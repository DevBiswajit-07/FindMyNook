package pack1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AdminLoginPage implements ActionListener {

    JFrame frame;
    JLabel lEmail, lPassword, lMessage, lTitle;
    JTextField tfEmail;
    JPasswordField pfPassword;
    JButton btnClick;

    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    AdminLoginPage() {
        frame = new JFrame("Admin Login Page");
        frame.setSize(400, 350);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Changed to DISPOSE_ON_CLOSE
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(240, 240, 245));

        lTitle = new JLabel("Admin Login");
        lTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lTitle.setBounds(130, 20, 150, 30);
        frame.add(lTitle);

        lEmail = new JLabel("Email:");
        lEmail.setBounds(50, 80, 100, 25);
        frame.add(lEmail);

        tfEmail = new JTextField();
        tfEmail.setBounds(150, 80, 180, 25);
        frame.add(tfEmail);

        lPassword = new JLabel("Password:");
        lPassword.setBounds(50, 120, 100, 25);
        frame.add(lPassword);

        pfPassword = new JPasswordField();
        pfPassword.setBounds(150, 120, 180, 25);
        frame.add(pfPassword);

        btnClick = new JButton("Login");
        btnClick.setBounds(150, 170, 100, 30);
        btnClick.setBackground(new Color(0, 102, 204));
        btnClick.setForeground(Color.WHITE);
        btnClick.addActionListener(this);
        frame.add(btnClick);

        lMessage = new JLabel("");
        lMessage.setBounds(50, 220, 300, 25);
        lMessage.setForeground(Color.RED);
        frame.add(lMessage);
        
        JButton registerButton = new JButton("Register");
        registerButton.setBounds(70, 170, 70, 30);
        registerButton.setBackground(new Color(46, 139, 87));
        registerButton.setForeground(Color.WHITE);
        frame.add(registerButton);
        
        registerButton.addActionListener(e -> {
            frame.dispose();
            new FindMyNookSignUp();
        });
        
        JButton backButton = new JButton("Back");
        backButton.setBounds(260, 170, 70, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        frame.add(backButton);

        backButton.addActionListener(e -> {
            frame.dispose();
        });

        frame.setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClick) {
            String email = tfEmail.getText();
            String password = new String(pfPassword.getPassword());
            
            if (email.isEmpty() || password.isEmpty()) {
                lMessage.setText("Please enter both email and password");
                return;
            }

            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");

                String query = "SELECT * FROM admin WHERE email=? AND password=?";
                ps = con.prepareStatement(query);
                ps.setString(1, email);
                ps.setString(2, password);

                rs = ps.executeQuery();
                if (rs.next()) {
                    lMessage.setText("Login successful!");
                    frame.dispose(); // Close login window
                    new AdminEntryPage(); // Open AdminEntryPage
                } else {
                    lMessage.setText("Invalid email or password.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                lMessage.setText("Error: " + ex.getMessage());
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
}