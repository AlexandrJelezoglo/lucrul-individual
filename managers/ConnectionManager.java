package managers;

import model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ConnectionManager {
    private final Map<Integer, Connection> connections;
    private final ServerConfig config;
    private final MemoryPoolManager memoryPool;
    private Consumer<LogEntry> logger;

    public ConnectionManager(ServerConfig config, MemoryPoolManager memoryPool) {
        this.connections = new ConcurrentHashMap<>();
        this.config = config;
        this.memoryPool = memoryPool;
    }

    public void setLogger(Consumer<LogEntry> logger) { this.logger = logger; }
    private void log(LogEntry entry) { if (logger != null) logger.accept(entry); }

    public synchronized Connection createConnection(FileRequest request) {
        if (connections.size() >= config.getMaxTotalConnections()) {
            log(LogEntry.warning("ConnectionManager", "Max connections reached"));
            return null;
        }
        User user = request.getUser();
        if (user != null && !user.canOpenConnection()) {
            log(LogEntry.warning("ConnectionManager", "User " + user.getUsername() + " at connection limit"));
            return null;
        }
        int bufferSize = config.getRecommendedBufferSize(request.getFileSize());
        MemoryBlock buffer = memoryPool.allocate(request, bufferSize);
        if (buffer == null) {
            log(LogEntry.warning("ConnectionManager", "Cannot allocate buffer for request #" + request.getId()));
            return null;
        }
        Connection conn = new Connection(request);
        conn.setTimeoutSeconds(config.getConnectionTimeoutSec());
        connections.put(conn.getConnectionId(), conn);
        if (user != null) user.incrementConnections();
        request.setStatus(RequestStatus.TRANSFERRING);
        log(LogEntry.info("ConnectionManager", String.format("Connection #%d created: %s -> %s (buffer: %d bytes)",
            conn.getConnectionId(), user != null ? user.getUsername() : "anon", request.getFilename(), buffer.getSize())));
        return conn;
    }

    public synchronized void closeConnection(Connection connection) {
        if (connection == null) return;
        Connection removed = connections.remove(connection.getConnectionId());
        if (removed == null) return;
        connection.close();
        FileRequest request = connection.getRequest();
        if (request.getAllocatedBuffer() != null) {
            memoryPool.free(request.getAllocatedBuffer());
            request.setAllocatedBuffer(null);
        }
        User user = request.getUser();
        if (user != null) user.decrementConnections();
        log(LogEntry.info("ConnectionManager", String.format("Connection #%d closed. Duration: %dms",
            connection.getConnectionId(), connection.getConnectionDuration())));
    }

    public void closeConnection(int connectionId) {
        Connection conn = connections.get(connectionId);
        if (conn != null) closeConnection(conn);
    }

    public long processConnectionTick(Connection connection, long availableBandwidth) {
        if (connection == null || !connection.isActive()) return 0;
        User user = connection.getUser();
        if (user != null) availableBandwidth = (long) (availableBandwidth * user.getEffectiveBandwidthMultiplier());
        long transferred = connection.processTick(availableBandwidth);
        connection.setCurrentBandwidth(transferred * (1000 / config.getTickIntervalMs()));
        return transferred;
    }

    public synchronized List<Connection> checkTimeouts() {
        List<Connection> timedOut = new ArrayList<>();
        for (Connection conn : connections.values())
            if (conn.isTimedOut()) timedOut.add(conn);
        for (Connection conn : timedOut) {
            log(LogEntry.warning("ConnectionManager", "Connection #" + conn.getConnectionId() + " timed out"));
            conn.terminate();
            closeConnection(conn);
        }
        return timedOut;
    }

    public Connection getConnection(int connectionId) { return connections.get(connectionId); }
    public Connection getConnectionForRequest(FileRequest request) {
        for (Connection conn : connections.values())
            if (conn.getRequest().equals(request)) return conn;
        return null;
    }
    public int getActiveConnectionCount() { return connections.size(); }
    public List<Connection> getActiveConnections() { return new ArrayList<>(connections.values()); }
    public long getTotalCurrentBandwidth() {
        long total = 0;
        for (Connection conn : connections.values()) total += conn.getCurrentBandwidth();
        return total;
    }
    public boolean hasCapacity() { return connections.size() < config.getMaxTotalConnections(); }

    public synchronized void closeAll() {
        List<Connection> toClose = new ArrayList<>(connections.values());
        for (Connection conn : toClose) closeConnection(conn);
        log(LogEntry.info("ConnectionManager", "All connections closed"));
    }
}
