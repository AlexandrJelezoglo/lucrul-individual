package model;

import java.util.concurrent.atomic.AtomicLong;

public class ServerStats {
    private final long serverStartTime;
    private final AtomicLong totalRequestsReceived = new AtomicLong(0);
    private final AtomicLong totalRequestsCompleted = new AtomicLong(0);
    private final AtomicLong totalRequestsFailed = new AtomicLong(0);
    private final AtomicLong totalBytesTransferred = new AtomicLong(0);
    private final AtomicLong totalConnectionsOpened = new AtomicLong(0);
    private volatile int activeConnections = 0;
    private volatile int queuedRequests = 0;
    private volatile long currentBandwidthUsage = 0;
    private volatile int allocatedMemoryBytes = 0;
    private volatile int freeMemoryBytes = 0;
    private volatile double cpuUsage = 0.0;
    private volatile long systemFreeMemory = 0;
    private volatile long systemTotalMemory = 0;

    public ServerStats() { this.serverStartTime = System.currentTimeMillis(); }

    public void recordRequestReceived() { totalRequestsReceived.incrementAndGet(); }
    public void recordRequestCompleted(long bytes) { totalRequestsCompleted.incrementAndGet(); totalBytesTransferred.addAndGet(bytes); }
    public void recordRequestFailed() { totalRequestsFailed.incrementAndGet(); }
    public void recordConnectionOpened() { totalConnectionsOpened.incrementAndGet(); }
    public void setActiveConnections(int c) { activeConnections = c; }
    public void setQueuedRequests(int c) { queuedRequests = c; }
    public void setCurrentBandwidthUsage(long b) { currentBandwidthUsage = b; }
    public void setMemoryUsage(int alloc, int free) { allocatedMemoryBytes = alloc; freeMemoryBytes = free; }
    public void setSystemResources(double cpu, long free, long total) { cpuUsage = cpu; systemFreeMemory = free; systemTotalMemory = total; }

    public long getServerStartTime() { return serverStartTime; }
    public long getUptimeMs() { return System.currentTimeMillis() - serverStartTime; }
    public String getFormattedUptime() {
        long s = getUptimeMs() / 1000;
        return String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }
    public long getTotalRequestsReceived() { return totalRequestsReceived.get(); }
    public long getTotalRequestsCompleted() { return totalRequestsCompleted.get(); }
    public long getTotalRequestsFailed() { return totalRequestsFailed.get(); }
    public long getTotalBytesTransferred() { return totalBytesTransferred.get(); }
    public String getFormattedTotalTransferred() {
        long b = totalBytesTransferred.get();
        if (b < 1024) return b + " B";
        if (b < 1024 * 1024) return String.format("%.1f KB", b / 1024.0);
        if (b < 1024L * 1024 * 1024) return String.format("%.1f MB", b / (1024.0 * 1024));
        return String.format("%.2f GB", b / (1024.0 * 1024 * 1024));
    }
    public long getTotalConnectionsOpened() { return totalConnectionsOpened.get(); }
    public int getActiveConnections() { return activeConnections; }
    public int getQueuedRequests() { return queuedRequests; }
    public long getCurrentBandwidthUsage() { return currentBandwidthUsage; }
    public String getFormattedBandwidth() {
        if (currentBandwidthUsage < 1024) return currentBandwidthUsage + " B/s";
        if (currentBandwidthUsage < 1024 * 1024) return String.format("%.1f KB/s", currentBandwidthUsage / 1024.0);
        return String.format("%.1f MB/s", currentBandwidthUsage / (1024.0 * 1024));
    }
    public int getAllocatedMemoryBytes() { return allocatedMemoryBytes; }
    public int getFreeMemoryBytes() { return freeMemoryBytes; }
    public double getMemoryUsagePercent() {
        int total = allocatedMemoryBytes + freeMemoryBytes;
        return total == 0 ? 0 : (allocatedMemoryBytes * 100.0) / total;
    }
    public double getCpuUsage() { return cpuUsage; }
    public long getSystemFreeMemory() { return systemFreeMemory; }
    public long getSystemTotalMemory() { return systemTotalMemory; }
    public double getSystemMemoryUsagePercent() {
        return systemTotalMemory == 0 ? 0 : ((systemTotalMemory - systemFreeMemory) * 100.0) / systemTotalMemory;
    }
}
