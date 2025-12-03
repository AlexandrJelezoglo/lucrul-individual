package model;

import java.util.concurrent.atomic.AtomicInteger;

public class User {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int id;
    private final String username;
    private UserGroup group;
    private int activeConnections;
    private long totalBytesTransferred;
    private int totalRequests;
    private long sessionStartTime;

    public User(String username, UserGroup group) {
        this.id = ID_GENERATOR.getAndIncrement();
        this.username = username;
        this.group = group;
        this.activeConnections = 0;
        this.totalBytesTransferred = 0;
        this.totalRequests = 0;
        this.sessionStartTime = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public UserGroup getGroup() { return group; }
    public void setGroup(UserGroup group) { this.group = group; }
    public int getActiveConnections() { return activeConnections; }
    public void incrementConnections() { this.activeConnections++; }
    public void decrementConnections() { if (activeConnections > 0) activeConnections--; }
    public boolean canOpenConnection() { return activeConnections < group.getMaxConcurrentConnections(); }
    public long getTotalBytesTransferred() { return totalBytesTransferred; }
    public void addBytesTransferred(long bytes) { this.totalBytesTransferred += bytes; }
    public int getTotalRequests() { return totalRequests; }
    public void incrementRequests() { this.totalRequests++; }
    public long getSessionStartTime() { return sessionStartTime; }
    public long getSessionDurationMs() { return System.currentTimeMillis() - sessionStartTime; }
    public double getEffectiveBandwidthMultiplier() { return group.getBandwidthMultiplier(); }

    @Override public String toString() { return String.format("%s [%s]", username, group.name()); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((User) o).id;
    }
    @Override public int hashCode() { return Integer.hashCode(id); }
}
