import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

// Item class for inventory
class Item implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int quantity;
    private double price;

    public Item(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    @Override
    public String toString() {
        return name + " | Qty: " + quantity + " | Price: $" + price;
    }
}

// Patient class with Concerned Doctor
class Patient implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int age;
    private String contact;
    private String concernedDoctor;

    public Patient(String name, int age, String contact, String concernedDoctor) {
        this.name = name;
        this.age = age;
        this.contact = contact;
        this.concernedDoctor = concernedDoctor;
    }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getContact() { return contact; }
    public String getConcernedDoctor() { return concernedDoctor; }
    @Override
    public String toString() {
        return name + " | Age: " + age + " | Contact: " + contact + " | Doctor: " + concernedDoctor;
    }
}

public class MedicalBillingSystem extends JFrame {
    // Login credentials
    private final String USERNAME = "admin";
    private final String PASSWORD = "forever";

    // Data files
    private final String INVENTORY_FILE = "inventory.dat";
    private final String PATIENT_FILE = "patients.dat";

    // Data lists
    private java.util.List<Item> inventory;
    private java.util.List<Patient> patients;

    // Components
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Login components
    private JTextField usernameField;
    private JPasswordField passwordField;

    // Inventory components
    private DefaultListModel<String> inventoryListModel;
    private JList<String> inventoryJList;
    private JTextField itemNameField, itemQtyField, itemPriceField;

    // Billing components
    private DefaultListModel<String> billingInventoryListModel;
    private JList<String> billingInventoryJList;
    private DefaultListModel<String> billItemsListModel;
    private JList<String> billItemsJList;
    private JButton addToBillButton, generateBillButton;
    private JLabel billTotalLabel;

    // Patient components
    private DefaultListModel<String> patientListModel;
    private JList<String> patientJList;
    private JTextField patientNameField, patientAgeField, patientContactField, patientDoctorField;

