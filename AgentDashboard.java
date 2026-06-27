package Project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AgentDashboard extends JFrame {
    private String agentUsername = ""; //
    private int agentID;

    private Connection conn;
    private JTabbedPane tabs;

    public AgentDashboard(String agentUsername) {
        this.agentUsername = agentUsername;
        setTitle("Agent Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectToDatabase();
        getAgentID();

        tabs = new JTabbedPane();
        tabs.addTab("Profile", createProfilePanel());
        tabs.addTab("Assigned Tasks", createTasksPanel());

        add(tabs);
        add(logoutButton(), BorderLayout.SOUTH);
        setVisible(true);
    }

    // Add this method to provide a logout button
    private JButton logoutButton() {
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(this, "Logged out successfully.");

        });
        return logout;
    }

    private void connectToDatabase() {
        try {
            String url = "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true;";
            String user = "sa";
            String password = "qwerty";
            conn = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection error: " + e.getMessage());
        }
    }

    private void getAgentID() {
        try {
            String sql = "SELECT agentID FROM Agent WHERE agentUserName = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, agentUsername);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                agentID = rs.getInt("agentID");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error fetching agentID: " + e.getMessage());
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        try {
            // Extract database query into a separate method for reusability
            final AgentProfile[] profile = new AgentProfile[] { loadAgentProfile(agentID) };

            if (profile[0] != null) {
                // Use a loop to add labels and values to the panel
                String[] labels = { "Username:", "Password:", "Full Name:", "Address:", "Phone Number:", "Status:" };
                JTextField[] fields = new JTextField[labels.length];

                for (int i = 0; i < labels.length; i++) {
                    panel.add(new JLabel(labels[i]));
                    fields[i] = new JTextField();
                    fields[i].setText(profile[0].getAttribute(i));
                    panel.add(fields[i]);
                }

                // Add update button
                JButton updateButton = new JButton("Update Profile");
                updateButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        try {
                            updateAgentProfile(fields);
                            // Reload the profile panel after updating
                            try {
                                profile[0] = loadAgentProfile(agentID);
                                for (int i = 0; i < fields.length; i++) {
                                    fields[i].setText(profile[0].getAttribute(i));
                                }
                                JOptionPane.showMessageDialog(null, "Profile updated successfully!");
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(null, "Error updating profile: " + ex.getMessage());
                            }
                        } catch (SQLException ex) {
                            JOptionPane.showMessageDialog(null, "Error updating profile: " + ex.getMessage());
                        }
                    }
                });
                panel.add(updateButton);
                panel.add(new JLabel()); // empty label to align the button
            } else {
                panel.add(new JLabel("Error loading profile"));
            }
        } catch (

        Exception e) {
            panel.add(new JLabel("Error loading profile: " + e.getMessage()));
        }

        return panel;
    }

    // New method to load agent profile from database
    private AgentProfile loadAgentProfile(int agentID) throws SQLException {
        String sql = "SELECT * FROM Agent WHERE agentID = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, agentID);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return new AgentProfile(
                    rs.getString("agentUserName"),
                    rs.getString("agentPassword"),
                    rs.getString("agentName"),
                    rs.getString("address"),
                    rs.getString("phoneNumber"),
                    rs.getDouble("Balance"),
                    rs.getString("status"));
        } else {
            return null;
        }
    }

    // New method to update agent profile in database
    private void updateAgentProfile(JTextField[] fields) throws SQLException {
        String sql = "UPDATE Agent SET agentUserName = ?, agentPassword = ?, agentName = ?, address = ?, phoneNumber = ?, status = ? WHERE agentID = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, fields[0].getText());
        stmt.setString(2, fields[1].getText());
        stmt.setString(3, fields[2].getText());
        stmt.setString(4, fields[3].getText());
        stmt.setString(5, fields[4].getText());
        stmt.setString(6, fields[5].getText());
        stmt.setInt(7, agentID);
        stmt.executeUpdate();
    }

    // Updated AgentProfile class
    class AgentProfile {
        private String username;
        private String password;
        private String agentName;
        private String address;
        private String phoneNumber;
        private double balance;
        private String status;

        public AgentProfile(String username, String password, String agentName, String address, String phoneNumber,
                double balance, String status) {
            this.username = username;
            this.password = password;
            this.agentName = agentName;
            this.address = address;
            this.phoneNumber = phoneNumber;
            this.balance = balance;
            this.status = status;
        }

        public String getAttribute(int index) {
            switch (index) {
                case 0:
                    return username;
                case 1:
                    return password;
                case 2:
                    return agentName;
                case 3:
                    return address;
                case 4:
                    return phoneNumber;
                case 5:
                    return status;
                default:
                    return "";
            }
        }
    }

    // Button renderer/editor classes to make buttons inside JTable work
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Mark Delivered" : value.toString());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private boolean isPushed;
        private JTable table;

        public ButtonEditor(JCheckBox checkBox, JTable table) {
            super(checkBox);
            this.table = table;
            button = new JButton("Mark Delivered");
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());

        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                int orderID = (int) table.getValueAt(table.getSelectedRow(), 0); // assuming orderID is in column 0
                markAsDelivered(orderID, (DefaultTableModel) table.getModel());
            }
            isPushed = false;
            return "Mark Delivered";
        }
    }

    private JPanel createTasksPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = { "Order ID", "Customer", "Supermarket", "Location", "Items", "Address", "Status",
                "Action" };
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        // Tell JTable how to render and edit the "Action" button
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox(), table));

        try {
            // Fetching agent's assigned tasks from the database
            String sql = "SELECT o.orderID, c.customerUserName, s.supermarketName, s.location, " +
                    "o.deliveryAddress, o.orderStatus " +
                    "FROM Orders o " +
                    "JOIN Customer c ON o.customerID = c.customerID " +
                    "JOIN OrderItem oi ON o.orderID = oi.orderID " +
                    "JOIN Item i ON oi.itemID = i.itemID " +
                    "JOIN Supermarket s ON i.supermarketID = s.supermarketID " +
                    "WHERE o.agentID = ? AND o.orderStatus != 'Delivered'";

            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, agentID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int orderID = rs.getInt("orderID");
                String customer = rs.getString("customerUserName");
                String market = rs.getString("supermarketName");

                String loc = rs.getString("location");
                String address = rs.getString("deliveryAddress");
                String status = rs.getString("orderStatus");

                JButton btn = new JButton("Mark Delivered");
                btn.addActionListener(e -> markAsDelivered(orderID, model));

                // Total items in the order
                String sqll = "select sum(quantity) as totalItems from OrderItem where orderID=?";
                PreparedStatement itemStmt = conn.prepareStatement(sqll);
                itemStmt.setInt(1, orderID);
                ResultSet itemRs = itemStmt.executeQuery();
                String items = "Items TBD";
                if (itemRs.next()) {
                    int totalItems = itemRs.getInt("totalItems");
                    items = String.valueOf(totalItems);
                }

                model.addRow(new Object[] { orderID, customer, market, loc, items, address, status, btn });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + e.getMessage());
        }

        panel.add(scroll);
        return panel;
    }

    private void markAsDelivered(int orderID, DefaultTableModel model) {
        try {

            /// update order status to delivered
            String sql = "UPDATE Orders SET orderStatus = 'Delivered' WHERE orderID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, orderID);
            int updated = stmt.executeUpdate();

            if (updated > 0) {
                /////////// retrieve agent id Get agentID and customerID from Orders

                String queryOrder = "SELECT agentID, customerID FROM Orders WHERE orderID = ?";
                PreparedStatement stmtOrderInfo = conn.prepareStatement(queryOrder);
                stmtOrderInfo.setInt(1, orderID);
                ResultSet rsOrder = stmtOrderInfo.executeQuery();

                if (rsOrder.next()) {
                    int agentID = rsOrder.getInt("agentID");
                    int customerID = rsOrder.getInt("customerID");

                    //////// . Update agent status to Available

                    String updateAgentStatus = "UPDATE Agent SET status = 'Available' WHERE agentID = ?";
                    PreparedStatement stmtUpdateAgent = conn.prepareStatement(updateAgentStatus);
                    stmtUpdateAgent.setInt(1, agentID);
                    stmtUpdateAgent.executeUpdate();

                    /////// Get invoice info (totalAmount, deliveryFee)
                    String queryInvoice = "SELECT totalAmount, deliveryFee FROM Invoice WHERE orderID = ?";
                    PreparedStatement stmtInvoice = conn.prepareStatement(queryInvoice);
                    stmtInvoice.setInt(1, orderID);
                    ResultSet rsInvoice = stmtInvoice.executeQuery();

                    if (rsInvoice.next()) {
                        double totalAmount = rsInvoice.getDouble("totalAmount");
                        double deliveryFee = rsInvoice.getDouble("deliveryFee");
                        double productAmount = totalAmount - deliveryFee;

                        /////// Get supermarketID from Orders table
                        String queryMarket = "SELECT supermarketID FROM Orders WHERE orderID = ?";
                        PreparedStatement stmtMarket = conn.prepareStatement(queryMarket);
                        stmtMarket.setInt(1, orderID);
                        ResultSet rsMarket = stmtMarket.executeQuery();

                        if (rsMarket.next()) {
                            int supermarketID = rsMarket.getInt("supermarketID");

                            // 1. Add productAmount to supermarket balance
                            String updateSupermarketBalance = "UPDATE Supermarket SET balance = balance + ? WHERE supermarketID = ?";
                            PreparedStatement stmtUpdateMarket = conn.prepareStatement(updateSupermarketBalance);
                            stmtUpdateMarket.setDouble(1, productAmount);
                            stmtUpdateMarket.setInt(2, supermarketID);
                            stmtUpdateMarket.executeUpdate();
                        }

                        // 2. Add deliveryFee to agent balance
                        String updateAgentBalance = "UPDATE Agent SET balance = balance + ? WHERE agentID = ?";
                        PreparedStatement stmtUpdateAgentBalance = conn.prepareStatement(updateAgentBalance);
                        stmtUpdateAgentBalance.setDouble(1, deliveryFee);
                        stmtUpdateAgentBalance.setInt(2, agentID);
                        stmtUpdateAgentBalance.executeUpdate();

                        // 3. Subtract totalAmount from customer balance
                        String updateCustomerBalance = "UPDATE Customer SET initialBalance = initialBalance - ? WHERE customerID = ?";
                        PreparedStatement stmtUpdateCustomer = conn.prepareStatement(updateCustomerBalance);
                        stmtUpdateCustomer.setDouble(1, totalAmount);
                        stmtUpdateCustomer.setInt(2, customerID);
                        stmtUpdateCustomer.executeUpdate();
                    }

                } // closes if (rsInvoice.next())

            } // closes if (rsOrder.next())

            JOptionPane.showMessageDialog(this, "Order marked as delivered and agent status updated.");
            // Refresh the tab
            tabs.setComponentAt(1, createTasksPanel());

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating order: " + e.getMessage());
        }

    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> new AgentDashboard("agentUsername"));
    }
}
