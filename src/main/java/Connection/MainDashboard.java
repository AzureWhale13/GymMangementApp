/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Connection;

/**
 *
 * @author jerik
 */
import javax.swing.*;

import javax.swing.*;
import java.awt.*;

public class MainDashboard extends JFrame {

    public MainDashboard() {

        setTitle("Gym Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.add("Members", new MembersPanel());
        tabbedPane.add("Trainers", new TrainersPanel());
        tabbedPane.add("Plans", new PlansPanel());
        tabbedPane.add("Payments", new PaymentsPanel());
        tabbedPane.add("Attendance", new AttendancePanel());
        
        
        
        add(tabbedPane);

        setVisible(true);
    }

    public static void main(String[] args) {
        new MainDashboard();
    
        
    }
}
