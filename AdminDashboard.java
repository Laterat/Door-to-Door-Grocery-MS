package Project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminDashboard extends JFrame {
    private final Connection conn;
    private JTabbedPane tabbedPane;
    private JTable managerSupermarketTable, pendingSupermarketsTable, agentTable, customerTable;
    private DefaultTableModel managerSupermarketModel, pendingSupermarketModel, agentModel, customerModel;

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            conn = DriverManager.getConnection(
                    "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true",
                    "sa", "qwerty");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + e.getMessage());
            throw new RuntimeException(e);
        }

        tabbedPane = new JTabbedPane();

        setupManagerSupermarketTab();
        setupPendingSupermarketTab();
        setupAgentTab();
        setupCustomerTab();

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.addActionListener(e -> refreshAllData());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(refreshButton);
        topPanel.add(logoutButton);

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private void logout() {
        dispose();
        JOptionPane.showMessageDialog(this, "Logged out successfully.");
    }

    private void refreshAllData() {
        loadManagerSupermarketData();
        loadPendingSupermarkets();
        loadAgentData();
        loadCustomerData();
        JOptionPane.showMessageDialog(this, "Data refreshed.");
    }

    private void setupManagerSupermarketTab() {
        JPanel panel = new JPanel(new BorderLayout());
        managerSupermarketModel = new DefaultTableModel(
                new String[] { "Manager ID", "Username", "Supermarket Name", "Location" }, 0);
        managerSupermarketTable = new JTable(managerSupermarketModel);
        loadManagerSupermarketData();

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedManagerAndSupermarket());

        panel.add(new JScrollPane(managerSupermarketTable), BorderLayout.CENTER);
        panel.add(deleteButton, BorderLayout.SOUTH);
        tabbedPane.add("Managers & Supermarkets", panel);
    }

    private void deleteSelectedManagerAndSupermarket() {
        int selectedRow = managerSupermarketTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            return;
        }

        int managerID = (int) managerSupermarketModel.getValueAt(selectedRow, 0);
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement deleteSupermarket = conn
                    .prepareStatement("DELETE FROM Supermarket WHERE managerID = ?");
                    PreparedStatement deleteManager = conn
                            .prepareStatement("DELETE FROM Manager WHERE managerID = ?")) {

                deleteSupermarket.setInt(1, managerID);
                deleteSupermarket.executeUpdate();

                deleteManager.setInt(1, managerID);
                deleteManager.executeUpdate();

                conn.commit();
                JOptionPane.showMessageDialog(this, "Manager and supermarket deleted successfully.");
                managerSupermarketModel.removeRow(selectedRow);

            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Error deleting manager/supermarket: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Transaction error: " + e.getMessage());
        }
    }

    private void loadManagerSupermarketData() {
        managerSupermarketModel.setRowCount(0);
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT m.managerID, m.managerUserName, s.supermarketName, s.location FROM Supermarket s JOIN Manager m ON s.managerID = m.managerID WHERE s.status = 1")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                managerSupermarketModel.addRow(new Object[] {
                        rs.getInt("managerID"),
                        rs.getString("managerUserName"),
                        rs.getString("supermarketName"),
                        rs.getString("location")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading approved supermarkets: " + e.getMessage());
        }
    }

    private void setupPendingSupermarketTab() {
        JPanel panel = new JPanel(new BorderLayout());
        pendingSupermarketModel = new DefaultTableModel(new String[] { "Supermarket ID", "Name", "Location" }, 0);
        pendingSupermarketsTable = new JTable(pendingSupermarketModel);
        loadPendingSupermarkets();

        JPanel buttonPanel = new JPanel();
        JButton approveButton = new JButton("Approve Selected");
        JButton rejectButton = new JButton("Reject Selected");
        JButton deleteButton = new JButton("Delete Manager & Supermarket");

        approveButton.addActionListener(e -> approveSelectedSupermarket());
        rejectButton.addActionListener(e -> rejectSelectedSupermarket());
        deleteButton.addActionListener(e -> deletePendingSupermarketAndManager());

        buttonPanel.add(approveButton);
        buttonPanel.add(rejectButton);
        buttonPanel.add(deleteButton);

        panel.add(new JScrollPane(pendingSupermarketsTable), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        tabbedPane.add("Approve Supermarkets", panel);
    }

    private void deletePendingSupermarketAndManager() {
        int selectedRow = pendingSupermarketsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row to delete.");
            return;
        }

        int supermarketID = (int) pendingSupermarketModel.getValueAt(selectedRow, 0);
        try {
            conn.setAutoCommit(false);

            int managerID = -1;
            try (PreparedStatement findManager = conn
                    .prepareStatement("SELECT managerID FROM Supermarket WHERE supermarketID = ?")) {
                findManager.setInt(1, supermarketID);
                ResultSet rs = findManager.executeQuery();
                if (rs.next()) {
                    managerID = rs.getInt("managerID");
                }
            }

            try (PreparedStatement deleteSupermarket = conn
                    .prepareStatement("DELETE FROM Supermarket WHERE supermarketID = ?");
                    PreparedStatement deleteManager = conn
                            .prepareStatement("DELETE FROM Manager WHERE managerID = ?")) {

                deleteSupermarket.setInt(1, supermarketID);
                deleteSupermarket.executeUpdate();

                if (managerID != -1) {
                    deleteManager.setInt(1, managerID);
                    deleteManager.executeUpdate();
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Manager and pending supermarket deleted successfully.");
                pendingSupermarketModel.removeRow(selectedRow);

            } catch (SQLException e) {
                conn.rollback();
                JOptionPane.showMessageDialog(this, "Error deleting pending supermarket/manager: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Transaction error: " + e.getMessage());
        }
    }

    private void loadPendingSupermarkets() {
        pendingSupermarketModel.setRowCount(0);
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT supermarketID, supermarketName, location FROM Supermarket WHERE status = 0")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                pendingSupermarketModel.addRow(new Object[] {
                        rs.getInt("supermarketID"),
                        rs.getString("supermarketName"),
                        rs.getString("location")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading pending supermarkets: " + e.getMessage());
        }
    }

    private void approveSelectedSupermarket() {
        int selectedRow = pendingSupermarketsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supermarket to approve.");
            return;
        }

        int supermarketID = (int) pendingSupermarketsTable.getValueAt(selectedRow, 0);
        try (PreparedStatement stmt = conn
                .prepareStatement("UPDATE Supermarket SET status = 1 WHERE supermarketID = ?")) {
            stmt.setInt(1, supermarketID);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Supermarket approved successfully.");
            pendingSupermarketModel.removeRow(selectedRow);
            loadManagerSupermarketData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error approving supermarket: " + e.getMessage());
        }
    }

    private void rejectSelectedSupermarket() {
        int selectedRow = pendingSupermarketsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a supermarket to reject.");
            return;
        }

        int supermarketID = (int) pendingSupermarketsTable.getValueAt(selectedRow, 0);
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Supermarket WHERE supermarketID = ?")) {
            stmt.setInt(1, supermarketID);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Supermarket rejected and deleted.");
            pendingSupermarketModel.removeRow(selectedRow);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error rejecting supermarket: " + e.getMessage());
        }
    }

    private void setupAgentTab() {
        JPanel panel = new JPanel(new BorderLayout());
        agentModel = new DefaultTableModel(new String[] { "Agent ID", "Name", "Phone", "Address" }, 0);
        agentTable = new JTable(agentModel);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedAgent());

        panel.add(new JScrollPane(agentTable), BorderLayout.CENTER);
        panel.add(deleteButton, BorderLayout.SOUTH);
        tabbedPane.add("Registered Agents", panel);

        loadAgentData();
    }

    private void loadAgentData() {
        agentModel.setRowCount(0);
        try (PreparedStatement stmt = conn
                .prepareStatement("SELECT agentID, agentName, phoneNumber, address FROM Agent")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                agentModel.addRow(new Object[] {
                        rs.getInt("agentID"),
                        rs.getString("agentName"),
                        rs.getString("phoneNumber"),
                        rs.getString("address")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading agents: " + e.getMessage());
        }
    }

    private void deleteSelectedAgent() {
        int selectedRow = agentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an agent to delete.");
            return;
        }

        int agentID = (int) agentModel.getValueAt(selectedRow, 0);
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Agent WHERE agentID = ?")) {
            stmt.setInt(1, agentID);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Agent deleted successfully.");
            agentModel.removeRow(selectedRow);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting agent: " + e.getMessage());
        }
    }

    private void setupCustomerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        customerModel = new DefaultTableModel(new String[] { "Customer ID", "Username", "Phone", "Address" }, 0);
        customerTable = new JTable(customerModel);

        JButton deleteButton = new JButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedCustomer());

        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        panel.add(deleteButton, BorderLayout.SOUTH);
        tabbedPane.add("Registered Customers", panel);

        loadCustomerData();
    }

    private void loadCustomerData() {
        customerModel.setRowCount(0);
        try (PreparedStatement stmt = conn
                .prepareStatement("SELECT customerID, customerUserName, phoneNumber, homeAddress FROM Customer")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                customerModel.addRow(new Object[] {
                        rs.getInt("customerID"),
                        rs.getString("customerUserName"),
                        rs.getString("phoneNumber"),
                        rs.getString("homeAddress")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
        }
    }

    private void deleteSelectedCustomer() {
        int selectedRow = customerTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.");
            return;
        }

        int customerID = (int) customerModel.getValueAt(selectedRow, 0);
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM Customer WHERE customerID = ?")) {
            stmt.setInt(1, customerID);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Customer deleted successfully.");
            customerModel.removeRow(selectedRow);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting customer: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AdminDashboard::new);
    }
}
