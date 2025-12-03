package panels;

import managers.Server;
import model.ServerStats;
import util.SystemMonitorUtil;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private final Server server;
    private JLabel uptimeLabel, activeConnLabel, queuedLabel, scenarioLabel;
    private JLabel receivedLabel, completedLabel, failedLabel;
    private JLabel transferredLabel, bandwidthLabel;
    private JLabel memoryLabel, cpuLabel, sysMemLabel;
    private JLabel schedLabel, allocLabel;
    private JProgressBar memoryBar, cpuBar, scenarioBar;

    public DashboardPanel(Server server) {
        this.server = server;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("Server Dashboard", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);
        JPanel content = new JPanel(new GridLayout(2, 3, 10, 10));
        content.add(createServerPanel());
        content.add(createRequestPanel());
        content.add(createTransferPanel());
        content.add(createMemoryPanel());
        content.add(createSystemPanel());
        content.add(createConfigPanel());
        add(content, BorderLayout.CENTER);
    }

    private JPanel createServerPanel() {
        JPanel p = titled("Server Status");
        p.setLayout(new GridLayout(4, 1, 5, 5));
        p.add(uptimeLabel = new JLabel("Uptime: 00:00:00"));
        p.add(activeConnLabel = new JLabel("Active Connections: 0"));
        p.add(queuedLabel = new JLabel("Queued Requests: 0"));
        p.add(scenarioLabel = new JLabel("Scenario: None"));
        return p;
    }

    private JPanel createRequestPanel() {
        JPanel p = titled("Request Statistics");
        p.setLayout(new GridLayout(4, 1, 5, 5));
        p.add(receivedLabel = new JLabel("Received: 0"));
        p.add(completedLabel = new JLabel("Completed: 0"));
        p.add(failedLabel = new JLabel("Failed: 0"));
        scenarioBar = new JProgressBar(0, 100);
        scenarioBar.setStringPainted(true);
        p.add(scenarioBar);
        return p;
    }

    private JPanel createTransferPanel() {
        JPanel p = titled("Transfer Statistics");
        p.setLayout(new GridLayout(3, 1, 5, 5));
        p.add(transferredLabel = new JLabel("Total Transferred: 0 B"));
        p.add(bandwidthLabel = new JLabel("Current Bandwidth: 0 B/s"));
        p.add(new JLabel(""));
        return p;
    }

    private JPanel createMemoryPanel() {
        JPanel p = titled("Buffer Pool Memory");
        p.setLayout(new GridLayout(3, 1, 5, 5));
        p.add(memoryLabel = new JLabel("Usage: 0 / 0 KB"));
        memoryBar = new JProgressBar(0, 100);
        memoryBar.setStringPainted(true);
        p.add(memoryBar);
        p.add(new JLabel(""));
        return p;
    }

    private JPanel createSystemPanel() {
        JPanel p = titled("System Resources");
        p.setLayout(new GridLayout(4, 1, 5, 5));
        p.add(cpuLabel = new JLabel("CPU: 0%"));
        cpuBar = new JProgressBar(0, 100);
        cpuBar.setStringPainted(true);
        p.add(cpuBar);
        p.add(sysMemLabel = new JLabel("System Memory: 0 / 0"));
        p.add(new JLabel("Processors: " + SystemMonitorUtil.getAvailableProcessors()));
        return p;
    }

    private JPanel createConfigPanel() {
        JPanel p = titled("Current Algorithms");
        p.setLayout(new GridLayout(2, 1, 5, 5));
        p.add(schedLabel = new JLabel("Scheduling: FCFS"));
        p.add(allocLabel = new JLabel("Memory: First Fit"));
        return p;
    }

    private JPanel titled(String t) {
        JPanel p = new JPanel();
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(t),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return p;
    }

    public void refresh() {
        ServerStats s = server.getStats();
        uptimeLabel.setText("Uptime: " + s.getFormattedUptime());
        activeConnLabel.setText("Active Connections: " + s.getActiveConnections());
        queuedLabel.setText("Queued Requests: " + s.getQueuedRequests());
        if (server.getActiveScenario() != null) {
            scenarioLabel.setText("Scenario: " + server.getActiveScenario().getName());
            scenarioBar.setValue(server.getActiveScenario().getProgress());
            scenarioBar.setString(server.getActiveScenario().getProgress() + "%");
        } else {
            scenarioLabel.setText("Scenario: None");
            scenarioBar.setValue(0);
            scenarioBar.setString("No scenario");
        }
        receivedLabel.setText("Received: " + s.getTotalRequestsReceived());
        completedLabel.setText("Completed: " + s.getTotalRequestsCompleted());
        failedLabel.setText("Failed: " + s.getTotalRequestsFailed());
        transferredLabel.setText("Total Transferred: " + s.getFormattedTotalTransferred());
        bandwidthLabel.setText("Current Bandwidth: " + s.getFormattedBandwidth());
        int allocKB = s.getAllocatedMemoryBytes() / 1024, totalKB = server.getConfig().getTotalMemoryKB();
        memoryLabel.setText(String.format("Usage: %d / %d KB", allocKB, totalKB));
        memoryBar.setValue((int) s.getMemoryUsagePercent());
        memoryBar.setString(String.format("%.1f%%", s.getMemoryUsagePercent()));
        cpuLabel.setText(String.format("CPU: %.1f%%", s.getCpuUsage()));
        cpuBar.setValue((int) s.getCpuUsage());
        cpuBar.setString(String.format("%.1f%%", s.getCpuUsage()));
        sysMemLabel.setText(String.format("System Memory: %s / %s",
            SystemMonitorUtil.formatBytes(s.getSystemTotalMemory() - s.getSystemFreeMemory()),
            SystemMonitorUtil.formatBytes(s.getSystemTotalMemory())));
        schedLabel.setText("Scheduling: " + server.getSchedulingAlgorithm().getDisplayName());
        allocLabel.setText("Memory: " + server.getAllocationAlgorithm().getDisplayName());
    }
}
