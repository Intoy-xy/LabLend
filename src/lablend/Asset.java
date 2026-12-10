package lablend;

import java.util.*;
import java.time.LocalDateTime;

public class Asset{

    private final String code;
    private String serialNumber, name, category, condition, location;
    private final ArrayList<AssetEvent> history = new ArrayList<>();
    private String assignee = null;
    private AssetStatus status = AssetStatus.AVAILABLE;

    public Asset(String code, String serialNumber, String name, String category , String condition, String location){
        this.code = code;
        this.serialNumber = serialNumber;
        this.name = name;
        this.category =category;
        this.condition = condition;
        this.location = location;
    }
    
    public List<AssetEvent> getHistory() {
        return List.copyOf(history);
    }

    public void updateDetails(String serialNumber, String name, String category , String condition, String location){
        this.serialNumber = serialNumber;
        this.name = name;
        this.category =category;
        this.condition = condition;
        this.location = location;

    }
    void setStatus(AssetStatus status) {
        this.status = status;
    }
    void setAssignee(String assignee) {
        this.assignee = assignee;
    }
    void setCondition(String condition) {
        this.condition = condition;
    }
    public void recordEvent(String action,String details){
        history.add(new AssetEvent(LocalDateTime.now(), action, details));
    }

    public String getCode() {
        return code;
    }
    public String getSerialNumber() {
        return serialNumber;
    }
    public String getName() {
        return name;
    }
    public String getCategory() {
        return category;
    }
    public String getCondition() {
        return condition;
    }
    public String getLocation() {
        return location;
    }
    public String getAssignee() {
        return assignee;
    }
    public AssetStatus getStatus() {
        return status;
    }
    
}