//ViewBillsFrame.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class ViewBillsFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private List<Bill> allBills;

    public ViewBillsFrame() {
        setTitle("View Bills History");
        setSize(900, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        loadData();
    }

    private void initUI() {
        model = new DefaultTableModel(
            new String[]{"Bill ID","Meter No","Name","Bill Date","Due Date","Units","Total","Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel p = new JPanel();
        JButton btnRefresh = new JButton("Refresh");
        JButton btnExport = new JButton("Export Selected to TXT");
        JButton btnCalcFine = new JButton("Calculate Fine (if overdue)");
        JButton btnClose = new JButton("Close");
        p.add(btnCalcFine); p.add(btnExport); p.add(btnRefresh); p.add(btnClose);
        add(p, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadData());
        btnExport.addActionListener(e -> onExportSelected());
        btnCalcFine.addActionListener(e -> onCalcFine());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadData() {
        allBills = DataStorage.getAllBills();
        model.setRowCount(0);
        for (Bill b : allBills) {
            String status = LocalDate.now().isAfter(b.getDueDate()) ? "Overdue" : "Due/OK";
            model.addRow(new Object[]{b.getBillId(), b.getMeterNo(), b.getCustomerName(),
                b.getBillDate().toString(), b.getDueDate().toString(), b.getUnits(), String.format("%.2f", b.getTotal()), status});
        }
    }

    private void onExportSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a bill to export."); return; }
        String billId = (String) model.getValueAt(row, 0);
        Bill b = allBills.stream().filter(x -> x.getBillId().equals(billId)).findFirst().orElse(null);
        if (b == null) return;
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("bill-" + billId + ".txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File out = fc.getSelectedFile();
        try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.FileWriter(out))) {
            pw.write(b.toPrintableString());
            pw.flush();
            JOptionPane.showMessageDialog(this, "Exported to " + out.getAbsolutePath());
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }

    private void onCalcFine() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a bill to calculate fine for."); return; }
        String billId = (String) model.getValueAt(row, 0);
        Bill b = allBills.stream().filter(x -> x.getBillId().equals(billId)).findFirst().orElse(null);
        if (b == null) return;
        LocalDate today = LocalDate.now();
        if (!today.isAfter(b.getDueDate())) {
            JOptionPane.showMessageDialog(this, "Bill is not overdue. No fine.");
            return;
        }
        long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(b.getDueDate(), today);
        double finePerDay = 5.0; // Rs 5 per day as fine (customize)
        double fine = daysOverdue * finePerDay;
        JOptionPane.showMessageDialog(this, "Days overdue: " + daysOverdue + "\nFine: Rs " + String.format("%.2f", fine));
    }
}
