import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

// ==========================================
// MODULE 1: PATIENT OBJECT (Eye Clinic)
// ==========================================
class EyePatient {
    int id;
    String name;
    String doctor;
    String type; // "Regular" or "Emergency"
    int priority; // 1-5 for Emergency (5 = most critical eye injury)
    String condition; // e.g., "Glaucoma", "Cataract", "Corneal Abrasion"

    public EyePatient(int id, String name, String doctor, String type, int priority, String condition) {
        this.id = id;
        this.name = name;
        this.doctor = doctor;
        this.type = type;
        this.priority = priority;
        this.condition = condition;
    }
}

// ==========================================
// MODULE 2: LENS LAB ORDER (From Restaurant System)
// Min-Heap based on lens prep time
// ==========================================
class LensOrder implements Comparable<LensOrder> {
    private String patientName;
    private String lensType; // e.g., "Progressive", "Bifocal", "Single Vision"
    private int prepTime; // minutes

    public LensOrder(String patientName, String lensType, int prepTime) {
        this.patientName = patientName;
        this.lensType = lensType;
        this.prepTime = prepTime;
    }
    public String getPatientName() { return patientName; }
    public String getLensType() { return lensType; }
    public int getPrepTime() { return prepTime; }

    @Override
    public int compareTo(LensOrder other) {
        return Integer.compare(this.prepTime, other.prepTime); // Min-Heap
    }
}

// ==========================================
// MODULE 3: BST FOR PATIENT EYE RECORD REGISTRY
// ==========================================
class EyePatientNode {
    EyePatient patient;
    EyePatientNode left, right;

    public EyePatientNode(EyePatient patient) {
        this.patient = patient;
        left = right = null;
    }
}

class EyePatientBST {
    EyePatientNode root;

    // Insert (Recursive)
    public void insert(EyePatient patient) {
        root = insertRec(root, patient);
    }
    private EyePatientNode insertRec(EyePatientNode root, EyePatient patient) {
        if (root == null) return new EyePatientNode(patient);
        if (patient.id < root.patient.id) {
            root.left = insertRec(root.left, patient);
        } else if (patient.id > root.patient.id) {
            root.right = insertRec(root.right, patient);
        } else {
            root.patient = patient; // Update if ID exists
        }
        return root;
    }

    // Delete (Recursive)
    public void delete(int id) {
        root = deleteRec(root, id);
    }
    private EyePatientNode deleteRec(EyePatientNode root, int id) {
        if (root == null) return root;
        if (id < root.patient.id) {
            root.left = deleteRec(root.left, id);
        } else if (id > root.patient.id) {
            root.right = deleteRec(root.right, id);
        } else {
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;
            root.patient = minValue(root.right);
            root.right = deleteRec(root.right, root.patient.id);
        }
        return root;
    }
    private EyePatient minValue(EyePatientNode root) {
        EyePatient minv = root.patient;
        while (root.left != null) {
            minv = root.left.patient;
            root = root.left;
        }
        return minv;
    }

    // Search
    public EyePatientNode search(int id) {
        return searchRec(root, id);
    }
    private EyePatientNode searchRec(EyePatientNode root, int id) {
        if (root == null || root.patient.id == id) return root;
        if (root.patient.id > id) return searchRec(root.left, id);
        return searchRec(root.right, id);
    }

    // In-Order Table Population
    public void populateTable(DefaultTableModel model) {
        model.setRowCount(0);
        inorderRec(root, model);
    }
    private void inorderRec(EyePatientNode root, DefaultTableModel model) {
        if (root != null) {
            inorderRec(root.left, model);
            model.addRow(new Object[]{root.patient.id, root.patient.name, root.patient.doctor, root.patient.type, root.patient.condition});
            inorderRec(root.right, model);
        }
    }

    // Traversals
    public String getTraversals() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pre-Order: ").append(preOrder(root)).append("\n");
        sb.append("In-Order:  ").append(inOrder(root)).append("\n");
        sb.append("Post-Order: ").append(postOrder(root)).append("\n");
        return sb.toString();
    }
    private String preOrder(EyePatientNode node) {
        if (node == null) return "";
        return node.patient.id + " " + preOrder(node.left) + preOrder(node.right);
    }
    private String inOrder(EyePatientNode node) {
        if (node == null) return "";
        return inOrder(node.left) + node.patient.id + " " + inOrder(node.right);
    }
    private String postOrder(EyePatientNode node) {
        if (node == null) return "";
        return postOrder(node.left) + postOrder(node.right) + node.patient.id + " ";
    }
}

