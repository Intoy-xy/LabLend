package lablend;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.JTabbedPane;

public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    MainFrame() {
        super("LabLend");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        InventoryService inventory = new InventoryService();
        LendingService lending = new LendingService();
        loadSampleAssets(inventory, lending);

        InventoryPanel inventoryPanel = new InventoryPanel(inventory);
        TransactionsPanel transactionsPanel = new TransactionsPanel(inventory, lending,
                new AlternativeService(inventory));
        AssetReportPanel reportPanel = new AssetReportPanel(inventory);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", inventoryPanel);
        tabs.addTab("Checkout & Maintenance", transactionsPanel);
        tabs.addTab("Report", reportPanel);
        // Reload each view from the shared inventory when the user opens it.
        tabs.addChangeListener(event -> {
            if (tabs.getSelectedComponent() == inventoryPanel) {
                inventoryPanel.refreshTable();
            } else if (tabs.getSelectedComponent() == transactionsPanel) {
                transactionsPanel.refreshTable();
            } else if (tabs.getSelectedComponent() == reportPanel) {
                reportPanel.refreshReport();
            }
        });
        setContentPane(tabs);
        setSize(960, 540);
        setLocationRelativeTo(null);
    }

    private static void loadSampleAssets(InventoryService inventory, LendingService lending) {
        Asset loanedProjector = inventory.addAsset("PROJ-01", "SN-101", "Epson Projector A",
                "Projectors", "Good", "Lab 2, Cabinet B, Shelf 1");
        inventory.addAsset("PROJ-02", "SN-102", "Epson Projector B",
                "Projectors", "Good", "Lab 2, Cabinet B, Shelf 3");
        Asset maintenanceProjector = inventory.addAsset("PROJ-03", "SN-103", "Epson Projector C",
                "Projectors", "Fair", "Lab 2, Cabinet B, Shelf 2");
        inventory.addAsset("LAP-01", "SN-201", "Dell Latitude",
                "Laptops", "Good", "Lab 1, Cabinet A, Shelf 1");

        try {
            lending.checkout(loanedProjector, "IT Lab Unit");
            lending.startMaintenance(maintenanceProjector, "Check the projector lamp");
        } catch (LendingException error) {
            throw new IllegalStateException("Could not load sample lending records.", error);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
