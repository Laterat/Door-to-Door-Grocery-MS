package Project;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;

import java.sql.Connection;
import java.sql.DriverManager;

public class MainApplication {

    // adminUserName = "admin";
    // adminPassword = "0000";

    public static void main(String[] args) {
        try {
            String sql = " Select FirstName, LastName from Customer;";
            String url = "jdbc:sqlserver://localhost\\sqlexpress; databaseName=DGrocery;encrypt=true;trustServerCertificate=true;";
            String user = "sa";
            String password = "qwerty"; // Replace with your actual password

            Connection conn = DriverManager.getConnection(url, user, password);

            System.out.println("Connection established successfully!");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Database connection error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        SwingUtilities.invokeLater(() -> {
            new SplashScreen();
        });
    }
}
