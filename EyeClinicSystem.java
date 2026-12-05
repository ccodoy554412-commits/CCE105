import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

class EyePatient {
    int id;
    String name;
    String doctor;
    String type;
    int priority;
    String condition;
    String needs;

    public EyePatient(int id, String name, String doctor, String type, int priority, String condition, String needs) {
        this.id = id;
        this.name = name;
        this.doctor = doctor;
        this.type = type;
        this.priority = priority;
        this.condition = condition;
        this.needs = needs;
    }
}

class LensOrder implements Comparable<LensOrder> {
    private String patientName;
    private String lensType;
    private int prepTime;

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
        return Integer.compare(this.prepTime, other.prepTime);
    }
}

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
            root.patient = patient;
        }
        return root;
    }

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

    public EyePatientNode search(int id) {
        return searchRec(root, id);
    }
    private EyePatientNode searchRec(EyePatientNode root, int id) {
        if (root == null || root.patient.id == id) return root;
        if (root.patient.id > id) return searchRec(root.left, id);
        return searchRec(root.right, id);
    }

    public void populateTable(DefaultTableModel model) {
        model.setRowCount(0);
        inorderRec(root, model);
    }
    private void inorderRec(EyePatientNode root, DefaultTableModel model) {
        if (root != null) {
            inorderRec(root.left, model);
            model.addRow(new Object[]{
                root.patient.id, root.patient.name, root.patient.doctor, 
                root.patient.type, root.patient.condition, root.patient.needs
            });
            inorderRec(root.right, model);
        }
    }

    // --- SAVE/Load Helpers for BST ---
    public void saveToFile(PrintWriter writer) {
        saveRec(root, writer);
    }
    private void saveRec(EyePatientNode node, PrintWriter writer) {
        if (node != null) {
            saveRec(node.left, writer);
            EyePatient p = node.patient;
            writer.println(p.id + "," + p.name + "," + p.doctor + "," + 
                           p.type + "," + p.priority + "," + p.condition + "," + p.needs);
            saveRec(node.right, writer);
        }
    }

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

public class EyeClinicSystem extends JFrame {
    
    private final Queue<EyePatient> regularQueue = new LinkedList<>();
    private final EyeEmergencyHeap emergencyHeap = new EyeEmergencyHeap();
    private final EyePatientBST patientBST = new EyePatientBST();
    
    private JTextField txtId, txtName;
    private JComboBox<String> cmbDoctor, cmbType, cmbPriority, cmbCondition, cmbNeeds;
    private JTextArea currentServingArea, traversalArea;
    private DefaultTableModel regularTableModel, emergencyTableModel, registryTableModel;
    private EyeHeapVisualPanel heapVisualPanel;
    private int orderCounter = 1;
    private int patientIdCounter = 1;

    private PriorityQueue<LensOrder> lensHeap = new PriorityQueue<>();
    private JTextField lensNameField, lensTypeField, lensTimeField;
    private DefaultTableModel lensTableModel;

    private JTextField txtN, txtA, txtB;
    private JComboBox<String> cmbSupplyType;
    private JTextArea manasaResultArea;

    // File names for persistence
    private static final String PATIENTS_FILE = "eye_clinic_patients.txt";
    private static final String LENS_FILE = "eye_clinic_lens_orders.txt";
    private static final String SUPPLIES_FILE = "eye_clinic_supplies.txt";

