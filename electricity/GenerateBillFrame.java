//GenerateBillFrame.java
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.io.*;

public class GenerateBillFrame extends JFrame {
    private JComboBox<String> cbCustomers;
    private JTextField tfPrev, tfCurrent, tfDueDays;
    private JTextArea taOutput;
    private java.util.List<Customer> customers;
    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE;

    public GenerateBillFrame() {
        setTitle("Generate Bill");
        setSize(620,500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        loadCustomers();
    }

    private void initUI() {
        JPanel top = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx=0; c.gridy=0; top.add(new JLabel("Select Customer:"), c);
        c.gridx=1; cbCustomers = new JComboBox<>(); cbCustomers.setPreferredSize(new Dimension(350,25)); top.add(cbCustomers, c);

        c.gridx=0; c.gridy=1; top.add(new JLabel("Previous Reading:"), c);
        c.gridx=1; tfPrev = new JTextField(12); tfPrev.setEditable(false); top.add(tfPrev, c);

        c.gridx=0; c.gridy=2; top.add(new JLabel("Current Reading:"), c);
        c.gridx=1; tfCurrent = new JTextField(12); top.add(tfCurrent, c);

        c.gridx=0; c.gridy=3; top.add(new JLabel("Due Days (e.g., 15):"), c);
        c.gridx=1; tfDueDays = new JTextField("15",8); top.add(tfDueDays, c);

        JButton btnCalc = new JButton("Calculate & Save Bill");
        JButton btnExport = new JButton("Export Last Bill to TXT");
        JButton btnClose = new JButton("Close");
        JPanel bp = new JPanel(); bp.add(btnCalc); bp.add(btnExport); bp.add(btnClose);
        c.gridx=0; c.gridy=4; c.gridwidth=2; top.add(bp, c);

        taOutput = new JTextArea(18,60); taOutput.setEditable(false);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(taOutput), BorderLayout.CENTER);

        cbCustomers.addActionListener(e -> onCustomerSelected());
        btnCalc.addActionListener(e -> onCalculateAndSave());
        btnExport.addActionListener(e -> onExport());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadCustomers() {
        customers = DataStorage.getAllCustomers();
        cbCustomers.removeAllItems();
        for (Customer c : customers) cbCustomers.addItem(c.getMeterNo() + " - " + c.getName());
        if (cbCustomers.getItemCount() > 0) cbCustomers.setSelectedIndex(0);
        onCustomerSelected();
    }

    private void onCustomerSelected() {
        int idx = cbCustomers.getSelectedIndex();
        if (idx < 0 || idx >= customers.size()) { tfPrev.setText(""); return; }
        Customer c = customers.get(idx);
        tfPrev.setText(String.valueOf(c.getPreviousReading()));
    }

    private void onCalculateAndSave() {
        int idx = cbCustomers.getSelectedIndex();
        if (idx < 0) { JOptionPane.showMessageDialog(this, "No customer selected."); return; }
        Customer c = customers.get(idx);
        int prev = c.getPreviousReading();
        int cur;
        try { cur = Integer.parseInt(tfCurrent.getText().trim()); if (cur < 0) throw new NumberFormatException(); }
        catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Invalid current reading."); return; }
        if (cur < prev) { JOptionPane.showMessageDialog(this, "Current reading cannot be less than previous."); return; }

        int units = cur - prev;
        // Billing slabs (customize if needed)
        double energy = computeEnergyCharge(units);
        double fixed = 50.0;
        double tax = energy * 0.05;
        LocalDate billDate = LocalDate.now();
        int dueDays = 15;
        try { dueDays = Integer.parseInt(tfDueDays.getText().trim()); if (dueDays < 1) dueDays = 15; } catch (Exception ex) { dueDays = 15; }
        LocalDate dueDate = billDate.plusDays(dueDays);

        double fine = 0.0; // when exporting/marking as paid later we can calculate if past due
        double total = energy + fixed + tax + fine;

        String billId = c.getMeterNo() + "-" + System.currentTimeMillis();
        Bill bill = new Bill(billId, c.getMeterNo(), c.getName(), billDate, dueDate, prev, cur, energy, fixed, tax, fine, total);

        try {
            DataStorage.addBill(bill);
            // update customer's previous reading to current reading
            c.setPreviousReading(cur);
            DataStorage.updateCustomer(c);
            taOutput.setText(bill.toPrintableString());
            JOptionPane.showMessageDialog(this, "Bill generated and saved. You can export the bill to a text file.");
            loadCustomers(); // refresh prev reading
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to save bill: " + ex.getMessage());
        }
    }

    private double computeEnergyCharge(int units) {
        double energy = 0;
        if (units <= 100) energy = units * 3.0;
        else if (units <= 300) energy = 100*3.0 + (units-100)*4.5;
        else energy = 100*3.0 + 200*4.5 + (units-300)*6.0;
        return energy;
    }

    private void onExport() {
        String text = taOutput.getText();
        if (text == null || text.trim().isEmpty()) { JOptionPane.showMessageDialog(this, "No bill to export. Generate a bill first."); return; }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("bill.txt"));
        int res = fc.showSaveDialog(this);
        if (res != JFileChooser.APPROVE_OPTION) return;
        java.io.File out = fc.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(out))) {
            pw.write(text);
            pw.flush();
            JOptionPane.showMessageDialog(this, "Bill exported to: " + out.getAbsolutePath());
        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }
}
