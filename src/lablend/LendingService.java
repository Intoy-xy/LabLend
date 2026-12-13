package lablend;

public class LendingService {
   public void checkout(Asset asset, String assignee) throws LendingException {
      if (asset == null)
         throw new LendingException("Please select an asset first");
         
      if(assignee == null || assignee.isBlank())
         throw new LendingException("Please fill in your name and department");
      
      if(asset.getStatus() != AssetStatus.AVAILABLE)
         throw new LendingException("Cannot checkout: the asset is " + asset.getStatus().getLabel() + ".");
         
      asset.setStatus(AssetStatus.CHECKED_OUT);
      asset.setAssignee(assignee);
      asset.recordEvent("CHECKOUT", "Assigned to " + assignee);
   }
   
   public void returnAsset(Asset asset, String condition) throws LendingException  {
      if(asset == null)
         throw new LendingException("Please select an asset.");
      
      if(condition == null || condition.isBlank())
         throw new LendingException("Please enter its current condition");
         
      if(asset.getStatus() != AssetStatus.CHECKED_OUT)
         throw new LendingException("The asset is not checked out. It is " + asset.getStatus().getLabel() + ".");
         
      asset.setStatus(AssetStatus.AVAILABLE);
      asset.setCondition(condition);
      asset.setAssignee(null);
      asset.recordEvent("RETURN", "Returned in " + condition + " condition");
   }
   
   public void startMaintenance(Asset asset, String note) throws LendingException {
      if(asset == null)
         throw new LendingException("Please select an asset.");
       
      if(note == null || note.isBlank())
         throw new LendingException("Please enter a note.");
      
      if(asset.getStatus() != AssetStatus.AVAILABLE)
         throw new LendingException("Cannot start maintenance: The asset is " + asset.getStatus().getLabel() + ".");
      
      asset.setStatus(AssetStatus.UNDER_MAINTENANCE);
      asset.recordEvent("MAINTENANCE_START", note);
   }
   
   public void finishMaintenance(Asset asset, String condition) throws LendingException {
      if(asset == null)
         throw new LendingException("Please select an asset.");
             
      if(asset.getStatus() != AssetStatus.UNDER_MAINTENANCE)
         throw new LendingException("Cannot finish maintenance: The asset is " + asset.getStatus().getLabel() + ".");
      
      if (condition == null || condition.isBlank())
         throw new LendingException("Select the final condition before finishing maintenance.");

      String finalCondition = condition.strip();
      if (finalCondition.equalsIgnoreCase("Needs repair"))
         throw new LendingException("Equipment that still needs repair must stay in maintenance.");

      asset.setCondition(finalCondition);
      asset.setStatus(AssetStatus.AVAILABLE);
      asset.recordEvent("MAINTENANCE_END", "Available in " + finalCondition + " condition");
   }
}
