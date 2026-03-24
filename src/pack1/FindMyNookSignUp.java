package pack1;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class FindMyNookSignUp implements ActionListener {
    JFrame frame;
    JLabel l1, l2, l3, l4, l5, l6, l7;
    JTextField nField, eField;
    JPasswordField pField, cpField;
    JButton signUpBtn, loginBtn;
    Font tFont, lFont, bFont;

    Connection con = null;
    PreparedStatement ps = null;
    
    FindMyNookSignUp() {
        frame = new JFrame("FindMyNook - Sign Up");
        frame.setSize(450, 500);
        frame.setLocation(300, 150);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Change to DISPOSE_ON_CLOSE
        frame.getContentPane().setBackground(Color.PINK);

        l1 = new JLabel("Admin Register");
        tFont = new Font("Arial", Font.BOLD, 28);
        l1.setFont(tFont);
        l1.setBounds(130, 20, 200, 40);
        frame.add(l1);

        l2 = new JLabel("User Name:");
        lFont = new Font("Arial", Font.PLAIN, 16);
        l2.setFont(lFont);
        l2.setBounds(50, 80, 100, 25);
        frame.add(l2);

        nField = new JTextField();
        nField.setBounds(190, 80, 200, 25);
        frame.add(nField);

        l3 = new JLabel("Email:");
        lFont = new Font("Arial", Font.PLAIN, 16);
        l3.setFont(lFont);
        l3.setBounds(50, 130, 100, 25);
        frame.add(l3);

        eField = new JTextField();
        eField.setBounds(190, 130, 200, 25);
        frame.add(eField);

        l4 = new JLabel("Password:");
        lFont = new Font("Arial", Font.PLAIN, 16);
        l4.setFont(lFont);
        l4.setBounds(50, 180, 100, 25);
        frame.add(l4);

        pField = new JPasswordField();
        pField.setBounds(190, 180, 200, 25);
        frame.add(pField);

        l5 = new JLabel("Confirm Password:");
        lFont = new Font("Arial", Font.PLAIN, 16);
        l5.setFont(lFont);
        l5.setBounds(50, 230, 150, 25);
        frame.add(l5);

        cpField = new JPasswordField();
        cpField.setBounds(190, 230, 200, 25);
        frame.add(cpField);

        signUpBtn = new JButton("Sign Up");
        bFont = new Font("Arial", Font.BOLD, 16);
        signUpBtn.setFont(bFont);
        signUpBtn.setForeground(Color.WHITE);
        signUpBtn.setBackground(Color.BLUE);
        signUpBtn.setBounds(150, 300, 130, 40);
        frame.add(signUpBtn);
        signUpBtn.addActionListener(this);
        
        l6 = new JLabel("Already have an account?");
        lFont = new Font("Arial", Font.PLAIN, 16);
        l6.setFont(lFont);
        l6.setBounds(50, 370, 220, 25);
        frame.add(l6);
        
        l7 = new JLabel("");
        l7.setFont(new Font("Arial", Font.PLAIN, 16));
        l7.setBounds(120, 260, 300, 25);
        l7.setForeground(Color.GREEN);
        frame.add(l7);

        loginBtn = new JButton("Login");
        bFont = new Font("Arial", Font.BOLD, 16);
        loginBtn.setFont(bFont);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setBackground(Color.ORANGE);
        loginBtn.setBounds(250, 365, 100, 30);
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            frame.dispose();
            new AdminLoginPage();
        });
        
        JButton backButton = new JButton("Back");
        backButton.setBounds(350, 260, 70, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        frame.add(backButton);

        backButton.addActionListener(e -> {
            frame.dispose();
        });
        
        frame.setVisible(true);
    }

    public void actionPerformed(ActionEvent ae) {
        if(ae.getSource() == signUpBtn) {
            try {
                String name = nField.getText();
                String email = eField.getText();
                String password = new String(pField.getPassword());
                String confirmPassword = new String(cpField.getPassword());
                
                // Check if passwords match
                if (!password.equals(confirmPassword)) {
                    JOptionPane.showMessageDialog(frame, "Passwords do not match!");
                    return;
                }
                
                // Validate fields are not empty
                if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "All fields are required!");
                    return;
                }
                
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");
                String qry = "INSERT INTO admin(name, email, password) VALUES (?, ?, ?)";
                
                ps = con.prepareStatement(qry);
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                
                int i = ps.executeUpdate();
                if(i == 1) {
                    JOptionPane.showMessageDialog(frame, "Registration Successful!");
                    frame.dispose();
                    new AdminLoginPage();
                }
            } catch(Exception e) {
                JOptionPane.showMessageDialog(frame, "Error: " + e.getMessage());
                System.out.println(e);
            } finally {
                try {
                    if (ps != null) ps.close();
                    if (con != null) con.close();
                } catch(SQLException se) {
                    System.out.println(se);
                }
            }
        }
    }
}