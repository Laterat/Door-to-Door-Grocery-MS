package Project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

class SplashScreen extends JFrame {

    public SplashScreen() {
        setTitle("Welcome to ABD Groceries");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel text = new JPanel();
        text.setBackground(new Color(130, 118, 118));
        JLabel label = new JLabel("           Welcome to ABD Groceries    ");
        label.setFont(new Font("Montserrat", Font.BOLD, 30));
        label.setAlignmentX(45);
        label.setForeground(Color.WHITE);
        text.setLayout(new BorderLayout());
        text.add(label, BorderLayout.CENTER);
        JPanel btnPAnel = new JPanel();
        btnPAnel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        btnPAnel.setBackground(new Color(130, 118, 118));

        // Continue button
        JButton continueButton = new JButton("GET STARTED");
        continueButton.setFont(new Font("Montserrat", Font.BOLD, 16));
        continueButton.setForeground(Color.WHITE);
        continueButton.setBackground(new Color(41, 128, 185));
        continueButton.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        continueButton.setFocusPainted(false);
        continueButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        add(text);
        btnPAnel.add(continueButton);
        add(btnPAnel, BorderLayout.SOUTH);

        continueButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                continueButton.setBackground(new Color(52, 152, 219));
            }

            public void mouseExited(MouseEvent e) {
                continueButton.setBackground(new Color(41, 128, 185));
            }
        });

        continueButton.addActionListener(e -> {

            this.dispose();
            new LandingPage();
        });

        setVisible(true);
    }

}
