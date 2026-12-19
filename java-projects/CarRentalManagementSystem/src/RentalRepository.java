import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class RentalRepository {
    private final Path file;
    public RentalRepository(){this("data/rentals.txt");}
    public RentalRepository(String path){file=Paths.get(path);}
    public synchronized void save(List<Rental> rentals)throws IOException{
        Path parent=file.getParent();if(parent!=null)Files.createDirectories(parent);
        List<String> rows=new ArrayList<>();rows.add("# rentalId\tcustomerId\tvehicleId\tstartDate\texpectedReturnDate\tdailyPrice\ttotalCost\tstatus\tactualReturnDate");
        for(Rental r:rentals){rows.add(r.getRentalId()+"\t"+User.enc(r.getCustomer().getId())+"\t"+User.enc(r.getVehicleId())+"\t"+r.getStartDate()+"\t"+r.getExpectedReturnDate()+"\t"+r.getDailyPrice()+"\t"+r.getTotalCost()+"\t"+r.getStatus().name()+"\t"+(r.getActualReturnDate()==null?"":r.getActualReturnDate()));}
        Path tmp=file.resolveSibling(file.getFileName()+".tmp");Files.write(tmp,rows,StandardCharsets.UTF_8);
        try{Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException e){Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);}
    }
    public synchronized boolean existsForVehicle(String vehicleId){return anyRow(2,vehicleId);}
    public synchronized boolean existsForCustomer(String customerId){return anyRow(1,customerId);}
    private boolean anyRow(int column,String id){
        if(id==null||!Files.exists(file))return false;
        try{for(String line:Files.readAllLines(file,StandardCharsets.UTF_8)){
            if(line.isBlank()||line.startsWith("#"))continue;String[] p=line.split("\t",-1);
            try{if(p.length>column&&User.dec(p[column]).equalsIgnoreCase(id.trim()))return true;}catch(IllegalArgumentException ignored){}
        }}catch(IOException e){throw new IllegalStateException("Could not read rental file: "+e.getMessage(),e);}
        return false;
    }
    public synchronized List<Rental> load(UserManager users,VehicleData vehicles)throws IOException{
        List<Rental> result=new ArrayList<>();if(!Files.exists(file))return result;
        for(String line:Files.readAllLines(file,StandardCharsets.UTF_8)){
            if(line.isBlank()||line.startsWith("#"))continue;String[] p=line.split("\t",-1);if(p.length!=8&&p.length!=9)throw new IOException("Invalid rental row in "+file+": "+line);
            try{
                int id=Integer.parseInt(p[0]);String customerId=User.dec(p[1]),vehicleId=User.dec(p[2]);
                User found=users.findById(customerId);if(!(found instanceof Customer))throw new IllegalArgumentException("Customer not found: "+customerId);
                Vehicle v=vehicles.findById(vehicleId);if(v==null)throw new IllegalArgumentException("Vehicle not found: "+vehicleId);
                Rental r=new Rental(id,(Customer)found,v,LocalDate.parse(p[3]),LocalDate.parse(p[4]));
                r.setDailyPrice(Double.parseDouble(p[5]));r.setStatus(RentalStatus.valueOf(p[7]));
                if(p.length==9&&!p[8].isBlank())r.setActualReturnDate(LocalDate.parse(p[8]));
                result.add(r);
            }catch(RuntimeException ex){throw new IOException("Could not load rental record: "+ex.getMessage(),ex);}
        }
        return result;
    }
}
