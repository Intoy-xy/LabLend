package lablend;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

final class InventoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String ALL_CATEGORIES = "All categories";
    private static final String[] CATEGORIES = {
        "Audio", "Cables & Accessories", "Cameras", "Laptops", "Networking",
        "Projectors", "Test Equipment", "Other"
    };
    private static final String[] CONDITIONS = {"Excellent", "Good", "Fair", "Needs repair"};

    private final JTextField search = new JTextField(19);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JTextField code = new JTextField();
    private final JTextField serialNumber = new JTextField();
    private final JTextField name = new JTextField();
    private final JComboBox<String> category = new JComboBox<>(CATEGORIES);
    private final JComboBox<String> condition = new JComboBox<>(CONDITIONS);
    private final JTextField location = new JTextField();
    private final JButton add = new JButton("Add");
    private final JButton edit = new JButton("Edit");
    private final JButton delete = new JButton("Delete");
    private final JLabel feedback = new JLabel(" ");

    private final InventoryService inventory;

    private final DefaultTableModel model = new DefaultTableModel(new String[] {
        "Code", "Serial Number", "Name", "Category", "Condition", "Location", "Status"
    }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    InventoryPanel(InventoryService inventory) {
        super(new BorderLayout(0, 12));
        this.inventory = inventory;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        search.setName("inventorySearch");
        categoryFilter.setName("inventoryCategory");
        code.setName("assetCode");
        table.setName("inventoryTable");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(5).setPreferredWidth(170);

        categoryFilter.addItem(ALL_CATEGORIES);
        for (String itemCategory : CATEGORIES) {
            categoryFilter.addItem(itemCategory);
        }
        categoryFilter.addActionListener(event -> applyFilters(sorter));
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { applyFilters(sorter); }
            @Override public void removeUpdate(DocumentEvent event) { applyFilters(sorter); }
            @Override public void changedUpdate(DocumentEvent event) { applyFilters(sorter); }
        });

        JLabel heading = new JLabel("Equipment inventory");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 23f));
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        toolbar.add(labelFor("Search", search));
        toolbar.add(search);
        toolbar.add(labelFor("Category", categoryFilter));
        toolbar.add(categoryFilter);
        JPanel header = new JPanel(new BorderLayout(0, 8));
        header.add(heading, BorderLayout.NORTH);
        header.add(toolbar, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createForm(), BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                updateSelection();
            }
        });
        refreshTable();
        clearForm();
        updateSelection();
    }

    private JPanel createForm() {
        JPanel fields = new JPanel(new GridLayout(3, 4, 10, 6));
        fields.add(labelFor("Asset code", code));
        fields.add(code);
        fields.add(labelFor("Serial number", serialNumber));
        fields.add(serialNumber);
        fields.add(labelFor("Name", name));
        fields.add(name);
        fields.add(labelFor("Category", category));
        fields.add(category);
        fields.add(labelFor("Condition", condition));
        fields.add(condition);
        fields.add(labelFor("Location", location));
        fields.add(location);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        add.addActionListener(event -> addAsset());
        edit.addActionListener(event -> editAsset());
        delete.addActionListener(event -> deleteAsset());
        actions.add(add);
        actions.add(edit);
        actions.add(delete);

        JButton clear = new JButton("Clear");
        clear.setName("clearAssetForm");
        clear.addActionListener(event -> {
            clearForm();
            feedback.setText(" ");
        });
        actions.add(clear);

        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.setBorder(BorderFactory.createTitledBorder("Asset details"));
        form.add(fields, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.add(feedback, BorderLayout.CENTER);
        footer.add(actions, BorderLayout.EAST);
        form.add(footer, BorderLayout.SOUTH);
        return form;
    }

    private void applyFilters(TableRowSorter<DefaultTableModel> sorter) {
        String searchPattern = "(?i)" + Pattern.quote(search.getText().strip());
        RowFilter<DefaultTableModel, Integer> searchFilter = RowFilter.regexFilter(searchPattern, 0, 1, 2);
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        if (ALL_CATEGORIES.equals(selectedCategory)) {
            sorter.setRowFilter(searchFilter);
        } else {
            RowFilter<DefaultTableModel, Integer> categoryMatch =
                RowFilter.regexFilter("^" + Pattern.quote(selectedCategory) + "$", 3);
            sorter.setRowFilter(RowFilter.andFilter(List.of(searchFilter, categoryMatch)));
        }
    }

    private void addAsset() {
        try {
            Asset added = inventory.addAsset(code.getText(), serialNumber.getText(),
                    name.getText(), (String) category.getSelectedItem(),
                    (String) condition.getSelectedItem(), location.getText());

            refreshTable();
            clearForm();
            feedback.setText("Added " + added.getCode() + ".");
        } catch (IllegalArgumentException error) {
            showError(error);
        }
    }

    private void editAsset() {
        String assetCode = selectedAssetCode();
        if (assetCode == null) {
            return;
        }

        try {
            inventory.updateAsset(assetCode, serialNumber.getText(), name.getText(),
                    (String) category.getSelectedItem(), (String) condition.getSelectedItem(),
                    location.getText());
            refreshTable();
            clearForm();
            feedback.setText("Updated " + assetCode + ".");
        } catch (IllegalArgumentException error) {
            showError(error);
        }
    }

    private void deleteAsset() {
        String assetCode = selectedAssetCode();
        if (assetCode == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Delete asset " + assetCode + "?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            inventory.deleteAsset(assetCode);
            refreshTable();
            clearForm();
            feedback.setText("Deleted " + assetCode + ".");
        } catch (IllegalArgumentException | IllegalStateException error) {
            showError(error);
        }
    }

    private void showError(RuntimeException error) {
        feedback.setText(" ");
        JOptionPane.showMessageDialog(this, error.getMessage(), "Inventory", JOptionPane.ERROR_MESSAGE);
    }

    private String selectedAssetCode() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(selectedRow);
        return (String) model.getValueAt(modelRow, 0);
    }

    private void updateSelection() {
        String assetCode = selectedAssetCode();
        boolean hasSelection = assetCode != null;
        boolean wasEditing = !code.isEditable();
        add.setEnabled(!hasSelection);
        edit.setEnabled(hasSelection);
        delete.setEnabled(hasSelection);
        code.setEditable(!hasSelection);

        if (!hasSelection) {
            if (wasEditing) {
                resetFields();
            }
            return;
        }

        Asset asset = inventory.findByCode(assetCode);
        code.setText(asset.getCode());
        serialNumber.setText(asset.getSerialNumber());
        name.setText(asset.getName());
        selectExistingValue(category, asset.getCategory());
        selectExistingValue(condition, asset.getCondition());
        location.setText(asset.getLocation());
    }

    private static void selectExistingValue(JComboBox<String> choices, String value) {
        for (int index = 0; index < choices.getItemCount(); index++) {
            if (value.equals(choices.getItemAt(index))) {
                choices.setSelectedIndex(index);
                return;
            }
        }
        choices.addItem(value);
        choices.setSelectedItem(value);
    }

    void refreshTable() {
        model.setRowCount(0);

        for (Asset asset : inventory.listAssets()) {
            model.addRow(new Object[] {
                asset.getCode(),
                asset.getSerialNumber(),
                asset.getName(),
                asset.getCategory(),
                asset.getCondition(),
                asset.getLocation(),
                asset.getStatus().getLabel()
            });
        }
    }

    private void clearForm() {
        table.clearSelection();
        resetFields();
    }

    private void resetFields() {
        code.setText("");
        serialNumber.setText("");
        name.setText("");
        category.setSelectedIndex(-1);
        condition.setSelectedIndex(-1);
        location.setText("");
    }

    private static JLabel labelFor(String text, java.awt.Component field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        return label;
    }
}
