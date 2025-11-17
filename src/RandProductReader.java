import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductReader extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    public RandProductReader() {
        super("Random Access Product Reader");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 400);

        // Table setup
        model = new DefaultTableModel(new Object[]{"ID", "Name", "Description", "Cost"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table));

        // Load file button
        JButton btnLoad = new JButton("Load Random Access File");
        add(btnLoad, "South");

        btnLoad.addActionListener(e -> loadFile());

        setVisible(true);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(".");
        int choice = chooser.showOpenDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            model.setRowCount(0); // clear table
            long numRecords = raf.length() / Product.getRecordSize();

            for (int i = 0; i < numRecords; i++) {
                raf.seek(i * Product.getRecordSize());

                byte[] idBytes = new byte[Product.ID_LENGTH];
                byte[] nameBytes = new byte[Product.NAME_LENGTH];
                byte[] descBytes = new byte[Product.DESC_LENGTH];
                byte[] costBytes = new byte[8];

                raf.readFully(idBytes);
                raf.readFully(nameBytes);
                raf.readFully(descBytes);
                raf.readFully(costBytes);

                String id = new String(idBytes).trim();
                String name = new String(nameBytes).trim();
                String desc = new String(descBytes).trim();

                long costLong = 0;
                for (int j = 0; j < 8; j++) {
                    costLong = (costLong << 8) | (costBytes[j] & 0xFF);
                }
                double cost = Double.longBitsToDouble(costLong);

                model.addRow(new Object[]{id, name, desc, cost});
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new RandProductReader();
    }
}
