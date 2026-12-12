package lablend.tests;

import java.util.ArrayList;
import lablend.AlternativeService;
import lablend.Asset;
import lablend.InventoryService;
import lablend.LendingException;
import lablend.LendingService;

public class AlternativeServiceTest {

    private static int passed = 0;
    private static int failed = 0;

    // Simple helper to print PASS or FAIL for each check
    private static void check(String testName, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + testName);
            passed++;
        } else {
            System.out.println("[FAIL] " + testName);
            failed++;
        }
    }

    public static void main(String[] args) {
        InventoryService inventory = new InventoryService();
        LendingService lending = new LendingService();
        AlternativeService altService = new AlternativeService(inventory);

        // Add sample equipment (3 projectors + 1 laptop in another category)
        Asset p1 = inventory.addAsset("PRJ-01", "SN-101", "Epson X1", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 1");
        Asset p2 = inventory.addAsset("PRJ-02", "SN-102", "Epson X2", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 2");
        Asset p3 = inventory.addAsset("PRJ-03", "SN-103", "Epson X3", "Projectors", "Good", "Lab 2, Cabinet B, Shelf 3");
        inventory.addAsset("LAP-01", "SN-201", "Dell Latitude", "Laptops", "Good", "Lab 1, Cabinet A, Shelf 1");

        try {
            // Make p1 Checked Out and p2 Under Maintenance
            lending.checkout(p1, "Maria - IT Dept");
            lending.startMaintenance(p2, "Replacing lamp");

            // Test 1: Checked-out projector suggests only the available projector (PRJ-03)
            ArrayList<Asset> forCheckedOut = altService.findAlternatives(p1);
            check("Checked-out projector returns 1 alternative", forCheckedOut.size() == 1);
            check("Suggested replacement is PRJ-03",
                    !forCheckedOut.isEmpty() && forCheckedOut.get(0).getCode().equals("PRJ-03"));
            check("Suggested replacement has correct shelf location",
                    !forCheckedOut.isEmpty() && forCheckedOut.get(0).getLocation().equals("Lab 2, Cabinet B, Shelf 3"));

            // Test 2: Under-maintenance projector also suggests PRJ-03
            ArrayList<Asset> forMaintenance = altService.findAlternatives(p2);
            check("Under-maintenance projector returns 1 alternative", forMaintenance.size() == 1);
            check("Under-maintenance suggestion is PRJ-03",
                    !forMaintenance.isEmpty() && forMaintenance.get(0).getCode().equals("PRJ-03"));

            // Test 3: Borrow PRJ-03, then verify no projector alternatives remain
            lending.checkout(p3, "Sven - CS Dept");
            ArrayList<Asset> afterBorrow = altService.findAlternatives(p1);
            check("After borrowing PRJ-03, suggestion list is empty", afterBorrow.isEmpty());

            // Test 4: Passing null does not crash and returns an empty list
            ArrayList<Asset> nullResult = altService.findAlternatives(null);
            check("Null asset safely returns empty list", nullResult.isEmpty());

        } catch (LendingException e) {
            System.out.println("[FAIL] Unexpected LendingException: " + e.getMessage());
            failed++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Passed: " + passed + " | Failed: " + failed);
    }
}