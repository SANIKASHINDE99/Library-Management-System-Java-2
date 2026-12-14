
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Arrays;

public class Login extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    Color darkBlue = new Color(25, 40, 65);

    public Login() {

        setTitle("Library Management System - Admin Login");
        setSize(450, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("LIBRARY PRO");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(darkBlue);
        title.setBounds(110, 30, 250, 40);

        JLabel subtitle = new JLabel("Admin Login");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 18));
        subtitle.setBounds(160, 80, 150, 30);

        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setBounds(60, 135, 120, 25);

        usernameField = new JTextField();
        usernameField.setBounds(60, 165, 310, 35);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(60, 215, 120, 25);

        passwordField = new JPasswordField();
        passwordField.setBounds(60, 245, 310, 35);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(60, 305, 310, 40);
        loginButton.setBackground(darkBlue);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        loginButton.setFocusPainted(false);

        loginButton.addActionListener(e -> loginAdmin());

        panel.add(title);
        panel.add(subtitle);
        panel.add(usernameLabel);
        panel.add(usernameField);
        panel.add(passwordLabel);
        panel.add(passwordField);
        panel.add(loginButton);

        add(panel);

        setVisible(true);
    }

    private void loginAdmin() {

        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (username.isEmpty() || password.length == 0) {
            JOptionPane.showMessageDialog(
                    this, "Please enter username and password."
            );
            Arrays.fill(password, '\0');
            return;
        }

        String sql = "SELECT password FROM admin WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                        this, "Database connection failed."
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String storedHash = rs.getString("password");

                        if (PasswordUtil.verifyPassword(
                                password, storedHash)) {

                            JOptionPane.showMessageDialog(
                                    this, "Login Successful!"
                            );

                            dispose();
                            new Dashboard();

                        } else {
                            JOptionPane.showMessageDialog(
                                    this, "Invalid Password!"
                            );
                        }

                    } else {
                        JOptionPane.showMessageDialog(
                                this, "Admin Username Not Found!"
                        );
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this, "Login Error: " + e.getMessage()
            );

        } finally {
            Arrays.fill(password, '\0');
            passwordField.setText("");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
