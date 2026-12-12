package lablend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionsPanel extends JPanel {
   private final InventoryService inventory;
   private final LendingService lending;
   //private final AlternativeService alternatives;
  
   private final DefaultTableModel tableModel;
   private final JTable table;
   
   private final JTextField assigneeField = new JTextField(15);
   private final JComboBox<String> conditionBox = new JComboBox<>(new String[] {"Excellent", "Good", "Fair", "Needs repair"});
   private final JTextField noteField = new JTextField(15);
   
   public TransactionsPanel(InventoryService inventory, LendingService lending) {
      this.inventory = inventory;
      this.lending = lending;
      //this.alternatives = alternatives;
      setLayout(new BorderLayout(10, 10));
      tableModel = new DefaultTableModel(new String[] {
         "Code", "Name", "Status", "Assignee", "Condition"
      }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
               return false;
            }
      };
      table = new JTable(tableModel);
      table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      add(new JScrollPane(table), BorderLayout.CENTER);
      add(buildFormPanel(), BorderLayout.SOUTH);
      refreshTable();
   }
   
   private void refreshTable() {
      tableModel.setRowCount(0);
      
      for(Asset asset: inventory.listAssets()) {
         tableModel.addRow(new Object[] {
            asset.getCode(), asset.getName(), asset.getStatus().getLabel(), asset.getAssignee() == null ? "-" : asset.getAssignee(), asset.getCondition()
         });
      }
   }
   
   private Asset getSelectedAsset() {
      int row = table.getSelectedRow();
      
      if(row == -1)
         return null;
      
      String code = (String) tableModel.getValueAt(row, 0);
      
      return inventory.findByCode(code);
   }
   
   private JPanel buildFormPanel() {
      JPanel components = new JPanel(new FlowLayout(FlowLayout.TRAILING));
      components.add(new JLabel("Borrower: "));
      components.add(assigneeField);
      
      JButton checkout = new JButton("Check Out");
      checkout.addActionListener(e -> handleCheckout());
      components.add(checkout);
      components.add(new JLabel("Condition: "));
      components.add(conditionBox);
      JButton returnButton = new JButton("Return");
      returnButton.addActionListener(e -> handleReturn());
      components.add(returnButton);
      return components;
   }
   
   private void handleCheckout() {
      try {
         String assignee = assigneeField.getText().trim();
         Asset asset = getSelectedAsset();
         lending.checkout(asset, assignee);
         refreshTable();
         assigneeField.setText("");
         JOptionPane.showMessageDialog(this, asset.getName() + " checked out.", "Checking out", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Checking out", JOptionPane.WARNING_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Checking out", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   private void handleReturn() {
      try {
         String condition = (String) conditionBox.getSelectedItem();
         Asset asset = getSelectedAsset();
         lending.returnAsset(asset, condition);
         refreshTable();
         JOptionPane.showMessageDialog(this, asset.getName() + " returned.", "Returning", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Returning", JOptionPane.WARNING_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Returning", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   
}