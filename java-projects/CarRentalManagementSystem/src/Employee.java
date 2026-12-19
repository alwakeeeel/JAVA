/** Employee: handles rentals and vehicle status; extra info holds the job title. */
public class Employee extends User {
    public Employee(String id, String name, String email, String phone, String address, String jobTitle, String password) {
        super(id, name, email, phone, address, jobTitle, "EMPLOYEE", password, false);
    }
    Employee(String id, String name, String email, String phone, String address, String jobTitle, String passwordOrHash, boolean hashed) {
        super(id, name, email, phone, address, jobTitle, "EMPLOYEE", passwordOrHash, hashed);
    }
    public String getJobTitle() { return getExtraInfo(); }
    @Override public String getRoleTitle() { return "Employee"; }
    @Override public boolean canManageUsers() { return false; }
    @Override public boolean canManageVehicles() { return false; }
    @Override public boolean canManageRentals() { return true; }
    @Override public boolean canViewReports() { return false; }
}
