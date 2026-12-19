import java.io.IOException;
public class VehicleStatusManager {
    private final VehicleData data;
    public VehicleStatusManager(VehicleData data){this.data=data;}
    public void updateVehicleStatus(String id,String status,AppSession session)throws IOException{
        if(session==null||!(session.isAdmin()||session.isEmployee()))throw new SecurityException("Only authorized employees can update vehicle status.");
        Vehicle v=data.findById(id);if(v==null)throw new IllegalArgumentException("Vehicle not found.");
        if("Rented".equalsIgnoreCase(v.getStatus())&&"Available".equalsIgnoreCase(status))throw new IllegalStateException("Record the vehicle return through Rental Management first.");
        data.updateStatus(id,status);
    }
}
