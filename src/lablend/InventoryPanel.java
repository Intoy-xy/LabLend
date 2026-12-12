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
        clearForm();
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
        for (String action : List.of("Edit", "Delete")) {
            JButton button = new JButton(action);
            button.setEnabled(false);
            actions.add(button);
        }
        JButton add = new JButton("Add");
        add.addActionListener(event -> addAsset());
        actions.add(add);

        JButton clear = new JButton("Clear");
        clear.setName("clearAssetForm");
        clear.addActionListener(event -> clearForm());
        actions.add(clear);

        JPanel form = new JPanel(new BorderLayout(0, 6));
        form.setBorder(BorderFactory.createTitledBorder("Asset details"));
        form.add(fields, BorderLayout.CENTER);
        form.add(actions, BorderLayout.SOUTH);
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
        inventory.addAsset(code.getText(), serialNumber.getText(),
                name.getText(), (String) category.getSelectedItem(),
                (String) condition.getSelectedItem(), location.getText());

        refreshTable();
        clearForm();
    } catch (IllegalArgumentException error) {
        JOptionPane.showMessageDialog(this, error.getMessage());
    }
}

private void refreshTable() {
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
        code.setText("");
        serialNumber.setText("");
        name.setText("");
        category.setSelectedIndex(-1);
        condition.setSelectedIndex(-1);
        location.setText("");
        table.clearSelection();
    }

    private static JLabel labelFor(String text, java.awt.Component field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        return label;
    }
}
