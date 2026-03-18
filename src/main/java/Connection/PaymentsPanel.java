/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class PaymentsPanel extends JPanel {

    JComboBox<String> cmbMember;
    JTextField txtAmount, txtDate;
    JComboBox<String> cmbMethod;
    JTable table;
    DefaultTableModel model;

    public PaymentsPanel() {

        setLayout(null);

        // LABELS
        addLabel("Member:", 20, 20);
        addLabel("Amount:", 20, 60);
        addLabel("Date:", 20, 100);
        addLabel("Method:", 20, 140);

        // INPUTS
        cmbMember = new JComboBox<>();
        cmbMember.setBounds(120, 20, 150, 25);
        add(cmbMember);

        txtAmount = addTextField(120, 60);
        txtDate = addTextField(120, 100);

        cmbMethod = new JComboBox<>(new String[]{"Cash", "GCash", "Card"});
        cmbMethod.setBounds(120, 140, 150, 25);
        add(cmbMethod);

        JButton btnPay = addButton("Pay", 300, 20);

        // TABLE
        model = new DefaultTableModel(new String[]{
                "ID", "Member", "Amount", "Date", "Method"
        }, 0);

        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBounds(20, 200, 650, 250);
        add(sp);

        // EVENTS
        btnPay.addActionListener(e -> addPayment());

        loadMembers();
        loadPayments();
    }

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

    // ADD PAYMENT
    void addPayment() {
        try {
            String selected = cmbMember.getSelectedItem().toString();
            int memberId = Integer.parseInt(selected.split(" - ")[0]);

            double amount = Double.parseDouble(txtAmount.getText());
            java.sql.Date date = java.sql.Date.valueOf(txtDate.getText());
            String method = cmbMethod.getSelectedItem().toString();

            Connection conn = DBConnection.connect();

            String sql = "INSERT INTO payments(member_id, amount, payment_date, method) VALUES (?,?,?,?)";

            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, memberId);
            pst.setDouble(2, amount);
            pst.setDate(3, date);
            pst.setString(4, method);

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Payment Added!");
            loadPayments();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.toString());
        }
    }

    // LOAD PAYMENTS
    void loadPayments() {
        try {
            model.setRowCount(0);

            Connection conn = DBConnection.connect();
            String sql = "SELECT p.payment_id, m.name, p.amount, p.payment_date, p.method " +
                         "FROM payments p JOIN members m ON p.member_id = m.member_id";

            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("payment_id"),
                        rs.getString("name"),
                        rs.getDouble("amount"),
                        rs.getDate("payment_date"),
                        rs.getString("method")
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}