/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class AttendancePanel extends JPanel {

    JComboBox<String> cmbMember;
    JTable table;
    DefaultTableModel model;

    public AttendancePanel() {

        setLayout(null);

        // LABEL
        JLabel lblMember = new JLabel("Member:");
        lblMember.setBounds(20, 20, 100, 25);
        add(lblMember);

        // DROPDOWN
        cmbMember = new JComboBox<>();
        cmbMember.setBounds(120, 20, 200, 25);
        add(cmbMember);

        // BUTTON
        JButton btnTimeIn = new JButton("Time In");
        btnTimeIn.setBounds(350, 20, 120, 25);
        add(btnTimeIn);

        // TABLE
        model = new DefaultTableModel(new String[]{
                "ID", "Member", "Date", "Time In"
        }, 0);

        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 80, 650, 300);
        add(sp);

        // EVENTS
        btnTimeIn.addActionListener(e -> timeIn());

        // LOAD DATA
        loadMembers();
        loadAttendance();
    }

    // LOAD MEMBERS INTO DROPDOWN
    void loadMembers() {
        try {
            Connection conn = DBConnection.connect();
            String sql = "SELECT member_id, name FROM members";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            cmbMember.removeAllItems();

            while (rs.next()) {
                cmbMember.addItem(rs.getInt("member_id") + " - " + rs.getString("name"));
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // TIME IN FUNCTION
    void timeIn() {
        try {
            String selected = cmbMember.getSelectedItem().toString();
            int memberId = Integer.parseInt(selected.split(" - ")[0]);

            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();

            Connection conn = DBConnection.connect();

            String sql = "INSERT INTO attendance(member_id, date, time_in) VALUES (?,?,?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, memberId);
            pst.setDate(2, java.sql.Date.valueOf(today));
            pst.setTime(3, java.sql.Time.valueOf(now));

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Time In Recorded!");
            loadAttendance();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.toString());
        }
    }

    // LOAD ATTENDANCE TABLE
    void loadAttendance() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();

            String sql = "SELECT a.attendance_id, m.name, a.date, a.time_in " +
                         "FROM attendance a JOIN members m ON a.member_id = m.member_id";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("attendance_id"),
                        rs.getString("name"),
                        rs.getDate("date"),
                        rs.getTime("time_in")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}