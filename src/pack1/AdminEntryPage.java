package pack1;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class AdminEntryPage implements ActionListener {

    JFrame f;
    JLabel titleLabel, lDistrict, lLocation, lType, lDescribe, lPrice, messageLabel;
    JComboBox<String> cbDistrict, cbLocation, cbBHK, cbRoomType;
    JTextField tfPrice;
    JButton submitButton;

    Map<String, String[]> distLocations;
    Connection con;
    PreparedStatement ps;

    AdminEntryPage() {
        // Frame setup
        f = new JFrame("FindMyNook - Room Provider Form");
        f.setSize(500, 500);
        f.setLayout(null);
        f.setLocationRelativeTo(null);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Changed to DISPOSE_ON_CLOSE
        f.getContentPane().setBackground(Color.WHITE);

        // Title
        titleLabel = new JLabel("You are providing room in,");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(100, 10, 300, 30);
        f.add(titleLabel);

        // District
        lDistrict = new JLabel("District:");
        lDistrict.setBounds(50, 60, 100, 25);
        f.add(lDistrict);

        String[] districts = {"Cuttack", "Khurda", "Puri", "Sambalpur"};
        cbDistrict = new JComboBox<>(districts);
        cbDistrict.setBounds(160, 60, 200, 25);
        f.add(cbDistrict);

        // Location
        lLocation = new JLabel("Location:");
        lLocation.setBounds(50, 100, 100, 25);
        f.add(lLocation);

        cbLocation = new JComboBox<>();
        cbLocation.setBounds(160, 100, 200, 25);
        f.add(cbLocation);

        // Location mapping
        distLocations = new HashMap<>();
        distLocations.put("Cuttack", new String[]{"Badambadi", "Choudhary Bazar", "Buxi", "CDA"});
        distLocations.put("Khurda", new String[]{"Patia", "Jatani", "Rasulgarh", "Baramunda"});
        distLocations.put("Puri", new String[]{"Grand Road", "VIP Road", "Konark", "Swargadwar"});
        distLocations.put("Sambalpur", new String[]{"Baraipali", "Thelkuli", "Rengali", "Remed"});
        updateLocations((String) cbDistrict.getSelectedItem());

        cbDistrict.addActionListener(e -> updateLocations((String) cbDistrict.getSelectedItem()));

        // Type (BHK)
        lType = new JLabel("Type:");
        lType.setBounds(50, 140, 100, 25);
        f.add(lType);

        String[] bhkTypes = {"1 BHK", "2 BHK", "3 BHK"};
        cbBHK = new JComboBox<>(bhkTypes);
        cbBHK.setBounds(160, 140, 200, 25);
        f.add(cbBHK);

        // Description (PG or Room)
        lDescribe = new JLabel("Describe:");
        lDescribe.setBounds(50, 180, 100, 25);
        f.add(lDescribe);

        String[] roomTypes = {"PG", "Room"};
        cbRoomType = new JComboBox<>(roomTypes);
        cbRoomType.setBounds(160, 180, 200, 25);
        f.add(cbRoomType);

        // Price
        lPrice = new JLabel("Price:");
        lPrice.setBounds(50, 220, 100, 25);
        f.add(lPrice);

        tfPrice = new JTextField();
        tfPrice.setBounds(160, 220, 200, 25);
        f.add(tfPrice);

        // Submit Button
        submitButton = new JButton("Submit");
        submitButton.setBounds(180, 300, 120, 40);
        submitButton.setBackground(Color.BLUE);
        submitButton.setForeground(Color.WHITE);
        submitButton.addActionListener(this);
        f.add(submitButton);

        // Message Label
        messageLabel = new JLabel();
        messageLabel.setBounds(50, 350, 380, 25);
        messageLabel.setForeground(Color.GREEN);
        f.add(messageLabel);
        
        // Back Button
        JButton backButton = new JButton("Back");
        backButton.setBounds(350, 300, 70, 30);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        f.add(backButton);

        backButton.addActionListener(e -> {
            f.dispose();
        });
        
        // View Available Rooms Button
        JButton viewRoomsButton = new JButton("View Available Rooms");
        viewRoomsButton.setBounds(140, 380, 200, 30);
        viewRoomsButton.setBackground(new Color(46, 139, 87));
        viewRoomsButton.setForeground(Color.WHITE);
        f.add(viewRoomsButton);
        
        viewRoomsButton.addActionListener(e -> {
            new AvailableRoomsPage();
        });

        f.setVisible(true);
    }

    private void updateLocations(String district) {
        cbLocation.removeAllItems();
        for (String loc : distLocations.getOrDefault(district, new String[]{})) {
            cbLocation.addItem(loc);
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton) {
            try {
                // Validation
                if (tfPrice.getText().trim().isEmpty()) {
                    messageLabel.setText("Please enter a price");
                    messageLabel.setForeground(Color.RED);
                    return;
                }
                
                try {
                    Double.parseDouble(tfPrice.getText());
                } catch (NumberFormatException ex) {
                    messageLabel.setText("Price must be a number");
                    messageLabel.setForeground(Color.RED);
                    return;
                }
                
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");

                String district = (String) cbDistrict.getSelectedItem();
                String location = (String) cbLocation.getSelectedItem();
                String bhk = (String) cbBHK.getSelectedItem();
                String type = (String) cbRoomType.getSelectedItem();
                String price = tfPrice.getText();

                String qry = "INSERT INTO room(district, location, price, description, type) VALUES (?, ?, ?, ?, ?)";
                ps = con.prepareStatement(qry);
                ps.setString(1, district);
                ps.setString(2, location);
                ps.setString(3, price);
                ps.setString(4, bhk);
                ps.setString(5, type);

                int i = ps.executeUpdate();
                if (i == 1) {
                    messageLabel.setText("Room info added successfully.");
                    messageLabel.setForeground(Color.GREEN);
                    
                    // Clear fields after successful submission
                    cbDistrict.setSelectedIndex(0);
                    updateLocations((String) cbDistrict.getSelectedItem());
                    cbBHK.setSelectedIndex(0);
                    cbRoomType.setSelectedIndex(0);
                    tfPrice.setText("");
                } else {
                    messageLabel.setText("Failed to add data.");
                    messageLabel.setForeground(Color.RED);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                messageLabel.setText("Error: " + ex.getMessage());
                messageLabel.setForeground(Color.RED);
            } finally {
                try {
                    if (ps != null) ps.close();
                    if (con != null) con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}