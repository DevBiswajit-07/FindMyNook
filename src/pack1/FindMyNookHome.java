package pack1;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class FindMyNookHome implements ActionListener {

    JFrame f;
    JLabel l1, l2, l3;
    JButton b1, b2, b3;
    JLabel menuIcon;
    JPopupMenu dot;

    FindMyNookHome() {
        f = new JFrame("FindMyNook Home Page");
        f.setSize(500, 400);
        f.setLocation(300, 200);
        f.setLayout(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.getContentPane().setBackground(Color.LIGHT_GRAY);

        l1 = new JLabel("Home");
        l1.setBounds(35, 20, 60, 30);
        f.add(l1);

        l2 = new JLabel("Find My Nook");
        Font labelFont = new Font("Italic", Font.PLAIN, 80);
        l2.setBounds(150, 50, 150, 40);
        f.add(l2);

        menuIcon = new JLabel("\u22EE"); // Vertical ellipsis
        menuIcon.setFont(new Font("Dialog", Font.BOLD, 18));
        menuIcon.setBounds(20, 20, 20, 30);
        menuIcon.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        f.add(menuIcon);

        dot = new JPopupMenu();
        JMenuItem accInfoItem = new JMenuItem("Account Info");
        JMenuItem settingsItem = new JMenuItem("Settings");
        JMenuItem logoutItem = new JMenuItem("Log Out");
        dot.add(accInfoItem);
        dot.add(settingsItem);
        dot.add(logoutItem);

        menuIcon.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                dot.show(f, l1.getX(), l1.getY() + l1.getHeight());
            }
        });

        l3 = new JLabel("Choose an option");
        labelFont = new Font("Arial", Font.PLAIN, 18);
        l3.setFont(labelFont);
        l3.setBounds(160, 250, 150, 30);
        f.add(l3);

        b1 = new JButton("Admin Regd.");
        Font btnFont = new Font("Arial", Font.BOLD, 16);
        b1.setFont(btnFont);
        b1.setBounds(40, 300, 130, 40);
        b1.setBackground(Color.CYAN);
        b1.setForeground(Color.WHITE);
        b1.addActionListener(this);
        f.add(b1);

        b2 = new JButton("User Regd.");
        b2.setFont(btnFont);
        b2.setBounds(180, 300, 130, 40);
        b2.setBackground(Color.ORANGE);
        b2.setForeground(Color.WHITE);
        b2.addActionListener(this);
        f.add(b2);

        b3 = new JButton("User Login");
        b3.setFont(btnFont);
        b3.setBounds(320, 300, 130, 40);
        b3.setBackground(Color.BLUE);
        b3.setForeground(Color.WHITE);
        b3.addActionListener(this);
        f.add(b3);

        f.setVisible(true);
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == b1) {
            new FindMyNookSignUp();
        } else if (ae.getSource() == b2) {
            new UserEntryPage();
        } else if (ae.getSource() == b3) {
            new UserLoginPage();
        }
    }

    public static void main(String[] args) {
        new FindMyNookHome();
    }
}
