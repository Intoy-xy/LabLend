package lablend.tests;

import java.util.*;
import lablend.*;

public class AssetReportServiceTest {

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
        AssetReportService reportService = new AssetReportService(inventory);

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

            // Test 1: Totals across ALL categories (3 available, 1 checked out, 1 maintenance)
            String all = AssetReportService.ALL_CATEGORIES;
            check("All categories - Available count is 3", reportService.countAvailable(all) == 3);
            check("All categories - Checked Out count is 1", reportService.countCheckedOut(all) == 1);
            check("All categories - Under Maintenance count is 1", reportService.countUnderMaintenance(all) == 1);

            // Test 2: Totals filtered by "Projectors" (1 available, 1 checked out, 1 maintenance)
            check("Projectors - Available count is 1", reportService.countAvailable("Projectors") == 1);
            check("Projectors - Checked Out count is 1", reportService.countCheckedOut("Projectors") == 1);
            check("Projectors - Under Maintenance count is 1", reportService.countUnderMaintenance("Projectors") == 1);

            // Test 3: Totals filtered by "Laptops" (2 available)
            check("Laptops - Available count is 2", reportService.countAvailable("Laptops") == 2);

            // Test 4: Filtering list and unique categories
            ArrayList<Asset> projectorRows = reportService.filterByCategory("Projectors");
            check("Filter by Projectors returns 3 rows", projectorRows.size() == 3);

            ArrayList<String> categories = reportService.getCategories();
            check("Categories list has 3 options (All, Projectors, Laptops)", categories.size() == 3);

            // Test 5: Check out replacement PRJ-03 and verify report totals update
            lending.checkout(p3, "Sven - CS Dept");
            check("After checkout - Projectors Available drops to 0", reportService.countAvailable("Projectors") == 0);
            check("After checkout - Projectors Checked Out rises to 2", reportService.countCheckedOut("Projectors") == 2);

        } catch (LendingException e) {
            System.out.println("[FAIL] Unexpected LendingException: " + e.getMessage());
            failed++;
        }

        System.out.println("----------------------------------------");
        System.out.println("Passed: " + passed + " | Failed: " + failed);
    }
}