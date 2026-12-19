import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class VehicleAdminFrame extends JFrame {
    private final VehicleAdminManager vehicleManager;
    private final VehicleTypeManager typeManager;
    private final AppSession session;

    private final DefaultTableModel vehicleModel = new DefaultTableModel(
            new String[]{"Vehicle ID", "Brand", "Model", "Year", "Type", "Daily Price", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable vehicleTable = new JTable(vehicleModel);
    private final JTextField idField = new JTextField(8);
    private final JTextField brandField = new JTextField(8);
    private final JTextField modelField = new JTextField(8);
    private final JTextField yearField = new JTextField(6);
    private final JTextField priceField = new JTextField(8);
    private final JComboBox<String> typeBox = new JComboBox<>();
    private final JTextField searchField = new JTextField(14);

    private final DefaultTableModel typeModel = new DefaultTableModel(
            new String[]{"Type Name", "Description", "Vehicles Using It"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable typeTable = new JTable(typeModel);
    private final JTextField typeNameField = new JTextField(14);
    private final JTextField typeDescField = new JTextField(24);

    public VehicleAdminFrame(VehicleAdminManager vehicleManager, VehicleTypeManager typeManager, AppSession session) {
        this.vehicleManager = vehicleManager;
        this.typeManager = typeManager;
        this.session = session;

        setTitle("Car Rental System | Vehicle & Vehicle Type Administration");
        setSize(1050, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("VEHICLE & VEHICLE TYPE ADMINISTRATION  |  Signed in: "
                + session.getDisplayName() + " (" + session.getRole() + ")");
        title.setOpaque(true);
        title.setBackground(new Color(22, 35, 55));
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Vehicles", buildVehiclesTab());
        tabs.addTab("Vehicle Types", buildTypesTab());
        add(tabs, BorderLayout.CENTER);

        reloadTypeBox();
        showVehicles(vehicleManager.listVehicles());
        showTypes();
    }

    private JPanel buildVehiclesTab() {
        JPanel form = new JPanel(new GridLayout(2, 6, 8, 8));
        form.add(new JLabel("Vehicle ID"));   form.add(idField);
        form.add(new JLabel("Brand"));        form.add(brandField);
        form.add(new JLabel("Model"));        form.add(modelField);
        form.add(new JLabel("Year"));         form.add(yearField);
        form.add(new JLabel("Daily price"));  form.add(priceField);
        form.add(new JLabel("Type"));         form.add(typeBox);

        JButton add = new JButton("Add"), update = new JButton("Update"),
                delete = new JButton("Delete"), clear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);

        
        JButton search = new JButton("Search"), showAll = new JButton("Show All");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search (ID / brand / model / year / type):"));
        searchBar.add(searchField); searchBar.add(search); searchBar.add(showAll);

        JPanel top = new JPanel(new BorderLayout(6, 6));
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.CENTER);
        top.add(searchBar, BorderLayout.SOUTH);

        vehicleTable.setRowHeight(26);
        vehicleTable.setAutoCreateRowSorter(true);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        
        add.addActionListener(e -> onAddVehicle());
        update.addActionListener(e -> onUpdateVehicle());
        delete.addActionListener(e -> onDeleteVehicle());
        clear.addActionListener(e -> clearVehicleForm());
        search.addActionListener(e -> showVehicles(vehicleManager.searchVehicles(searchField.getText())));
        showAll.addActionListener(e -> { searchField.setText(""); showVehicles(vehicleManager.listVehicles()); });
        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillVehicleForm();
        });
        return panel;
    }

    private void onAddVehicle() {
        try {
            vehicleManager.addVehicle(session, idField.getText(), brandField.getText(), modelField.getText(),
                    yearField.getText(), priceField.getText(), (String) typeBox.getSelectedItem());
            showVehicles(vehicleManager.listVehicles());
            clearVehicleForm();
            info("Vehicle added successfully.");
        } catch (Exception ex) { error(ex); }
    }

    private void onUpdateVehicle() {
        if (vehicleTable.getSelectedRow() < 0) { info("Select a vehicle from the table first."); return; }
        try {
            vehicleManager.updateVehicle(session, idField.getText(), brandField.getText(), modelField.getText(),
                    yearField.getText(), priceField.getText(), (String) typeBox.getSelectedItem());
            showVehicles(vehicleManager.listVehicles());
            clearVehicleForm();
            info("Vehicle updated successfully.");
        } catch (Exception ex) { error(ex); }
    }

    private void onDeleteVehicle() {
        if (vehicleTable.getSelectedRow() < 0) { info("Select a vehicle from the table first."); return; }
        String id = idField.getText();
        int answer = JOptionPane.showConfirmDialog(this, "Delete vehicle " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            vehicleManager.deleteVehicle(session, id);
            showVehicles(vehicleManager.listVehicles());
            clearVehicleForm();
            info("Vehicle deleted.");
        } catch (Exception ex) { error(ex); }
    }

    private void fillVehicleForm() {
        int row = vehicleTable.getSelectedRow();
        if (row < 0) return;
        int r = vehicleTable.convertRowIndexToModel(row);
        idField.setText(vehicleModel.getValueAt(r, 0).toString());
        brandField.setText(vehicleModel.getValueAt(r, 1).toString());
        modelField.setText(vehicleModel.getValueAt(r, 2).toString());
        yearField.setText(vehicleModel.getValueAt(r, 3).toString());
        typeBox.setSelectedItem(vehicleModel.getValueAt(r, 4).toString());
        priceField.setText(vehicleModel.getValueAt(r, 5).toString());
        idField.setEditable(false);
    }

    private void clearVehicleForm() {
        vehicleTable.clearSelection();
        idField.setText(""); brandField.setText(""); modelField.setText("");
        yearField.setText(""); priceField.setText("");
        idField.setEditable(true);
        if (typeBox.getItemCount() > 0) typeBox.setSelectedIndex(0);
    }

    private void showVehicles(List<Vehicle> list) {
        vehicleModel.setRowCount(0);
        for (Vehicle v : list)
            vehicleModel.addRow(new Object[]{v.getId(), v.getBrand(), v.getModel(), v.getYear(),
                    v.getType(), v.getDailyPrice(), v.getStatus()});
    }

    private void reloadTypeBox() {
        Object selected = typeBox.getSelectedItem();
        typeBox.removeAllItems();
        for (VehicleType t : typeManager.listTypes()) typeBox.addItem(t.getName());
        if (selected != null) typeBox.setSelectedItem(selected);
    }

    private JPanel buildTypesTab() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Type name")); form.add(typeNameField);
        form.add(new JLabel("Description")); form.add(typeDescField);

        JButton add = new JButton("Add"), update = new JButton("Update"),
                delete = new JButton("Delete"), clear = new JButton("Clear");
        form.add(add); form.add(update); form.add(delete); form.add(clear);

        typeTable.setRowHeight(26);
        typeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(typeTable), BorderLayout.CENTER);

        add.addActionListener(e -> onAddType());
        update.addActionListener(e -> onUpdateType());
        delete.addActionListener(e -> onDeleteType());
        clear.addActionListener(e -> clearTypeForm());
        typeTable.getSelectionModel().addListSelectionListener(e -> {
            int row = typeTable.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                typeNameField.setText(typeModel.getValueAt(row, 0).toString());
                typeDescField.setText(typeModel.getValueAt(row, 1).toString());
            }
        });
        return panel;
    }

    private void onAddType() {
        try {
            typeManager.addType(session, typeNameField.getText(), typeDescField.getText());
            afterTypeChange();
            info("Vehicle type added.");
        } catch (Exception ex) { error(ex); }
    }

    private void onUpdateType() {
        int row = typeTable.getSelectedRow();
        if (row < 0) { info("Select a type from the table first."); return; }
        String oldName = typeModel.getValueAt(row, 0).toString();
        try {
            typeManager.updateType(session, oldName, typeNameField.getText(), typeDescField.getText());
            afterTypeChange();
            showVehicles(vehicleManager.listVehicles());
            info("Vehicle type updated.");
        } catch (Exception ex) { error(ex); }
    }

    private void onDeleteType() {
        int row = typeTable.getSelectedRow();
        if (row < 0) { info("Select a type from the table first."); return; }
        String name = typeModel.getValueAt(row, 0).toString();
        int answer = JOptionPane.showConfirmDialog(this, "Delete vehicle type \"" + name + "\"?",
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            typeManager.deleteType(session, name);
            afterTypeChange();
            info("Vehicle type deleted.");
        } catch (Exception ex) { error(ex); }
    }

    private void afterTypeChange() {
        showTypes();
        reloadTypeBox();
        clearTypeForm();
    }

    private void clearTypeForm() {
        typeTable.clearSelection();
        typeNameField.setText("");
        typeDescField.setText("");
    }

    private void showTypes() {
        typeModel.setRowCount(0);
        for (VehicleType t : typeManager.listTypes())
            typeModel.addRow(new Object[]{t.getName(), t.getDescription(), typeManager.vehiclesUsing(t.getName())});
    }

    
    private void info(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Operation failed", JOptionPane.ERROR_MESSAGE);
    }
}