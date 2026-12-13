package lablend;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class TransactionsPanel extends JPanel {
   private final InventoryService inventory;
   private final LendingService lending;
   private final AlternativeService alternatives;
  
   private final DefaultTableModel tableModel;
   private final JTable table;
   
   private final JTextField assigneeField = new JTextField(15);
   private final JComboBox<String> conditionBox = new JComboBox<>(new String[] {"Excellent", "Good", "Fair", "Needs repair"});
   private final JTextField noteField = new JTextField(15);
   
   public TransactionsPanel(InventoryService inventory, LendingService lending, AlternativeService alternatives) {
      this.inventory = inventory;
      this.lending = lending;
      this.alternatives = alternatives;
      conditionBox.setSelectedIndex(-1);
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
   
   void refreshTable() {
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
      JPanel lendingRow = new JPanel(new FlowLayout(FlowLayout.LEADING));
      lendingRow.add(new JLabel("Borrower: "));
      lendingRow.add(assigneeField);
      
      JButton checkout = new JButton("Check Out");
      checkout.addActionListener(e -> handleCheckout());
      lendingRow.add(checkout);
      lendingRow.add(new JLabel("Return / finish condition: "));
      lendingRow.add(conditionBox);
      JButton returnButton = new JButton("Return");
      returnButton.addActionListener(e -> handleReturn());
      lendingRow.add(returnButton);
      
      JButton viewHistory = new JButton("View History");
      viewHistory.addActionListener(e -> handleViewHistory());
      lendingRow.add(viewHistory);
      
      JPanel maintenanceRow = new JPanel(new FlowLayout(FlowLayout.LEADING));
      maintenanceRow.add(new JLabel("Note: "));
      maintenanceRow.add(noteField);
      JButton startButton = new JButton("Start Maintenance");
      startButton.addActionListener(e -> handleStartMaintenance());
      maintenanceRow.add(startButton);
      JButton finishButton = new JButton("Finish Maintenance");
      finishButton.addActionListener(e -> handleFinishMaintenance());
      maintenanceRow.add(finishButton);
      
      JPanel form = new JPanel(new GridLayout(2, 1));
      form.add(lendingRow);
      form.add(maintenanceRow);
      return form;
   }
   
   private void handleCheckout() {
      Asset asset = null; 
      String assignee = assigneeField.getText().trim();
      try {
         asset = getSelectedAsset();
         lending.checkout(asset, assignee);
         refreshTable();
         assigneeField.setText("");
         JOptionPane.showMessageDialog(this, asset.getName() + " checked out.", "Checking out", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Checking out", JOptionPane.WARNING_MESSAGE);
         
         if(asset != null && asset.getStatus() != AssetStatus.AVAILABLE)
            offerAlternatives(asset, assignee);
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
         conditionBox.setSelectedIndex(-1);
         JOptionPane.showMessageDialog(this, asset.getName() + " returned.", "Returning", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Returning", JOptionPane.WARNING_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Returning", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   private void handleStartMaintenance() {
      try {
         String note = noteField.getText().trim();
         Asset asset = getSelectedAsset();
         lending.startMaintenance(asset, note);
         refreshTable();
         noteField.setText("");
         JOptionPane.showMessageDialog(this, asset.getName() + " sent to maintenance.", "Maintenance", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Maintenance", JOptionPane.WARNING_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Maintenance", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   private void handleFinishMaintenance() {
      try {
         Asset asset = getSelectedAsset();
         String condition = (String) conditionBox.getSelectedItem();
         lending.finishMaintenance(asset, condition);
         refreshTable();
         conditionBox.setSelectedIndex(-1);
         JOptionPane.showMessageDialog(this, asset.getName() + " is available again.", "Maintenance", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Maintenance", JOptionPane.WARNING_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Maintenance", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   private void handleViewHistory() {
      try {
         Asset asset = getSelectedAsset();
         
         if(asset == null) {
            JOptionPane.showMessageDialog(this, "Please select an asset first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
         }
         
         if(asset.getHistory().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No activity yet.", "Asset History", JOptionPane.INFORMATION_MESSAGE);
            return;
         }
         
         StringBuilder text = new StringBuilder();
         for(AssetEvent event: asset.getHistory()) {
            text.append(event).append("\n");
         }
         
         JOptionPane.showMessageDialog(this, text.toString(), "History of " + asset.getCode(), JOptionPane.INFORMATION_MESSAGE);
      }
      catch(IllegalArgumentException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "History", JOptionPane.ERROR_MESSAGE);
      }
   }
   
   private void offerAlternatives(Asset blocked, String assignee) {
      ArrayList<Asset> options = alternatives.findAlternatives(blocked);
      
      Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
      AlternativeDialog dialog = new AlternativeDialog(parent, blocked, options);      
      dialog.setVisible(true); 
      Asset pick = dialog.getSelectedReplacement();
      
      if(pick == null) 
         return; 
      
      try {
         lending.checkout(pick, assignee);
         refreshTable();
         JOptionPane.showMessageDialog(this, pick.getName() + " (" + pick.getCode() + ") checked out to " + assignee + ".", "Checking Out", JOptionPane.INFORMATION_MESSAGE);
      }
      catch(LendingException e) {
         JOptionPane.showMessageDialog(this, e.getMessage(), "Alternatives", JOptionPane.WARNING_MESSAGE);
      }
   }
   
}
