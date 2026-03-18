/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PlansPanel extends JPanel {

    // Admin controls
    JTextField txtName, txtDuration, txtPrice;
    JTable table;
    DefaultTableModel model;

    // Side catalog
    JPanel catalogPanel;

    public PlansPanel() {
        setLayout(new BorderLayout());

        // === LEFT SIDE: Plan Catalog ===
        catalogPanel = new JPanel();
        catalogPanel.setLayout(new BoxLayout(catalogPanel, BoxLayout.Y_AXIS));
        catalogPanel.setPreferredSize(new Dimension(250, 0));
        catalogPanel.setBorder(BorderFactory.createTitledBorder("Gym Plans"));
        JScrollPane catalogScroll = new JScrollPane(catalogPanel);
        add(catalogScroll, BorderLayout.WEST);

        // === RIGHT SIDE: Admin Table & Controls ===
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null); // absolute positioning for inputs/buttons
        add(rightPanel, BorderLayout.CENTER);
        

        // Labels
        JLabel lblName = new JLabel("Plan Name:");
        lblName.setBounds(20, 20, 100, 25);
        rightPanel.add(lblName);

        JLabel lblDuration = new JLabel("Duration (days):");
        lblDuration.setBounds(20, 60, 120, 25);
        rightPanel.add(lblDuration);

        JLabel lblPrice = new JLabel("Price:");
        lblPrice.setBounds(20, 100, 100, 25);
        rightPanel.add(lblPrice);

        // Text fields
        txtName = new JTextField();
        txtName.setBounds(150, 20, 150, 25);
        rightPanel.add(txtName);

        txtDuration = new JTextField();
        txtDuration.setBounds(150, 60, 150, 25);
        rightPanel.add(txtDuration);

        txtPrice = new JTextField();
        txtPrice.setBounds(150, 100, 150, 25);
        rightPanel.add(txtPrice);

        // Buttons
        JButton btnAdd = new JButton("Add");
        btnAdd.setBounds(320, 20, 100, 25);
        rightPanel.add(btnAdd);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(320, 60, 100, 25);
        rightPanel.add(btnDelete);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Plan Name", "Duration", "Price"}, 0);
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 150, 600, 250);
        rightPanel.add(sp);

        // === EVENTS ===
        btnAdd.addActionListener(e -> addPlan());
        btnDelete.addActionListener(e -> deletePlan());

        // Load data
        loadPlans();       // Load table
        loadCatalog();     // Load left-side catalog
    }

    // --- CRUD FUNCTIONS ---
    void loadPlans() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            String sql = "SELECT plan_id, plan_name, duration, price FROM membership_plans";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("plan_id"),
                        rs.getString("plan_name"),
                        rs.getInt("duration"),
                        rs.getDouble("price")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void addPlan() {
        try {
            Connection conn = DBConnection.connect();
            String sql = "INSERT INTO membership_plans(plan_name, duration, price) VALUES (?,?,?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setInt(2, Integer.parseInt(txtDuration.getText()));
            pst.setDouble(3, Double.parseDouble(txtPrice.getText()));
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Plan Added!");
            loadPlans();
            loadCatalog(); // Refresh catalog too

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void deletePlan() {
        try {
            int row = table.getSelectedRow();
            if (row == -1) return;

            int id = (int) model.getValueAt(row, 0);

            Connection conn = DBConnection.connect();
            String sql = "DELETE FROM membership_plans WHERE plan_id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();

            loadPlans();
            loadCatalog(); // Refresh catalog too

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // --- SIDE CATALOG ---
    void loadCatalog() {
        try {
            catalogPanel.removeAll(); // Clear previous

            Connection conn = DBConnection.connect();
            String sql = "SELECT plan_name, duration, price FROM membership_plans";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String text = "<html><b>" + rs.getString("plan_name") + "</b><br>" +
                        "Duration: " + rs.getInt("duration") + " days<br>" +
                        "Price: $" + rs.getDouble("price") + "</html>";

                JLabel lbl = new JLabel(text);
                lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                lbl.setOpaque(true);
                lbl.setBackground(Color.WHITE);
                lbl.setPreferredSize(new Dimension(220, 70));
                lbl.setMaximumSize(new Dimension(220, 70));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setVerticalAlignment(SwingConstants.TOP);

                catalogPanel.add(lbl);
                catalogPanel.add(Box.createRigidArea(new Dimension(0, 5)));
            }

            catalogPanel.revalidate();
            catalogPanel.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}