package model;

public class MemoryBlock {
    private final int startAddress;
    private int size;
    private boolean allocated;
    private FileRequest allocatedTo;
    private long allocationTime;

    public MemoryBlock(int startAddress, int size) {
        this.startAddress = startAddress;
        this.size = size;
        this.allocated = false;
        this.allocatedTo = null;
        this.allocationTime = 0;
    }

    public boolean allocate(FileRequest request) {
        if (allocated) return false;
        this.allocated = true;
        this.allocatedTo = request;
        this.allocationTime = System.currentTimeMillis();
        return true;
    }

    public void free() {
        this.allocated = false;
        this.allocatedTo = null;
        this.allocationTime = 0;
    }

    public MemoryBlock split(int requestedSize) {
        if (requestedSize >= size) return null;
        int remainingSize = size - requestedSize;
        int newBlockStart = startAddress + requestedSize;
        this.size = requestedSize;
        return new MemoryBlock(newBlockStart, remainingSize);
    }

    public boolean canMergeWith(MemoryBlock other) {
        if (this.allocated || other.allocated) return false;
        return (this.startAddress + this.size == other.startAddress) ||
               (other.startAddress + other.size == this.startAddress);
    }

    public void mergeWith(MemoryBlock other) {
        this.size += other.size;
    }

    public int getStartAddress() { return startAddress; }
    public int getEndAddress() { return startAddress + size - 1; }
    public int getSize() { return size; }
    public boolean isAllocated() { return allocated; }
    public boolean isFree() { return !allocated; }
    public FileRequest getAllocatedTo() { return allocatedTo; }
    public long getAllocationTime() { return allocationTime; }

    public String getFormattedSize() {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        return String.format("%.1f MB", size / (1024.0 * 1024));
    }

    @Override
    public String toString() {
        if (allocated) {
            return String.format("Block[%d-%d, %s, USED by Request #%d]",
                startAddress, getEndAddress(), getFormattedSize(),
                allocatedTo != null ? allocatedTo.getId() : -1);
        }
        return String.format("Block[%d-%d, %s, FREE]", startAddress, getEndAddress(), getFormattedSize());
    }
}