    public MedicalBillingSystem() {
        setTitle("Medical Billing System");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        loadData();

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(createLoginPanel(), "Login");
        mainPanel.add(createDashboardPanel(), "Dashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    // Load inventory and patients from files (or initialize empty)
    private void loadData() {
        inventory = loadListFromFile(INVENTORY_FILE);
        if (inventory == null) {
            inventory = new ArrayList<>();
            // Add some default items
            inventory.add(new Item("Paracetamol", 100, 0.50));
            inventory.add(new Item("Ibuprofen", 50, 0.75));
            inventory.add(new Item("Amoxicillin", 40, 1.20));
        }

        patients = loadListFromFile(PATIENT_FILE);
        if (patients == null) {
            patients = new ArrayList<>();
        }
    }

    // Generic method to load list from file
    @SuppressWarnings("unchecked")
    private <T> java.util.List<T> loadListFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (java.util.List<T>) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }

    // Generic method to save list to file
    private <T> void saveListToFile(java.util.List<T> list, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage());
        }
    }

    // Login panel
    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel userLabel = new JLabel("Username:");
        JLabel passLabel = new JLabel("Password:");

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        JButton loginButton = new JButton("Login");

        loginButton.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            if (user.equals(USERNAME) && pass.equals(PASSWORD)) {
                usernameField.setText("");
                passwordField.setText("");
                refreshInventoryList();
                refreshBillingInventoryList();
                refreshPatientList();
                cardLayout.show(mainPanel, "Dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(userLabel, gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passLabel, gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(loginButton, gbc);

        return panel;
    }

    // Dashboard with tabs for Inventory, Billing, Patients
    private JPanel createDashboardPanel() {
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Inventory", createInventoryPanel());
        tabbedPane.addTab("Billing", createBillingPanel());
        tabbedPane.addTab("Patients", createPatientPanel());

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(tabbedPane, BorderLayout.CENTER);

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            saveAllData();
            cardLayout.show(mainPanel, "Login");
        });
        panel.add(logoutButton, BorderLayout.SOUTH);

        return panel;
    }

    // Inventory Panel
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        inventoryListModel = new DefaultListModel<>();
        inventoryJList = new JList<>(inventoryListModel);
        JScrollPane scrollPane = new JScrollPane(inventoryJList);

        JPanel addPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Item"));

        itemNameField = new JTextField();
        itemQtyField = new JTextField();
        itemPriceField = new JTextField();

        addPanel.add(new JLabel("Item Name:"));
        addPanel.add(itemNameField);
        addPanel.add(new JLabel("Quantity:"));
        addPanel.add(itemQtyField);
        addPanel.add(new JLabel("Price per Unit:"));
        addPanel.add(itemPriceField);

        JButton addItemButton = new JButton("Add to Inventory");
        addItemButton.addActionListener(e -> addItem());
        addPanel.add(new JLabel());
        addPanel.add(addItemButton);

        JButton showInventoryButton = new JButton("Show Inventory Summary");
        showInventoryButton.addActionListener(e -> showInventorySummary());

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(addPanel, BorderLayout.EAST);
        panel.add(showInventoryButton, BorderLayout.SOUTH);

        refreshInventoryList();

        return panel;
    }

    private void addItem() {
        String name = itemNameField.getText().trim();
        String qtyStr = itemQtyField.getText().trim();
        String priceStr = itemPriceField.getText().trim();

        if (name.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        int qty;
        double price;
        try {
            qty = Integer.parseInt(qtyStr);
            price = Double.parseDouble(priceStr);
            if (qty <= 0 || price <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter valid positive numbers for quantity and price.");
            return;
        }

        // Check if item exists, update quantity if yes
        boolean found = false;
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(name)) {
                item.setQuantity(item.getQuantity() + qty);
                found = true;
                break;
            }
        }
        if (!found) {
            inventory.add(new Item(name, qty, price));
        }

        saveListToFile(inventory, INVENTORY_FILE);
        refreshInventoryList();
        refreshBillingInventoryList();

        itemNameField.setText("");
        itemQtyField.setText("");
        itemPriceField.setText("");
    }

    private void showInventorySummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total unique items: ").append(inventory.size()).append("\n");
        sb.append("Full Inventory List:\n");
        for (Item item : inventory) {
            sb.append(item.toString()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Inventory Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshInventoryList() {
        inventoryListModel.clear();
        for (Item item : inventory) {
            inventoryListModel.addElement(item.toString());
        }
    }

    // Billing Panel
    private JPanel createBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        billingInventoryListModel = new DefaultListModel<>();
        billingInventoryJList = new JList<>(billingInventoryListModel);
        JScrollPane inventoryScrollPane = new JScrollPane(billingInventoryJList);

        billItemsListModel = new DefaultListModel<>();
        billItemsJList = new JList<>(billItemsListModel);
        JScrollPane billItemsScrollPane = new JScrollPane(billItemsJList);

        addToBillButton = new JButton("Add to Bill");
        generateBillButton = new JButton("Generate Bill");

        JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        buttonsPanel.add(addToBillButton);
        buttonsPanel.add(generateBillButton);

        billTotalLabel = new JLabel("Total: $0.00");

        addToBillButton.addActionListener(e -> addItemToBill());
        generateBillButton.addActionListener(e -> generateBill());

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Inventory Items:"), BorderLayout.NORTH);
        leftPanel.add(inventoryScrollPane, BorderLayout.CENTER);
        leftPanel.add(buttonsPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JLabel("Bill Items:"), BorderLayout.NORTH);
        rightPanel.add(billItemsScrollPane, BorderLayout.CENTER);
        rightPanel.add(billTotalLabel, BorderLayout.SOUTH);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);

        refreshBillingInventoryList();

        return panel;
    }

    private void refreshBillingInventoryList() {
        if (billingInventoryListModel == null) return;
        billingInventoryListModel.clear();
        for (Item item : inventory) {
            billingInventoryListModel.addElement(item.toString());
        }
    }

    // Bill storage map for added items with quantities
    private Map<Item, Integer> currentBillItems = new HashMap<>();

    private void addItemToBill() {
        int selectedIndex = billingInventoryJList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Select an item from inventory to add.");
            return;
        }
        Item selectedItem = inventory.get(selectedIndex);

        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity to add for " + selectedItem.getName() + ":");
        if (qtyStr == null) return; // Cancel pressed

        int qty;
        try {
            qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
            return;
        }

        if (qty > selectedItem.getQuantity()) {
            JOptionPane.showMessageDialog(this, "Not enough stock. Available quantity: " + selectedItem.getQuantity());
            return;
        }

        currentBillItems.put(selectedItem, currentBillItems.getOrDefault(selectedItem, 0) + qty);

        refreshBillItemsList();
    }

    private void refreshBillItemsList() {
        billItemsListModel.clear();
        double total = 0;
        for (Map.Entry<Item, Integer> entry : currentBillItems.entrySet()) {
            Item item = entry.getKey();
            int qty = entry.getValue();
            double cost = qty * item.getPrice();
            total += cost;
            billItemsListModel.addElement(item.getName() + " x" + qty + " = $" + String.format("%.2f", cost));
        }
        billTotalLabel.setText("Total: $" + String.format("%.2f", total));
    }

    private void generateBill() {
        if (currentBillItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No items added to bill.");
            return;
        }
        // Update inventory quantities
        for (Map.Entry<Item, Integer> entry : currentBillItems.entrySet()) {
            Item item = entry.getKey();
            int qty = entry.getValue();
            item.setQuantity(item.getQuantity() - qty);
        }
        saveListToFile(inventory, INVENTORY_FILE);
        refreshInventoryList();
        refreshBillingInventoryList();

        // Show bill details
        JOptionPane.showMessageDialog(this, getBillDetails(), "Bill", JOptionPane.INFORMATION_MESSAGE);

        // Clear bill
        currentBillItems.clear();
        refreshBillItemsList();
    }

    // Completed getBillDetails method
    private String getBillDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append("----- Medical Billing System -----\n");
        sb.append("Items Purchased:\n");
        double total = 0;
        for (Map.Entry<Item, Integer> entry : currentBillItems.entrySet()) {
            Item item = entry.getKey();
            int qty = entry.getValue();
            double cost = qty * item.getPrice();
            total += cost;
            sb.append(item.getName()).append(" x").append(qty)
              .append(" @ $").append(item.getPrice())
              .append(" = $").append(String.format("%.2f", cost)).append("\n");
        }
        sb.append("------------------------------\n");
        sb.append("Total Amount Due: $").append(String.format("%.2f", total)).append("\n");
        sb.append("Thank you for your purchase!\n");
        sb.append("------------------------------");
        return sb.toString();
    }

    // Patient Panel
    private JPanel createPatientPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        patientListModel = new DefaultListModel<>();
        patientJList = new JList<>(patientListModel);
        JScrollPane scrollPane = new JScrollPane(patientJList);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Patient"));

        patientNameField = new JTextField();
        patientAgeField = new JTextField();
        patientContactField = new JTextField();
        patientDoctorField = new JTextField();

        formPanel.add(new JLabel("Patient Name:"));
        formPanel.add(patientNameField);
        formPanel.add(new JLabel("Age:"));
        formPanel.add(patientAgeField);
        formPanel.add(new JLabel("Contact No:"));
        formPanel.add(patientContactField);
        formPanel.add(new JLabel("Concerned Doctor:"));
        formPanel.add(patientDoctorField);

        JButton addPatientButton = new JButton("Add Patient");
        addPatientButton.addActionListener(e -> addPatient());

        formPanel.add(new JLabel());
        formPanel.add(addPatientButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.EAST);

        refreshPatientList();

        return panel;
    }

    private void addPatient() {
        String name = patientNameField.getText().trim();
        String ageStr = patientAgeField.getText().trim();
        String contact = patientContactField.getText().trim();
        String doctor = patientDoctorField.getText().trim();

        if (name.isEmpty() || ageStr.isEmpty() || contact.isEmpty() || doctor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid positive age.");
            return;
        }

        Patient newPatient = new Patient(name, age, contact, doctor);
        patients.add(newPatient);
        saveListToFile(patients, PATIENT_FILE);
        refreshPatientList();

        patientNameField.setText("");
        patientAgeField.setText("");
        patientContactField.setText("");
        patientDoctorField.setText("");
    }

    private void refreshPatientList() {
        if (patientListModel == null) return;
        patientListModel.clear();
        for (Patient p : patients) {
            patientListModel.addElement(p.toString());
        }
    }

    // Save all data on logout
    private void saveAllData() {
        saveListToFile(inventory, INVENTORY_FILE);
        saveListToFile(patients, PATIENT_FILE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MedicalBillingSystem app = new MedicalBillingSystem();
            app.setVisible(true);
        });
    }
}
