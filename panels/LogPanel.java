package panels;

import managers.Server;
import model.LogEntry;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LogPanel extends JPanel {
    private final Server server;
    private final JTable table;
    private final LogTableModel tableModel;
    private JCheckBox autoScroll;

    public LogPanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JLabel("Server Logs"), BorderLayout.NORTH);
        tableModel = new LogTableModel();
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(22);
        table.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        table.getColumnModel().getColumn(1).setCellRenderer(new LevelRenderer());
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { server.clearLogs(); refresh(); });
        btns.add(clearBtn);
        btns.add(Box.createHorizontalStrut(20));
        autoScroll = new JCheckBox("Auto-scroll", true);
        btns.add(autoScroll);
        add(btns, BorderLayout.SOUTH);
    }

    public void refresh() {
        tableModel.setData(server.getLogs());
        if (autoScroll.isSelected() && table.getRowCount() > 0)
            table.scrollRectToVisible(table.getCellRect(table.getRowCount() - 1, 0, true));
    }

    private static class LogTableModel extends AbstractTableModel {
        private final String[] cols = {"Time", "Level", "Source", "Message"};
        private List<LogEntry> data = new ArrayList<>();
        void setData(List<LogEntry> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            LogEntry e = data.get(r);
            return switch (c) {
                case 0 -> e.getFormattedTimestamp();
                case 1 -> e.getLevel();
                case 2 -> e.getSource();
                case 3 -> e.getMessage();
                default -> "";
            };
        }
    }

    private static class LevelRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
            if (v instanceof LogEntry.LogLevel lvl) {
                setText(lvl.name());
                if (!s) {
                    switch (lvl) {
                        case ERROR -> setForeground(new Color(200, 0, 0));
                        case WARNING -> setForeground(new Color(200, 150, 0));
                        case INFO -> setForeground(new Color(0, 100, 0));
                        case DEBUG -> setForeground(Color.GRAY);
                    }
                }
            }
            return comp;
        }
    }
}
