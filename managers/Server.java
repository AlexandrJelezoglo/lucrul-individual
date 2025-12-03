package managers;

import model.*;
import scenarios.Scenario;
import util.SystemMonitorUtil;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class Server {
    private final ServerConfig config;
    private final ServerStats stats;
    private final MemoryPoolManager memoryPool;
    private final RequestScheduler scheduler;
    private final ConnectionManager connectionManager;
    private final List<User> users;
    private final List<LogEntry> logs;
    private final int maxLogEntries = 1000;
    private Scenario activeScenario;
    private boolean running = false;
    private Consumer<Void> updateCallback;

    public Server(ServerConfig config) {
        this.config = config;
        this.stats = new ServerStats();
        this.memoryPool = new MemoryPoolManager(config.getTotalMemoryBytes());
        this.scheduler = new RequestScheduler(config.getRoundRobinQuantumBytes());
        this.connectionManager = new ConnectionManager(config, memoryPool);
        this.users = new CopyOnWriteArrayList<>();
        this.logs = new CopyOnWriteArrayList<>();
        Consumer<LogEntry> logConsumer = this::addLog;
        memoryPool.setLogger(logConsumer);
        scheduler.setLogger(logConsumer);
        connectionManager.setLogger(logConsumer);
        addLog(LogEntry.info("Server", "Server initialized"));
    }

    public void setUpdateCallback(Consumer<Void> callback) { this.updateCallback = callback; }
    private void notifyUpdate() { if (updateCallback != null) updateCallback.accept(null); }

    public User addUser(String username, UserGroup group) {
        User user = new User(username, group);
        users.add(user);
        addLog(LogEntry.info("Server", "User added: " + user));
        return user;
    }
    public void removeUser(User user) { users.remove(user); addLog(LogEntry.info("Server", "User removed: " + user.getUsername())); }
    public List<User> getUsers() { return new ArrayList<>(users); }

    public void submitRequest(FileRequest request) {
        scheduler.enqueue(request);
        stats.recordRequestReceived();
        request.getUser().incrementRequests();
        notifyUpdate();
    }

    public void setScenario(Scenario scenario) {
        this.activeScenario = scenario;
        if (scenario != null) { scenario.reset(); addLog(LogEntry.info("Server", "Scenario set: " + scenario.getName())); }
    }
    public Scenario getActiveScenario() { return activeScenario; }

    public void tick() {
        if (!running) return;
        if (activeScenario != null && !activeScenario.isComplete()) {
            List<FileRequest> newReqs = activeScenario.tick(users);
            for (FileRequest req : newReqs) submitRequest(req);
        }
        processQueue();
        processConnections();
        connectionManager.checkTimeouts();
        updateStats();
        notifyUpdate();
    }

    private void processQueue() {
        while (connectionManager.hasCapacity() && !scheduler.isEmpty()) {
            FileRequest next = scheduler.getNextRequest();
            if (next == null) break;
            if (next.isComplete()) { scheduler.completeRequest(next); continue; }
            Connection conn = connectionManager.createConnection(next);
            if (conn == null) break;  // Can't allocate buffer, stop trying
            scheduler.removeFromQueue(next);  // Remove from queue once connection is active
            stats.recordConnectionOpened();
        }
    }

    private void processConnections() {
        long bandwidthPerTick = config.getBandwidthPerTick();
        List<Connection> activeConns = connectionManager.getActiveConnections();
        if (activeConns.isEmpty()) return;
        long bandwidthPerConnection = bandwidthPerTick / activeConns.size();
        for (Connection conn : activeConns) {
            if (!conn.isActive()) continue;
            long transferred = connectionManager.processConnectionTick(conn, bandwidthPerConnection);
            scheduler.notifyBytesTransferred(conn.getRequest(), transferred);
            if (conn.getRequest().isComplete()) {
                scheduler.completeRequest(conn.getRequest());
                stats.recordRequestCompleted(conn.getRequest().getFileSize());
                connectionManager.closeConnection(conn);
            }
        }
    }

    private void updateStats() {
        stats.setActiveConnections(connectionManager.getActiveConnectionCount());
        stats.setQueuedRequests(scheduler.getQueueSize());
        stats.setCurrentBandwidthUsage(connectionManager.getTotalCurrentBandwidth());
        stats.setMemoryUsage(memoryPool.getAllocatedSize(), memoryPool.getFreeSize());
        stats.setSystemResources(SystemMonitorUtil.getCpuUsage(), SystemMonitorUtil.getFreeMemory(), SystemMonitorUtil.getTotalMemory());
    }

    public void start() { running = true; addLog(LogEntry.info("Server", "Server started")); }
    public void stop() { running = false; addLog(LogEntry.info("Server", "Server stopped")); }
    public void reset() {
        stop();
        connectionManager.closeAll();
        scheduler.clear();
        memoryPool.reset();
        if (activeScenario != null) activeScenario.reset();
        addLog(LogEntry.info("Server", "Server reset"));
    }
    public boolean isRunning() { return running; }

    public void setSchedulingAlgorithm(SchedulingAlgorithm alg) { scheduler.setAlgorithm(alg); }
    public SchedulingAlgorithm getSchedulingAlgorithm() { return scheduler.getAlgorithm(); }
    public void setAllocationAlgorithm(AllocationAlgorithm alg) { memoryPool.setAlgorithm(alg); }
    public AllocationAlgorithm getAllocationAlgorithm() { return memoryPool.getAlgorithm(); }

    public ServerConfig getConfig() { return config; }
    public ServerStats getStats() { return stats; }
    public MemoryPoolManager getMemoryPool() { return memoryPool; }
    public RequestScheduler getScheduler() { return scheduler; }
    public ConnectionManager getConnectionManager() { return connectionManager; }

    public void addLog(LogEntry entry) {
        logs.add(entry);
        while (logs.size() > maxLogEntries) logs.remove(0);
        System.out.println(entry);
    }
    public List<LogEntry> getLogs() { return new ArrayList<>(logs); }
    public List<LogEntry> getRecentLogs(int count) {
        int size = logs.size();
        int start = Math.max(0, size - count);
        return new ArrayList<>(logs.subList(start, size));
    }
    public void clearLogs() { logs.clear(); }
}
