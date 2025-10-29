//ElectricityBillingApp.java
import javax.swing.*;
import java.awt.*;

public class ElectricityBillingApp extends JFrame {
    public ElectricityBillingApp() {
        setTitle("Electricity Billing System - Dashboard");
        setSize(600,280);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initUI();
    }

    private void initUI() {
        JPanel p = new JPanel(new GridLayout(2,4,12,12));
        p.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JButton btnAdd = new JButton("Add Customer");
        JButton btnView = new JButton("View Customers");
        JButton btnGenerate = new JButton("Generate Bill");
        JButton btnViewBills = new JButton("View Bills");
        JButton btnExit = new JButton("Exit");
        JButton btnUpdate = new JButton("Update Customer");
        JButton btnDelete = new JButton("Delete Customer");
        JButton btnDummy = new JButton("About");

        p.add(btnAdd); p.add(btnView); p.add(btnGenerate); p.add(btnViewBills);
        p.add(btnUpdate); p.add(btnDelete); p.add(btnDummy); p.add(btnExit);

        add(p);

        btnAdd.addActionListener(e -> new AddCustomerFrame().setVisible(true));
        btnView.addActionListener(e -> new ViewCustomersFrame().setVisible(true));
        btnGenerate.addActionListener(e -> new GenerateBillFrame().setVisible(true));
        btnViewBills.addActionListener(e -> new ViewBillsFrame().setVisible(true));
        btnUpdate.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "To update a customer, open 'View Customers' then select a row and click Update.");
            new ViewCustomersFrame().setVisible(true);
        });
        btnDelete.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "To delete a customer, open 'View Customers' then select a row and click Delete.");
            new ViewCustomersFrame().setVisible(true);
        });
        btnDummy.addActionListener(e -> JOptionPane.showMessageDialog(this, "Electricity Billing System\nBy: Your Name\nFeatures: Add/View/Update/Delete, Generate/View Bills, Export, Fine calc."));
        btnExit.addActionListener(e -> System.exit(0));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ElectricityBillingApp().setVisible(true));
    }
}
