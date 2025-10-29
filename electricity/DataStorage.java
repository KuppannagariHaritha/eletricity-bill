import java.io.*;
import java.util.*;
import java.time.LocalDate;

public class DataStorage {
    private static final String CUSTOMERS_FILE = "customers.csv";
    private static final String BILLS_FILE = "bills.csv";

    // --- Customers ---
    public static synchronized void addCustomer(Customer c) throws IOException {
        File f = new File(CUSTOMERS_FILE);
        if (!f.exists()) f.createNewFile();
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(f, true)))) {
            pw.println(c.toRecord());
        }
    }

    public static synchronized List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        File f = new File(CUSTOMERS_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Customer c = Customer.fromRecord(line);
                if (c != null) list.add(c);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static synchronized boolean updateCustomer(Customer updated) {
        List<Customer> all = getAllCustomers();
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getMeterNo().equals(updated.getMeterNo())) {
                all.set(i, updated);
                found = true;
                break;
            }
        }
        if (!found) return false;
        return writeAllCustomers(all);
    }

    public static synchronized boolean deleteCustomer(String meterNo) {
        List<Customer> all = getAllCustomers();
        boolean removed = all.removeIf(c -> c.getMeterNo().equals(meterNo));
        if (!removed) return false;
        return writeAllCustomers(all);
    }

    private static boolean writeAllCustomers(List<Customer> all) {
        File f = new File(CUSTOMERS_FILE);
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(f, false)))) {
            for (Customer c : all) pw.println(c.toRecord());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- Bills ---
    public static synchronized void addBill(Bill b) throws IOException {
        File f = new File(BILLS_FILE);
        if (!f.exists()) f.createNewFile();
        try (PrintWriter pw = new PrintWriter(new BufferedWriter(new FileWriter(f, true)))) {
            pw.println(b.toRecord());
        }
    }

    public static synchronized List<Bill> getAllBills() {
        List<Bill> list = new ArrayList<>();
        File f = new File(BILLS_FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Bill b = Bill.fromRecord(line);
                if (b != null) list.add(b);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static synchronized List<Bill> getBillsForMeter(String meterNo) {
        List<Bill> result = new ArrayList<>();
        for (Bill b : getAllBills()) if (b.getMeterNo().equals(meterNo)) result.add(b);
        return result;
    }
}