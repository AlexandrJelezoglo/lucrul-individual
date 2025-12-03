package model;

import java.util.concurrent.atomic.AtomicInteger;

public class Connection {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1);

    private final int connectionId;
    private final FileRequest request;
    private final long establishedAt;
    private long lastActivityAt;
    private boolean active;
    private long currentBandwidth;
    private int timeoutSeconds;

    public Connection(FileRequest request) {
        this.connectionId = ID_GENERATOR.getAndIncrement();
        this.request = request;
        this.establishedAt = System.currentTimeMillis();
        this.lastActivityAt = establishedAt;
        this.active = true;
        this.currentBandwidth = 0;
        this.timeoutSeconds = 30;
    }

    public long processTick(long bandwidthBytesPerTick) {
        if (!active || request.isComplete()) return 0;
        long bytesToTransfer = Math.min(bandwidthBytesPerTick, request.getBytesRemaining());
        request.transferBytes(bytesToTransfer);
        if (bytesToTransfer > 0) lastActivityAt = System.currentTimeMillis();
        if (request.isComplete()) active = false;
        return bytesToTransfer;
    }

    public boolean isTimedOut() { return System.currentTimeMillis() - lastActivityAt > timeoutSeconds * 1000L; }
    public void close() {
        this.active = false;
        if (request.getStatus() == RequestStatus.TRANSFERRING) request.setStatus(RequestStatus.PAUSED);
    }
    public void terminate() { this.active = false; request.setStatus(RequestStatus.FAILED); }

    public int getConnectionId() { return connectionId; }
    public FileRequest getRequest() { return request; }
    public User getUser() { return request.getUser(); }
    public long getEstablishedAt() { return establishedAt; }
    public long getLastActivityAt() { return lastActivityAt; }
    public long getConnectionDuration() { return System.currentTimeMillis() - establishedAt; }
    public long getIdleTime() { return System.currentTimeMillis() - lastActivityAt; }
    public boolean isActive() { return active; }
    public long getCurrentBandwidth() { return currentBandwidth; }
    public void setCurrentBandwidth(long bandwidth) { this.currentBandwidth = bandwidth; }
    public int getTimeoutSeconds() { return timeoutSeconds; }
    public void setTimeoutSeconds(int timeoutSeconds) { this.timeoutSeconds = timeoutSeconds; }
    public double getProgress() { return request.getProgress(); }

    public String getFormattedBandwidth() {
        if (currentBandwidth < 1024) return currentBandwidth + " B/s";
        if (currentBandwidth < 1024 * 1024) return String.format("%.1f KB/s", currentBandwidth / 1024.0);
        return String.format("%.1f MB/s", currentBandwidth / (1024.0 * 1024));
    }

    @Override public String toString() {
        return String.format("Connection #%d: %s -> %s (%.1f%%)",
            connectionId, request.getUser().getUsername(), request.getFilename(), getProgress() * 100);
    }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return connectionId == ((Connection) o).connectionId;
    }
    @Override public int hashCode() { return Integer.hashCode(connectionId); }
}
