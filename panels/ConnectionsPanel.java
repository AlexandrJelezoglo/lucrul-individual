package panels;

import managers.Server;
import model.Connection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ConnectionsPanel extends JPanel {
    private final Server server;
    private final JTable table;
    private final ConnTableModel tableModel;

    public ConnectionsPanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JLabel("Active Connections", JLabel.LEFT), BorderLayout.NORTH);
        tableModel = new ConnTableModel();
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton closeBtn = new JButton("Close Selected");
        closeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) { server.getConnectionManager().closeConnection(tableModel.getAt(row)); refresh(); }
        });
        btns.add(closeBtn);
        add(btns, BorderLayout.SOUTH);
    }

    public void refresh() { tableModel.setData(server.getConnectionManager().getActiveConnections()); }

    private static class ConnTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "User", "File", "Size", "Progress", "Bandwidth", "Duration"};
        private List<Connection> data = new ArrayList<>();
        void setData(List<Connection> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        Connection getAt(int row) { return row >= 0 && row < data.size() ? data.get(row) : null; }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            Connection conn = data.get(r);
            return switch (c) {
                case 0 -> conn.getConnectionId();
                case 1 -> conn.getUser() != null ? conn.getUser().getUsername() : "anon";
                case 2 -> conn.getRequest().getFilename();
                case 3 -> conn.getRequest().getFormattedSize();
                case 4 -> conn.getProgress();
                case 5 -> conn.getFormattedBandwidth();
                case 6 -> conn.getConnectionDuration() / 1000 + "s";
                default -> "";
            };
        }
    }

    private static class ProgressRenderer extends DefaultTableCellRenderer {
        private final JProgressBar bar = new JProgressBar(0, 100);
        ProgressRenderer() { bar.setStringPainted(true); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            if (v instanceof Double) { int pct = (int) ((Double) v * 100); bar.setValue(pct); bar.setString(pct + "%"); }
            return bar;
        }
    }
}
