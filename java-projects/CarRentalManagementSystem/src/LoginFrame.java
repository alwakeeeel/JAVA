import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class LoginFrame extends JFrame {
    private final UserManager users; private final VehicleData vehicles;
    private final JTextField id=new JTextField(18); private final JPasswordField password=new JPasswordField(18);
    public LoginFrame(){
        super("Car Rental Management System | Login");
        try{users=new UserManager();vehicles=new VehicleData();}catch(IOException e){throw new IllegalStateException("Could not initialize application data: "+e.getMessage(),e);}
        setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(420,280);setLocationRelativeTo(null);
        JPanel panel=new JPanel(new GridBagLayout());panel.setBorder(BorderFactory.createEmptyBorder(20,30,20,30));GridBagConstraints c=new GridBagConstraints();c.insets=new Insets(8,6,8,6);c.fill=GridBagConstraints.HORIZONTAL;
        c.gridx=0;c.gridy=0;panel.add(new JLabel("User ID"),c);c.gridx=1;panel.add(id,c);c.gridx=0;c.gridy=1;panel.add(new JLabel("Password"),c);c.gridx=1;panel.add(password,c);
        JButton login=new JButton("Log In");c.gridx=0;c.gridy=2;c.gridwidth=2;panel.add(login,c);login.addActionListener(e->login());password.addActionListener(e->login());
        JLabel hint=new JLabel("Demo admin: A001 / admin123",SwingConstants.CENTER);hint.setForeground(Color.GRAY);c.gridy=3;panel.add(hint,c);add(panel);
    }
    private void login(){try{AppSession session=new AuthService(users).login(id.getText().trim(),new String(password.getPassword()));if(session==null){JOptionPane.showMessageDialog(this,"Invalid ID or password.","Login failed",JOptionPane.ERROR_MESSAGE);return;}new DashboardFrame(users,vehicles,session).setVisible(true);dispose();}catch(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Login error",JOptionPane.ERROR_MESSAGE);}}
}
