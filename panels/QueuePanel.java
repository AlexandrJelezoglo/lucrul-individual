package panels;

import managers.Server;
import model.FileRequest;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QueuePanel extends JPanel {
    private final Server server;
    private final JTable table;
    private final QueueTableModel tableModel;
    private JLabel infoLabel;

    public QueuePanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Request Queue"), BorderLayout.WEST);
        header.add(infoLabel = new JLabel("0 requests", JLabel.RIGHT), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        tableModel = new QueueTableModel();
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton cancelBtn = new JButton("Cancel Selected");
        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) { server.getScheduler().dequeue(tableModel.getAt(row)); refresh(); }
        });
        btns.add(cancelBtn);
        JButton clearBtn = new JButton("Clear Queue");
        clearBtn.addActionListener(e -> { server.getScheduler().clear(); refresh(); });
        btns.add(clearBtn);
        add(btns, BorderLayout.SOUTH);
    }

    public void refresh() {
        List<FileRequest> q = server.getScheduler().getSortedQueue();
        tableModel.setData(q);
        FileRequest cur = server.getScheduler().getCurrentRequest();
        infoLabel.setText(String.format("%d requests (Processing: %s)", q.size(), cur != null ? "#" + cur.getId() : "none"));
    }

    private static class QueueTableModel extends AbstractTableModel {
        private final String[] cols = {"#", "User", "File", "Type", "Size", "Remaining", "Status", "Wait"};
        private List<FileRequest> data = new ArrayList<>();
        void setData(List<FileRequest> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        FileRequest getAt(int row) { return row >= 0 && row < data.size() ? data.get(row) : null; }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            FileRequest req = data.get(r);
            return switch (c) {
                case 0 -> req.getId();
                case 1 -> req.getUser() != null ? req.getUser().getUsername() : "anon";
                case 2 -> req.getFilename();
                case 3 -> req.getFileType().getDisplayName();
                case 4 -> req.getFormattedSize();
                case 5 -> formatBytes(req.getBytesRemaining());
                case 6 -> req.getStatus().getDisplayName();
                case 7 -> req.getWaitTime() / 1000 + "s";
                default -> "";
            };
        }
        private String formatBytes(long b) {
            if (b < 1024) return b + " B";
            if (b < 1024 * 1024) return String.format("%.1f KB", b / 1024.0);
            return String.format("%.1f MB", b / (1024.0 * 1024));
        }
    }
}