    public EyeClinicSystem() {
        setTitle("Ophthalmologist Clinic Management System");
        setSize(1350, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Patient Management", createPatientPanel());
        tabbedPane.addTab("Lens Lab Orders", createLensLabPanel());
        tabbedPane.addTab("Supply Calculator", createManasaPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // Load saved data on startup
        loadAllData();
    }

    // SAVE & LOAD LOGIC
    
    private void saveAllData() {
        try {
            // 1. Save Patients (from BST)
            try (PrintWriter writer = new PrintWriter(new FileWriter(PATIENTS_FILE))) {
                patientBST.saveToFile(writer);
            }

            // 2. Save Lens Orders (from PriorityQueue)
            try (PrintWriter writer = new PrintWriter(new FileWriter(LENS_FILE))) {
                for (LensOrder order : lensHeap) {
                    writer.println(order.getPatientName() + "," + order.getLensType() + "," + order.getPrepTime());
                }
            }

            // 3. Save Supply Calculation History (just the most recent result)
            try (PrintWriter writer = new PrintWriter(new FileWriter(SUPPLIES_FILE))) {
                writer.println(manasaResultArea.getText());
            }

            JOptionPane.showMessageDialog(this, "All data saved successfully to local files!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + ex.getMessage());
        }
    }

    private void loadAllData() {
        //Load Patients into BST, Queues, and Tables
        File patientFile = new File(PATIENTS_FILE);
        if (patientFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(patientFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 7) {
                        int id = Integer.parseInt(parts[0]);
                        String name = parts[1];
                        String doctor = parts[2];
                        String type = parts[3];
                        int priority = Integer.parseInt(parts[4]);
                        String condition = parts[5];
                        String needs = parts[6];
                        
                        EyePatient p = new EyePatient(id, name, doctor, type, priority, condition, needs);
                        
                        patientBST.insert(p);
                        patientIdCounter = Math.max(patientIdCounter, id + 1);

                        if (type.equals("Emergency")) {
                            emergencyHeap.insert(p);
                            emergencyTableModel.addRow(new Object[]{priority, name, condition, needs});
                        } else {
                            regularQueue.add(p);
                            regularTableModel.addRow(new Object[]{orderCounter++, name, condition, needs});
                        }
                    }
                }
                updateRegistryTable();
                heapVisualPanel.repaint();
            } catch (Exception ex) {
                System.out.println("Error loading patients: " + ex.getMessage());
            }
        }

        // 2. Load Lens Orders
        File lensFile = new File(LENS_FILE);
        if (lensFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(lensFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length == 3) {
                        LensOrder order = new LensOrder(parts[0], parts[1], Integer.parseInt(parts[2]));
                        lensHeap.add(order);
                    }
                }
                refreshLensTable();
            } catch (Exception ex) {
                System.out.println("Error loading lens orders: " + ex.getMessage());
            }
        }

