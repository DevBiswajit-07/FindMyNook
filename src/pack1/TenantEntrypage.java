package pack1;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TenantEntrypage implements ActionListener {

    JFrame f;
    JLabel l1, l2, l3;
    JComboBox<String> cbDistrict, cbLocation, cbPrice;
    JButton b, showAvailableBtn;
    Map<String, String[]> distLocations;

    Connection con;
    PreparedStatement ps;
    ResultSet rs;
    
    TenantEntrypage() {
        f = new JFrame("Choose Your Preference");
        f.setSize(500, 400);
        f.setLayout(null);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null); // Center the window initially
        f.getContentPane().setBackground(Color.WHITE);

        l1 = new JLabel("District:");
        l1.setBounds(50, 40, 100, 25);
        f.add(l1);

        String[] districts = {"Cuttack", "Khurda", "Puri", "Sambalpur"};
        cbDistrict = new JComboBox<>(districts);
        cbDistrict.setBounds(160, 40, 200, 25);
        f.add(cbDistrict);

        l2 = new JLabel("Location:");
        l2.setBounds(50, 90, 100, 25);
        f.add(l2);

        cbLocation = new JComboBox<>();
        cbLocation.setBounds(160, 90, 200, 25);
        f.add(cbLocation);

        distLocations = new HashMap<>();
        distLocations.put("Cuttack", new String[]{"Badambadi", "Choudhary Bazar", "Buxi", "CDA"});
        distLocations.put("Khurda", new String[]{"Patia", "Jatani", "Rasulgarh", "Baramunda"});
        distLocations.put("Puri", new String[]{"Grand Road", "VIP Road", "Konark", "Swargadwar"});
        distLocations.put("Sambalpur", new String[]{"Baraipali", "Thelkuli", "Rengali", "Remed"});

        updateLocations("Cuttack");

        cbDistrict.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String selectedDistrict = (String) cbDistrict.getSelectedItem();
                updateLocations(selectedDistrict);
            }
        });

        l3 = new JLabel("Price:");
        l3.setBounds(50, 140, 100, 25);
        f.add(l3);

        String[] prices = {"<5000", "5000 - 7000", "7000 - 10000", ">10000"};
        cbPrice = new JComboBox<>(prices);
        cbPrice.setBounds(160, 140, 200, 25);
        f.add(cbPrice);

        b = new JButton("Submit");
        b.setBounds(140, 230, 150, 25);
        b.setBackground(Color.BLUE);
        b.setForeground(Color.WHITE);
        b.addActionListener(this);
        f.add(b);
        
        // Add a button to show available rooms
        showAvailableBtn = new JButton("Show Available Rooms");
        showAvailableBtn.setBounds(140, 270, 200, 25);
        showAvailableBtn.setBackground(Color.GREEN);
        showAvailableBtn.setForeground(Color.BLACK);
        showAvailableBtn.addActionListener(e -> showAvailableRooms());
        f.add(showAvailableBtn);

        JButton backButton = new JButton("Back");
        backButton.setBounds(300, 230, 70, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        f.add(backButton);

        backButton.addActionListener(e -> {
            f.dispose(); 
            // Get the current location to pass to the next frame
            final java.awt.Point location = f.getLocationOnScreen();
            SwingUtilities.invokeLater(() -> {
                UserLoginPage login = new UserLoginPage();
                login.frame.setLocation(location); // Set to the same location as current frame
            });
        });
        
        //f.setVisible(true);
    }

    // Method to show available rooms
    private void showAvailableRooms() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/findmynook";
            String user = "root";
            String password = "root";
            con = DriverManager.getConnection(url, user, password);
            
            String query = "SELECT * FROM room WHERE roomid NOT IN (SELECT roomid FROM booking)";
            ps = con.prepareStatement(query);
            rs = ps.executeQuery();
            
            // Create a new frame to display the results
            JFrame availableRoomsFrame = new JFrame("Available Rooms");
            availableRoomsFrame.setSize(600, 400);
            availableRoomsFrame.setLayout(new BorderLayout());
            availableRoomsFrame.setLocationRelativeTo(f); // Center relative to parent frame
            
            // Create table model
            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Room ID");
            model.addColumn("District");
            model.addColumn("Location");
            model.addColumn("Type");
            model.addColumn("Description");
            model.addColumn("Price");
            
            // Add data to table
            while (rs.next()) {
                model.addRow(new Object[] {
                    rs.getInt("roomid"),
                    rs.getString("district"),
                    rs.getString("location"),
                    rs.getString("type"),
                    rs.getString("description"),
                    rs.getString("price")
                });
            }
            
            // Create table and add to frame
            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            availableRoomsFrame.add(scrollPane, BorderLayout.CENTER);
            
            JButton closeButton = new JButton("Close");
            closeButton.addActionListener(e -> availableRoomsFrame.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(closeButton);
            availableRoomsFrame.add(buttonPanel, BorderLayout.SOUTH);
            
            availableRoomsFrame.setVisible(true);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(f, "Error fetching available rooms: " + e.getMessage());
            e.printStackTrace();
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

    private void updateLocations(String district) {
        cbLocation.removeAllItems();
        for (String loc : distLocations.getOrDefault(district, new String[]{})) {
            cbLocation.addItem(loc);
        }
    }
    
    public void actionPerformed(ActionEvent ae) {
        if(ae.getSource() == b) {
            
            String district = (String) cbDistrict.getSelectedItem();
            String location = (String) cbLocation.getSelectedItem();
            String priceRange = (String) cbPrice.getSelectedItem();
            
            double minPrice = 0, maxPrice = Double.MAX_VALUE;
            switch (priceRange) {
                case "<5000":
                    maxPrice = 4999;
                    break;
                case "5000 - 7000": 
                    minPrice = 5000;
                    maxPrice = 7000; 
                    break;
                case "7000 - 10000": 
                    minPrice = 7000;
                    maxPrice = 10000; 
                    break;
                case ">10000":
                    minPrice = 10001;
                    break;
            }
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = "jdbc:mysql://localhost:3306/findmynook";
                String user = "root";
                String password = "root";
                con = DriverManager.getConnection(url, user, password);
                    
                String findQuery = "SELECT roomid FROM room WHERE district=? AND location=? AND price BETWEEN ? AND ? AND roomid NOT IN (SELECT roomid FROM booking) LIMIT 1";
                ps = con.prepareStatement(findQuery);
                ps.setString(1, district);
                ps.setString(2, location);
                ps.setDouble(3, minPrice);
                ps.setDouble(4, maxPrice);
                rs = ps.executeQuery();
                
                if (rs.next()) {
                    int roomId = rs.getInt("roomid");
                    String name = JOptionPane.showInputDialog(f, "Enter your name:");

                    if (name != null && !name.trim().isEmpty()) {
                        String bookQuery = "INSERT INTO booking (roomid, name) VALUES (?, ?)";
                        PreparedStatement bookPs = con.prepareStatement(bookQuery);
                        bookPs.setInt(1, roomId);
                        bookPs.setString(2, name.trim());
                        bookPs.executeUpdate();

                        JOptionPane.showMessageDialog(f, "Room booked successfully!");
                        bookPs.close();
                    } else {
                        JOptionPane.showMessageDialog(f, "Booking cancelled. Name is required.");
                    }
                } else {
                    JOptionPane.showMessageDialog(f, "No rooms available matching your criteria.");
                }
            } catch(ClassNotFoundException ce) {
                System.out.println(ce);
                JOptionPane.showMessageDialog(f, "Driver not found: " + ce.getMessage());
            } catch(SQLException se) {
                System.out.println(se);
                JOptionPane.showMessageDialog(f, "Database error: " + se.getMessage());
            } finally {
                try {
                    if (rs != null) rs.close();
                    if (ps != null) ps.close();
                    if (con != null) con.close();
                } catch(SQLException se) {
                    System.out.println(se);
                }
            }
        }
    }  
    
    // Removed main method so this class doesn't run independently
}