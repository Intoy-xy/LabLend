package lablend;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.*;

public class AlternativeDialog extends JDialog {

    private JTable table;
    private DefaultTableModel tableModel;
    private ArrayList<Asset> alternatives;
    private Asset selectedReplacement = null;

    public AlternativeDialog(Frame parent, Asset unavailableAsset, ArrayList<Asset> alternatives) {
        // true makes this a modal dialog (pauses the main window until closed)
        super(parent, "Suggested Replacements", true);
        this.alternatives = alternatives;

        setSize(580, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        // Top message showing which item is unavailable
        String itemInfo = unavailableAsset.getName() + " (" + unavailableAsset.getCode()
                + ") is currently " + unavailableAsset.getStatus().getLabel() + ".";
        JLabel headerLabel = new JLabel(itemInfo);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        add(headerLabel, BorderLayout.NORTH);

        // Center area: show message if empty, or table if replacements exist
        boolean hasAlternatives = (alternatives != null && !alternatives.isEmpty());

        if (!hasAlternatives) {
            JLabel emptyLabel = new JLabel("No available equipment in this category.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
            add(emptyLabel, BorderLayout.CENTER);
        } else {
            String[] columns = {"Asset Code", "Name", "Physical Location"};

            // Make table cells read-only so users cannot type inside the table
            tableModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            // Add each suggested asset as a row
            for (int i = 0; i < alternatives.size(); i++) {
                Asset item = alternatives.get(i);
                Object[] row = {
                    item.getCode(),
                    item.getName(),
                    item.getLocation()
                };
                tableModel.addRow(row);
            }

            table = new JTable(tableModel);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setRowHeight(24);
            add(new JScrollPane(table), BorderLayout.CENTER);
        }

        // Bottom buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton borrowButton = new JButton("Borrow Selected");
        JButton closeButton = new JButton("Close");

        // Disable Borrow button if there are no replacements
        borrowButton.setEnabled(hasAlternatives);

        borrowButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleBorrow();
            }
        });

        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        buttonPanel.add(borrowButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    // Runs when the user clicks "Borrow Selected"
    private void handleBorrow() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a replacement item first.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Save the chosen asset and close the dialog
        selectedReplacement = alternatives.get(selectedRow);
        dispose();
    }

    // Ivan's checkout flow calls this after the dialog closes
    public Asset getSelectedReplacement() {
        return selectedReplacement;
    }
}