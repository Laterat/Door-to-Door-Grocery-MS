package Project;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;

public class CustomerDashboard extends JFrame {
    private String username;
    private int customerID;
    private JPanel profilePanel;
    private JTextField usernameField, phoneField, addressField, balanceField;
    private JPasswordField passwordField;

    private JComboBox<String> supermarketCombo;
    private JTable itemTable;
    private DefaultTableModel itemModel;
    private JTable orderTable;
    private JTable invoiceTable;
    private java.util.List<CartItem> cart = new ArrayList<>();

    public CustomerDashboard(String username) {
        this.username = username;
        setTitle("Customer Dashboard");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Profile", buildProfileTab());
        tabs.addTab("Browse Supermarkets", buildBrowseTab());
        tabs.addTab("My Orders", buildOrdersTab());
        tabs.addTab("Invoices", buildInvoicesTab());

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setForeground(Color.RED);
        logoutBtn.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(this, "Logged out Succesfully");
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(logoutBtn);

        add(tabs, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel buildProfileTab() {
        profilePanel = new JPanel(new GridBagLayout());
        profilePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Customer WHERE customerUserName = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                customerID = rs.getInt("customerID");
                int row = 0;

                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Username:"), gbc);
                usernameField = new JTextField(rs.getString("customerUserName"));
                gbc.gridx = 1;
                profilePanel.add(usernameField, gbc);

                row++;
                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Password:"), gbc);
                passwordField = new JPasswordField(rs.getString("CustomerPassword"));
                gbc.gridx = 1;
                profilePanel.add(passwordField, gbc);

                row++;
                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Phone Number:"), gbc);
                phoneField = new JTextField(rs.getString("phoneNumber"));
                gbc.gridx = 1;
                profilePanel.add(phoneField, gbc);

                row++;
                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Home Address:"), gbc);
                addressField = new JTextField(rs.getString("homeAddress"));
                gbc.gridx = 1;
                profilePanel.add(addressField, gbc);

                row++;
                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Balance:"), gbc);
                balanceField = new JTextField(rs.getBigDecimal("initialBalance").toString());
                gbc.gridx = 1;
                profilePanel.add(balanceField, gbc);

                row++;
                gbc.gridx = 0;
                gbc.gridy = row;
                profilePanel.add(new JLabel("Registered On:"), gbc);
                gbc.gridx = 1;
                profilePanel.add(new JLabel(rs.getTimestamp("registrationDate").toString()), gbc);

                row++;
                JButton saveBtn = new JButton("Update Profile");
                saveBtn.setBackground(new Color(0, 123, 255));
                saveBtn.setForeground(Color.WHITE);
                saveBtn.addActionListener(e -> updateProfile());
                gbc.gridx = 1;
                gbc.gridy = row;
                profilePanel.add(saveBtn, gbc);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return profilePanel;
    }

    private void updateProfile() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Customer SET customerUserName=?, CustomerPassword=?, phoneNumber=?, homeAddress=?, initialBalance=? WHERE customerID=?");
            ps.setString(1, usernameField.getText());
            ps.setString(2, new String(passwordField.getPassword()));
            ps.setString(3, phoneField.getText());
            ps.setString(4, addressField.getText());
            ps.setString(5, balanceField.getText());
            ps.setInt(6, customerID);
            int rows = ps.executeUpdate();
            JOptionPane.showMessageDialog(this, rows > 0 ? "Profile updated!" : "Update failed.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel buildBrowseTab() {
        JPanel panel = new JPanel(new BorderLayout());

        supermarketCombo = new JComboBox<>();
        loadSupermarkets();
        supermarketCombo.addActionListener(e -> loadItemsForSupermarket());
        panel.add(supermarketCombo, BorderLayout.NORTH);

        itemModel = new DefaultTableModel(new String[] { "Item ID", "Name", "Price", "Qty Available", "Add" }, 0);
        itemTable = new JTable(itemModel) {
            public boolean isCellEditable(int row, int column) {
                return column == 4;
            }
        };
        itemTable.getColumn("Add").setCellRenderer(new ButtonRenderer());
        itemTable.getColumn("Add").setCellEditor(new ButtonEditor(new JCheckBox()));

        panel.add(new JScrollPane(itemTable), BorderLayout.CENTER);

        JButton confirmOrderBtn = new JButton("Confirm Order");
        confirmOrderBtn.addActionListener(e -> performCheckout());
        panel.add(confirmOrderBtn, BorderLayout.SOUTH);

        return panel;
    }

    private void loadSupermarkets() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT supermarketName FROM Supermarket WHERE status = 1");
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                supermarketCombo.addItem(rs.getString("supermarketName"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadItemsForSupermarket() {
        itemModel.setRowCount(0);
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT i.* FROM Item i JOIN Supermarket s ON i.supermarketID = s.supermarketID WHERE s.supermarketName = ?");
            ps.setString(1, (String) supermarketCombo.getSelectedItem());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                itemModel.addRow(new Object[] { rs.getInt("itemID"), rs.getString("itemName"),
                        rs.getBigDecimal("price"), rs.getInt("quantity"), "Add to Cart" });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void performCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        // Check if total cart value (with 5% delivery fee) is within customer's balance
        double totall = 0;
        for (CartItem item : cart) {
            totall += item.quantity * item.price;
        }
        totall *= 1.05; // Add 5% delivery fee

        // Fetch customer balance
        double customerBalance = 0;
        try (Connection conn = DB.getConnection()) {
            PreparedStatement balanceStmt = conn
                    .prepareStatement("SELECT initialBalance FROM Customer WHERE customerID = ?");
            balanceStmt.setInt(1, customerID);
            ResultSet rsBalance = balanceStmt.executeQuery();
            if (rsBalance.next()) {
                customerBalance = rsBalance.getDouble("initialBalance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (totall > customerBalance) {
            JOptionPane.showMessageDialog(this,
                    "Insufficient balance. Your total is " + totall + " and your balance is " + customerBalance);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement orderStmt = conn.prepareStatement(
                    "INSERT INTO Orders (customerID, deliveryAddress) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, customerID);
            orderStmt.setString(2, addressField.getText());
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            rs.next();
            int orderID = rs.getInt(1);
            /////////
            /// //
            /// /
            ///
            ///
            // 1. Get supermarketID from the first item in the cart (assuming all items are
            // from the same supermarket)
            int supermarketID = -1;
            if (!cart.isEmpty()) {
                int itemID = cart.get(0).itemID;
                PreparedStatement stmt = conn.prepareStatement(
                        "SELECT supermarketID FROM Item WHERE itemID = ?");
                stmt.setInt(1, itemID);
                ResultSet rsMarket = stmt.executeQuery();
                if (rsMarket.next()) {
                    supermarketID = rsMarket.getInt("supermarketID");
                }
            }

            // 2. Update Orders table with supermarketID
            if (supermarketID != -1) {
                PreparedStatement updateSupermarket = conn.prepareStatement(
                        "UPDATE Orders SET supermarketID = ? WHERE orderID = ?");
                updateSupermarket.setInt(1, supermarketID);
                updateSupermarket.setInt(2, orderID);
                updateSupermarket.executeUpdate();
            }
            ///
            ///
            ///
            /// // INSERT INTO OrderItem TABLE — added code starts here
            PreparedStatement insertOrderItem = conn.prepareStatement(
                    "INSERT INTO OrderItem (orderID, itemID, quantity) VALUES (?, ?, ?)");
            for (CartItem item : cart) {
                insertOrderItem.setInt(1, orderID);
                insertOrderItem.setInt(2, item.itemID);
                insertOrderItem.setInt(3, item.quantity);
                insertOrderItem.addBatch();
            }
            insertOrderItem.executeBatch();
            double total = 0;
            for (CartItem item : cart) {
                PreparedStatement updateItem = conn.prepareStatement(
                        "UPDATE Item SET quantity = quantity - ? WHERE itemID = ?");
                updateItem.setInt(1, item.quantity);
                updateItem.setInt(2, item.itemID);
                updateItem.executeUpdate();
                total += item.quantity * item.price;
            }

            PreparedStatement updateTotal = conn.prepareStatement(
                    "UPDATE Orders SET totalAmount = ? WHERE orderID = ?");
            total *= 1.05; // Assuming a 5% delivery fee
            updateTotal.setDouble(1, total);
            updateTotal.setInt(2, orderID);
            updateTotal.executeUpdate();

            conn.commit();
            cart.clear();
            JOptionPane.showMessageDialog(this, "Order confirmed! Order ID: " + orderID);
            loadItemsForSupermarket();
            loadOrders();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel buildOrdersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        orderTable = new JTable();
        panel.add(new JScrollPane(orderTable), BorderLayout.CENTER);
        loadOrders();
        return panel;
    }

    private void loadOrders() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT orderID, orderDate, orderStatus, totalAmount FROM Orders WHERE customerID = ?");
            ps.setInt(1, customerID);
            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel(new String[] { "Order ID", "Date", "Status", "Total" }, 0);
            while (rs.next()) {
                model.addRow(new Object[] { rs.getInt(1), rs.getTimestamp(2), rs.getString(3), rs.getBigDecimal(4) });
            }
            orderTable.setModel(model);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private JPanel buildInvoicesTab() {
        JPanel panel = new JPanel(new BorderLayout());
        invoiceTable = new JTable();
        panel.add(new JScrollPane(invoiceTable), BorderLayout.CENTER);
        loadInvoices();
        return panel;
    }

    private void loadInvoices() {
        try (Connection conn = DB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM Invoice WHERE customerID = ?");
            ps.setInt(1, customerID);
            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = new DefaultTableModel(
                    new String[] { "Invoice ID", "Order ID", "CustomerID", "Delivery Fee", "Total (Amount + Delivery) ",
                            "Date" },
                    0);
            while (rs.next()) {
                model.addRow(new Object[] { rs.getInt("invoiceID"), rs.getInt("orderID"), rs.getFloat("customerID"),
                        rs.getFloat("deliveryFee"), rs.getFloat("totalAmount"), rs.getTimestamp("invoiceDate") });
            }
            invoiceTable.setModel(model);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    class CartItem {
        int itemID;
        double price;
        int quantity;

        public CartItem(int itemID, double price, int quantity) {
            this.itemID = itemID;
            this.price = price;
            this.quantity = quantity;
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setText("Add to Cart");
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private int selectedRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Add to Cart");
            button.addActionListener(e -> {
                int itemID = (int) itemModel.getValueAt(selectedRow, 0);
                int quantityAvailable = (int) itemModel.getValueAt(selectedRow, 3);
                double price = Double.parseDouble(itemModel.getValueAt(selectedRow, 2).toString());
                String qtyStr = JOptionPane.showInputDialog("Enter quantity:");
                try {
                    int qty = Integer.parseInt(qtyStr);

                    cart.add(new CartItem(itemID, price, qty));
                    JOptionPane.showMessageDialog(null, "Added to cart.");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Invalid quantity.");
                }
            });
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            selectedRow = row;
            return button;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerDashboard("sampleUsername"));
    }
}

class DB {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true",
                "sa", "qwerty");
    }
}