        // 3. Load Supply History
        File supplyFile = new File(SUPPLIES_FILE);
        if (supplyFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(supplyFile))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                manasaResultArea.setText(sb.toString());
            } catch (Exception ex) {
                System.out.println("Error loading supply history: " + ex.getMessage());
            }
        }
    }

    // TAB 1: PATIENT MANAGEMENT
    private JPanel createPatientPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel controlPanel = new JPanel(new GridLayout(3, 1));
        controlPanel.setBackground(new Color(240, 242, 245));
        
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.setBackground(new Color(240, 242, 245));
        row1.add(new JLabel("Patient ID:"));
        txtId = new JTextField(5);
        row1.add(txtId);
        row1.add(new JLabel("Name:"));
        txtName = new JTextField(10);
        row1.add(txtName);
        row1.add(new JLabel("Doctor:"));
        cmbDoctor = new JComboBox<>(new String[]{"Dr. Reyes", "Dr. Santos", "Dr. Cruz"});
        row1.add(cmbDoctor);
        row1.add(new JLabel("Condition:"));
        cmbCondition = new JComboBox<>(new String[]{"Check-up", "Cataract", "Glaucoma", "Corneal Abrasion", "Retinal Detachment"});
        row1.add(cmbCondition);
        
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.setBackground(new Color(240, 242, 245));
        row2.add(new JLabel("Needs:"));
        cmbNeeds = new JComboBox<>(new String[]{"None", "Glasses", "Eyedrops", "Both"});
        row2.add(cmbNeeds);
        row2.add(new JLabel("Type:"));
        cmbType = new JComboBox<>(new String[]{"Regular", "Emergency"});
        row2.add(cmbType);
        row2.add(new JLabel("Priority (1-5):"));
        cmbPriority = new JComboBox<>(new String[]{"1", "2", "3", "4", "5"});
        cmbPriority.setEnabled(false);
        row2.add(cmbPriority);
        
        JButton btnAdd = new JButton("Add Patient");
        JButton btnProcess = new JButton("Process Next");
        JButton btnDelete = new JButton("Delete Registry");
        row2.add(btnAdd);
        row2.add(btnProcess);
        row2.add(btnDelete);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.setBackground(new Color(240, 242, 245));
        JButton btnSave = new JButton("Save All Data");
        btnSave.setBackground(new Color(46, 139, 87));
        btnSave.setForeground(Color.WHITE);
        row3.add(btnSave);
        
        controlPanel.add(row1);
        controlPanel.add(row2);
        controlPanel.add(row3);
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        
        JPanel servingPanel = new JPanel(new BorderLayout());
        servingPanel.setBorder(BorderFactory.createTitledBorder("Currently Serving"));
        currentServingArea = new JTextArea(4, 20);
        currentServingArea.setEditable(false);
        servingPanel.add(new JScrollPane(currentServingArea), BorderLayout.CENTER);
        
        JPanel registryPanel = new JPanel(new BorderLayout());
        registryPanel.setBorder(BorderFactory.createTitledBorder("Patient Eye Record Registry (BST)"));
        registryTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Doctor", "Type", "Condition", "Needs"}, 0);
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
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        JPanel heapPanel = new JPanel(new BorderLayout());
        heapPanel.setBorder(BorderFactory.createTitledBorder("Emergency Eye Triage Max Heap"));
        heapVisualPanel = new EyeHeapVisualPanel(emergencyHeap);
        heapPanel.add(new JScrollPane(heapVisualPanel), BorderLayout.CENTER);
        
        JPanel tablesPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        
        emergencyTableModel = new DefaultTableModel(new String[]{"Priority", "Name", "Condition", "Needs"}, 0);
        JTable emergencyTable = new JTable(emergencyTableModel);
        JPanel emPanel = new JPanel(new BorderLayout());
        emPanel.setBorder(BorderFactory.createTitledBorder("Emergency Eye Triage (Priority)"));
        emPanel.add(new JScrollPane(emergencyTable), BorderLayout.CENTER);
        
        regularTableModel = new DefaultTableModel(new String[]{"Order", "Name", "Condition", "Needs"}, 0);
        JTable regularTable = new JTable(regularTableModel);
        JPanel regPanel = new JPanel(new BorderLayout());
        regPanel.setBorder(BorderFactory.createTitledBorder("Regular Eye Clinic (FIFO)"));
        regPanel.add(new JScrollPane(regularTable), BorderLayout.CENTER);
        
        tablesPanel.add(emPanel);
        tablesPanel.add(regPanel);
        
        rightPanel.add(heapPanel, BorderLayout.CENTER);
        rightPanel.add(tablesPanel, BorderLayout.SOUTH);
        
        mainSplit.setRightComponent(rightPanel);
        mainSplit.setDividerLocation(520);
        
        mainPanel.add(mainSplit, BorderLayout.CENTER);

        cmbType.addActionListener(e -> cmbPriority.setEnabled(cmbType.getSelectedItem().equals("Emergency")));
        btnAdd.addActionListener(e -> addPatient());
        btnProcess.addActionListener(e -> processNext());
        btnDelete.addActionListener(e -> deleteRegistry());
        btnSave.addActionListener(e -> saveAllData());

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
            String needs = (String) cmbNeeds.getSelectedItem();
            String type = (String) cmbType.getSelectedItem();
            int priority = type.equals("Emergency") ? Integer.parseInt((String) cmbPriority.getSelectedItem()) : 0;
            
            EyePatient p = new EyePatient(id, name, doctor, type, priority, condition, needs);
            patientBST.insert(p);
            updateRegistryTable();
            
            if (type.equals("Emergency")) {
                emergencyHeap.insert(p);
                emergencyTableModel.addRow(new Object[]{priority, name, condition, needs});
            } else {
                regularQueue.add(p);
                regularTableModel.addRow(new Object[]{orderCounter++, name, condition, needs});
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
            String prescription = p.needs.equals("None") ? "No prescription needed" :
                                 p.needs.equals("Both") ? "Prescribe: Glasses + Eyedrops" :
                                 "Prescribe: " + p.needs;
            currentServingArea.setText(
                "Name: " + p.name + 
                "\nCondition: " + p.condition + 
                "\nType: " + p.type + (p.type.equals("Emergency") ? " (Priority " + p.priority + ")" : "") + 
                "\nDoctor: " + p.doctor + 
                "\n" + prescription
            );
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

    // TAB 2: LENS LAB ORDERS (Min-Heap)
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

    // TAB 3: SUPPLY CALCULATOR
    private JPanel createManasaPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Supply Calculator"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Supply Type:"), gbc);
        cmbSupplyType = new JComboBox<>(new String[]{"Glasses (frames/lenses)", "Eyedrops (bottles)"});
        gbc.gridx = 1; inputPanel.add(cmbSupplyType, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Number of deliveries (n):"), gbc);
        txtN = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtN, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Shipment size a (units):"), gbc);
        txtA = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtA, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        inputPanel.add(new JLabel("Shipment size b (units):"), gbc);
        txtB = new JTextField(10);
        gbc.gridx = 1; inputPanel.add(txtB, gbc);

        JButton btnCalculate = new JButton("Calculate Possible Total Supplies");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        inputPanel.add(btnCalculate, gbc);

        manasaResultArea = new JTextArea(10, 45);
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
            String supplyType = (String) cmbSupplyType.getSelectedItem();

            if (n <= 0) {
                manasaResultArea.setText("Error: n must be >= 1");
                return;
            }

            List<Integer> results = stones(n, a, b);
            StringBuilder sb = new StringBuilder();
            sb.append("Supply Type: ").append(supplyType).append("\n");
            sb.append("Possible Total Supplies After ").append(n-1).append(" Deliveries:\n");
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