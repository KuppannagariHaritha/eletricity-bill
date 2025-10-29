//AddCustomerFrame.java
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddCustomerFrame extends JFrame {
    private JTextField tfMeter, tfName, tfAddress, tfPrevReading;
    private JButton btnSave, btnCancel;

    public AddCustomerFrame() {
        setTitle("Add New Customer");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0; c.gridy = 0; p.add(new JLabel("Meter No:"), c);
        c.gridx = 1; tfMeter = new JTextField(20); p.add(tfMeter, c);

        c.gridx = 0; c.gridy = 1; p.add(new JLabel("Name:"), c);
        c.gridx = 1; tfName = new JTextField(20); p.add(tfName, c);

        c.gridx = 0; c.gridy = 2; p.add(new JLabel("Address:"), c);
        c.gridx = 1; tfAddress = new JTextField(20); p.add(tfAddress, c);

        c.gridx = 0; c.gridy = 3; p.add(new JLabel("Previous Reading:"), c);
        c.gridx = 1; tfPrevReading = new JTextField(12); p.add(tfPrevReading, c);

        btnSave = new JButton("Save");
        btnCancel = new JButton("Cancel");
        JPanel btnPanel = new JPanel(); btnPanel.add(btnSave); btnPanel.add(btnCancel);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER; p.add(btnPanel, c);

        add(p);

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());
    }

    private void onSave() {
        String meter = tfMeter.getText().trim();
        String name = tfName.getText().trim();
        String addr = tfAddress.getText().trim();
        String prev = tfPrevReading.getText().trim();

        if (meter.isEmpty() || name.isEmpty() || prev.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Meter, Name and Previous Reading are required.");
            return;
        }
        int prevVal;
        try { prevVal = Integer.parseInt(prev); if (prevVal < 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Previous reading must be a non-negative integer.");
            return;
        }

        List<Customer> all = DataStorage.getAllCustomers();
        for (Customer c : all)
            if (c.getMeterNo().equals(meter)) {
                JOptionPane.showMessageDialog(this, "A customer with this Meter No already exists.");
                return;
            }

        Customer cust = new Customer(meter, name, addr, prevVal);
        try {
            DataStorage.addCustomer(cust);
            JOptionPane.showMessageDialog(this, "Customer added successfully.");
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving customer: " + ex.getMessage());
        }
    }
}