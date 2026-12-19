public class VehicleType {
    private String name;          
    private String description;

    public VehicleType(String name, String description) {
        setName(name);
        setDescription(description);
    }

    public String getName()        { return name; }
    public String getDescription() { return description; }

    public void setName(String v) { name = User.required(v, "Type name"); }
    public void setDescription(String v) { description = v == null ? "" : v.trim(); }

    public String toRecord() {
        return User.enc(name) + "\t" + User.enc(description);
    }
}