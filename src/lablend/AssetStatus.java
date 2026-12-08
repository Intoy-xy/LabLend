package lablend;

public enum AssetStatus {
    AVAILABLE("Available"),
    CHECKED_OUT("Checked Out"),
    UNDER_MAINTENANCE("Under Maintenance");

    private final String label;

    AssetStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
