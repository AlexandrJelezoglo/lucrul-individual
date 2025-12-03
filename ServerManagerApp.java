import managers.*;
import model.*;
import scenarios.*;
import panels.*;

import javax.swing.*;
import java.awt.*;
import java.util.Timer;
import java.util.TimerTask;

public class ServerManagerApp extends JFrame {
    private final Server server;
    private final Timer simulationTimer;
    private TimerTask simulationTask;

    private DashboardPanel dashboardPanel;
    private ConnectionsPanel connectionsPanel;
    private QueuePanel queuePanel;
    private UsersPanel usersPanel;
    private ResourcesPanel resourcesPanel;
    private LogPanel logPanel;

    private JButton startStopButton;
    private JComboBox<SchedulingAlgorithm> schedulingCombo;
    private JComboBox<AllocationAlgorithm> allocationCombo;
    private JComboBox<String> scenarioCombo;
    private JLabel statusLabel;

    public ServerManagerApp() {
        ServerConfig config = new ServerConfig();
        this.server = new Server(config);
        this.simulationTimer = new Timer("SimulationTimer", true);
        createDefaultUsers();
        setupFrame();
        setupMainContent();
        setupControlPanel();
        server.setUpdateCallback(v -> SwingUtilities.invokeLater(this::refreshPanels));
        refreshPanels();
    }

    private void createDefaultUsers() {
        server.addUser("admin", UserGroup.ADMIN);
        server.addUser("alice", UserGroup.VIP);
        server.addUser("bob", UserGroup.STANDARD);
        server.addUser("charlie", UserGroup.STANDARD);
        server.addUser("guest1", UserGroup.GUEST);
    }

    private void setupFrame() {
        setTitle("Shared Server Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void setupMainContent() {
        JTabbedPane tabs = new JTabbedPane();
        dashboardPanel = new DashboardPanel(server);
        connectionsPanel = new ConnectionsPanel(server);
        queuePanel = new QueuePanel(server);
        usersPanel = new UsersPanel(server);
        resourcesPanel = new ResourcesPanel(server);
        logPanel = new LogPanel(server);
        tabs.addTab("Dashboard", dashboardPanel);
        tabs.addTab("Connections", connectionsPanel);
        tabs.addTab("Queue", queuePanel);
        tabs.addTab("Users", usersPanel);
        tabs.addTab("Resources", resourcesPanel);
        tabs.addTab("Logs", logPanel);
        add(tabs, BorderLayout.CENTER);
    }

    private void setupControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        startStopButton = new JButton("Start");
        startStopButton.setPreferredSize(new Dimension(80, 28));
        startStopButton.addActionListener(e -> toggleServer());
        controlPanel.add(startStopButton);

        JButton resetButton = new JButton("Reset");
        resetButton.addActionListener(e -> resetServer());
        controlPanel.add(resetButton);

        controlPanel.add(new JLabel("  Scheduling:"));
        schedulingCombo = new JComboBox<>(SchedulingAlgorithm.values());
        schedulingCombo.addActionListener(e -> server.setSchedulingAlgorithm((SchedulingAlgorithm) schedulingCombo.getSelectedItem()));
        controlPanel.add(schedulingCombo);

        controlPanel.add(new JLabel("  Memory:"));
        allocationCombo = new JComboBox<>(AllocationAlgorithm.values());
        allocationCombo.addActionListener(e -> server.setAllocationAlgorithm((AllocationAlgorithm) allocationCombo.getSelectedItem()));
        controlPanel.add(allocationCombo);

        controlPanel.add(new JLabel("  Scenario:"));
        scenarioCombo = new JComboBox<>(new String[]{"None", "Normal Day", "Rush Hour", "Backup Window", "Mixed Workload"});
        scenarioCombo.addActionListener(e -> selectScenario());
        controlPanel.add(scenarioCombo);

        controlPanel.add(Box.createHorizontalStrut(20));
        statusLabel = new JLabel("Status: Stopped");
        controlPanel.add(statusLabel);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void toggleServer() {
        if (server.isRunning()) stopSimulation();
        else startSimulation();
    }

    private void startSimulation() {
        server.start();
        startStopButton.setText("Stop");
        statusLabel.setText("Status: Running");
        simulationTask = new TimerTask() {
            @Override public void run() { server.tick(); }
        };
        simulationTimer.scheduleAtFixedRate(simulationTask, 0, server.getConfig().getTickIntervalMs());
    }

    private void stopSimulation() {
        if (simulationTask != null) { simulationTask.cancel(); simulationTask = null; }
        server.stop();
        startStopButton.setText("Start");
        statusLabel.setText("Status: Stopped");
        refreshPanels();
    }

    private void resetServer() { stopSimulation(); server.reset(); refreshPanels(); }

    private void selectScenario() {
        String sel = (String) scenarioCombo.getSelectedItem();
        Scenario scenario = switch (sel) {
            case "Normal Day" -> new NormalDayScenario();
            case "Rush Hour" -> new RushHourScenario();
            case "Backup Window" -> new BackupScenario();
            case "Mixed Workload" -> new MixedWorkloadScenario();
            default -> null;
        };
        server.setScenario(scenario);
    }

    private void refreshPanels() {
        if (dashboardPanel != null) dashboardPanel.refresh();
        if (connectionsPanel != null) connectionsPanel.refresh();
        if (queuePanel != null) queuePanel.refresh();
        if (usersPanel != null) usersPanel.refresh();
        if (resourcesPanel != null) resourcesPanel.refresh();
        if (logPanel != null) logPanel.refresh();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new ServerManagerApp().setVisible(true));
    }
}
