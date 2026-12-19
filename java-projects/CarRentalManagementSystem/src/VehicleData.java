import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class VehicleData {
    private final Path path;
    private final List<Vehicle> vehicles = new ArrayList<>();

    public VehicleData() throws IOException { this("data/vehicles.txt"); }
    public VehicleData(String file) throws IOException { path = Paths.get(file); load(); }

    public synchronized List<Vehicle> getVehicles() { return new ArrayList<>(vehicles); }

    public synchronized Vehicle findById(String id) {
        if (id == null) return null;
        for (Vehicle v : vehicles)
            if (v.getId().equalsIgnoreCase(id.trim())) return v;
        return null;
    }

    public synchronized int countByType(String type) {
        int n = 0;
        for (Vehicle v : vehicles)
            if (v.getType().equalsIgnoreCase(type)) n++;
        return n;
    }

    public synchronized void addVehicle(Vehicle v) throws IOException {
        if (findById(v.getId()) != null)
            throw new IllegalArgumentException("A vehicle with this ID already exists.");
        vehicles.add(v);
        try { save(); } catch (IOException e) { vehicles.remove(v); throw e; }
    }

    public synchronized void updateVehicle(String id, String brand, String model,
                                           int year, String type, double price) throws IOException {
        int i = indexOf(id);
        if (i < 0) throw new IllegalArgumentException("Vehicle not found.");
        Vehicle old = vehicles.get(i);
        Vehicle candidate = new Vehicle(old.getId(), brand, model, year, type, price, old.getStatus());
        vehicles.set(i, candidate);
        try { save(); } catch (IOException e) { vehicles.set(i, old); throw e; }
    }

    public synchronized void deleteVehicle(String id) throws IOException {
        int i = indexOf(id);
        if (i < 0) throw new IllegalArgumentException("Vehicle not found.");
        Vehicle old = vehicles.remove(i);
        try { save(); } catch (IOException e) { vehicles.add(i, old); throw e; }
    }

    public synchronized void renameType(String oldName, String newName) throws IOException {
        List<Vehicle> changed = new ArrayList<>();
        for (Vehicle v : vehicles)
            if (v.getType().equalsIgnoreCase(oldName)) { v.setType(newName); changed.add(v); }
        if (changed.isEmpty()) return;
        try { save(); } catch (IOException e) {
            for (Vehicle v : changed) v.setType(oldName);
            throw e;
        }
    }

    public synchronized void updateStatus(String id, String status) throws IOException {
        Vehicle v = findById(id);
        if (v == null) throw new IllegalArgumentException("Vehicle not found.");
        String old = v.getStatus();
        v.setStatus(status);
        try { save(); } catch (IOException e) { v.setStatus(old); throw e; }
    }

    private int indexOf(String id) {
        if (id == null) return -1;
        for (int i = 0; i < vehicles.size(); i++)
            if (vehicles.get(i).getId().equalsIgnoreCase(id.trim())) return i;
        return -1;
    }

    private void load() throws IOException {
        if (!Files.exists(path)) { seed(); save(); return; }
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            String[] p = line.split("\t", -1);
            if (p.length != 6 && p.length != 7) continue;
            try {
                int year = p.length == 7 ? Integer.parseInt(p[6].trim()) : Vehicle.DEFAULT_YEAR;
                vehicles.add(new Vehicle(User.dec(p[0]), User.dec(p[1]), User.dec(p[2]), year,
                        User.dec(p[3]), Double.parseDouble(p[4]), User.dec(p[5])));
            } catch (RuntimeException ex) {
                System.err.println("Skipping invalid vehicle row: " + ex.getMessage());
            }
        }
        if (vehicles.isEmpty()) { seed(); save(); }
    }

    private void seed() {
        vehicles.add(new Vehicle("V001", "Toyota", "Corolla", 2022, "Sedan", 1000, "Available"));
        vehicles.add(new Vehicle("V002", "BMW", "X5", 2021, "SUV", 2500, "Available"));
        vehicles.add(new Vehicle("V003", "Hyundai", "Elantra", 2023, "Sedan", 1200, "Available"));
        vehicles.add(new Vehicle("V004", "Kia", "Sportage", 2022, "SUV", 1800, "Under Maintenance"));
        vehicles.add(new Vehicle("V005", "Suzuki", "Swift", 2020, "Economy", 800, "Available"));
        vehicles.add(new Vehicle("V006", "Mercedes", "C-Class", 2024, "Sedan", 3000, "Available"));
    }

    private void save() throws IOException {
        Path parent = path.getParent();
        if (parent != null) Files.createDirectories(parent);
        List<String> rows = new ArrayList<>();
        rows.add("# vehicleId\\tbrand\\tmodel\\ttype\\tdailyPrice\\tstatus\\tyear");
        for (Vehicle v : vehicles) rows.add(v.toRecord());
        Path tmp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.write(tmp, rows, StandardCharsets.UTF_8);
        try { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) { Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING); }
    }
}