// ==========================================
// MODULE 4: MAX HEAP FOR EMERGENCY EYE PATIENTS
// ==========================================
class EyeEmergencyHeap {
    private final ArrayList<EyePatient> heap = new ArrayList<>();

    public void insert(EyePatient patient) {
        heap.add(patient);
        siftUp(heap.size() - 1);
    }
    public EyePatient extractMax() {
        if (heap.isEmpty()) return null;
        EyePatient max = heap.get(0);
        EyePatient last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return max;
    }
    public ArrayList<EyePatient> getHeapData() { return heap; }
    public boolean isEmpty() { return heap.isEmpty(); }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (heap.get(index).priority > heap.get(parent).priority) {
                swap(index, parent);
                index = parent;
            } else break;
        }
    }
    private void siftDown(int index) {
        int size = heap.size();
        while (2 * index + 1 < size) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int largest = left;
            if (right < size && heap.get(right).priority > heap.get(left).priority) {
                largest = right;
            }
            if (heap.get(largest).priority > heap.get(index).priority) {
                swap(index, largest);
                index = largest;
            } else break;
        }
    }
    private void swap(int i, int j) {
        EyePatient temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}

// ==========================================
// MODULE 5: HEAP VISUAL PANEL
// ==========================================
class EyeHeapVisualPanel extends JPanel {
    private final EyeEmergencyHeap heap;
    private final int nodeRadius = 20;
    private final int rowHeight = 60;

    public EyeHeapVisualPanel(EyeEmergencyHeap heap) {
        this.heap = heap;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 300));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ArrayList<EyePatient> data = heap.getHeapData();
        if (data.isEmpty()) {
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("Emergency Eye Triage Empty", getWidth() / 2 - 110, getHeight() / 2);
            return;
        }
        drawNode(g2, 0, getWidth() / 2, 40, getWidth() / 4, data);
    }

    private void drawNode(Graphics2D g2, int index, int x, int y, int hGap, ArrayList<EyePatient> data) {
        if (index >= data.size()) return;
        int leftChild = 2 * index + 1;
        int rightChild = 2 * index + 2;

        g2.setColor(new Color(150, 150, 150));
        g2.setStroke(new BasicStroke(2));
        if (leftChild < data.size()) {
            g2.drawLine(x, y, x - hGap, y + rowHeight);
            drawNode(g2, leftChild, x - hGap, y + rowHeight, hGap / 2, data);
        }
        if (rightChild < data.size()) {
            g2.drawLine(x, y, x + hGap, y + rowHeight);
            drawNode(g2, rightChild, x + hGap, y + rowHeight, hGap / 2, data);
        }

        g2.setColor(new Color(220, 53, 69));
        g2.fillOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);
        g2.setColor(Color.DARK_GRAY);
        g2.drawOval(x - nodeRadius, y - nodeRadius, nodeRadius * 2, nodeRadius * 2);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        String valStr = String.valueOf(data.get(index).priority);
        FontMetrics fm = g2.getFontMetrics();
        int textX = x - fm.stringWidth(valStr) / 2;
        int textY = y + fm.getAscent() / 2 - 2;
        g2.drawString(valStr, textX, textY);
        
        g2.setColor(Color.GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString(data.get(index).name, x - 15, y + nodeRadius + 15);
    }
}

// ==========================================
// MAIN GUI: OPHTHALMOLOGIST CLINIC SYSTEM
// ==========================================
public class EyeClinicSystem extends JFrame {
    
    // --- Patient Module Variables ---
    private final Queue<EyePatient> regularQueue = new LinkedList<>();
    private final EyeEmergencyHeap emergencyHeap = new EyeEmergencyHeap();
    private final EyePatientBST patientBST = new EyePatientBST();
    
    private JTextField txtId, txtName;
    private JComboBox<String> cmbDoctor, cmbType, cmbPriority, cmbCondition;
    private JTextArea currentServingArea, traversalArea;
    private DefaultTableModel regularTableModel, emergencyTableModel, registryTableModel;
    private EyeHeapVisualPanel heapVisualPanel;
    private int orderCounter = 1;
    private int patientIdCounter = 1;

