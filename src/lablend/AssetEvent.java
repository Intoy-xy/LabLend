package lablend;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AssetEvent {
   private final LocalDateTime timestamp;
   private final String action;
   private final String details;
   private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
   
   public AssetEvent (LocalDateTime timestamp, String action, String details) {
      this.timestamp = timestamp;
      this.action = action;
      this.details = details;
   }
   
   public LocalDateTime getTimestamp() {
      return timestamp;
   }
   
   public String getAction() {
      return action;
   }
   
   public String getDetails() {
      return details;
   }
   
   @Override
   public String toString() {
      return timestamp.format(FMT) + " | " + action + " | " + details;
   }
}