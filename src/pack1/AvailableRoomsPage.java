package pack1;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AvailableRoomsPage implements ActionListener {

    JFrame frame;
    JTable roomTable;
    DefaultTableModel tableModel;
    JScrollPane scrollPane;
    JButton bookButton, refreshButton, backButton;
    JLabel titleLabel, filterLabel;
    JComboBox<String> filterTypeCombo;
    
    Connection con = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    public AvailableRoomsPage() {
        // Frame setup
        frame = new JFrame("Available Rooms");
        frame.setSize(800, 600);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(240, 240, 240));

        // Title
        titleLabel = new JLabel("Available Rooms");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(300, 20, 200, 30);
        frame.add(titleLabel);

        // Filter options
        filterLabel = new JLabel("Filter by Type:");
        filterLabel.setBounds(50, 70, 100, 25);
        frame.add(filterLabel);

        String[] filterOptions = {"All", "PG", "Room"};
        filterTypeCombo = new JComboBox<>(filterOptions);
        filterTypeCombo.setBounds(150, 70, 150, 25);
        filterTypeCombo.addActionListener(this);
        frame.add(filterTypeCombo);

        // Table setup
        String[] columnNames = {"Room ID", "District", "Location", "Price", "Description", "Type"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.getTableHeader().setReorderingAllowed(false);
        roomTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        roomTable.setRowHeight(25);
        
        scrollPane = new JScrollPane(roomTable);
        scrollPane.setBounds(50, 110, 700, 350);
        frame.add(scrollPane);

        // Buttons
        bookButton = new JButton("Book Selected Room");
        bookButton.setBounds(200, 480, 180, 40);
        bookButton.setBackground(new Color(0, 122, 255));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 14));
        bookButton.addActionListener(this);
        frame.add(bookButton);

        refreshButton = new JButton("Refresh");
        refreshButton.setBounds(400, 480, 120, 40);
        refreshButton.setBackground(new Color(46, 204, 113));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.addActionListener(this);
        frame.add(refreshButton);

        backButton = new JButton("Back");
        backButton.setBounds(50, 480, 120, 40);
        backButton.setBackground(Color.GRAY);
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.addActionListener(this);
        frame.add(backButton);

        // Load data initially
        loadRoomData("All");

        frame.setVisible(true);
    }

    private void loadRoomData(String filterType) {
        // Clear existing data
        tableModel.setRowCount(0);
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");
            
            String query;
            if (filterType.equals("All")) {
                query = "SELECT r.* FROM room r LEFT JOIN booking b ON r.roomid = b.roomid WHERE b.roomid IS NULL";
                ps = con.prepareStatement(query);
            } else {
                query = "SELECT r.* FROM room r LEFT JOIN booking b ON r.roomid = b.roomid WHERE b.roomid IS NULL AND r.type = ?";
                ps = con.prepareStatement(query);
                ps.setString(1, filterType);
            }
            
            rs = ps.executeQuery();
            
            while (rs.next()) {
                int roomId = rs.getInt("roomid");
                String district = rs.getString("district");
                String location = rs.getString("location");
                String price = rs.getString("price");
                String description = rs.getString("description");
                String type = rs.getString("type");
                
                Object[] row = {roomId, district, location, price, description, type};
                tableModel.addRow(row);
            }
            
            // If no rooms found
            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(frame, "No available rooms found for the selected filter.");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error loading room data: " + e.getMessage());
        } finally {
            closeResources();
        }
    }
    
    private void bookSelectedRoom() {
        int selectedRow = roomTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a room to book.");
            return;
        }
        
        int roomId = (int) tableModel.getValueAt(selectedRow, 0);
        String district = (String) tableModel.getValueAt(selectedRow, 1);
        String location = (String) tableModel.getValueAt(selectedRow, 2);
        String price = (String) tableModel.getValueAt(selectedRow, 3);
        
        int option = JOptionPane.showConfirmDialog(frame, 
                "Book this room?\n" +
                "District: " + district + "\n" +
                "Location: " + location + "\n" +
                "Price: " + price,
                "Confirm Booking", 
                JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            String name = JOptionPane.showInputDialog(frame, "Enter your name for booking:");
            
            if (name != null && !name.trim().isEmpty()) {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    con = DriverManager.getConnection("jdbc:mysql://localhost:3306/findmynook", "root", "root");
                    
                    String bookQuery = "INSERT INTO booking (roomid, name) VALUES (?, ?)";
                    ps = con.prepareStatement(bookQuery);
                    ps.setInt(1, roomId);
                    ps.setString(2, name.trim());
                    
                    int result = ps.executeUpdate();
                    if (result > 0) {
                        JOptionPane.showMessageDialog(frame, "Room booked successfully!");
                        loadRoomData((String) filterTypeCombo.getSelectedItem()); // Refresh the table
                    } else {
                        JOptionPane.showMessageDialog(frame, "Failed to book room.");
                    }
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Error booking room: " + e.getMessage());
                } finally {
                    closeResources();
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Booking cancelled. Name is required.");
            }
        }
    }
    
    private void closeResources() {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (con != null) con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == filterTypeCombo) {
            String selectedFilter = (String) filterTypeCombo.getSelectedItem();
            loadRoomData(selectedFilter);
        } else if (e.getSource() == bookButton) {
            bookSelectedRoom();
        } else if (e.getSource() == refreshButton) {
            loadRoomData((String) filterTypeCombo.getSelectedItem());
        } else if (e.getSource() == backButton) {
            frame.dispose();
            new UserLoginPage(); // Go back to previous page
        }
    }

    public static void main(String[] args) {
        new AvailableRoomsPage();
    }
}