
public class Vehicle {
    public static final int DEFAULT_YEAR = 2020;
    private static final int MIN_YEAR = 1980;

    private final String id;
    private String brand, model, type, status;
    private int year;
    private double dailyPrice;

    public Vehicle(String id, String brand, String model, int year,
                   String type, double dailyPrice, String status) {
        this.id = User.required(id, "Vehicle ID");
        setBrand(brand);
        setModel(model);
        setYear(year);
        setType(type);
        setDailyPrice(dailyPrice);
        setStatus(status);
    }

    public Vehicle(String id, String brand, String model, String type,
                   double dailyPrice, String status) {
        this(id, brand, model, DEFAULT_YEAR, type, dailyPrice, status);
    }

    public String getId()        { return id; }
    public String getBrand()     { return brand; }
    public String getModel()     { return model; }
    public int    getYear()      { return year; }
    public String getType()      { return type; }
    public double getDailyPrice(){ return dailyPrice; }
    public String getStatus()    { return status; }

    public void setBrand(String v) { brand = User.required(v, "Brand"); }
    public void setModel(String v) { model = User.required(v, "Model"); }
    public void setType(String v)  { type = User.required(v, "Vehicle type"); }

    public void setYear(int v) {
        int maxYear = java.time.Year.now().getValue() + 1;
        if (v < MIN_YEAR || v > maxYear)
            throw new IllegalArgumentException("Year must be between " + MIN_YEAR + " and " + maxYear + ".");
        year = v;
    }

    public void setDailyPrice(double v) {
        if (!Double.isFinite(v) || v < 0)
            throw new IllegalArgumentException("Daily rental price must be a valid non-negative number.");
        dailyPrice = v;
    }

    public void setStatus(String v) {
        String x = User.required(v, "Status");
        if (!x.equalsIgnoreCase("Available") && !x.equalsIgnoreCase("Rented")
                && !x.equalsIgnoreCase("Under Maintenance"))
            throw new IllegalArgumentException("Invalid vehicle status.");
        status = x;
    }

    @Override public String toString() { return id + " - " + brand + " " + model + " (" + status + ")"; }

    public String toRecord() {
        return String.join("\t", User.enc(id), User.enc(brand), User.enc(model),
                User.enc(type), Double.toString(dailyPrice), User.enc(status),
                Integer.toString(year));
    }
}