/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class TrainersPanel extends JPanel {

    // Admin controls
    JTextField txtName, txtSpecialty, txtContact;
    JTable table;
    DefaultTableModel model;

    // Side catalog
    JPanel catalogPanel;

    public TrainersPanel() {
        setLayout(new BorderLayout());

        // === LEFT SIDE: Trainers Catalog ===
        catalogPanel = new JPanel();
        catalogPanel.setLayout(new BoxLayout(catalogPanel, BoxLayout.Y_AXIS));
        catalogPanel.setPreferredSize(new Dimension(250, 0));
        catalogPanel.setBorder(BorderFactory.createTitledBorder("Trainers"));
        JScrollPane catalogScroll = new JScrollPane(catalogPanel);
        add(catalogScroll, BorderLayout.WEST);

        // === RIGHT SIDE: Admin Table & Controls ===
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(null); // absolute positioning
        add(rightPanel, BorderLayout.CENTER);

        // Labels
        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(20, 20, 100, 25);
        rightPanel.add(lblName);

        JLabel lblSpecialty = new JLabel("Specialty:");
        lblSpecialty.setBounds(20, 60, 100, 25);
        rightPanel.add(lblSpecialty);

        JLabel lblContact = new JLabel("Contact:");
        lblContact.setBounds(20, 100, 100, 25);
        rightPanel.add(lblContact);

        // Text fields
        txtName = new JTextField();
        txtName.setBounds(120, 20, 150, 25);
        rightPanel.add(txtName);

        txtSpecialty = new JTextField();
        txtSpecialty.setBounds(120, 60, 150, 25);
        rightPanel.add(txtSpecialty);

        txtContact = new JTextField();
        txtContact.setBounds(120, 100, 150, 25);
        rightPanel.add(txtContact);

        // Buttons
        JButton btnAdd = new JButton("Add");
        btnAdd.setBounds(300, 20, 100, 25);
        rightPanel.add(btnAdd);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(300, 60, 100, 25);
        rightPanel.add(btnDelete);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Specialty", "Contact"}, 0);
        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 150, 600, 250);
        rightPanel.add(sp);

        // === EVENTS ===
        btnAdd.addActionListener(e -> addTrainer());
        btnDelete.addActionListener(e -> deleteTrainer());

        // Load data
        loadTrainers();     // load table
        loadCatalog();      // load left-side trainer cards
    }

    // --- CRUD ---
    void loadTrainers() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            String sql = "SELECT * FROM trainers";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("trainer_id"),
                        rs.getString("name"),
                        rs.getString("specialty"),
                        rs.getString("contact")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void addTrainer() {
        try {
            Connection conn = DBConnection.connect();
            String sql = "INSERT INTO trainers(name, specialty, contact) VALUES (?,?,?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, txtSpecialty.getText());
            pst.setString(3, txtContact.getText());
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Trainer Added!");
            loadTrainers();
            loadCatalog(); // refresh left-side catalog

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    void deleteTrainer() {
        try {
            int row = table.getSelectedRow();
            if (row == -1) return;

            int id = (int) model.getValueAt(row, 0);

            Connection conn = DBConnection.connect();
            String sql = "DELETE FROM trainers WHERE trainer_id=?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();

            loadTrainers();
            loadCatalog();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // --- SIDE CATALOG ---
    void loadCatalog() {
        try {
            catalogPanel.removeAll();

            Connection conn = DBConnection.connect();
            String sql = "SELECT name, specialty, contact FROM trainers";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String text = "<html><b>" + rs.getString("name") + "</b><br>" +
                        "Specialty: " + rs.getString("specialty") + "<br>" +
                        "Contact: " + rs.getString("contact") + "</html>";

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