    // --- Lens Lab Module Variables ---
    private PriorityQueue<LensOrder> lensHeap = new PriorityQueue<>();
    private JTextField lensNameField, lensTypeField, lensTimeField;
    private DefaultTableModel lensTableModel;

    // --- Manasa Module Variables ---
    private JTextField txtN, txtA, txtB;
    private JTextArea manasaResultArea;

    public EyeClinicSystem() {
        setTitle("Ophthalmologist Clinic Management System (All Exercises Integrated)");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Patient Management", createPatientPanel());
        tabbedPane.addTab("Lens Lab Orders (Min-Heap)", createLensLabPanel());
        tabbedPane.addTab("Lens Supply Calculator (Manasa)", createManasaPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==========================================
    // TAB 1: PATIENT MANAGEMENT
    // ==========================================
    private JPanel createPatientPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.setBackground(new Color(240, 242, 245));
        
        controlPanel.add(new JLabel("Patient ID:"));
        txtId = new JTextField(5);
        controlPanel.add(txtId);
        
        controlPanel.add(new JLabel("Name:"));
        txtName = new JTextField(10);
        controlPanel.add(txtName);
        
        controlPanel.add(new JLabel("Doctor:"));
        cmbDoctor = new JComboBox<>(new String[]{"Dr. Reyes", "Dr. Santos", "Dr. Cruz"});
        controlPanel.add(cmbDoctor);
        
        controlPanel.add(new JLabel("Condition:"));
        cmbCondition = new JComboBox<>(new String[]{"Check-up", "Cataract", "Glaucoma", "Corneal Abrasion", "Retinal Detachment"});
        controlPanel.add(cmbCondition);
        
        controlPanel.add(new JLabel("Type:"));
        cmbType = new JComboBox<>(new String[]{"Regular", "Emergency"});
        controlPanel.add(cmbType);
        
        controlPanel.add(new JLabel("Priority (1-5):"));
        cmbPriority = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        cmbPriority.setEnabled(false);
        controlPanel.add(cmbPriority);
        
        JButton btnAdd = new JButton("Add Patient");
        JButton btnProcess = new JButton("Process Next");
        JButton btnDelete = new JButton("Delete Registry (BST)");
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnProcess);
        controlPanel.add(btnDelete);
        
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        // Left: Serving, Registry, Traversals
        JPanel leftPanel = new JPanel(new BorderLayout());
        
        JPanel servingPanel = new JPanel(new BorderLayout());
        servingPanel.setBorder(BorderFactory.createTitledBorder("Currently Serving"));
        currentServingArea = new JTextArea(4, 20);
        currentServingArea.setEditable(false);
        servingPanel.add(new JScrollPane(currentServingArea), BorderLayout.CENTER);
        
        JPanel registryPanel = new JPanel(new BorderLayout());
        registryPanel.setBorder(BorderFactory.createTitledBorder("Patient Eye Record Registry (BST - In-Order)"));
        registryTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Doctor", "Type", "Condition"}, 0);
        JTable registryTable = new JTable(registryTableModel);
        registryPanel.add(new JScrollPane(registryTable), BorderLayout.CENTER);
        
        traversalArea = new JTextArea(4, 20);
        traversalArea.setEditable(false);
        traversalArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        traversalArea.setBorder(BorderFactory.createTitledBorder("BST Traversals"));
        
        leftPanel.add(servingPanel, BorderLayout.NORTH);
        leftPanel.add(registryPanel, BorderLayout.CENTER);
        leftPanel.add(traversalArea, BorderLayout.SOUTH);
        
        mainSplit.setLeftComponent(leftPanel);
        
        // Right: Heap Visualizer and Tables
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        JPanel heapPanel = new JPanel(new BorderLayout());
        heapPanel.setBorder(BorderFactory.createTitledBorder("Emergency Eye Triage Max Heap"));
        heapVisualPanel = new EyeHeapVisualPanel(emergencyHeap);
        heapPanel.add(new JScrollPane(heapVisualPanel), BorderLayout.CENTER);
        
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        
        emergencyTableModel = new DefaultTableModel(new String[]{"Priority", "Name", "Condition"}, 0);
        JTable emergencyTable = new JTable(emergencyTableModel);
        JPanel emPanel = new JPanel(new BorderLayout());
        emPanel.setBorder(BorderFactory.createTitledBorder("Emergency Eye Triage (Priority)"));
        emPanel.add(new JScrollPane(emergencyTable), BorderLayout.CENTER);
        
        regularTableModel = new DefaultTableModel(new String[]{"Order", "Name", "Condition"}, 0);
        JTable regularTable = new JTable(regularTableModel);
        JPanel regPanel = new JPanel(new BorderLayout());
        regPanel.setBorder(BorderFactory.createTitledBorder("Regular Eye Clinic (FIFO)"));
        regPanel.add(new JScrollPane(regularTable), BorderLayout.CENTER);
        
        tablesPanel.add(emPanel);
        tablesPanel.add(regPanel);
        
        rightPanel.add(heapPanel, BorderLayout.CENTER);
        rightPanel.add(tablesPanel, BorderLayout.SOUTH);
        
        mainSplit.setRightComponent(rightPanel);
        mainSplit.setDividerLocation(500);
        
        mainPanel.add(mainSplit, BorderLayout.CENTER);

        cmbType.addActionListener(e -> cmbPriority.setEnabled(cmbType.getSelectedItem().equals("Emergency")));
        btnAdd.addActionListener(e -> addPatient());
        btnProcess.addActionListener(e -> processNext());
        btnDelete.addActionListener(e -> deleteRegistry());

        return mainPanel;
    }

