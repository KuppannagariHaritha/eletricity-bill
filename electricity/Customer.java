// Customer.java
import java.util.Objects;

public class Customer {
    private String meterNo;
    private String name;
    private String address;
    private int previousReading;

    public Customer(String meterNo, String name, String address, int previousReading) {
        this.meterNo = meterNo;
        this.name = name;
        this.address = address;
        this.previousReading = previousReading;
    }

    public String getMeterNo() { return meterNo; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public int getPreviousReading() { return previousReading; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setPreviousReading(int previousReading) { this.previousReading = previousReading; }

    public String toRecord() {
        String n = name == null ? "" : name.replace("|", " ");
        String a = address == null ? "" : address.replace("|", " ");
        return meterNo + "|" + n + "|" + a + "|" + previousReading;
    }

    public static Customer fromRecord(String line) {
        if (line == null) return null;
        String[] p = line.split("\\|");
        if (p.length < 4) return null;
        try {
            return new Customer(p[0], p[1], p[2], Integer.parseInt(p[3]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return meterNo + " - " + name + " (Prev: " + previousReading + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer c = (Customer)o;
        return Objects.equals(meterNo, c.meterNo);
    }

    @Override
    public int hashCode() { return Objects.hash(meterNo); }
}