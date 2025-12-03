package model;

public class ServerConfig {
    private int totalMemoryKB = 1024;
    private int minBufferSizeKB = 4;
    private int maxBufferSizeKB = 256;
    private long totalBandwidthBytesPerSec = 10 * 1024 * 1024;
    private long tickIntervalMs = 100;
    private int maxTotalConnections = 100;
    private int connectionTimeoutSec = 30;
    private int maxQueueSize = 500;
    private int roundRobinQuantumKB = 64;

    public int getTotalMemoryKB() { return totalMemoryKB; }
    public void setTotalMemoryKB(int v) { totalMemoryKB = v; }
    public int getTotalMemoryBytes() { return totalMemoryKB * 1024; }
    public int getMinBufferSizeKB() { return minBufferSizeKB; }
    public void setMinBufferSizeKB(int v) { minBufferSizeKB = v; }
    public int getMinBufferSizeBytes() { return minBufferSizeKB * 1024; }
    public int getMaxBufferSizeKB() { return maxBufferSizeKB; }
    public void setMaxBufferSizeKB(int v) { maxBufferSizeKB = v; }
    public int getMaxBufferSizeBytes() { return maxBufferSizeKB * 1024; }
    public long getTotalBandwidthBytesPerSec() { return totalBandwidthBytesPerSec; }
    public void setTotalBandwidthBytesPerSec(long v) { totalBandwidthBytesPerSec = v; }
    public long getTickIntervalMs() { return tickIntervalMs; }
    public void setTickIntervalMs(long v) { tickIntervalMs = v; }
    public long getBandwidthPerTick() { return totalBandwidthBytesPerSec * tickIntervalMs / 1000; }
    public int getMaxTotalConnections() { return maxTotalConnections; }
    public void setMaxTotalConnections(int v) { maxTotalConnections = v; }
    public int getConnectionTimeoutSec() { return connectionTimeoutSec; }
    public void setConnectionTimeoutSec(int v) { connectionTimeoutSec = v; }
    public int getMaxQueueSize() { return maxQueueSize; }
    public void setMaxQueueSize(int v) { maxQueueSize = v; }
    public int getRoundRobinQuantumKB() { return roundRobinQuantumKB; }
    public void setRoundRobinQuantumKB(int v) { roundRobinQuantumKB = v; }
    public int getRoundRobinQuantumBytes() { return roundRobinQuantumKB * 1024; }

    public int getRecommendedBufferSize(long fileSize) {
        int recommended = (int) Math.min(fileSize / 4, maxBufferSizeKB * 1024);
        return Math.max(minBufferSizeKB * 1024, recommended);
    }
}
