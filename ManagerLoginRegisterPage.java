package Project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class ManagerLoginRegisterPage extends JFrame {

    private JPanel mainPanel;
    private CardLayout cardLayout;
    private final String url = "jdbc:sqlserver://localhost\\sqlexpress;databaseName=DGrocery;encrypt=true;trustServerCertificate=true;";
    private final String user = "sa";
    private final String dbPassword = "qwerty";

    public ManagerLoginRegisterPage() {
        setTitle("Manager Portal");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        mainPanel = new JPanel();
        cardLayout = new CardLayout();
        mainPanel.setLayout(cardLayout);

        mainPanel.add(buildLoginPanel(), "login");
        mainPanel.add(buildRegisterPanel(), "register");

        add(mainPanel);
        cardLayout.show(mainPanel, "login");

        setVisible(true);
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel label = new JLabel("Manager Login");
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 20, 0);
        panel.add(label, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField usernameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginBtn, gbc);

        JLabel switchToRegister = new JLabel("Don't have an account?    Register");
        switchToRegister.setForeground(Color.BLUE.darker());
        switchToRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 4;
        panel.add(switchToRegister, gbc);

        // Action: Login
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText();
            String password = String.valueOf(passwordField.getPassword());
            if (authenticateManager(username, password)) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                dispose();
                new ManagerDashboard(username); /// Open manager dashboard
                // or move to manager dashboard
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Switch to Register Panel
        switchToRegister.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainPanel, "register");
            }
        });

        return panel;
    }

    private JPanel buildRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();

        JLabel label = new JLabel("Manager Registration");
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 0, 20, 0);
        panel.add(label, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField usernameField = new JTextField(15);
        JTextField nameField = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JTextField phoneField = new JTextField(15);
        JButton registerBtn = new JButton("Register");

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Phone Number:"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(registerBtn, gbc);

        JLabel switchToLogin = new JLabel("Already have an account?    Login");
        switchToLogin.setForeground(Color.BLUE.darker());
        switchToLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        gbc.gridy = 6;
        panel.add(switchToLogin, gbc);

        // Register action
        registerBtn.addActionListener(e -> {
            try {
                String username = usernameField.getText();
                String name = nameField.getText();
                String password = String.valueOf(passwordField.getPassword());
                String phone = phoneField.getText();

                registerManager(username, name, password, phone);
                JOptionPane.showMessageDialog(this, "Registration successful!");
                cardLayout.show(mainPanel, "login");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Registration Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // Switch to login panel
        switchToLogin.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainPanel, "login");
            }
        });

        return panel;
    }

    private boolean authenticateManager(String username, String password) {
        try (Connection conn = DriverManager.getConnection(url, user, dbPassword)) {
            String sql = "SELECT * FROM Manager WHERE managerUserName=? AND password=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("DB Error: " + e.getMessage());
            return false;
        }
    }

    private void registerManager(String username, String name, String password, String phone) throws SQLException {
        String sql = "INSERT INTO Manager (managerUserName, managerName, password, phoneNumber) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(url, user, dbPassword);
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, name);
            stmt.setString(3, password);
            stmt.setString(4, phone);

            stmt.executeUpdate();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ManagerLoginRegisterPage::new);
    }
}
