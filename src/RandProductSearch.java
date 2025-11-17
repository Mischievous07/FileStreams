import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch extends JFrame {

    private JTextField tfSearch;
    private JButton btnSearch, btnLoadFile;
    private JTable table;
    private DefaultTableModel model;
    private File file;

    public RandProductSearch() {
        super("Random Access Product Search");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 400);
        setLayout(null);

        JLabel lblFile = new JLabel("Select Random File:");
        lblFile.setBounds(10, 10, 150, 25);
        add(lblFile);

        btnLoadFile = new JButton("Load File");
        btnLoadFile.setBounds(160, 10, 120, 25);
        add(btnLoadFile);

        JLabel lblSearch = new JLabel("Enter Product Name:");
        lblSearch.setBounds(10, 50, 150, 25);
        add(lblSearch);

        tfSearch = new JTextField();
        tfSearch.setBounds(160, 50, 200, 25);
        add(tfSearch);

        btnSearch = new JButton("Search");
        btnSearch.setBounds(380, 50, 100, 25);
        add(btnSearch);

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Description", "Cost"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(10, 90, 760, 250);
        add(scrollPane);

        btnLoadFile.addActionListener(e -> loadFile());
        btnSearch.addActionListener(e -> searchProducts());

        setVisible(true);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(".");
        int choice = chooser.showOpenDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            file = chooser.getSelectedFile();
            JOptionPane.showMessageDialog(this, "File loaded: " + file.getName());
        }
    }

    private void searchProducts() {
        if (file == null) {
            JOptionPane.showMessageDialog(this, "Please load a Random Access File first.");
            return;
        }

        String searchTerm = tfSearch.getText().trim().toLowerCase();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a search term.");
            return;
        }

        model.setRowCount(0); // clear table

        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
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

                if (name.toLowerCase().contains(searchTerm)) {
                    model.addRow(new Object[]{id, name, desc, cost});
                }
            }

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new RandProductSearch();
    }
}
