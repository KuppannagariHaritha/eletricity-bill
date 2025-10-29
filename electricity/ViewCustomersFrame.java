//ViewCustomerFrame.java
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ViewCustomersFrame extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private List<Customer> allCustomers;  // Fixed: use java.util.List directly

    public ViewCustomersFrame() {
        setTitle("View / Search / Sort Customers");
        setSize(800, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        initUI();
        loadData();
    }

    private void initUI() {
        // Define table model
        model = new DefaultTableModel(new String[]{"Meter No", "Name", "Address", "Previous Reading"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // Table not editable directly
            }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- Top panel for controls -----
        JPanel top = new JPanel();
        top.add(new JLabel("Search:"));
        JTextField tfSearch = new JTextField(18);
        top.add(tfSearch);
        JButton btnSearch = new JButton("Go");
        top.add(btnSearch);

        top.add(new JLabel("Sort by:"));
        String[] sorts = {"None", "Name (A-Z)", "Units (Asc)", "Units (Desc)"};
        JComboBox<String> cbSort = new JComboBox<>(sorts);
        top.add(cbSort);

        JButton btnRefresh = new JButton("Refresh");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnUpdate = new JButton("Update Selected");
        top.add(btnUpdate);
        top.add(btnDelete);
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);

        // ----- Button Actions -----
        btnRefresh.addActionListener(e -> loadData());

        btnDelete.addActionListener(e -> onDelete());

        btnUpdate.addActionListener(e -> onUpdate());

        // 🔍 Search Functionality
        btnSearch.addActionListener(e -> {
            String q = tfSearch.getText().trim().toLowerCase();
            if (q.isEmpty()) {
                loadData();
                return;
            }
            List<Customer> filtered = allCustomers.stream()
                    .filter(c -> c.getMeterNo().toLowerCase().contains(q) ||
                                 c.getName().toLowerCase().contains(q))
                    .collect(Collectors.toList());
            populateTable(filtered);
        });

        // 🔽 Sorting Functionality
        cbSort.addActionListener(e -> {
            String selected = (String) cbSort.getSelectedItem();
            List<Customer> sortedList = new ArrayList<>(allCustomers);

            switch (Objects.requireNonNull(selected)) {
                case "Name (A-Z)" -> sortedList.sort(Comparator.comparing(Customer::getName, String.CASE_INSENSITIVE_ORDER));
                case "Units (Asc)" -> sortedList.sort(Comparator.comparingInt(Customer::getPreviousReading));
                case "Units (Desc)" -> sortedList.sort(Comparator.comparingInt(Customer::getPreviousReading).reversed());
                default -> { /* None */ }
            }
            populateTable(sortedList);
        });
    }

    // Load all customers
    private void loadData() {
        allCustomers = DataStorage.getAllCustomers(); // Must return List<Customer>
        populateTable(allCustomers);
    }

    // Populate JTable with given list
    private void populateTable(List<Customer> list) {
        model.setRowCount(0); // Clear table
        for (Customer c : list) {
            model.addRow(new Object[]{
                    c.getMeterNo(),
                    c.getName(),
                    c.getAddress(),
                    c.getPreviousReading()
            });
        }
    }

    // Delete customer
    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to delete.");
            return;
        }

        String meter = (String) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete customer " + meter + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = DataStorage.deleteCustomer(meter);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Customer deleted successfully.");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Error: Could not delete customer.");
        }
    }

    // Update customer
    private void onUpdate() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row to update.");
            return;
        }

        String meter = (String) model.getValueAt(row, 0);
        Customer selectedCustomer = allCustomers.stream()
                .filter(c -> c.getMeterNo().equals(meter))
                .findFirst()
                .orElse(null);

        if (selectedCustomer != null) {
            UpdateCustomerFrame updateFrame = new UpdateCustomerFrame(selectedCustomer);
            updateFrame.setVisible(true);

            updateFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    loadData(); // Refresh after update
                }
            });
        }
    }

    // Main method for standalone testing
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ViewCustomersFrame().setVisible(true));
    }
}
