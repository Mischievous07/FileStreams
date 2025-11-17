import java.nio.charset.StandardCharsets;

public class Product {
    private final String ID; // 6 characters fixed
    private String name;     // 35 characters fixed
    private String description; // 75 characters fixed
    private double cost;

    public static final int ID_LENGTH = 6;
    public static final int NAME_LENGTH = 35;
    public static final int DESC_LENGTH = 75;

    public Product(String ID, String name, String description, double cost) {
        this.ID = padString(ID, ID_LENGTH);
        this.name = padString(name, NAME_LENGTH);
        this.description = padString(description, DESC_LENGTH);
        this.cost = cost;
    }

    // Getters
    public String getID() { return ID.trim(); }
    public String getName() { return name.trim(); }
    public String getDescription() { return description.trim(); }
    public double getCost() { return cost; }

    // Setters (pad strings)
    public void setName(String name) { this.name = padString(name, NAME_LENGTH); }
    public void setDescription(String description) { this.description = padString(description, DESC_LENGTH); }
    public void setCost(double cost) { this.cost = cost; }

    // Padding utility
    private static String padString(String s, int length) {
        if (s.length() > length) return s.substring(0, length);
        return String.format("%-" + length + "s", s);
    }

    // Convert to bytes for RandomAccessFile
    public byte[] toBytes() {
        byte[] bytes = new byte[ID_LENGTH + NAME_LENGTH + DESC_LENGTH + 8]; // 8 bytes for double
        System.arraycopy(padString(ID, ID_LENGTH).getBytes(StandardCharsets.UTF_8), 0, bytes, 0, ID_LENGTH);
        System.arraycopy(padString(name, NAME_LENGTH).getBytes(StandardCharsets.UTF_8), 0, bytes, ID_LENGTH, NAME_LENGTH);
        System.arraycopy(padString(description, DESC_LENGTH).getBytes(StandardCharsets.UTF_8), 0, bytes, ID_LENGTH + NAME_LENGTH, DESC_LENGTH);

        // convert double to bytes
        long costLong = Double.doubleToLongBits(cost);
        for (int i = 0; i < 8; i++) {
            bytes[ID_LENGTH + NAME_LENGTH + DESC_LENGTH + i] = (byte) ((costLong >> (8 * (7 - i))) & 0xFF);
        }

        return bytes;
    }

    public static int getRecordSize() {
        return ID_LENGTH + NAME_LENGTH + DESC_LENGTH + 8; // 8 bytes for double
    }

    @Override
    public String toString() {
        return getID() + " | " + getName() + " | " + getDescription() + " | $" + getCost();
    }
}
