import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Base class for every account in the system.
 * It is abstract: only Admin, Employee and Customer can actually exist.
 * Each subclass decides (polymorphism) what its role is allowed to do.
 */
public abstract class User {
    private final String id;
    private final String userType;
    private String fullName, email, phone, address, extraInfo, passwordHash;

    protected User(String id, String fullName, String email, String phone, String address,
                   String extraInfo, String userType, String password, boolean alreadyHashed) {
        this.id = required(id, "User ID");
        setFullName(fullName); setEmail(email); setPhone(phone); setAddress(address);
        setExtraInfo(extraInfo);
        this.userType = required(userType, "User role").toUpperCase(java.util.Locale.ROOT);
        if (alreadyHashed) {
            this.passwordHash = required(password, "Password hash");
        } else {
            if (password == null || password.isEmpty()) throw new IllegalArgumentException("Password is required.");
            this.passwordHash = hash(password);
        }
    }

    // ---- behaviour that each role defines differently (abstraction + polymorphism) ----
    public abstract String getRoleTitle();
    public abstract boolean canManageUsers();
    public abstract boolean canManageVehicles();
    public abstract boolean canManageRentals();
    public abstract boolean canViewReports();

    /** Template method: built from the abstract permission checks above. */
    public String describePermissions() {
        StringBuilder sb = new StringBuilder("Search vehicles, edit own profile");
        if (canManageRentals()) sb.append(", manage rentals and vehicle status");
        if (canManageVehicles()) sb.append(", manage vehicles and vehicle types");
        if (canManageUsers()) sb.append(", manage users");
        if (canViewReports()) sb.append(", view reports");
        return sb.toString();
    }

    // ---- factory: the only place that decides which subclass to build ----
    public static User create(String role, String id, String name, String email, String phone,
                              String address, String extra, String password) {
        return build(role, id, name, email, phone, address, extra, password, false);
    }

    private static User build(String role, String id, String name, String email, String phone,
                              String address, String extra, String password, boolean hashed) {
        String r = required(role, "User role").toUpperCase(java.util.Locale.ROOT);
        switch (r) {
            case "ADMIN":    return new Admin(id, name, email, phone, address, extra, password, hashed);
            case "EMPLOYEE": return new Employee(id, name, email, phone, address, extra, password, hashed);
            case "CUSTOMER": return new Customer(id, name, email, phone, address, extra, password, hashed);
            default: throw new IllegalArgumentException("Role must be ADMIN, EMPLOYEE or CUSTOMER.");
        }
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getExtraInfo() { return extraInfo; }
    public String getUserType() { return userType; }
    public boolean verifyPassword(String password) { return password != null && constantEquals(passwordHash, hash(password)); }
    public void setFullName(String v) { fullName = required(v, "Full name"); }
    public void setEmail(String v) { email = required(v, "Email"); }
    public void setPhone(String v) { phone = v == null ? "" : v.trim(); }
    public void setAddress(String v) { address = v == null ? "" : v.trim(); }
    public void setExtraInfo(String v) { extraInfo = v == null ? "" : v.trim(); }
    public void changePassword(String password) {
        if (password != null && !password.isEmpty()) passwordHash = hash(password);
    }
    public String getPasswordHash() { return passwordHash; }
    @Override public String toString() { return fullName + " (" + id + ")"; }
    public String toRecord() {
        return String.join("\t", enc(id), enc(fullName), enc(email), enc(phone), enc(address),
                enc(extraInfo), enc(userType), enc(passwordHash));
    }
    public static User fromRecord(String row) {
        String[] p = row.split("\t", -1);
        if (p.length != 8) throw new IllegalArgumentException("Invalid user record.");
        return build(dec(p[6]), dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]), dec(p[4]), dec(p[5]), dec(p[7]), true);
    }
    public static String required(String v, String field) {
        if (v == null || v.trim().isEmpty()) throw new IllegalArgumentException(field + " is required.");
        return v.trim();
    }
    public static String enc(String v) { return Base64.getEncoder().encodeToString((v == null ? "" : v).getBytes(StandardCharsets.UTF_8)); }
    public static String dec(String v) { return new String(Base64.getDecoder().decode(v), StandardCharsets.UTF_8); }
    private static String hash(String s) {
        try { return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    private static boolean constantEquals(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
