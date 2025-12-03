package model;

import java.util.concurrent.atomic.AtomicLong;

public class FileRequest {
    private static final AtomicLong ID_GENERATOR = new AtomicLong(1);

    private final long id;
    private final User user;
    private final String filename;
    private final FileType fileType;
    private final long fileSize;
    private long bytesTransferred;
    private RequestStatus status;
    private final long createdAt;
    private long startedAt;
    private long completedAt;
    private int priority;
    private MemoryBlock allocatedBuffer;

    public FileRequest(User user, String filename, long fileSize) {
        this.id = ID_GENERATOR.getAndIncrement();
        this.user = user;
        this.filename = filename;
        this.fileType = FileType.fromFilename(filename);
        this.fileSize = fileSize;
        this.bytesTransferred = 0;
        this.status = RequestStatus.QUEUED;
        this.createdAt = System.currentTimeMillis();
        this.startedAt = 0;
        this.completedAt = 0;
        this.priority = calculateDefaultPriority();
        this.allocatedBuffer = null;
    }

    public FileRequest(FileRequest other) {
        this.id = other.id;
        this.user = other.user;
        this.filename = other.filename;
        this.fileType = other.fileType;
        this.fileSize = other.fileSize;
        this.bytesTransferred = other.bytesTransferred;
        this.status = other.status;
        this.createdAt = other.createdAt;
        this.startedAt = other.startedAt;
        this.completedAt = other.completedAt;
        this.priority = other.priority;
        this.allocatedBuffer = other.allocatedBuffer;
    }

    private int calculateDefaultPriority() {
        if (user == null) return 50;
        return switch (user.getGroup()) {
            case ADMIN -> 100;
            case VIP -> 75;
            case STANDARD -> 50;
            case GUEST -> 25;
        };
    }

    public int getBurstTime() { return (int) (fileSize / 1024); }
    public int getRemainingTime() { return (int) ((fileSize - bytesTransferred) / 1024); }

    public void execute(int timeUnits) {
        long bytesToTransfer = timeUnits * 1024L;
        this.bytesTransferred = Math.min(fileSize, bytesTransferred + bytesToTransfer);
        if (bytesTransferred > 0 && startedAt == 0) {
            startedAt = System.currentTimeMillis();
            status = RequestStatus.TRANSFERRING;
        }
        if (isComplete() && completedAt == 0) {
            completedAt = System.currentTimeMillis();
            status = RequestStatus.COMPLETED;
        }
    }

    public void transferBytes(long bytes) {
        this.bytesTransferred = Math.min(fileSize, bytesTransferred + bytes);
        if (bytesTransferred > 0 && startedAt == 0) {
            startedAt = System.currentTimeMillis();
            status = RequestStatus.TRANSFERRING;
        }
        if (isComplete() && completedAt == 0) {
            completedAt = System.currentTimeMillis();
            status = RequestStatus.COMPLETED;
            if (user != null) user.addBytesTransferred(fileSize);
        }
    }

    public boolean isComplete() { return bytesTransferred >= fileSize; }
    public void reset() {
        this.bytesTransferred = 0;
        this.status = RequestStatus.QUEUED;
        this.startedAt = 0;
        this.completedAt = 0;
    }

    public long getId() { return id; }
    public User getUser() { return user; }
    public String getFilename() { return filename; }
    public FileType getFileType() { return fileType; }
    public long getFileSize() { return fileSize; }
    public long getBytesTransferred() { return bytesTransferred; }
    public long getBytesRemaining() { return fileSize - bytesTransferred; }
    public double getProgress() { return fileSize == 0 ? 1.0 : (double) bytesTransferred / fileSize; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public long getCreatedAt() { return createdAt; }
    public long getStartedAt() { return startedAt; }
    public long getCompletedAt() { return completedAt; }
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    public MemoryBlock getAllocatedBuffer() { return allocatedBuffer; }
    public void setAllocatedBuffer(MemoryBlock allocatedBuffer) {
        this.allocatedBuffer = allocatedBuffer;
        if (allocatedBuffer != null && status == RequestStatus.QUEUED)
            this.status = RequestStatus.WAITING_BUFFER;
    }

    public long getWaitTime() { return startedAt > 0 ? startedAt - createdAt : System.currentTimeMillis() - createdAt; }
    public long getTurnaroundTime() { return completedAt > 0 ? completedAt - createdAt : 0; }

    public String getFormattedSize() {
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return String.format("%.1f KB", fileSize / 1024.0);
        if (fileSize < 1024 * 1024 * 1024) return String.format("%.1f MB", fileSize / (1024.0 * 1024));
        return String.format("%.2f GB", fileSize / (1024.0 * 1024 * 1024));
    }

    @Override public String toString() { return String.format("Request #%d: %s (%s) - %s", id, filename, getFormattedSize(), status); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((FileRequest) o).id;
    }
    @Override public int hashCode() { return Long.hashCode(id); }
}
