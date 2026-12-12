package lablend.tests;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import lablend.*;

public class AssetReportPanelTest {

    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        LendingService lending = new LendingService();

        // Add sample equipment: 3 projectors and 2 laptops
        Asset p1 = inventory.addAsset("PRJ-01", "SN-101", "Epson X1", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 1");
        Asset p2 = inventory.addAsset("PRJ-02", "SN-102", "Epson X2", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 2");
        Asset p3 = inventory.addAsset("PRJ-03", "SN-103", "Epson X3", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 3");
        inventory.addAsset("LAP-01", "SN-201", "Dell Latitude", "Laptops", "Good", "Lab 1, Cabinet A, Shelf 1");
        inventory.addAsset("LAP-02", "SN-202", "ThinkPad T14", "Laptops", "Good", "Lab 1, Cabinet A, Shelf 2");

        try {
            // Make PRJ-01 Checked Out and PRJ-02 Under Maintenance
            lending.checkout(p1, "Maria - IT Dept");
            lending.startMaintenance(p2, "Replacing lamp");
        } catch (LendingException e) {
            System.out.println("Setup error: " + e.getMessage());
        }

        // Put AssetReportPanel inside a test JFrame
        JFrame frame = new JFrame("Asset Report Panel Test");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(760, 480);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        AssetReportPanel reportPanel = new AssetReportPanel(inventory);
        frame.add(reportPanel, BorderLayout.CENTER);

        // Extra test button to simulate checking out PRJ-03 live
        JButton simulateCheckoutBtn = new JButton("Simulate Checkout PRJ-03 (Test Live Update)");
        simulateCheckoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    lending.checkout(p3, "Sven - CS Dept");
                    reportPanel.refreshReport();
                    simulateCheckoutBtn.setEnabled(false);
                    JOptionPane.showMessageDialog(frame, "PRJ-03 checked out! Check the updated totals.");
                } catch (LendingException ex) {
                    JOptionPane.showMessageDialog(frame, ex.getMessage());
                }
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(simulateCheckoutBtn);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        frame.setVisible(true);
    }
}