package model;

public class User {
    private String userId;
    private String username;
    private String password;
    private String householdName;

    public User() {}

    public User(String userId, String username, String password, String householdName) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.householdName = householdName;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getHouseholdName() { return householdName; }
    public void setHouseholdName(String householdName) { this.householdName = householdName; }
}
