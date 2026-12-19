import javax.swing.*;
import java.awt.*;

public class Gui {

    public static void main(String[] args) {

        // Connect the GUI to the Atm class
        Atm atm = new Atm();

        // Create the window
        JFrame frame = new JFrame("Boody Banque ATM");
        frame.setSize(400, 300);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(6, 1, 10, 10));

        // Create GUI components
        JLabel title = new JLabel(
            "BOODY BANQUE ATM",
            SwingConstants.CENTER
        );

        JLabel balanceLabel = new JLabel(
            "Balance: " + atm.getBalance() + " EGP",
            SwingConstants.CENTER
        );

        JTextField amountField = new JTextField();

        JButton depositButton = new JButton("Deposit");
        JButton withdrawButton = new JButton("Withdraw");
        JButton checkButton = new JButton("Check Balance");

        // Add components to the window
        frame.add(title);
        frame.add(balanceLabel);
        frame.add(amountField);
        frame.add(depositButton);
        frame.add(withdrawButton);
        frame.add(checkButton);

        // Deposit button
        depositButton.addActionListener(e -> {
            try {
                int amount = Integer.parseInt(amountField.getText());

                if (atm.deposit(amount)) {
                    balanceLabel.setText(
                        "Balance: " + atm.getBalance() + " EGP"
                    );

                    JOptionPane.showMessageDialog(
                        frame, "Deposit successful!"
                    );
                    amountField.setText("");
                } else {
                    JOptionPane.showMessageDialog(
                        frame, "Enter a positive amount!"
                    );
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame, "Please enter a valid number!"
                );
            }
        });

        // Withdraw button
        withdrawButton.addActionListener(e -> {
            try {
                int amount = Integer.parseInt(amountField.getText());

                if (atm.withdraw(amount)) {
                    balanceLabel.setText(
                        "Balance: " + atm.getBalance() + " EGP"
                    );

                    JOptionPane.showMessageDialog(
                        frame, "Withdrawal successful!"
                    );
                    amountField.setText("");
                } else {
                    JOptionPane.showMessageDialog(
                        frame,
                        "Invalid amount or insufficient balance!"
                    );
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame, "Please enter a valid number!"
                );
            }
        });

        // Check balance button
        checkButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                frame,
                "Your balance is " + atm.getBalance() + " EGP"
            );
        });

        // Display the window
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}