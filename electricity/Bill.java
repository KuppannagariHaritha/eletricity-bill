//Bill.java
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Bill {
    private String billId;       // unique id (e.g., meterNo + timestamp)
    private String meterNo;
    private String customerName;
    private LocalDate billDate;  // date when bill is generated
    private LocalDate dueDate;   // payment due date
    private int previousReading;
    private int currentReading;
    private int units;
    private double energyCharge;
    private double fixedCharge;
    private double tax;
    private double fine;         // late fine (if paid after dueDate)
    private double total;

    private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE;

    public Bill(String billId, String meterNo, String customerName,
                LocalDate billDate, LocalDate dueDate,
                int previousReading, int currentReading,
                double energyCharge, double fixedCharge, double tax,
                double fine, double total) {
        this.billId = billId;
        this.meterNo = meterNo;
        this.customerName = customerName;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.previousReading = previousReading;
        this.currentReading = currentReading;
        this.units = currentReading - previousReading;
        this.energyCharge = energyCharge;
        this.fixedCharge = fixedCharge;
        this.tax = tax;
        this.fine = fine;
        this.total = total;
    }

    public String getBillId() { return billId; }
    public String getMeterNo() { return meterNo; }
    public String getCustomerName() { return customerName; }
    public LocalDate getBillDate() { return billDate; }
    public LocalDate getDueDate() { return dueDate; }
    public int getUnits() { return units; }
    public double getTotal() { return total; }

    public String toRecord() {
        // pipe-separated; dates as ISO
        return billId + "|" + meterNo + "|" + customerName.replace("|"," ") + "|"
            + billDate.format(F) + "|" + dueDate.format(F) + "|" + previousReading + "|"
            + currentReading + "|" + units + "|" + energyCharge + "|" + fixedCharge + "|"
            + tax + "|" + fine + "|" + total;
    }

    public static Bill fromRecord(String line) {
        if (line == null) return null;
        String[] p = line.split("\\|");
        if (p.length < 13) return null;
        try {
            String id = p[0];
            String meter = p[1];
            String name = p[2];
            LocalDate bDate = LocalDate.parse(p[3]);
            LocalDate dDate = LocalDate.parse(p[4]);
            int prev = Integer.parseInt(p[5]);
            int cur = Integer.parseInt(p[6]);
            double energy = Double.parseDouble(p[8]);
            double fixed = Double.parseDouble(p[9]);
            double tax = Double.parseDouble(p[10]);
            double fine = Double.parseDouble(p[11]);
            double total = Double.parseDouble(p[12]);
            return new Bill(id, meter, name, bDate, dDate, prev, cur, energy, fixed, tax, fine, total);
        } catch (Exception e) {
            return null;
        }
    }

    public String toPrintableString() {
        StringBuilder sb = new StringBuilder();
        sb.append("---------- Electricity Bill ----------\n");
        sb.append("Bill ID: ").append(billId).append("\n");
        sb.append("Meter No: ").append(meterNo).append("\n");
        sb.append("Name: ").append(customerName).append("\n");
        sb.append("Bill Date: ").append(billDate.format(F)).append("\n");
        sb.append("Due Date: ").append(dueDate.format(F)).append("\n");
        sb.append("Previous Reading: ").append(previousReading).append("\n");
        sb.append("Current Reading: ").append(currentReading).append("\n");
        sb.append("Units Consumed: ").append(units).append("\n");
        sb.append(String.format("Energy Charge: Rs %.2f\n", energyCharge));
        sb.append(String.format("Fixed Charge: Rs %.2f\n", fixedCharge));
        sb.append(String.format("Tax: Rs %.2f\n", tax));
        sb.append(String.format("Late Fine: Rs %.2f\n", fine));
        sb.append(String.format("Total Payable: Rs %.2f\n", total));
        sb.append("--------------------------------------\n");
        return sb.toString();
    }
}