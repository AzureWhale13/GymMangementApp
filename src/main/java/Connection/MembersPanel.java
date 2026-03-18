/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class MembersPanel extends JPanel {

    JTextField txtName, txtContact, txtAddress, txtDate, txtAge, txtEmergency;
    JComboBox<String> cmbGender, cmbPlan, cmbStatus;
    JButton btnAdd, btnDelete, btnLoad, btnUpdate, btnClear;

    JTable table;
    DefaultTableModel model;

    public MembersPanel() {

        setLayout(null);
        
        
        // SEARCH BAR
        JTextField txtSearch = new JTextField();
        txtSearch.setBounds(450, 20, 150, 25);
        add(txtSearch);

        JButton btnSearch = new JButton("Search");
        btnSearch.setBounds(610, 20, 90, 25);
        add(btnSearch);
        

        // LABELS
        addLabel("Name:", 20, 20);
        addLabel("Gender:", 20, 60);
        addLabel("Age:", 20, 100);
        addLabel("Contact:", 20, 140);
        addLabel("Emergency:", 20, 180);
        addLabel("Address:", 20, 220);
        addLabel("Join Date:", 20, 260);
        addLabel("Plan:", 20, 300);
        addLabel("Status:", 20, 340);

        // INPUTS
        txtName = addTextField(120, 20);
        cmbGender = new JComboBox<>(new String[]{"Male", "Female"});
        cmbGender.setBounds(120, 60, 150, 25);
        add(cmbGender);

        txtAge = addTextField(120, 100);
        txtContact = addTextField(120, 140);
        txtEmergency = addTextField(120, 180);
        txtAddress = addTextField(120, 220);
        txtDate = addTextField(120, 260);

        cmbPlan = new JComboBox<>(new String[]{"Monthly", "Quarterly", "Annual"});
        cmbPlan.setBounds(120, 300, 150, 25);
        add(cmbPlan);

        cmbStatus = new JComboBox<>(new String[]{"Active", "Expired"});
        cmbStatus.setBounds(120, 340, 150, 25);
        add(cmbStatus);

        // BUTTONS
        btnAdd = addButton("Add", 300, 20);
        btnUpdate = addButton("Update", 300, 60);
        btnDelete = addButton("Delete", 300, 100);
        btnLoad = addButton("Refresh", 300, 140);
        btnClear = addButton("Clear", 300, 180);

        // TABLE
        model = new DefaultTableModel(new String[]{
                "ID", "Name", "Gender", "Age", "Contact", "Emergency",
                "Address", "Join Date", "Plan", "Status"
        }, 0);

        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 380, 700, 200);
        add(sp);

        // EVENTS
        btnAdd.addActionListener(e -> addMember());
        btnLoad.addActionListener(e -> loadData());
        btnDelete.addActionListener(e -> deleteMember());
        btnUpdate.addActionListener(e -> updateMember());
        btnClear.addActionListener(e -> clearFields());
        btnSearch.addActionListener(e -> searchMember(txtSearch.getText()));

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tableClick();
            }
        });

        loadData(); // auto load on start
    }

    // UI HELPERS
    JLabel addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 100, 25);
        add(lbl);
        return lbl;
    }

    JTextField addTextField(int x, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(x, y, 150, 25);
        add(txt);
        return txt;
    }

    JButton addButton(String text, int x, int y) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, 120, 25);
        add(btn);
        return btn;
    }

    // ADD
    void addMember() {
        try {
            if (txtName.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required!");
                return;
            }

            Connection conn = DBConnection.connect();

            String sql = "INSERT INTO members(name, gender, age, contact, emergency_contact, address, join_date, plan, status) VALUES (?,?,?,?,?,?,?,?,?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, cmbGender.getSelectedItem().toString());
            pst.setInt(3, Integer.parseInt(txtAge.getText()));
            pst.setString(4, txtContact.getText());
            pst.setString(5, txtEmergency.getText());
            pst.setString(6, txtAddress.getText());
            pst.setDate(7, java.sql.Date.valueOf(txtDate.getText()));
            pst.setString(8, cmbPlan.getSelectedItem().toString());
            pst.setString(9, cmbStatus.getSelectedItem().toString());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Member Added!");
            loadData();
            clearFields();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // LOAD
    void loadData() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            String sql = "SELECT * FROM members";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getInt("age"),
                        rs.getString("contact"),
                        rs.getString("emergency_contact"),
                        rs.getString("address"),
                        rs.getDate("join_date"),
                        rs.getString("plan"),
                        rs.getString("status")
                });
            }

        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    // DELETE
    void deleteMember() {
        try {
            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a row!");
                return;
            }

            int id = (int) model.getValueAt(row, 0);

            Connection conn = DBConnection.connect();
            String sql = "DELETE FROM members WHERE member_id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Deleted!");
            loadData();

        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    // UPDATE
    void updateMember() {
        try {
            int row = table.getSelectedRow();
            int id = (int) model.getValueAt(row, 0);

            Connection conn = DBConnection.connect();

            String sql = "UPDATE members SET name=?, gender=?, age=?, contact=?, emergency_contact=?, address=?, join_date=?, plan=?, status=? WHERE member_id=?";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtName.getText());
            pst.setString(2, cmbGender.getSelectedItem().toString());
            pst.setInt(3, Integer.parseInt(txtAge.getText()));
            pst.setString(4, txtContact.getText());
            pst.setString(5, txtEmergency.getText());
            pst.setString(6, txtAddress.getText());
            pst.setDate(7, java.sql.Date.valueOf(txtDate.getText()));
            pst.setString(8, cmbPlan.getSelectedItem().toString());
            pst.setString(9, cmbStatus.getSelectedItem().toString());
            pst.setInt(10, id);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Updated!");
            loadData();

        } catch (Exception ex) {
            System.out.println(ex);
        }
    }

    // TABLE CLICK
    void tableClick() {
        int row = table.getSelectedRow();

        txtName.setText(model.getValueAt(row, 1).toString());
        cmbGender.setSelectedItem(model.getValueAt(row, 2).toString());
        txtAge.setText(model.getValueAt(row, 3).toString());
        txtContact.setText(model.getValueAt(row, 4).toString());
        txtEmergency.setText(model.getValueAt(row, 5).toString());
        txtAddress.setText(model.getValueAt(row, 6).toString());
        txtDate.setText(model.getValueAt(row, 7).toString());
        cmbPlan.setSelectedItem(model.getValueAt(row, 8).toString());
        cmbStatus.setSelectedItem(model.getValueAt(row, 9).toString());
    }

    // CLEAR
    void clearFields() {
        txtName.setText("");
        txtAge.setText("");
        txtContact.setText("");
        txtEmergency.setText("");
        txtAddress.setText("");
        txtDate.setText("");
        cmbGender.setSelectedIndex(0);
        cmbPlan.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }
        void searchMember(String keyword) {
    try {
        model.setRowCount(0);

        Connection conn = DBConnection.connect();
        String sql = "SELECT * FROM members WHERE name LIKE ?";

        PreparedStatement pst = conn.prepareStatement(sql);
        pst.setString(1, "%" + keyword + "%");

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("member_id"),
                rs.getString("name"),
                rs.getString("gender"),
                rs.getInt("age"),
                rs.getString("contact"),
                rs.getString("emergency_contact"),
                rs.getString("address"),
                rs.getDate("join_date"),
                rs.getString("plan"),
                rs.getString("status")
            });
        }

    } catch (Exception ex) {
        ex.printStackTrace();
    }
    
    }
}