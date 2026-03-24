package pack1;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.*;
import java.sql.*;

public class UserLoginPage implements ActionListener {

    JFrame frame;
    JLabel lEmail, lPassword, lMessage, titleLabel;
    JTextField tfEmail;
    JPasswordField pfPassword;
    JButton btnClick;

    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    UserLoginPage() {
        frame = new JFrame("User Login Page");
        frame.setSize(400, 350);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null); // This centers the window on the screen
        frame.getContentPane().setBackground(new Color(240, 248, 255)); // Light blue background

        // Title
        titleLabel = new JLabel("User Login");
        titleLabel.setBounds(130, 10, 200, 30);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(0, 102, 204));
        frame.add(titleLabel);

        lEmail = new JLabel("Email:");
        lEmail.setBounds(50, 70, 100, 25);
        lEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        frame.add(lEmail);

        tfEmail = new JTextField();
        tfEmail.setBounds(150, 70, 180, 25);
        frame.add(tfEmail);

        lPassword = new JLabel("Password:");
        lPassword.setBounds(50, 120, 100, 25);
        lPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        frame.add(lPassword);

        pfPassword = new JPasswordField();
        pfPassword.setBounds(150, 120, 180, 25);
        frame.add(pfPassword);

        btnClick = new JButton("Login");
        btnClick.setBounds(150, 170, 100, 30);
        btnClick.setBackground(new Color(0, 102, 204));
        btnClick.setForeground(Color.WHITE);
        btnClick.setFont(new Font("Arial", Font.BOLD, 14));
        btnClick.addActionListener(this);
        frame.add(btnClick);

        lMessage = new JLabel("");
        lMessage.setBounds(50, 220, 300, 25);
        lMessage.setForeground(Color.RED);
        frame.add(lMessage);
        
        // Register link
        JLabel registerLabel = new JLabel("Don't have an account? Register here");
        registerLabel.setBounds(100, 250, 250, 25);
        registerLabel.setForeground(Color.BLUE);
        registerLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        frame.add(registerLabel);
        
        registerLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                frame.dispose();
                new UserEntryPage();
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                registerLabel.setForeground(new Color(0, 0, 128)); // Darker blue when hovering
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                registerLabel.setForeground(Color.BLUE);
            }
        });
    
        JButton backButton = new JButton("Back");
        backButton.setBounds(50, 170, 70, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        frame.add(backButton);

        backButton.addActionListener(e -> {
            frame.dispose(); 
            new FindMyNookHome(); // Go back to home page
        });

        frame.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClick) {
            String email = tfEmail.getText();
            String password = new String(pfPassword.getPassword());
            
            if (email.isEmpty() || password.isEmpty()) {
                lMessage.setText("Email and password cannot be empty!");
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");

                String query = "SELECT * FROM user WHERE email=? AND password=?";
                ps = con.prepareStatement(query);
                ps.setString(1, email);
                ps.setString(2, password);

                rs = ps.executeQuery();
                if (rs.next()) {
                    lMessage.setText("Login successful!");
                    lMessage.setForeground(new Color(0, 128, 0)); // Green color for success
                    
                    // Store the location of the current frame to use for the next one
                    final java.awt.Point location = frame.getLocationOnScreen();
                    
                    // Short delay before opening new page
//                    new Timer(500, event -> {
//                        frame.dispose(); // Close login window

                        SwingUtilities.invokeLater(() -> {
                            TenantEntrypage tenant = new TenantEntrypage();
                            tenant.f.setLocation(location); // Set the same location
                            tenant.f.setVisible(true);      // NOW show the frame after setting location
                        });
//                    }).start();

                } else {
                    lMessage.setText("Invalid email or password.");
                    lMessage.setForeground(Color.RED);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                lMessage.setText("Error: " + ex.getMessage());
                lMessage.setForeground(Color.RED);
            } finally {
                try {
                    if (rs != null) rs.close();
                    if (ps != null) ps.close();
                    if (con != null) con.close();
                } catch (SQLException se) {
                    System.out.println(se);
                }
            }
        }
    }
    
    // Removed main method so this class doesn't run independently
}