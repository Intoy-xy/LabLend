package lablend.tests;

import java.util.*;
import lablend.*;

public class AlternativeDialogTest {

    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        LendingService lending = new LendingService();
        AlternativeService altService = new AlternativeService(inventory);

        // Add sample projectors and 1 laptop
        Asset p1 = inventory.addAsset("PRJ-01", "SN-101", "Epson X1", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 1");
        Asset p2 = inventory.addAsset("PRJ-02", "SN-102", "Epson X2", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 2");
        inventory.addAsset("PRJ-03", "SN-103", "Epson X3", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 3");
        inventory.addAsset("LAP-01", "SN-201", "Dell Latitude", "Laptops", "Good", "Lab 1, Cabinet A, Shelf 1");

        try {
            // Make PRJ-01 Checked Out and PRJ-02 Under Maintenance
            lending.checkout(p1, "Maria - IT Dept");
            lending.startMaintenance(p2, "Replacing lamp");

            // Pop-up 1: Should show PRJ-03 (Lab 2, Cabinet B, Shelf 3)
            System.out.println("Opening Dialog 1 (checked-out PRJ-01)...");
            ArrayList<Asset> firstList = altService.findAlternatives(p1);
            AlternativeDialog dialog1 = new AlternativeDialog(null, p1, firstList);
            dialog1.setVisible(true);

            // Check if user selected PRJ-03 and clicked "Borrow Selected"
            Asset chosen = dialog1.getSelectedReplacement();
            if (chosen != null) {
                lending.checkout(chosen, "Sven - CS Dept");
                System.out.println("[PASS] Checked out replacement: " + chosen.getCode() + " (" + chosen.getLocation() + ")");
            } else {
                System.out.println("No replacement was selected in Dialog 1.");
            }

            // Pop-up 2: Now PRJ-03 is checked out, so this should show "No available equipment in this category."
            System.out.println("Opening Dialog 2 (under-maintenance PRJ-02)...");
            ArrayList<Asset> secondList = altService.findAlternatives(p2);
            AlternativeDialog dialog2 = new AlternativeDialog(null, p2, secondList);
            dialog2.setVisible(true);

            System.out.println("[PASS] Dialog 2 closed cleanly.");

        } catch (LendingException e) {
            System.out.println("[FAIL] Error: " + e.getMessage());
        }
    }
}