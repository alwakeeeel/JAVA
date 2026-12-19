import javax.swing.*;
import java.awt.Component;

public class AuthService {
    private final UserManager users;

    public AuthService(UserManager users) {
        this.users = users;
    }

    public AppSession login(String id, String password) {
        User user = users.findById(id);
        if (user == null || !user.verifyPassword(password)) return null;
        return new AppSession(user.getId(), user.getFullName(), user.getUserType().toUpperCase(java.util.Locale.ROOT));
    }

    public void logout(AppSession session) {
        session.logout();
    }

    public void showProfile(Component parent, AppSession session, JLabel signedIn) {
        try {
            User user = users.getOwnProfile(session);
            JTextField name = new JTextField(user.getFullName());
            JTextField email = new JTextField(user.getEmail());
            JTextField phone = new JTextField(user.getPhone());
            JTextField address = new JTextField(user.getAddress());
            JTextField extra = new JTextField(user.getExtraInfo());
            extra.setEditable(user instanceof Customer);
            JPasswordField password = new JPasswordField();
            Object[] fields = {"ID: " + user.getId(), "Role: " + user.getRoleTitle(), "Permissions: " + user.describePermissions(),
                    "Name", name, "Email", email, "Phone", phone, "Address", address,
                    "License / Job title / Account type", extra, "New password (optional)", password};
            if (JOptionPane.showConfirmDialog(parent, fields, "My Profile", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            users.updateOwnProfile(session, name.getText(), email.getText(), phone.getText(), address.getText(), extra.getText(), new String(password.getPassword()));
            signedIn.setText("Logged in as: " + session.getDisplayName() + " - " + session.getRole());
            JOptionPane.showMessageDialog(parent, "Profile saved.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, e.getMessage());
        }
    }
}
