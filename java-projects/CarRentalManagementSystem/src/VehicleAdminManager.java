import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class VehicleAdminManager {
    private final VehicleData data;
    private final VehicleTypeData types;

    public VehicleAdminManager(VehicleData data, VehicleTypeData types) {
        this.data = data;
        this.types = types;
    }

    private void requireAdmin(AppSession session) {
        if (session == null || !session.isAdmin())
            throw new SecurityException("Only the administrator can add, update or delete vehicles.");
    }

    public void addVehicle(AppSession session, String id, String brand, String model,
                           String year, String price, String type) throws IOException {
        requireAdmin(session);
        requireExistingType(type);
        data.addVehicle(new Vehicle(id, brand, model, parseYear(year), type, parsePrice(price), "Available"));
    }

    public void updateVehicle(AppSession session, String id, String brand, String model,
                              String year, String price, String type) throws IOException {
        requireAdmin(session);
        requireExistingType(type);
        data.updateVehicle(id, brand, model, parseYear(year), type, parsePrice(price));
    }

    public void deleteVehicle(AppSession session, String id) throws IOException {
        requireAdmin(session);
        Vehicle v = data.findById(id);
        if (v == null) throw new IllegalArgumentException("Vehicle not found.");
        if ("Rented".equalsIgnoreCase(v.getStatus()))
            throw new IllegalStateException("Cannot delete a vehicle that is currently rented.");
        if (new RentalRepository().existsForVehicle(id))
            throw new IllegalStateException("Cannot delete this vehicle: it has rental records.");
        data.deleteVehicle(id);
    }

    public List<Vehicle> listVehicles() { return data.getVehicles(); }

    public List<Vehicle> searchVehicles(String text) {
        String q = text == null ? "" : text.trim().toLowerCase();
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : data.getVehicles()) {
            if (q.isEmpty() || v.getId().toLowerCase().contains(q)
                    || v.getBrand().toLowerCase().contains(q)
                    || v.getModel().toLowerCase().contains(q)
                    || v.getType().toLowerCase().contains(q)
                    || String.valueOf(v.getYear()).contains(q))
                result.add(v);
        }
        return result;
    }

    
    private void requireExistingType(String type) {
        if (type == null || types.find(type) == null)
            throw new IllegalArgumentException("Choose a valid vehicle type.");
    }

    private static int parseYear(String text) {
        try { return Integer.parseInt(text.trim()); }
        catch (RuntimeException e) { throw new IllegalArgumentException("Year must be a whole number, e.g. 2022."); }
    }

    private static double parsePrice(String text) {
        try { return Double.parseDouble(text.trim()); }
        catch (RuntimeException e) { throw new IllegalArgumentException("Daily rental price must be a number."); }
    }
}