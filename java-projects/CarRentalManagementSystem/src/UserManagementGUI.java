import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class UserManagementGUI extends JFrame {
    private final UserManager users; private final AppSession session;
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID","Name","Email","Phone","Role"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(14);
    public UserManagementGUI(UserManager users, AppSession session) {
        if(session==null||!session.isAdmin()) throw new SecurityException("Administrator access required.");
        this.users=users; this.session=session; setTitle("User Management"); setSize(1050,480); setLocationRelativeTo(null); setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JButton add=new JButton("Add User"), edit=new JButton("Edit User"), del=new JButton("Delete User"), refresh=new JButton("Refresh");
        JButton search=new JButton("Search"), showAll=new JButton("Show All");
        JPanel bar=new JPanel(); for(JButton b:new JButton[]{add,edit,del,refresh})bar.add(b);
        bar.add(new JLabel("   Search (ID / name / email / phone / role):")); bar.add(searchField); bar.add(search); bar.add(showAll);
        search.addActionListener(e->refresh()); searchField.addActionListener(e->refresh()); showAll.addActionListener(e->{searchField.setText("");refresh();});
        add(bar,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER);
        add.addActionListener(e->edit(null)); edit.addActionListener(e->{User u=selected();if(u!=null)edit(u);});
        del.addActionListener(e->delete()); refresh.addActionListener(e->refresh()); refresh();
    }
    private User selected(){int r=table.getSelectedRow();return r<0?null:users.findById(model.getValueAt(table.convertRowIndexToModel(r),0).toString());}
    private void edit(User old){
        JTextField id=new JTextField(old==null?"":old.getId()),name=new JTextField(old==null?"":old.getFullName()),email=new JTextField(old==null?"":old.getEmail()),phone=new JTextField(old==null?"":old.getPhone()),address=new JTextField(old==null?"":old.getAddress()),extra=new JTextField(old==null?"":old.getExtraInfo());
        JPasswordField pass=new JPasswordField(); JComboBox<String> role=new JComboBox<>(new String[]{"ADMIN","EMPLOYEE","CUSTOMER"}); if(old!=null)role.setSelectedItem(old.getUserType());
        id.setEditable(old==null); role.setEnabled(old==null); Object[] fields={"ID",id,"Full name",name,"Email",email,"Phone",phone,"Address",address,"License / extra info",extra,"Role",role,"Password (required for new user; optional to keep current)",pass};
        if(JOptionPane.showConfirmDialog(this,fields,old==null?"Add User":"Update User",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try{
            String password=new String(pass.getPassword());
            if(old==null){if(password.isEmpty())throw new IllegalArgumentException("Password is required."); User u=User.create(role.getSelectedItem().toString(),id.getText(),name.getText(),email.getText(),phone.getText(),address.getText(),extra.getText(),password);users.add(u,session);}
            else {old.setFullName(name.getText());old.setEmail(email.getText());old.setPhone(phone.getText());old.setAddress(address.getText());old.setExtraInfo(extra.getText());old.changePassword(password);users.update(old,session);}
            refresh();
        }catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"User error",JOptionPane.ERROR_MESSAGE);}
    }
    private void delete(){User u=selected();if(u==null)return;if(u.getId().equals(session.getUserId())){JOptionPane.showMessageDialog(this,"You cannot delete your own active account.");return;}if(JOptionPane.showConfirmDialog(this,"Delete "+u.getFullName()+"?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try{users.delete(u.getId(),session);refresh();}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage());}}
    private void refresh(){model.setRowCount(0);for(User u:users.searchUsers(searchField.getText()))model.addRow(new Object[]{u.getId(),u.getFullName(),u.getEmail(),u.getPhone(),u.getUserType()});}
}
