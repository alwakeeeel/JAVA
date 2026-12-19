import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;


public class VehicleTypeData {
    private final Path path;
    private final List<VehicleType> types = new ArrayList<>();

    public VehicleTypeData() throws IOException { this("data/vehicle_types.txt"); }
    public VehicleTypeData(String file) throws IOException { path = Paths.get(file); load(); }

    public synchronized List<VehicleType> getAll() { return new ArrayList<>(types); }

    public synchronized VehicleType find(String name) {
        int i = indexOf(name);
        return i < 0 ? null : types.get(i);
    }

    public synchronized void add(VehicleType t) throws IOException {
        if (find(t.getName()) != null)
            throw new IllegalArgumentException("This vehicle type already exists.");
        types.add(t);
        try { save(); } catch (IOException e) { types.remove(t); throw e; }
    }

    public synchronized void update(String oldName, String newName, String description) throws IOException {
        int i = indexOf(oldName);
        if (i < 0) throw new IllegalArgumentException("Vehicle type not found.");
        int other = indexOf(newName);
        if (other >= 0 && other != i)
            throw new IllegalArgumentException("Another type already uses this name.");
        VehicleType old = types.get(i);
        VehicleType candidate = new VehicleType(newName, description);   
        types.set(i, candidate);
        try { save(); } catch (IOException e) { types.set(i, old); throw e; }
    }

    public synchronized void delete(String name) throws IOException {
        int i = indexOf(name);
        if (i < 0) throw new IllegalArgumentException("Vehicle type not found.");
        VehicleType old = types.remove(i);
        try { save(); } catch (IOException e) { types.add(i, old); throw e; }
    }

    private int indexOf(String name) {
        if (name == null) return -1;
        for (int i = 0; i < types.size(); i++)
            if (types.get(i).getName().equalsIgnoreCase(name.trim())) return i;
        return -1;
    }

    
    private void load() throws IOException {
        if (!Files.exists(path)) { seed(); save(); return; }
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\t", -1);
            if (p.length != 2) continue;
            try { types.add(new VehicleType(User.dec(p[0]), User.dec(p[1]))); }
            catch (RuntimeException ex) { System.err.println("Skipping invalid type row: " + ex.getMessage()); }
        }
        if (types.isEmpty()) { seed(); save(); }
    }

    private void seed() {
        types.add(new VehicleType("Sedan", "Standard family car"));
        types.add(new VehicleType("SUV", "Sport utility vehicle"));
        types.add(new VehicleType("Economy", "Small, low-cost car"));
    }

    private void save() throws IOException {
        Path parent = path.getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> rows = new ArrayList<>();
        rows.add("# name\\tdescription");
        for (VehicleType t : types) rows.add(t.toRecord());
        Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.write(tmp, rows, StandardCharsets.UTF_8);
        try { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING); }
    }
}