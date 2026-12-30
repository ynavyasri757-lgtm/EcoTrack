import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class EcoTrackDashboard extends JFrame {
    private final BinManager manager = new BinManager();
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel statsLabel = new JLabel();

    public EcoTrackDashboard() {
        super("EcoTrack Dashboard - Smart Waste Management");
        loadSampleData();

        String[] columns = {"Bin ID", "Location", "Area", "Type", "Capacity (kg)", "Fill %", "Waste (kg)", "Status"};
        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                String status = String.valueOf(t.getValueAt(row, 7));
                if (status.contains("ALERT")) c.setBackground(new Color(255, 205, 210));
                else if (status.contains("Half")) c.setBackground(new Color(255, 243, 205));
                else c.setBackground(new Color(220, 245, 220));
                c.setForeground(Color.BLACK);
                return c;
            }
        });

        JLabel title = new JLabel("EcoTrack: Smart Waste Management Dashboard", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JButton sensorButton = new JButton("Simulate Sensor Reading");
        JButton collectButton = new JButton("Collect Selected Bin");
        JButton refreshButton = new JButton("Refresh");

        sensorButton.addActionListener(e -> simulateSensor());
        collectButton.addActionListener(e -> collectSelected());
        refreshButton.addActionListener(e -> refreshTable());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(sensorButton);
        buttonPanel.add(collectButton);
        buttonPanel.add(refreshButton);

        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        statsLabel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttonPanel, BorderLayout.NORTH);
        bottom.add(statsLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        refreshTable();
        setSize(1050, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void loadSampleData() {
        try {
            manager.addBin(new OrganicBin("BIN101", "College Canteen", "Kukatpally", 100, 65));
            manager.addBin(new RecyclableBin("BIN102", "Market Road", "Kukatpally", "Plastic", 80, 85));
            manager.addBin(new GeneralBin("BIN103", "Bus Stop", "Miyapur", 120, 40));
            manager.addBin(new RecyclableBin("BIN104", "Tech Park", "Hitech City", "E-Waste", 60, 90));
            manager.addBin(new OrganicBin("BIN105", "Hostel Block", "Miyapur", 90, 55));
        } catch (EcoTrackException ignored) {}
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (WasteBin bin : manager.getAllBins()) {
            model.addRow(new Object[]{
                    bin.getBinId(), bin.getLocation(), bin.getArea(), bin.getWasteType(),
                    String.format("%.1f", bin.getCapacityKg()),
                    String.format("%.1f%%", bin.getFillLevelPercent()),
                    String.format("%.1f", bin.currentWasteKg()),
                    bin.status()
            });
        }
        statsLabel.setText(String.format(
                "Total Waste: %.1f kg    |    Bins Needing Collection: %d    |    Alert Threshold: 80%%",
                manager.totalWasteKg(), manager.binsNeedingCollection().size()));
    }

    private void simulateSensor() {
        try {
            for (WasteBin bin : manager.getAllBins()) {
                double newLevel = Math.min(100, bin.getFillLevelPercent() + 5 + Math.random() * 10);
                bin.updateFillLevel(newLevel);
            }
            refreshTable();
            if (!manager.binsNeedingCollection().isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        manager.binsNeedingCollection().size() + " bin(s) crossed 80% fill level. Collection required!",
                        "EcoTrack Alert", JOptionPane.WARNING_MESSAGE);
            }
        } catch (EcoTrackException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void collectSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bin first.");
            return;
        }
        try {
            String binId = String.valueOf(model.getValueAt(row, 0));
            WasteBin bin = manager.searchBin(binId);
            String truck = JOptionPane.showInputDialog(this, "Enter Truck Number:", "TS09AB1234");
            if (truck == null || truck.trim().isEmpty()) return;
            CollectionRecord record = bin.collect(truck.trim());
            refreshTable();
            JOptionPane.showMessageDialog(this, "Collection Completed\n" + record);
        } catch (EcoTrackException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(EcoTrackDashboard::new);
    }
}
