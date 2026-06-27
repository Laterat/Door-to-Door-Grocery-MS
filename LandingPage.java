package Project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LandingPage extends JFrame {

    public LandingPage() {
        setTitle("ABD Door-to-Door Grocery System");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(new Color(40, 40, 40)); // Flat dark background
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Title
        JLabel titleLabel = new JLabel("ABD GROCERIES", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.black);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Role Buttons
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        rolePanel.setOpaque(false); // Let the dark background show through
        String[] roles = { "Admin", "Customer", "Manager", "Agent" };
        for (String role : roles) {
            rolePanel.add(createRoleButton(role));
        }

        mainPanel.add(rolePanel, BorderLayout.CENTER);

        // Footer
        JLabel footerLabel = new JLabel("© 2025 ABD Groceries. All rights reserved.", JLabel.CENTER);
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footerLabel.setForeground(new Color(160, 160, 160));
        mainPanel.add(footerLabel, BorderLayout.SOUTH);

        // Back Button Panel
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(new Color(40, 40, 40)); // Match the main panel background
        JButton BackButton = new JButton("Back");
        BackButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        BackButton.setForeground(Color.WHITE);
        BackButton.setBackground(new Color(70, 130, 180));

        BackButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                BackButton.setBackground(new Color(100, 149, 237)); // Hover color
            }

            public void mouseExited(MouseEvent e) {
                BackButton.setBackground(new Color(70, 130, 180));
            }

            public void mouseClicked(MouseEvent e) {
                dispose();
                new SplashScreen();
            }
        });
        btnPanel.add(BackButton);

        add(mainPanel);
        add(btnPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    private JButton createRoleButton(String role) {
        JButton button = new JButton(role);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(70, 130, 180)); // Steel blue
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setOpaque(true);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(new Color(100, 149, 237)); // Hover color
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(new Color(70, 130, 180));
            }

            public void mouseClicked(MouseEvent e) {
                switch (button.getText()) {
                    case "Admin":
                        new AdminLoginPage();
                        break;
                    case "Customer":
                        new CustomerLoginRegisterPage();
                        break;
                    case "Manager":
                        new ManagerLoginRegisterPage();
                        break;
                    case "Agent":
                        new AgentLoginRegisterPage();
                        break;
                }
            }
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LandingPage());
    }
}
