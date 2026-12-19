public class AppSession {
    private final String userId, role;
    private String displayName;
    private boolean active = true;

    public AppSession(String id, String name, String role) {
        userId = id;
        displayName = name;
        this.role = role;
    }

    public String getUserId() { return userId; }
    public String getDisplayName() { return displayName; }
    public String getRole() { return role; }
    public boolean isActive() { return active; }
    public boolean isAdmin() { return active && "ADMIN".equals(role); }
    public boolean isEmployee() { return active && "EMPLOYEE".equals(role); }
    public boolean isCustomer() { return active && "CUSTOMER".equals(role); }
    public void logout() { active = false; }
    void setDisplayName(String name) { displayName = name; }
}
