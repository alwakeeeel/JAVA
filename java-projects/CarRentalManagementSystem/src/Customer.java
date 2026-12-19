/** Customer: can search vehicles and edit own profile; extra info holds the licence number. */
public class Customer extends User {
    public Customer(String id, String name, String email, String phone, String address, String licenseNumber, String password) {
        super(id, name, email, phone, address, licenseNumber, "CUSTOMER", password, false);
    }
    Customer(String id, String name, String email, String phone, String address, String licenseNumber, String passwordOrHash, boolean hashed) {
        super(id, name, email, phone, address, licenseNumber, "CUSTOMER", passwordOrHash, hashed);
    }
    public String getLicenseNumber() { return getExtraInfo(); }
    @Override public String getRoleTitle() { return "Customer"; }
    @Override public boolean canManageUsers() { return false; }
    @Override public boolean canManageVehicles() { return false; }
    @Override public boolean canManageRentals() { return false; }
    @Override public boolean canViewReports() { return false; }
}
