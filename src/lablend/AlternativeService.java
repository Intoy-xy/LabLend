package lablend;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AlternativeService {
    private final InventoryService inventory;

    public AlternativeService(InventoryService inventory) {
        this.inventory = inventory;
    }

    // Finds other available assets in the same category as the selected item
    public ArrayList<Asset> findAlternatives(Asset selectedAsset) {
        ArrayList<Asset> suggestions = new ArrayList<Asset>();

        if (selectedAsset == null || inventory == null) {
            return suggestions;
        }

        List<Asset> allAssets = inventory.listAssets();

        for (int i = 0; i < allAssets.size(); i++) {
            Asset current = allAssets.get(i);

            // Check 1: Same category (e.g., both are "Projectors")
            boolean sameCategory = current.getCategory().equalsIgnoreCase(selectedAsset.getCategory());

            // Check 2: Currently available
            boolean isAvailable = (current.getStatus() == AssetStatus.AVAILABLE);

            // Check 3: Not the exact same item
            boolean isDifferentItem = !current.getCode().equalsIgnoreCase(selectedAsset.getCode());

            if (sameCategory && isAvailable && isDifferentItem) {
                suggestions.add(current);
            }
        }

        suggestions.sort(Comparator.comparing(Asset::getCode, String.CASE_INSENSITIVE_ORDER));
        return suggestions;
    }
}
