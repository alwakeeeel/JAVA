/** Administrator: full access to every module. */
public class Admin extends User {
    public Admin(String id, String name, String email, String phone, String address, String extra, String password) {
        super(id, name, email, phone, address, extra, "ADMIN", password, false);
    }
    Admin(String id, String name, String email, String phone, String address, String extra, String passwordOrHash, boolean hashed) {
        super(id, name, email, phone, address, extra, "ADMIN", passwordOrHash, hashed);
    }
    @Override public String getRoleTitle() { return "Administrator"; }
    @Override public boolean canManageUsers() { return true; }
    @Override public boolean canManageVehicles() { return true; }
    @Override public boolean canManageRentals() { return true; }
    @Override public boolean canViewReports() { return true; }
}
