package Project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManagerDashboard extends JFrame {
    private JTabbedPane tabbedPane;
    private JPanel itemPanel, orderPanel, assignAgentPanel;
    private JTable itemTable, orderTable;
    private JComboBox<String> agentList, statusList;
    private JButton assignButton;

    private Connection conn;
    private String managerUsername;
    private int supermarketID;

    public ManagerDashboard(String managerUsername) {
        this.managerUsername = managerUsername;

        setTitle("Manager Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            conn = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true",
                    "sa", "qwerty");
        } catch (SQLException e) {
            showError("Database connection error: " + e.getMessage());
            return;
        }

        supermarketID = fetchSupermarketID(managerUsername);
        if (supermarketID == -1) {
            int response = JOptionPane.showConfirmDialog(this, "No supermarket found. Would you like to register one?",
                    "Register Supermarket", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {

                registerSupermarket();

                supermarketID = fetchSupermarketID(managerUsername);
                if (supermarketID == -1) {
                    showError("Failed to register supermarket or waiting for approval.");
                    dispose();
                    return;
                }
            } else {
                dispose();
                return;
            }
        }

        tabbedPane = new JTabbedPane();
        setupItemPanel();
        setupOrderPanel();
        setupAssignAgentPanel();

        tabbedPane.add("Grocery Item Management", itemPanel);
        tabbedPane.add("Customer Orders", orderPanel);
        tabbedPane.add("Assign Agent", assignAgentPanel);

        add(tabbedPane);
        add(logoutBtnonPanel(), BorderLayout.SOUTH);
        setVisible(true);
    }

    private JPanel logoutBtnonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(this, "You have logged out successfully.");

        });
        panel.add(logoutButton);
        return panel;
    }

    private int fetchSupermarketID(String username) {
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT s.supermarketID FROM Supermarket s JOIN Manager m ON s.managerID = m.managerID WHERE m.managerUserName = ? AND s.status = 1")) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("supermarketID");
            }
        } catch (SQLException e) {
            showError("Failed to fetch supermarket info: " + e.getMessage());
        }
        return -1;
    }

    private void registerSupermarket() {
        JTextField nameField = new JTextField();
        JTextField locationField = new JTextField();
        JTextField balanceField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2));
        panel.add(new JLabel("Supermarket Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Location:"));
        panel.add(locationField);
        panel.add(new JLabel("Initial Balance:"));
        panel.add(balanceField);

        System.out.println("1" + nameField.getText() + locationField.getText() + balanceField.getText());

        int result = JOptionPane.showConfirmDialog(this, panel, "Register Supermarket", JOptionPane.OK_CANCEL_OPTION);

        System.out.println("2" + result);

        if (result == 0) {
            String name = nameField.getText();
            String location = locationField.getText();
            double balance = Double.parseDouble(balanceField.getText());

            System.out.println("checkin name ......." + name + location + balance);

            try (Connection conn = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true",
                    "sa", "qwerty")) {
                String sql = "SELECT managerID FROM Manager WHERE managerUserName = ?";
                PreparedStatement getManagerId = conn.prepareStatement(sql);
                getManagerId.setString(1, managerUsername);

                ResultSet rs = getManagerId.executeQuery();
                // Check if manager exists

                // System.out.println("managerUsername: [" + managerUsername + "]");

                if (rs.next()) {
                    int managerID = rs.getInt("managerID");
                    JOptionPane.showMessageDialog(this, "Manager found.");

                    try (PreparedStatement insertStmt = conn.prepareStatement(
                            "INSERT INTO Supermarket (managerID, supermarketName, location, Balance, status) VALUES (?, ?, ?, ?, 0)")) {
                        insertStmt.setInt(1, managerID);
                        insertStmt.setString(2, name);
                        insertStmt.setString(3, location);
                        insertStmt.setDouble(4, balance);
                        insertStmt.executeUpdate();
                        JOptionPane.showMessageDialog(this,
                                "Supermarket registered successfully. Awaiting admin approval.");
                    }
                } else {
                    showError("Manager not found.");
                }
            } catch (SQLException e) {
                showError("Failed to register supermarket: " + e.getMessage());
            }

        }
    }

    private void setupItemPanel() {
        itemPanel = new JPanel(new BorderLayout());
        itemTable = new JTable();

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadItems());

        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(e -> addItem());

        JButton updateButton = new JButton("Update Item");
        updateButton.addActionListener(e -> updateItem());

        JButton deleteButton = new JButton("Delete Item");
        deleteButton.addActionListener(e -> deleteItem());

        JPanel topPanel = new JPanel();
        topPanel.add(refreshButton);
        topPanel.add(addButton);
        topPanel.add(updateButton);
        topPanel.add(deleteButton);

        itemPanel.add(topPanel, BorderLayout.NORTH);
        itemPanel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        loadItems();
    }

    private void loadItems() {
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT itemID, itemName, Price, quantity FROM Item WHERE supermarketID = ?")) {
            stmt.setInt(1, supermarketID);
            ResultSet rs = stmt.executeQuery();
            itemTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            showError("Failed to load grocery items: " + e.getMessage());
        }
    }

    private void addItem() {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Item Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Item", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());

            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO Item (itemName, Price, quantity, supermarketID) VALUES (?, ?, ?, ?)")) {
                stmt.setString(1, name);
                stmt.setDouble(2, price);
                stmt.setInt(3, quantity);
                stmt.setInt(4, supermarketID);
                stmt.executeUpdate();
                loadItems();
                JOptionPane.showMessageDialog(this, "Item added successfully.");
            } catch (SQLException e) {
                showError("Failed to add item: " + e.getMessage());
            }
        }
    }

    private void updateItem() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select an item to update.");
            return;
        }

        int itemID = (int) itemTable.getValueAt(selectedRow, 0);
        String currentName = (String) itemTable.getValueAt(selectedRow, 1);
        double currentPrice = (double) itemTable.getValueAt(selectedRow, 2);
        int currentQuantity = (int) itemTable.getValueAt(selectedRow, 3);

        JTextField nameField = new JTextField(currentName);
        JTextField priceField = new JTextField(String.valueOf(currentPrice));
        JTextField quantityField = new JTextField(String.valueOf(currentQuantity));

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Item Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Update Item", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE Item SET itemName = ?, Price = ?, quantity = ? WHERE itemID = ?")) {
                stmt.setString(1, nameField.getText());
                stmt.setDouble(2, Double.parseDouble(priceField.getText()));
                stmt.setInt(3, Integer.parseInt(quantityField.getText()));
                stmt.setInt(4, itemID);
                stmt.executeUpdate();
                loadItems();
                JOptionPane.showMessageDialog(this, "Item updated successfully.");
            } catch (SQLException e) {
                showError("Failed to update item: " + e.getMessage());
            }
        }
    }

    private void deleteItem() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select an item to delete.");
            return;
        }

        int itemID = (int) itemTable.getValueAt(selectedRow, 0);
        int result = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this item?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Item WHERE itemID = ?")) {
                stmt.setInt(1, itemID);
                stmt.executeUpdate();
                loadItems();
                JOptionPane.showMessageDialog(this, "Item deleted successfully.");
            } catch (SQLException e) {
                showError("Failed to delete item: " + e.getMessage());
            }
        }
    }

    private void setupOrderPanel() {
        orderPanel = new JPanel(new BorderLayout());
        orderTable = new JTable();
        statusList = new JComboBox<>(new String[] { "Pending", "Processing", "Delivered" });

        JButton filterButton = new JButton("Filter Orders");
        filterButton.addActionListener(e -> loadOrders((String) statusList.getSelectedItem()));

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Order Status:"));
        topPanel.add(statusList);
        topPanel.add(filterButton);

        orderPanel.add(topPanel, BorderLayout.NORTH);
        orderPanel.add(new JScrollPane(orderTable), BorderLayout.CENTER);

        loadOrders("Pending");
    }

    private void loadOrders(String status) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT o.orderID, c.customerUserName, o.totalAmount, o.orderStatus, o.orderDate " +
                            "FROM Orders o JOIN Customer c ON o.customerID = c.customerID WHERE o.orderStatus = ?");
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            orderTable.setModel(buildTableModel(rs));
        } catch (SQLException e) {
            showError("Failed to load orders: " + e.getMessage());
        }
    }

    //////
    /// ///
    /// /// Assign Agent Panel

    private void setupAssignAgentPanel() {
        assignAgentPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        agentList = new JComboBox<>();
        JTextField orderIdField = new JTextField();
        assignButton = new JButton("Assign Agent");

        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT agentName FROM Agent WHERE status = 'Available'")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                agentList.addItem(rs.getString("agentName"));
            }
        } catch (SQLException e) {
            showError("Failed to load available agents: " + e.getMessage());
        }

        assignButton.addActionListener(e -> {
            String agentName = (String) agentList.getSelectedItem();
            String orderID = orderIdField.getText().trim();

            if (agentName == null || orderID.isEmpty()) {
                showError("Please select an agent and enter a valid order ID.");
                return;
            }

            try {
                PreparedStatement getAgentID = conn.prepareStatement(
                        "SELECT agentID FROM Agent WHERE agentName = ?");
                getAgentID.setString(1, agentName);
                ResultSet agentRS = getAgentID.executeQuery();

                if (agentRS.next()) {
                    int agentID = agentRS.getInt("agentID");

                    PreparedStatement updateOrder = conn.prepareStatement(
                            "UPDATE Orders SET agentID = ?, orderStatus = 'Processing' WHERE orderID = ?");
                    updateOrder.setInt(1, agentID);
                    updateOrder.setInt(2, Integer.parseInt(orderID));
                    updateOrder.executeUpdate();

                    PreparedStatement updateAgent = conn.prepareStatement(
                            "UPDATE Agent SET status = 'Unavailable' WHERE agentID = ?");
                    updateAgent.setInt(1, agentID);
                    updateAgent.executeUpdate();

                    PreparedStatement getDetails = conn.prepareStatement(
                            "SELECT customerID, totalAmount FROM Orders WHERE orderID = ?");
                    getDetails.setInt(1, Integer.parseInt(orderID));
                    ResultSet orderRS = getDetails.executeQuery();

                    if (orderRS.next()) {
                        int customerID = orderRS.getInt("customerID");
                        double totalAmount = orderRS.getDouble("totalAmount");

                        PreparedStatement insertInvoice = conn.prepareStatement(
                                "INSERT INTO Invoice (customerID, orderID, totalAmount, deliveryFee, invoiceDate) VALUES (?, ?, ?, ?, GETDATE())");
                        insertInvoice.setInt(1, customerID);
                        insertInvoice.setInt(2, Integer.parseInt(orderID));
                        insertInvoice.setDouble(3, totalAmount);
                        int fee = (int) (totalAmount * 0.05);
                        insertInvoice.setDouble(4, fee);
                        insertInvoice.executeUpdate();
                    }

                    JOptionPane.showMessageDialog(this, "Agent assigned and invoice created.");
                } else {
                    showError("Agent not found.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Assignment error: r in catch ", "Error",
                        JOptionPane.ERROR_MESSAGE);
                showError("Assignment error: " + ex.getMessage());
            }
        });

        assignAgentPanel.add(new JLabel("Select Agent:"));
        assignAgentPanel.add(agentList);
        assignAgentPanel.add(new JLabel("Order ID:"));
        assignAgentPanel.add(orderIdField);
        assignAgentPanel.add(new JLabel());
        assignAgentPanel.add(assignButton);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int columns = meta.getColumnCount();
        String[] columnNames = new String[columns];

        for (int i = 1; i <= columns; i++) {
            columnNames[i - 1] = meta.getColumnName(i);
        }

        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        while (rs.next()) {
            Object[] row = new Object[columns];
            for (int i = 1; i <= columns; i++) {
                row[i - 1] = rs.getObject(i);
            }
            model.addRow(row);
        }

        return model;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManagerDashboard("manager1"));
    }
}
