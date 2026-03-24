package pack1;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.*;
import java.sql.*;

public class UserEntryPage {
    JFrame frame;
    JTextField tfName, tfMobile, tfEmail;
    JPasswordField pfPassword;
    JButton btnAdd;
    JLabel messageLabel;

    Connection con;
    PreparedStatement ps;

    public UserEntryPage() {
        // Frame setup
        frame = new JFrame("FindMyNook - User Registration");
        frame.setSize(450, 400);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Changed to DISPOSE_ON_CLOSE
        frame.getContentPane().setBackground(new Color(240, 248, 255)); // Light blue background

        // Title
        JLabel titleLabel = new JLabel("User Registration");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setBounds(130, 20, 200, 30);
        frame.add(titleLabel);

        // Name field
        JLabel lName = new JLabel("Name:");
        lName.setFont(new Font("Arial", Font.PLAIN, 16));
        lName.setBounds(50, 70, 100, 25);
        frame.add(lName);

        tfName = new JTextField();
        tfName.setBounds(150, 70, 230, 30);
        frame.add(tfName);

        // Mobile field
        JLabel lMobile = new JLabel("Mobile:");
        lMobile.setFont(new Font("Arial", Font.PLAIN, 16));
        lMobile.setBounds(50, 110, 100, 25);
        frame.add(lMobile);

        tfMobile = new JTextField();
        tfMobile.setBounds(150, 110, 230, 30);
        frame.add(tfMobile);

        // Email field
        JLabel lEmail = new JLabel("Email:");
        lEmail.setFont(new Font("Arial", Font.PLAIN, 16));
        lEmail.setBounds(50, 150, 100, 25);
        frame.add(lEmail);

        tfEmail = new JTextField();
        tfEmail.setBounds(150, 150, 230, 30);
        frame.add(tfEmail);

        // Password field
        JLabel lPassword = new JLabel("Password:");
        lPassword.setFont(new Font("Arial", Font.PLAIN, 16));
        lPassword.setBounds(50, 190, 100, 25);
        frame.add(lPassword);

        pfPassword = new JPasswordField();
        pfPassword.setBounds(150, 190, 230, 30);
        frame.add(pfPassword);

        // Message label for feedback
        messageLabel = new JLabel("");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        messageLabel.setBounds(50, 230, 330, 25);
        messageLabel.setForeground(Color.GREEN);
        frame.add(messageLabel);

        // Register button
        btnAdd = new JButton("Register");
        btnAdd.setFont(new Font("Arial", Font.BOLD, 16));
        btnAdd.setBounds(150, 270, 150, 40);
        btnAdd.setBackground(new Color(0, 102, 204));
        btnAdd.setForeground(Color.WHITE);
        frame.add(btnAdd);

        // Back button
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.PLAIN, 14));
        backButton.setBounds(330, 320, 80, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        frame.add(backButton);

        // Action listeners
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                registerUser();
            }
        });

        backButton.addActionListener(e -> {
            frame.dispose();
            // Don't create a new FindMyNookHome here - just close this window
        });

        frame.setVisible(true);
    }

    private void registerUser() {
        String name = tfName.getText().trim();
        String mobile = tfMobile.getText().trim();
        String email = tfEmail.getText().trim();
        String password = new String(pfPassword.getPassword());

        // Basic validation
        if (name.isEmpty() || mobile.isEmpty() || email.isEmpty() || password.isEmpty()) {
            messageLabel.setText("All fields are required!");
            messageLabel.setForeground(Color.RED);
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");

            String query = "INSERT INTO user (name, mobile, email, password) VALUES (?, ?, ?, ?)";
            ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, mobile);
            ps.setString(3, email);
            ps.setString(4, password);

            int inserted = ps.executeUpdate();
            if (inserted > 0) {
                messageLabel.setText("User registered successfully!");
                messageLabel.setForeground(Color.GREEN);
                
                // Show success message and open login page
                JOptionPane.showMessageDialog(frame, "Registration successful! Please login.");
                frame.dispose();
                new UserLoginPage();
            } else {
                messageLabel.setText("Failed to register user.");
                messageLabel.setForeground(Color.RED);
            }
        } catch (SQLException se) {
            if (se.getMessage().contains("Duplicate")) {
                messageLabel.setText("Email already exists!");
            } else {
                messageLabel.setText("Database error: " + se.getMessage());
            }
            messageLabel.setForeground(Color.RED);
            se.printStackTrace();
        } catch (Exception ex) {
            messageLabel.setText("Error: " + ex.getMessage());
            messageLabel.setForeground(Color.RED);
            ex.printStackTrace();
        } finally {
            try {
                if (ps != null) ps.close();
                if (con != null) con.close();
            } catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }

    // Remove the main method - this class shouldn't be run directly
}