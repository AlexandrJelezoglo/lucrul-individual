package panels;

import managers.Server;
import model.User;
import model.UserGroup;
import util.SystemMonitorUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UsersPanel extends JPanel {
    private final Server server;
    private final JTable table;
    private final UserTableModel tableModel;

    public UsersPanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JLabel("Users"), BorderLayout.NORTH);
        tableModel = new UserTableModel();
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add User");
        addBtn.addActionListener(e -> addUser());
        btns.add(addBtn);
        JButton removeBtn = new JButton("Remove Selected");
        removeBtn.addActionListener(e -> removeSelected());
        btns.add(removeBtn);
        JButton groupBtn = new JButton("Change Group");
        groupBtn.addActionListener(e -> changeGroup());
        btns.add(groupBtn);
        add(btns, BorderLayout.SOUTH);
    }

    private void addUser() {
        String name = JOptionPane.showInputDialog(this, "Username:");
        if (name != null && !name.trim().isEmpty()) {
            UserGroup group = (UserGroup) JOptionPane.showInputDialog(this, "Group:", "User Group",
                JOptionPane.PLAIN_MESSAGE, null, UserGroup.values(), UserGroup.STANDARD);
            if (group != null) { server.addUser(name.trim(), group); refresh(); }
        }
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            User u = tableModel.getAt(row);
            if (u != null && JOptionPane.showConfirmDialog(this, "Remove " + u.getUsername() + "?") == JOptionPane.YES_OPTION) {
                server.removeUser(u); refresh();
            }
        }
    }

    private void changeGroup() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            User u = tableModel.getAt(row);
            if (u != null) {
                UserGroup g = (UserGroup) JOptionPane.showInputDialog(this, "New group for " + u.getUsername() + ":",
                    "Change Group", JOptionPane.PLAIN_MESSAGE, null, UserGroup.values(), u.getGroup());
                if (g != null) { u.setGroup(g); refresh(); }
            }
        }
    }

    public void refresh() { tableModel.setData(server.getUsers()); }

    private static class UserTableModel extends AbstractTableModel {
        private final String[] cols = {"ID", "Username", "Group", "Connections", "Requests", "Transferred", "Session"};
        private List<User> data = new ArrayList<>();
        void setData(List<User> d) { data = new ArrayList<>(d); fireTableDataChanged(); }
        User getAt(int row) { return row >= 0 && row < data.size() ? data.get(row) : null; }
        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Object getValueAt(int r, int c) {
            User u = data.get(r);
            return switch (c) {
                case 0 -> u.getId();
                case 1 -> u.getUsername();
                case 2 -> u.getGroup().name();
                case 3 -> u.getActiveConnections();
                case 4 -> u.getTotalRequests();
                case 5 -> SystemMonitorUtil.formatBytes(u.getTotalBytesTransferred());
                case 6 -> formatDuration(u.getSessionDurationMs());
                default -> "";
            };
        }
        private String formatDuration(long ms) {
            long s = ms / 1000, m = s / 60, h = m / 60;
            return h > 0 ? String.format("%d:%02d:%02d", h, m % 60, s % 60) : String.format("%d:%02d", m, s % 60);
        }
    }
}
