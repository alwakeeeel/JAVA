import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportingFrame extends JFrame {
    private final JTextArea output = new JTextArea();

    public ReportingFrame(VehicleData vehicles, AppSession session) {
        requireAdmin(session);
        setTitle("Reports");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        output.setEditable(false);
        output.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JPanel buttons = new JPanel();
        JButton rentals = new JButton("Rental Report");
        JButton fleet = new JButton("Vehicle Report");
        JButton revenue = new JButton("Revenue Report");
        buttons.add(rentals);
        buttons.add(fleet);
        buttons.add(revenue);
        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        rentals.addActionListener(e -> showRentals(session, false));
        revenue.addActionListener(e -> showRentals(session, true));
        fleet.addActionListener(e -> {
            output.setText("");
            try {
                String[] statuses = {"Available", "Rented", "Under Maintenance", "Unavailable"};
                for (String status : statuses) {
                    List<Vehicle> rows = vehicleReport(session, vehicles.getVehicles(), status);
                    output.append("\n" + status + " (" + rows.size() + ")\n");
                    for (Vehicle v : rows)
                        output.append(v.getId() + " | " + v.getBrand() + " | " + v.getModel() + " | " + v.getStatus() + "\n");
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
    }

    private void showRentals(AppSession session, boolean revenue) {
        output.setText("");
        JTextField from = new JTextField(), to = new JTextField();
        JTextField customer = new JTextField(), vehicle = new JTextField();
        Object[] fields = revenue ? new Object[]{"From (YYYY-MM-DD)", from, "To", to}
                : new Object[]{"From (optional)", from, "To (optional)", to, "Customer ID (optional)", customer, "Vehicle ID (optional)", vehicle};
        if (JOptionPane.showConfirmDialog(this, fields, "Dates: YYYY-MM-DD", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            List<String[]> rows = rentalReport(session, "data/rentals.txt", date(from.getText()), date(to.getText()), customer.getText().trim(), vehicle.getText().trim(), revenue);
            if (revenue) output.setText(String.format("Total revenue: %.2f\n", totalRevenue(rows)));
            else output.setText("ID | Customer | Vehicle | Start | Return | Daily price | Cost | Status\n");
            if (!revenue) for (String[] row : rows) output.append(String.join(" | ", row) + "\n");
            output.append("\nMatching rentals: " + rows.size());
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
    }

    static List<Vehicle> vehicleReport(AppSession session, List<Vehicle> all, String status) {
        requireAdmin(session);
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : all) {
            if (status.equals("All") || status.equalsIgnoreCase(v.getStatus()) ||
                    (status.equals("Unavailable") && !v.getStatus().equalsIgnoreCase("Available"))) result.add(v);
        }
        return result;
    }

    static List<String[]> rentalReport(AppSession session, String file, LocalDate from, LocalDate to,
                                      String customer, String vehicle, boolean revenue) throws IOException {
        requireAdmin(session);
        if (revenue && (from == null || to == null)) throw new IllegalArgumentException("Enter both dates.");
        if (from != null && to != null && from.isAfter(to)) throw new IllegalArgumentException("Invalid date range.");
        List<String[]> rows = new ArrayList<>();
        if (!java.nio.file.Files.exists(java.nio.file.Paths.get(file))) return rows;   // no rentals recorded yet
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("\t", -1);
                if (p.length != 8 && p.length != 9) throw new IOException("Invalid rental record.");
                p[1] = User.dec(p[1]);
                p[2] = User.dec(p[2]);
                LocalDate start = LocalDate.parse(p[3]);
                if (from != null && start.isBefore(from)) continue;
                if (to != null && start.isAfter(to)) continue;
                if (!customer.isEmpty() && !customer.equalsIgnoreCase(p[1])) continue;
                if (!vehicle.isEmpty() && !vehicle.equalsIgnoreCase(p[2])) continue;
                if (revenue && !p[7].equals("COMPLETED")) continue;
                double cost = Double.parseDouble(p[6]);
                if (!Double.isFinite(cost) || cost < 0) throw new IOException("Invalid rental cost.");
                rows.add(p);
            }
        }
        return rows;
    }

    static double totalRevenue(List<String[]> rows) {
        double total = 0;
        for (String[] row : rows) total += Double.parseDouble(row[6]);
        return total;
    }

    private LocalDate date(String text) {
        return text.trim().isEmpty() ? null : LocalDate.parse(text.trim());
    }

    private static void requireAdmin(AppSession session) {
        if (session == null || !session.isAdmin()) throw new SecurityException("Admin access only.");
    }
}
