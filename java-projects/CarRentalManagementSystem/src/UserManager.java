import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class UserManager {
    private final Path file;
    private final List<User> users = new ArrayList<>();
    public UserManager() throws IOException { this("data/users.txt"); }
    public UserManager(String path) throws IOException { file = Paths.get(path); load(); }
    public synchronized List<User> getAll() { return new ArrayList<>(users); }
    public synchronized List<User> searchUsers(String text) {
        String q = text == null ? "" : text.trim().toLowerCase();
        List<User> result = new ArrayList<>();
        for (User u : users)
            if (q.isEmpty() || u.getId().toLowerCase().contains(q) || u.getFullName().toLowerCase().contains(q)
                    || u.getEmail().toLowerCase().contains(q) || u.getPhone().toLowerCase().contains(q)
                    || u.getUserType().toLowerCase().contains(q))
                result.add(u);
        return result;
    }
    public synchronized User findById(String id) {
        if (id == null) return null;
        for (User u : users) if (u.getId().equalsIgnoreCase(id.trim())) return u;
        return null;
    }
    public synchronized void add(User user, AppSession actor) throws IOException {
        requireAdmin(actor);
        if (findById(user.getId()) != null) throw new IllegalArgumentException("User ID already exists.");
        users.add(user); persist();
    }
    public synchronized void update(User user, AppSession actor) throws IOException {
        requireAdmin(actor);
        int i = index(user.getId()); if (i < 0) throw new IllegalArgumentException("User not found.");
        User old = users.set(i, user); try { persist(); } catch (IOException e) { users.set(i, old); throw e; }
    }
    public synchronized void delete(String id, AppSession actor) throws IOException {
        requireAdmin(actor); int i = index(id); if (i < 0) throw new IllegalArgumentException("User not found.");
        if (new RentalRepository().existsForCustomer(id)) throw new IllegalStateException("Cannot delete this user: they have rental records.");
        User old = users.remove(i); try { persist(); } catch (IOException e) { users.add(i, old); throw e; }
    }
    public synchronized User getOwnProfile(AppSession session) {
        requireActive(session); User u = findById(session.getUserId());
        if (u == null) throw new IllegalStateException("Your account no longer exists."); return u;
    }
    public synchronized void updateOwnProfile(AppSession session, String name, String email, String phone,
                                               String address, String extra, String password) throws IOException {
        User u = getOwnProfile(session);
        u.setFullName(name); u.setEmail(email); u.setPhone(phone); u.setAddress(address);
        if (u instanceof Customer) u.setExtraInfo(extra);
        u.changePassword(password); session.setDisplayName(name.trim()); persist();
    }
    private int index(String id) { for (int i=0;i<users.size();i++) if(users.get(i).getId().equalsIgnoreCase(id)) return i; return -1; }
    private void load() throws IOException {
        if (!Files.exists(file)) {
            users.add(new Admin("A001", "System Administrator", "admin@carrental.local", "", "", "", "admin123"));
            users.add(new Employee("E001", "Rental Employee", "employee@carrental.local", "", "", "Rental Clerk", "emp123"));
            users.add(new Customer("C001", "Sample Customer", "customer@carrental.local", "", "", "LIC-C001", "cust123"));
            persist(); return;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            try { users.add(User.fromRecord(line)); } catch (RuntimeException e) { System.err.println("Skipping invalid user row: " + e.getMessage()); }
        }
    }
    private void persist() throws IOException {
        Path parent=file.getParent(); if(parent!=null) Files.createDirectories(parent);
        List<String> rows=new ArrayList<>(); rows.add("# id\tname\temail\tphone\taddress\textra\trole\tpasswordHash");
        for(User u:users) rows.add(u.toRecord());
        Path tmp=file.resolveSibling(file.getFileName()+".tmp"); Files.write(tmp, rows, StandardCharsets.UTF_8);
        try { Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
        catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    }
    private static void requireAdmin(AppSession s){if(s==null||!s.isAdmin())throw new SecurityException("Administrator access required.");}
    private static void requireActive(AppSession s){if(s==null||!s.isActive())throw new SecurityException("Please log in first.");}
}
