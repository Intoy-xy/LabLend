package lablend;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

public class AssetReportPanel extends JPanel {

    private final AssetReportService reportService;
    private final JComboBox<String> categoryBox;
    private final JLabel availableLabel;
    private final JLabel checkedOutLabel;
    private final JLabel maintenanceLabel;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private boolean isRefreshing = false;

    public AssetReportPanel(InventoryService inventory) {
        this.reportService = new AssetReportService(inventory);

        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Top section: Heading + Filter bar + Summary totals
        JPanel topPanel = new JPanel(new BorderLayout(0, 10));

        JLabel heading = new JLabel("Asset status report");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        topPanel.add(heading, BorderLayout.NORTH);

        // Filter bar (Category dropdown + Refresh button)
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterPanel.add(new JLabel("Category:"));

        categoryBox = new JComboBox<String>();
        categoryBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!isRefreshing) {
                    updateReportView();
                }
            }
        });
        filterPanel.add(categoryBox);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshReport();
            }
        });
        filterPanel.add(refreshButton);

        topPanel.add(filterPanel, BorderLayout.CENTER);

        // Summary totals row (3 boxes side by side)
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        availableLabel = createSummaryLabel("Available: 0");
        checkedOutLabel = createSummaryLabel("Checked Out: 0");
        maintenanceLabel = createSummaryLabel("Under Maintenance: 0");

        summaryPanel.add(availableLabel);
        summaryPanel.add(checkedOutLabel);
        summaryPanel.add(maintenanceLabel);

        topPanel.add(summaryPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // Center section: Table of matching assets
        String[] columns = {"Asset Code", "Name", "Category", "Status", "Location"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load initial data
        refreshReport();
    }

    // Helper to style the 3 total boxes consistently
    private JLabel createSummaryLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        return label;
    }

    // Reloads categories and refreshes counts + table rows
    public void refreshReport() {
        isRefreshing = true;

        String previouslySelected = (String) categoryBox.getSelectedItem();
        categoryBox.removeAllItems();

        ArrayList<String> categories = reportService.getCategories();
        for (int i = 0; i < categories.size(); i++) {
            categoryBox.addItem(categories.get(i));
        }

        // Keep the user's previous filter if it still exists
        if (previouslySelected != null && categories.contains(previouslySelected)) {
            categoryBox.setSelectedItem(previouslySelected);
        } else {
            categoryBox.setSelectedIndex(0);
        }

        isRefreshing = false;
        updateReportView();
    }

    // Updates the 3 summary counts and the table rows for the selected category
    private void updateReportView() {
        String selectedCategory = (String) categoryBox.getSelectedItem();
        if (selectedCategory == null) {
            selectedCategory = AssetReportService.ALL_CATEGORIES;
        }

        // Update the 3 totals
        int available = reportService.countAvailable(selectedCategory);
        int checkedOut = reportService.countCheckedOut(selectedCategory);
        int maintenance = reportService.countUnderMaintenance(selectedCategory);

        availableLabel.setText("Available: " + available);
        checkedOutLabel.setText("Checked Out: " + checkedOut);
        maintenanceLabel.setText("Under Maintenance: " + maintenance);

        // Clear old rows and add matching assets
        tableModel.setRowCount(0);
        ArrayList<Asset> filteredAssets = reportService.filterByCategory(selectedCategory);

        for (int i = 0; i < filteredAssets.size(); i++) {
            Asset item = filteredAssets.get(i);
            Object[] row = {
                item.getCode(),
                item.getName(),
                item.getCategory(),
                item.getStatus().getLabel(),
                item.getLocation()
            };
            tableModel.addRow(row);
        }
    }
}