    private void addPatient() {
        try {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Patient Name.");
                return;
            }
            int id = txtId.getText().trim().isEmpty() ? patientIdCounter++ : Integer.parseInt(txtId.getText().trim());
            String doctor = (String) cmbDoctor.getSelectedItem();
            String condition = (String) cmbCondition.getSelectedItem();
            String type = (String) cmbType.getSelectedItem();
            int priority = type.equals("Emergency") ? Integer.parseInt((String) cmbPriority.getSelectedItem()) : 0;
            
            EyePatient p = new EyePatient(id, name, doctor, type, priority, condition);
            patientBST.insert(p);
            updateRegistryTable();
            
            if (type.equals("Emergency")) {
                emergencyHeap.insert(p);
                emergencyTableModel.addRow(new Object[]{priority, name, condition});
            } else {
                regularQueue.add(p);
                regularTableModel.addRow(new Object[]{orderCounter++, name, condition});
            }
            heapVisualPanel.repaint();
            txtId.setText("");
            txtName.setText("");
            txtName.requestFocus();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid ID format. Leave empty for auto-ID.");
        }
    }
    
    private void processNext() {
        EyePatient p = null;
        if (!emergencyHeap.isEmpty()) {
            p = emergencyHeap.extractMax();
            for (int i = 0; i < emergencyTableModel.getRowCount(); i++) {
                if (emergencyTableModel.getValueAt(i, 1).equals(p.name)) {
                    emergencyTableModel.removeRow(i);
                    break;
                }
            }
        } else if (!regularQueue.isEmpty()) {
            p = regularQueue.poll();
            if (regularTableModel.getRowCount() > 0) regularTableModel.removeRow(0);
        }
        
        if (p != null) {
            currentServingArea.setText("Name: " + p.name + "\nCondition: " + p.condition + 
                "\nType: " + p.type + 
                (p.type.equals("Emergency") ? " (Priority " + p.priority + ")" : "") + 
                "\nDoctor: " + p.doctor);
            heapVisualPanel.repaint();
        } else {
            currentServingArea.setText("No patients waiting.");
        }
    }
    
    private void deleteRegistry() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            patientBST.delete(id);
            updateRegistryTable();
            JOptionPane.showMessageDialog(this, "Patient ID " + id + " deleted from eye record registry.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID to delete from registry.");
        }
    }
    
    private void updateRegistryTable() {
        patientBST.populateTable(registryTableModel);
        traversalArea.setText(patientBST.getTraversals());
    }

    // ==========================================
    // TAB 2: LENS LAB ORDERS (From Restaurant Heap System)
    // ==========================================
    private JPanel createLensLabPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(new Color(245, 245, 245));
        
        lensNameField = new JTextField();
        lensTypeField = new JTextField();
        lensTimeField = new JTextField();
        
        inputPanel.add(new JLabel("Patient Name:"));
        inputPanel.add(new JLabel("Lens Type:"));
        inputPanel.add(new JLabel("Prep Time (Mins):"));
        inputPanel.add(new JLabel("Action:"));
        inputPanel.add(lensNameField);
        inputPanel.add(lensTypeField);
        inputPanel.add(lensTimeField);
        
        JButton addButton = new JButton("Add Lens Order (Push)");
        addButton.setBackground(new Color(46, 139, 87));
        addButton.setForeground(Color.WHITE);
        inputPanel.add(addButton);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        lensTableModel = new DefaultTableModel(new String[]{"Patient", "Lens Type", "Prep Time (Mins)"}, 0);
        JTable lensTable = new JTable(lensTableModel);
        panel.add(new JScrollPane(lensTable), BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel();
        controlPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton processButton = new JButton("Process Next Quick Lens Order (Pop Heap)");
        processButton.setBackground(new Color(220, 20, 60));
        processButton.setForeground(Color.WHITE);
        controlPanel.add(processButton);
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        addButton.addActionListener(e -> addLensOrder());
        processButton.addActionListener(e -> processNextLensOrder());
        
        return panel;
    }
    
    private void addLensOrder() {
        String name = lensNameField.getText().trim();
        String type = lensTypeField.getText().trim();
        String timeStr = lensTimeField.getText().trim();
        
        if (name.isEmpty() || type.isEmpty() || timeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }
        try {
            int time = Integer.parseInt(timeStr);
            LensOrder newOrder = new LensOrder(name, type, time);
            lensHeap.add(newOrder);
            refreshLensTable();
            lensNameField.setText("");
            lensTypeField.setText("");
            lensTimeField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Prep time must be a valid number!");
        }
    }
    
    private void processNextLensOrder() {
        if (lensHeap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No lens orders left in the queue!");
            return;
        }
        LensOrder nextOrder = lensHeap.poll();
        JOptionPane.showMessageDialog(this, 
                "Now Preparing Lens:\nPatient: " + nextOrder.getPatientName() + 
                "\nLens Type: " + nextOrder.getLensType() + 
                "\nPrep Time: " + nextOrder.getPrepTime() + " mins");
        refreshLensTable();
    }
    
    private void refreshLensTable() {
        lensTableModel.setRowCount(0);
        for (LensOrder order : lensHeap) {
            lensTableModel.addRow(new Object[]{order.getPatientName(), order.getLensType(), order.getPrepTime()});
        }
    }

    // ==========================================
    // TAB 3: MANASA AND STONES (Lens Supply Calculator)
    // ==========================================
    private JPanel createManasaPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Lens Supply Calculator (Manasa & Stones)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Number of deliveries (n):"), gbc);
        txtN = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtN, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Shipment size a (lenses):"), gbc);
        txtA = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtA, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Shipment size b (lenses):"), gbc);
        txtB = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtB, gbc);

        JButton btnCalculate = new JButton("Calculate Possible Total Lenses");
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        inputPanel.add(btnCalculate, gbc);

        manasaResultArea = new JTextArea(10, 40);
        manasaResultArea.setEditable(false);
        manasaResultArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(manasaResultArea);

        panel.add(inputPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        btnCalculate.addActionListener(e -> calculateManasa());

        return panel;
    }

    private void calculateManasa() {
        try {
            int n = Integer.parseInt(txtN.getText().trim());
            int a = Integer.parseInt(txtA.getText().trim());
            int b = Integer.parseInt(txtB.getText().trim());

            if (n <= 0) {
                manasaResultArea.setText("Error: n must be >= 1");
                return;
            }

            List<Integer> results = stones(n, a, b);
            StringBuilder sb = new StringBuilder("Possible Total Lens Counts After " + (n-1) + " Deliveries:\n");
            for (int val : results) {
                sb.append(val).append(" ");
            }
            manasaResultArea.setText(sb.toString());

        } catch (NumberFormatException ex) {
            manasaResultArea.setText("Error: Please enter valid integers.");
        }
    }

    public static List<Integer> stones(int n, int a, int b) {
        int steps = n - 1;
        List<Integer> result = new ArrayList<>();
        if (a == b) {
            result.add(steps * a);
            return result;
        }
        int min = Math.min(a, b);
        int max = Math.max(a, b);
        for (int i = 0; i <= steps; i++) {
            int value = (steps - i) * min + i * max;
            result.add(value);
        }
        return result;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EyeClinicSystem().setVisible(true));
    }
}
