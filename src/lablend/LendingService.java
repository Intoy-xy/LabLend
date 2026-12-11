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
}