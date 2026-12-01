import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

// ==========================================
// MODULE 1: PATIENT OBJECT
// ==========================================
class Patient {
    int id;
    String name;
    String doctor;
    String type; // "Regular" or "Emergency"
    int priority; // 1-5 for Emergency

    public Patient(int id, String name, String doctor, String type, int priority) {
        this.id = id;
        this.name = name;
        this.doctor = doctor;
        this.type = type;
        this.priority = priority;
    }
}

// ==========================================
// MODULE 2: PHARMACY ORDER (From Restaurant System)
// Min-Heap based on prep time
// ==========================================
class PharmacyOrder implements Comparable<PharmacyOrder> {
    private String patientName;
    private String medicine;
    private int prepTime;

    public PharmacyOrder(String patientName, String medicine, int prepTime) {
        this.patientName = patientName;
        this.medicine = medicine;
        this.prepTime = prepTime;
    }
    public String getPatientName() { return patientName; }
    public String getMedicine() { return medicine; }
    public int getPrepTime() { return prepTime; }

    @Override
    public int compareTo(PharmacyOrder other) {
        return Integer.compare(this.prepTime, other.prepTime); // Min-Heap
    }
}

// ==========================================
// MODULE 3: BST FOR PATIENT REGISTRY (From Enrollment / BST Exercises)
// ==========================================
class PatientNode {
    Patient patient;
    PatientNode left, right;

    public PatientNode(Patient patient) {
        this.patient = patient;
        left = right = null;
    }
}

class PatientBST {
    PatientNode root;

