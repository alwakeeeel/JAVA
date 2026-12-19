import java.io.IOException;
import java.util.List;


public class VehicleTypeManager {
    private final VehicleTypeData types;
    private final VehicleData vehicles;

    public VehicleTypeManager(VehicleTypeData types, VehicleData vehicles) {
        this.types = types;
        this.vehicles = vehicles;
    }

    private void requireAdmin(AppSession session) {
        if (session == null || !session.isAdmin())
            throw new SecurityException("Only the administrator can manage vehicle types.");
    }

    public List<VehicleType> listTypes() { return types.getAll(); }

    public int vehiclesUsing(String typeName) { return vehicles.countByType(typeName); }

    public void addType(AppSession session, String name, String description) throws IOException {
        requireAdmin(session);
        types.add(new VehicleType(name, description));
    }

    public void updateType(AppSession session, String oldName, String newName, String description) throws IOException {
        requireAdmin(session);
        VehicleType existing = types.find(oldName);
        if (existing == null) throw new IllegalArgumentException("Vehicle type not found.");
        String oldExact = existing.getName();
        boolean renamed = !oldExact.equals(newName == null ? "" : newName.trim());

        types.update(oldExact, newName, description);
        if (renamed) {
            try { vehicles.renameType(oldExact, newName.trim()); }
            catch (IOException e) {
                types.update(newName.trim(), oldExact, existing.getDescription());
                throw e;
            }
        }
    }

    public void deleteType(AppSession session, String name) throws IOException {
        requireAdmin(session);
        int used = vehicles.countByType(name);
        if (used > 0)
            throw new IllegalStateException("Cannot delete this type: " + used + " vehicle(s) still use it.");
        types.delete(name);
    }
}