import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class DashboardFrame extends JFrame {
    private final UserManager users; private final VehicleData vehicles; private final AppSession session;
    public DashboardFrame(UserManager users, VehicleData vehicles, AppSession session) {
        this.users=users;this.vehicles=vehicles;this.session=session;
        setTitle("Car Rental Management System");setSize(760,430);setLocationRelativeTo(null);setDefaultCloseOperation(EXIT_ON_CLOSE);setLayout(new BorderLayout(12,12));
        JLabel title=new JLabel("CAR RENTAL MANAGEMENT SYSTEM",SwingConstants.CENTER);title.setFont(new Font("SansSerif",Font.BOLD,22));title.setBorder(BorderFactory.createEmptyBorder(22,10,10,10));add(title,BorderLayout.NORTH);
        JPanel buttons=new JPanel(new GridLayout(0,2,15,15));buttons.setBorder(BorderFactory.createEmptyBorder(25,35,25,35));
        addButton(buttons,"Vehicle Search & Availability",()->new VehicleManagementFrame(vehicles,session).setVisible(true));
        if(session.isAdmin()||session.isEmployee()) addButton(buttons,"Rental Management",()->openRentals());
        if(session.isAdmin()){
            addButton(buttons,"User Management",()->new UserManagementGUI(users,session).setVisible(true));
            addButton(buttons,"Vehicle & Type Administration",()->openVehicleAdmin());
            addButton(buttons,"Reports",()->new ReportingFrame(vehicles,session).setVisible(true));
        }
        addButton(buttons,"My Profile",()->new AuthService(users).showProfile(this,session,signed));
        add(buttons,BorderLayout.CENTER);
        signed.setText("Logged in as: " + session.getDisplayName() + " — " + session.getRole());signed.setBorder(BorderFactory.createEmptyBorder(0,10,15,10));JButton logout=new JButton("Log Out");logout.addActionListener(e->{session.logout();new LoginFrame().setVisible(true);dispose();});
        JPanel south=new JPanel(new BorderLayout());south.add(signed,BorderLayout.CENTER);south.add(logout,BorderLayout.EAST);add(south,BorderLayout.SOUTH);
    }
    private final JLabel signed=new JLabel();
    private void addButton(JPanel panel,String text,Runnable action){JButton b=new JButton(text);b.setFont(new Font("SansSerif",Font.BOLD,15));b.addActionListener(e->{try{action.run();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}});panel.add(b);}
    private void openVehicleAdmin(){try{VehicleTypeData types=new VehicleTypeData();VehicleAdminManager vm=new VehicleAdminManager(vehicles,types);VehicleTypeManager tm=new VehicleTypeManager(types,vehicles);new VehicleAdminFrame(vm,tm,session).setVisible(true);}catch(IOException ex){throw new IllegalStateException(ex);}}
    private void openRentals(){try{new RentalManagementFrame(users,vehicles,session).setVisible(true);}catch(IOException ex){throw new IllegalStateException(ex);}}
}