    // Insert (Recursive)
    public void insert(Patient patient) {
        root = insertRec(root, patient);
    }
    private PatientNode insertRec(PatientNode root, Patient patient) {
        if (root == null) return new PatientNode(patient);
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
    private PatientNode deleteRec(PatientNode root, int id) {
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
    private Patient minValue(PatientNode root) {
        Patient minv = root.patient;
        while (root.left != null) {
            minv = root.left.patient;
            root = root.left;
        }
        return minv;
    }

    // Search
    public PatientNode search(int id) {
        return searchRec(root, id);
    }
    private PatientNode searchRec(PatientNode root, int id) {
        if (root == null || root.patient.id == id) return root;
        if (root.patient.id > id) return searchRec(root.left, id);
        return searchRec(root.right, id);
    }

    // In-Order Table Population
    public void populateTable(DefaultTableModel model) {
        model.setRowCount(0);
        inorderRec(root, model);
    }
    private void inorderRec(PatientNode root, DefaultTableModel model) {
        if (root != null) {
            inorderRec(root.left, model);
            model.addRow(new Object[]{root.patient.id, root.patient.name, root.patient.doctor, root.patient.type});
            inorderRec(root.right, model);
        }
    }

    // Traversals (From BST Traversal Exercise)
    public String getTraversals() {
        StringBuilder sb = new StringBuilder();
        sb.append("Pre-Order: ").append(preOrder(root)).append("\n");
        sb.append("In-Order:  ").append(inOrder(root)).append("\n");
        sb.append("Post-Order: ").append(postOrder(root)).append("\n");
        return sb.toString();
    }
    private String preOrder(PatientNode node) {
        if (node == null) return "";
        return node.patient.id + " " + preOrder(node.left) + preOrder(node.right);
    }
    private String inOrder(PatientNode node) {
        if (node == null) return "";
        return inOrder(node.left) + node.patient.id + " " + inOrder(node.right);
    }
    private String postOrder(PatientNode node) {
        if (node == null) return "";
        return postOrder(node.left) + postOrder(node.right) + node.patient.id + " ";
    }
}

// ==========================================
// MODULE 4: MAX HEAP FOR EMERGENCY PATIENTS (From Heap Visualizer)
// ==========================================
class EmergencyHeap {
    private final ArrayList<Patient> heap = new ArrayList<>();

    public void insert(Patient patient) {
        heap.add(patient);
        siftUp(heap.size() - 1);
    }
    public Patient extractMax() {
        if (heap.isEmpty()) return null;
        Patient max = heap.get(0);
        Patient last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return max;
    }
    public ArrayList<Patient> getHeapData() { return heap; }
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
        Patient temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}

// ==========================================
// MODULE 5: HEAP VISUAL PANEL (From Heap Visualizer)
// ==========================================
class HeapVisualPanel extends JPanel {
    private final EmergencyHeap heap;
    private final int nodeRadius = 20;
    private final int rowHeight = 60;

    public HeapVisualPanel(EmergencyHeap heap) {
        this.heap = heap;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(400, 300));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        ArrayList<Patient> data = heap.getHeapData();
        if (data.isEmpty()) {
            g2.setColor(Color.LIGHT_GRAY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("Emergency Heap Empty", getWidth() / 2 - 100, getHeight() / 2);
            return;
        }
        drawNode(g2, 0, getWidth() / 2, 40, getWidth() / 4, data);
    }

    private void drawNode(Graphics2D g2, int index, int x, int y, int hGap, ArrayList<Patient> data) {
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
// MAIN GUI: HOSPITAL MANAGEMENT SYSTEM (TABBED)
// ==========================================
public class HospitalSystem extends JFrame {
    
    // --- Hospital Module Variables ---
    private final Queue<Patient> regularQueue = new LinkedList<>();
    private final EmergencyHeap emergencyHeap = new EmergencyHeap();
    private final PatientBST patientBST = new PatientBST();
    
    private JTextField txtId, txtName;
    private JComboBox<String> cmbDoctor, cmbType, cmbPriority;
    private JTextArea currentServingArea, traversalArea;
    private DefaultTableModel regularTableModel, emergencyTableModel, registryTableModel;
    private HeapVisualPanel heapVisualPanel;
    private int orderCounter = 1;
    private int patientIdCounter = 1;

    // --- Pharmacy Module Variables ---
    private PriorityQueue<PharmacyOrder> pharmacyHeap = new PriorityQueue<>();
    private JTextField pharmNameField, pharmItemField, pharmTimeField;
    private DefaultTableModel pharmTableModel;

    // --- Manasa Module Variables ---
    private JTextField txtN, txtA, txtB;
    private JTextArea manasaResultArea;

    public HospitalSystem() {
        setTitle("Complete Hospital Management System (All Exercises Integrated)");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Patient Management", createHospitalPanel());
        tabbedPane.addTab("Pharmacy Orders (Min-Heap)", createPharmacyPanel());
        tabbedPane.addTab("Manasa & Stones (Supply Calc)", createManasaPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==========================================
    // TAB 1: HOSPITAL PATIENT MANAGEMENT
    // ==========================================
    private JPanel createHospitalPanel() {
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
        cmbDoctor = new JComboBox<>(new String[]{"Dr. One", "Dr. Two", "Dr. Three"});
        controlPanel.add(cmbDoctor);
        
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
        registryPanel.setBorder(BorderFactory.createTitledBorder("Patient Registry (BST - In-Order)"));
        registryTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Doctor", "Type"}, 0);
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
        heapPanel.setBorder(BorderFactory.createTitledBorder("Emergency Max Heap Visualizer"));
        heapVisualPanel = new HeapVisualPanel(emergencyHeap);
        heapPanel.add(new JScrollPane(heapVisualPanel), BorderLayout.CENTER);
        
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        
        emergencyTableModel = new DefaultTableModel(new String[]{"Priority", "Name", "Doctor"}, 0);
        JTable emergencyTable = new JTable(emergencyTableModel);
        JPanel emPanel = new JPanel(new BorderLayout());
        emPanel.setBorder(BorderFactory.createTitledBorder("Emergency Waiting (Priority)"));
        emPanel.add(new JScrollPane(emergencyTable), BorderLayout.CENTER);
        
        regularTableModel = new DefaultTableModel(new String[]{"Order", "Name", "Doctor"}, 0);
        JTable regularTable = new JTable(regularTableModel);
        JPanel regPanel = new JPanel(new BorderLayout());
        regPanel.setBorder(BorderFactory.createTitledBorder("Regular Waiting (FIFO)"));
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
            String type = (String) cmbType.getSelectedItem();
            int priority = type.equals("Emergency") ? Integer.parseInt((String) cmbPriority.getSelectedItem()) : 0;
            
            Patient p = new Patient(id, name, doctor, type, priority);
            patientBST.insert(p);
            updateRegistryTable();
            
            if (type.equals("Emergency")) {
                emergencyHeap.insert(p);
                emergencyTableModel.addRow(new Object[]{priority, name, doctor});
            } else {
                regularQueue.add(p);
                regularTableModel.addRow(new Object[]{orderCounter++, name, doctor});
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
        Patient p = null;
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
            currentServingArea.setText("Name: " + p.name + "\nType: " + p.type + 
                (p.type.equals("Emergency") ? " (" + p.priority + ")" : "") + 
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
            JOptionPane.showMessageDialog(this, "Patient ID " + id + " deleted from registry.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid ID to delete from registry.");
        }
    }
    
    private void updateRegistryTable() {
        patientBST.populateTable(registryTableModel);
        traversalArea.setText(patientBST.getTraversals());
    }

    // ==========================================
    // TAB 2: PHARMACY ORDERS (From Restaurant Heap System)
    // ==========================================
    private JPanel createPharmacyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        JPanel inputPanel = new JPanel(new GridLayout(2, 4, 8, 8));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        inputPanel.setBackground(new Color(245, 245, 245));
        
        pharmNameField = new JTextField();
        pharmItemField = new JTextField();
        pharmTimeField = new JTextField();
        
        inputPanel.add(new JLabel("Patient Name:"));
        inputPanel.add(new JLabel("Medicine:"));
        inputPanel.add(new JLabel("Prep Time (Mins):"));
        inputPanel.add(new JLabel("Action:"));
        inputPanel.add(pharmNameField);
        inputPanel.add(pharmItemField);
        inputPanel.add(pharmTimeField);
        
        JButton addButton = new JButton("Add Order (Push)");
        addButton.setBackground(new Color(46, 139, 87));
        addButton.setForeground(Color.WHITE);
        inputPanel.add(addButton);
        
        panel.add(inputPanel, BorderLayout.NORTH);
        
        pharmTableModel = new DefaultTableModel(new String[]{"Patient", "Medicine", "Prep Time (Mins)"}, 0);
        JTable pharmTable = new JTable(pharmTableModel);
        panel.add(new JScrollPane(pharmTable), BorderLayout.CENTER);
        
        JPanel controlPanel = new JPanel();
        controlPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton processButton = new JButton("Process Next Quick Order (Pop Heap)");
        processButton.setBackground(new Color(220, 20, 60));
        processButton.setForeground(Color.WHITE);
        controlPanel.add(processButton);
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        addButton.addActionListener(e -> addPharmacyOrder());
        processButton.addActionListener(e -> processNextPharmacyOrder());
        
        return panel;
    }
    
    private void addPharmacyOrder() {
        String name = pharmNameField.getText().trim();
        String item = pharmItemField.getText().trim();
        String timeStr = pharmTimeField.getText().trim();
        
        if (name.isEmpty() || item.isEmpty() || timeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }
        try {
            int time = Integer.parseInt(timeStr);
            PharmacyOrder newOrder = new PharmacyOrder(name, item, time);
            pharmacyHeap.add(newOrder);
            refreshPharmTable();
            pharmNameField.setText("");
            pharmItemField.setText("");
            pharmTimeField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Prep time must be a valid number!");
        }
    }
    
    private void processNextPharmacyOrder() {
        if (pharmacyHeap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No orders left in the queue!");
            return;
        }
        PharmacyOrder nextOrder = pharmacyHeap.poll();
        JOptionPane.showMessageDialog(this, 
                "Now Preparing:\nPatient: " + nextOrder.getPatientName() + 
                "\nMedicine: " + nextOrder.getMedicine() + 
                "\nPrep Time: " + nextOrder.getPrepTime() + " mins");
        refreshPharmTable();
    }
    
    private void refreshPharmTable() {
        pharmTableModel.setRowCount(0);
        for (PharmacyOrder order : pharmacyHeap) {
            pharmTableModel.addRow(new Object[]{order.getPatientName(), order.getMedicine(), order.getPrepTime()});
        }
    }

    // ==========================================
    // TAB 3: MANASA AND STONES (Supply Calculator)
    // ==========================================
    private JPanel createManasaPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Manasa & Stones: Hospital Supply Distribution Solver"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Number of non-zero stones (n):"), gbc);
        txtN = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtN, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Difference a:"), gbc);
        txtA = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtA, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Difference b:"), gbc);
        txtB = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtB, gbc);

        JButton btnCalculate = new JButton("Calculate Possible Last Stones");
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
            StringBuilder sb = new StringBuilder("Possible Last Stone Values:\n");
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
        SwingUtilities.invokeLater(() -> new CompleteHospitalSystem().setVisible(true));
    }
}
