package lablend;

import java.util.*;

public class AssetReportService {
    public static final String ALL_CATEGORIES = "All categories";
    private final InventoryService inventory;

    public AssetReportService(InventoryService inventory) {
        this.inventory = inventory;
    }

    // Returns all assets matching the chosen category (or all assets if "All categories")
    public ArrayList<Asset> filterByCategory(String category) {
        ArrayList<Asset> result = new ArrayList<Asset>();

        if (inventory == null) {
            return result;
        }

        List<Asset> allAssets = inventory.listAssets();

        for (int i = 0; i < allAssets.size(); i++) {
            Asset current = allAssets.get(i);

            if (category == null || category.equalsIgnoreCase(ALL_CATEGORIES)
                    || category.equalsIgnoreCase("All")) {
                result.add(current);
            } else if (current.getCategory().equalsIgnoreCase(category)) {
                result.add(current);
            }
        }

        return result;
    }

    // Counts how many assets in the chosen category have a specific status
    private int countByStatus(String category, AssetStatus targetStatus) {
        ArrayList<Asset> filtered = filterByCategory(category);
        int count = 0;

        for (int i = 0; i < filtered.size(); i++) {
            Asset current = filtered.get(i);
            if (current.getStatus() == targetStatus) {
                count++;
            }
        }

        return count;
    }

    public int countAvailable(String category) {
        return countByStatus(category, AssetStatus.AVAILABLE);
    }

    public int countCheckedOut(String category) {
        return countByStatus(category, AssetStatus.CHECKED_OUT);
    }

    public int countUnderMaintenance(String category) {
        return countByStatus(category, AssetStatus.UNDER_MAINTENANCE);
    }

    // Gets a list of unique categories currently in the inventory for the dropdown
    public ArrayList<String> getCategories() {
        ArrayList<String> categories = new ArrayList<String>();
        categories.add(ALL_CATEGORIES);

        if (inventory == null) {
            return categories;
        }

        List<Asset> allAssets = inventory.listAssets();

        for (int i = 0; i < allAssets.size(); i++) {
            String cat = allAssets.get(i).getCategory();
            if (!categories.contains(cat)) {
                categories.add(cat);
            }
        }

        return categories;
    }
}