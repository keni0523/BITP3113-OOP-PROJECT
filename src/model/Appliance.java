package model;

public class Appliance {
    private String applianceId;
    private String userId;
    private String roomId;
    private String roomName; // Optional helper field for JOIN display in JTable
    private String applianceName;
    private double wattage;
    private double dailyHours;
    private int quantity;
    private int isDeleted; // 0 = Active, 1 = Soft Deleted

    public Appliance() {}

    public Appliance(String applianceId, String userId, String roomId, String applianceName,
                     double wattage, double dailyHours, int quantity, int isDeleted) {
        this.applianceId = applianceId;
        this.userId = userId;
        this.roomId = roomId;
        this.applianceName = applianceName;
        this.wattage = wattage;
        this.dailyHours = dailyHours;
        this.quantity = quantity;
        this.isDeleted = isDeleted;
    }

    public String getApplianceId() { return applianceId; }
    public void setApplianceId(String applianceId) { this.applianceId = applianceId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getApplianceName() { return applianceName; }
    public void setApplianceName(String applianceName) { this.applianceName = applianceName; }

    public double getWattage() { return wattage; }
    public void setWattage(double wattage) { this.wattage = wattage; }

    public double getDailyHours() { return dailyHours; }
    public void setDailyHours(double dailyHours) { this.dailyHours = dailyHours; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getIsDeleted() { return isDeleted; }
    public void setIsDeleted(int isDeleted) { this.isDeleted = isDeleted; }
}