package lablend;

import java.util.*;

public final class InventoryService{
 private final ArrayList<Asset> assets = new ArrayList<>();

    public Asset addAsset(String code, String serialNumber, String name,
            String category, String condition, String location) {
        String assetCode = requiredText(code, "Asset code");
        String serial = requiredText(serialNumber, "Serial number");

        for (Asset asset : assets) {
            if (asset.getCode().equalsIgnoreCase(assetCode)) {
                throw new IllegalArgumentException(
                        "An asset with code " + assetCode + " already exists.");
            }
        }
        checkUniqueSerial(serial, null);

        Asset asset = new Asset(assetCode, serial, requiredText(name, "Name"),
                requiredText(category, "Category"), requiredText(condition, "Condition"),
                requiredText(location, "Location"));
        assets.add(asset);
        return asset;
    }

    public Asset findByCode(String code) {
        String assetCode = requiredText(code, "Asset code");

        for (Asset asset : assets) {
            if (asset.getCode().equalsIgnoreCase(assetCode)) {
                return asset;
            }
        }

        throw new IllegalArgumentException(
                "No asset was found with code " + assetCode + ".");
    }

    public List<Asset> listAssets() {
        return List.copyOf(assets);
    }

    public void updateAsset(String code, String serialNumber, String name,
            String category, String condition, String location) {
        Asset asset = findByCode(code);
        String serial = requiredText(serialNumber, "Serial number");
        checkUniqueSerial(serial, asset);

        asset.updateDetails(serial, requiredText(name, "Name"),
                requiredText(category, "Category"), requiredText(condition, "Condition"),
                requiredText(location, "Location"));
    }

    public void deleteAsset(String code) {
        Asset asset = findByCode(code);

        if (asset.getStatus() != AssetStatus.AVAILABLE || !asset.getHistory().isEmpty()) {
            throw new IllegalStateException(
                    "Only available assets with no lending or maintenance history can be deleted.");
        }

        assets.remove(asset);
    }

    private void checkUniqueSerial(String serialNumber, Asset currentAsset) {
        for (Asset asset : assets) {
            if (asset != currentAsset && asset.getSerialNumber().equalsIgnoreCase(serialNumber)) {
                throw new IllegalArgumentException(
                        "An asset with serial number " + serialNumber + " already exists.");
            }
        }
    }

    static String requiredText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }

        return value.strip();
    }

}