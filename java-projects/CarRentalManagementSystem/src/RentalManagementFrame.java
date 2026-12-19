import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class RentalManagementFrame extends JFrame {
    private final UserManager users; private final VehicleData vehicles; private final AppSession session;
    private final RentalRepository repository=new RentalRepository(); private final RentalManager manager;
    private final DefaultTableModel model=new DefaultTableModel(new String[]{"Rental ID","Customer ID","Customer","Vehicle ID","Start","Expected Return","Daily Price","Total Cost","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public RentalManagementFrame(UserManager users,VehicleData vehicles,AppSession session)throws IOException{
        if(session==null||!(session.isAdmin()||session.isEmployee()))throw new SecurityException("Rental operations are available to employees and administrators.");
        this.users=users;this.vehicles=vehicles;this.session=session;manager=new RentalManager(repository.load(users,vehicles));if(!java.nio.file.Files.exists(java.nio.file.Paths.get("data/rentals.txt")))repository.save(manager.getAllRentals());
        if(manager.markOverdue(LocalDate.now()))repository.save(manager.getAllRentals());
        for(Vehicle fv:vehicles.getVehicles())if(repository.existsForVehicle(fv.getId()))syncVehicleStatus(fv.getId());
        setTitle("Rental Management");setSize(1050,560);setLocationRelativeTo(null);setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel actions=new JPanel();JButton create=new JButton("Create Rental"),modify=new JButton("Modify Dates"),cancel=new JButton("Cancel Rental"),ret=new JButton("Record Return"),refresh=new JButton("Refresh");for(JButton b:new JButton[]{create,modify,cancel,ret,refresh})actions.add(b);
        add(actions,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);
        create.addActionListener(e->create());modify.addActionListener(e->modify());cancel.addActionListener(e->cancel());ret.addActionListener(e->returnRental());refresh.addActionListener(e->refresh());refresh();
    }
    private void create(){
        List<User> customers=users.getAll().stream().filter(u->u instanceof Customer).toList();List<Vehicle> fleet=vehicles.getVehicles();
        if(customers.isEmpty()||fleet.isEmpty()){error("Add at least one customer and vehicle first.");return;}
        JComboBox<User> customer=new JComboBox<>(customers.toArray(new User[0]));JComboBox<Vehicle> vehicle=new JComboBox<>(fleet.stream().filter(v->!"Under Maintenance".equalsIgnoreCase(v.getStatus())).toArray(Vehicle[]::new));
        JTextField id=new JTextField(""+(nextId())),start=new JTextField(LocalDate.now().toString()),end=new JTextField(LocalDate.now().plusDays(1).toString());
        Object[] f={"Rental ID",id,"Customer",customer,"Vehicle",vehicle,"Start date (YYYY-MM-DD)",start,"Expected return date",end};
        if(JOptionPane.showConfirmDialog(this,f,"Create Rental",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{Vehicle v=(Vehicle)vehicle.getSelectedItem();if(v==null)throw new IllegalArgumentException("No vehicle selected.");
            Rental r=manager.createRental(Integer.parseInt(id.getText().trim()),(Customer)customer.getSelectedItem(),v,LocalDate.parse(start.getText().trim()),LocalDate.parse(end.getText().trim()));
            try{repository.save(manager.getAllRentals());syncVehicleStatus(v.getId());}catch(Exception ex){manager.removeRental(r.getRentalId());throw ex;}refresh();
        }catch(Exception ex){error(ex.getMessage());}
    }
    private void modify(){Rental r=selected();if(r==null)return;JTextField start=new JTextField(r.getStartDate().toString()),end=new JTextField(r.getExpectedReturnDate().toString());Object[] f={"New start date",start,"New expected return date",end};if(JOptionPane.showConfirmDialog(this,f,"Modify Rental",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;try{manager.updateRental(r.getRentalId(),LocalDate.parse(start.getText().trim()),LocalDate.parse(end.getText().trim()));repository.save(manager.getAllRentals());syncVehicleStatus(r.getVehicleId());refresh();}catch(Exception ex){error(ex.getMessage());}}
    private void cancel(){Rental r=selected();if(r==null)return;if(JOptionPane.showConfirmDialog(this,"Cancel rental #"+r.getRentalId()+"?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{manager.cancelRental(r.getRentalId());repository.save(manager.getAllRentals());syncVehicleStatus(r.getVehicleId());refresh();}catch(Exception ex){error(ex.getMessage());}}
    private void returnRental(){Rental r=selected();if(r==null)return;String d=JOptionPane.showInputDialog(this,"Actual return date (YYYY-MM-DD)",LocalDate.now().toString());if(d==null)return;try{ReturnManager returns=new ReturnManager(manager.getAllRentals(),id->{try{vehicles.updateStatus(id,"Available");}catch(IOException ex){throw new IllegalStateException(ex.getMessage(),ex);}});returns.returnVehicle(r.getRentalId(),LocalDate.parse(d.trim()));repository.save(manager.getAllRentals());syncVehicleStatus(r.getVehicleId());refresh();}catch(Exception ex){error(ex.getMessage());}}
    private Rental selected(){int row=table.getSelectedRow();if(row<0){error("Select a rental first.");return null;}int id=Integer.parseInt(model.getValueAt(table.convertRowIndexToModel(row),0).toString());try{return manager.searchRental(id);}catch(Exception e){error(e.getMessage());return null;}}
    private void syncVehicleStatus(String vehicleId)throws IOException{
        Vehicle v=vehicles.findById(vehicleId);if(v==null)return;if("Under Maintenance".equalsIgnoreCase(v.getStatus()))return;
        LocalDate today=LocalDate.now();boolean currentlyRented=false;
        for(Rental rental:manager.getAllRentals())if(rental.getVehicleId().equalsIgnoreCase(vehicleId)&&rental.isBlockingAvailability()&&!today.isBefore(rental.getStartDate())&&(rental.getStatus()==RentalStatus.OVERDUE||today.isBefore(rental.getExpectedReturnDate()))){currentlyRented=true;break;}
        String desired=currentlyRented?"Rented":"Available";if(!v.getStatus().equalsIgnoreCase(desired))vehicles.updateStatus(vehicleId,desired);
    }
    private int nextId(){int n=1;for(Rental r:manager.getAllRentals())n=Math.max(n,r.getRentalId()+1);return n;}
    private void refresh(){model.setRowCount(0);for(Rental r:manager.getAllRentals())model.addRow(new Object[]{r.getRentalId(),r.getCustomer().getId(),r.getCustomer().getFullName(),r.getVehicleId(),r.getStartDate(),r.getExpectedReturnDate(),r.getDailyPrice(),r.getTotalCost(),r.getStatus()});}
    private void error(String m){JOptionPane.showMessageDialog(this,m,"Rental Management",JOptionPane.ERROR_MESSAGE);}
}
