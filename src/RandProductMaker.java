import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class RandProductMaker extends JFrame {
    private JTextField tfID, tfName, tfDesc, tfCost, tfCount;
    private JButton btnAdd;
    private RandomAccessFile raf;
    private BufferedWriter txtWriter;
    private int recordCount = 0;

    public RandProductMaker() {
        super("Random Product Maker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);
        setLayout(new GridLayout(6, 2));

        // Fields
        add(new JLabel("ID (6 chars):"));
        tfID = new JTextField();
        add(tfID);

        add(new JLabel("Name (35 chars):"));
        tfName = new JTextField();
        add(tfName);

        add(new JLabel("Description (75 chars):"));
        tfDesc = new JTextField();
        add(tfDesc);

        add(new JLabel("Cost:"));
        tfCost = new JTextField();
        add(tfCost);

        add(new JLabel("Record Count:"));
        tfCount = new JTextField("0");
        tfCount.setEditable(false);
        add(tfCount);

        btnAdd = new JButton("Add Product");
        add(btnAdd);

        // Button action
        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addProduct();
            }
        });

        try {
            // Random access file
            raf = new RandomAccessFile("products.dat", "rw");
            // Text file (append mode)
            txtWriter = new BufferedWriter(new FileWriter("products.txt", true));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(RandProductMaker.this, "Error opening file: " + ex.getMessage());
        }

        setVisible(true);
    }

    private void addProduct() {
        String id = tfID.getText().trim();
        String name = tfName.getText().trim();
        String desc = tfDesc.getText().trim();
        double cost;

        // Validation
        if (id.length() != 6) {
            JOptionPane.showMessageDialog(this, "ID must be exactly 6 characters.");
            return;
        }
        if (name.isEmpty() || name.length() > 35) {
            JOptionPane.showMessageDialog(this, "Name must be 1-35 characters.");
            return;
        }
        if (desc.isEmpty() || desc.length() > 75) {
            JOptionPane.showMessageDialog(this, "Description must be 1-75 characters.");
            return;
        }
        try {
            cost = Double.parseDouble(tfCost.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid cost.");
            return;
        }

        Product p = new Product(id, name, desc, cost);

        try {
            // Write to RandomAccessFile
            raf.seek(recordCount * Product.getRecordSize());
            raf.write(p.toBytes());

            // Write to readable text file
            txtWriter.write(String.format("%-6s %-35s %-75s $%.2f%n",
                    p.getID(), p.getName(), p.getDescription(), p.getCost()));
            txtWriter.flush();

            // Update count and clear fields
            recordCount++;
            tfCount.setText(String.valueOf(recordCount));
            tfID.setText("");
            tfName.setText("");
            tfDesc.setText("");
            tfCost.setText("");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error writing to file: " + e.getMessage());
        }
    }

    // Close files when the program exits
    @Override
    public void dispose() {
        try {
            if (raf != null) raf.close();
            if (txtWriter != null) txtWriter.close();
        } catch (IOException e) {
            System.out.println("Error closing files: " + e.getMessage());
        }
        super.dispose();
    }

    public static void main(String[] args) {
        new RandProductMaker();
    }
}
