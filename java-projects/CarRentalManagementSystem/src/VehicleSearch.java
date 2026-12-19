import java.util.*;
public class VehicleSearch {
    private final VehicleData data;
    public VehicleSearch(VehicleData data){this.data=data;}
    public List<Vehicle> all(){return data.getVehicles();}
    public List<Vehicle> searchByBrand(String q){return filter(v->v.getBrand().toLowerCase().contains(norm(q)));}
    public List<Vehicle> searchByType(String q){return filter(v->v.getType().toLowerCase().contains(norm(q)));}
    public List<Vehicle> searchByPrice(double min,double max){if(!Double.isFinite(min)||!Double.isFinite(max)||min<0||max<min)throw new IllegalArgumentException("Enter a valid price range.");return filter(v->v.getDailyPrice()>=min&&v.getDailyPrice()<=max);}
    private List<Vehicle> filter(java.util.function.Predicate<Vehicle> p){List<Vehicle> r=new ArrayList<>();for(Vehicle v:data.getVehicles())if(p.test(v))r.add(v);return r;}
    private String norm(String s){return s==null?"":s.trim().toLowerCase();}
}
