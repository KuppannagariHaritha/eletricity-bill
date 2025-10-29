//UpdateCustomerFrame.java
import javax.swing.*;
import java.awt.*;

public class UpdateCustomerFrame extends JFrame {
    private Customer customer;
    private JTextField tfName, tfAddress, tfPrev;

    public UpdateCustomerFrame(Customer c) {
        this.customer = c;
        setTitle("Update Customer - " + c.getMeterNo());
        setSize(420,220);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints cst = new GridBagConstraints();
        cst.insets = new Insets(6,6,6,6);
        cst.anchor = GridBagConstraints.WEST;

        cst.gridx=0; cst.gridy=0; p.add(new JLabel("Meter No:"), cst);
        cst.gridx=1; p.add(new JLabel(customer.getMeterNo()), cst);

        cst.gridx=0; cst.gridy=1; p.add(new JLabel("Name:"), cst);
        cst.gridx=1; tfName = new JTextField(customer.getName(), 20); p.add(tfName, cst);

        cst.gridx=0; cst.gridy=2; p.add(new JLabel("Address:"), cst);
        cst.gridx=1; tfAddress = new JTextField(customer.getAddress(), 20); p.add(tfAddress, cst);

        cst.gridx=0; cst.gridy=3; p.add(new JLabel("Previous Reading:"), cst);
        cst.gridx=1; tfPrev = new JTextField(String.valueOf(customer.getPreviousReading()), 12); p.add(tfPrev, cst);

        JButton btnSave = new JButton("Save"), btnCancel = new JButton("Cancel");
        JPanel bp = new JPanel(); bp.add(btnSave); bp.add(btnCancel);
        cst.gridx=0; cst.gridy=4; cst.gridwidth=2; p.add(bp, cst);

        add(p);

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());
    }

    private void onSave() {
        String name = tfName.getText().trim();
        String addr = tfAddress.getText().trim();
        String prevS = tfPrev.getText().trim();
        if (name.isEmpty() || prevS.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Previous reading required.");
            return;
        }
        int prev;
        try { prev = Integer.parseInt(prevS); if (prev < 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid previous reading."); return; }

        customer.setName(name);
        customer.setAddress(addr);
        customer.setPreviousReading(prev);
        boolean ok = DataStorage.updateCustomer(customer);
        if (ok) { JOptionPane.showMessageDialog(this, "Updated."); dispose(); }
        else JOptionPane.showMessageDialog(this, "Update failed.");
    }
}