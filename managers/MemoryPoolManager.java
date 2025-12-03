package managers;

import model.FileRequest;
import model.MemoryBlock;
import model.LogEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class MemoryPoolManager {
    private final List<MemoryBlock> blocks;
    private final int totalSize;
    private AllocationAlgorithm algorithm;
    private int lastAllocatedIndex;
    private Consumer<LogEntry> logger;

    public MemoryPoolManager(int totalSizeBytes) {
        this.totalSize = totalSizeBytes;
        this.blocks = new ArrayList<>();
        this.algorithm = AllocationAlgorithm.FIRST_FIT;
        this.lastAllocatedIndex = 0;
        blocks.add(new MemoryBlock(0, totalSizeBytes));
    }

    public void setLogger(Consumer<LogEntry> logger) { this.logger = logger; }
    private void log(LogEntry entry) { if (logger != null) logger.accept(entry); }

    public void setAlgorithm(AllocationAlgorithm algorithm) {
        this.algorithm = algorithm;
        log(LogEntry.info("MemoryPool", "Algorithm changed to: " + algorithm.getDisplayName()));
    }
    public AllocationAlgorithm getAlgorithm() { return algorithm; }

    public synchronized MemoryBlock allocate(FileRequest request, int requestedSize) {
        MemoryBlock block = switch (algorithm) {
            case FIRST_FIT -> allocateFirstFit(requestedSize);
            case BEST_FIT -> allocateBestFit(requestedSize);
            case WORST_FIT -> allocateWorstFit(requestedSize);
            case NEXT_FIT -> allocateNextFit(requestedSize);
        };
        if (block != null) {
            block.allocate(request);
            request.setAllocatedBuffer(block);
            log(LogEntry.info("MemoryPool", String.format("Allocated %d bytes at %d for Request #%d using %s",
                block.getSize(), block.getStartAddress(), request.getId(), algorithm)));
        } else {
            log(LogEntry.warning("MemoryPool", String.format("Failed to allocate %d bytes for Request #%d", requestedSize, request.getId())));
        }
        return block;
    }

    private MemoryBlock allocateFirstFit(int size) {
        for (int i = 0; i < blocks.size(); i++) {
            MemoryBlock block = blocks.get(i);
            if (block.isFree() && block.getSize() >= size) return splitAndAllocate(i, size);
        }
        return null;
    }

    private MemoryBlock allocateBestFit(int size) {
        int bestIndex = -1, bestSize = Integer.MAX_VALUE;
        for (int i = 0; i < blocks.size(); i++) {
            MemoryBlock block = blocks.get(i);
            if (block.isFree() && block.getSize() >= size && block.getSize() < bestSize) {
                bestSize = block.getSize();
                bestIndex = i;
            }
        }
        return bestIndex >= 0 ? splitAndAllocate(bestIndex, size) : null;
    }

    private MemoryBlock allocateWorstFit(int size) {
        int worstIndex = -1, worstSize = -1;
        for (int i = 0; i < blocks.size(); i++) {
            MemoryBlock block = blocks.get(i);
            if (block.isFree() && block.getSize() >= size && block.getSize() > worstSize) {
                worstSize = block.getSize();
                worstIndex = i;
            }
        }
        return worstIndex >= 0 ? splitAndAllocate(worstIndex, size) : null;
    }

    private MemoryBlock allocateNextFit(int size) {
        int n = blocks.size();
        for (int i = lastAllocatedIndex; i < n; i++) {
            MemoryBlock block = blocks.get(i);
            if (block.isFree() && block.getSize() >= size) {
                lastAllocatedIndex = i;
                return splitAndAllocate(i, size);
            }
        }
        for (int i = 0; i < lastAllocatedIndex && i < n; i++) {
            MemoryBlock block = blocks.get(i);
            if (block.isFree() && block.getSize() >= size) {
                lastAllocatedIndex = i;
                return splitAndAllocate(i, size);
            }
        }
        return null;
    }

    private MemoryBlock splitAndAllocate(int index, int requestedSize) {
        MemoryBlock block = blocks.get(index);
        if (block.getSize() > requestedSize) {
            MemoryBlock remainder = block.split(requestedSize);
            if (remainder != null) blocks.add(index + 1, remainder);
        }
        return block;
    }

    public synchronized void free(MemoryBlock block) {
        if (block == null || block.isFree()) return;
        int index = blocks.indexOf(block);
        if (index < 0) { log(LogEntry.error("MemoryPool", "Attempted to free unknown block")); return; }
        log(LogEntry.info("MemoryPool", String.format("Freed %d bytes at %d", block.getSize(), block.getStartAddress())));
        block.free();
        if (index + 1 < blocks.size()) {
            MemoryBlock next = blocks.get(index + 1);
            if (next.isFree()) { block.mergeWith(next); blocks.remove(index + 1); }
        }
        if (index > 0) {
            MemoryBlock prev = blocks.get(index - 1);
            if (prev.isFree()) { prev.mergeWith(block); blocks.remove(index); }
        }
    }

    public synchronized void freeRequest(FileRequest request) {
        for (MemoryBlock block : blocks) {
            if (block.isAllocated() && block.getAllocatedTo() != null && block.getAllocatedTo().equals(request)) {
                free(block);
                request.setAllocatedBuffer(null);
                return;
            }
        }
    }

    public int getTotalSize() { return totalSize; }
    public synchronized int getAllocatedSize() {
        int alloc = 0;
        for (MemoryBlock b : blocks) if (b.isAllocated()) alloc += b.getSize();
        return alloc;
    }
    public synchronized int getFreeSize() { return totalSize - getAllocatedSize(); }
    public synchronized int getLargestFreeBlock() {
        int largest = 0;
        for (MemoryBlock b : blocks) if (b.isFree() && b.getSize() > largest) largest = b.getSize();
        return largest;
    }
    public synchronized int getFragmentCount() {
        int count = 0;
        for (MemoryBlock b : blocks) if (b.isFree()) count++;
        return count;
    }
    public synchronized double getFragmentationRatio() {
        int freeSize = getFreeSize(), largestFree = getLargestFreeBlock();
        return freeSize == 0 ? 0 : 1.0 - ((double) largestFree / freeSize);
    }
    public synchronized List<MemoryBlock> getBlocks() { return new ArrayList<>(blocks); }
    public synchronized int getBlockCount() { return blocks.size(); }
    public synchronized int getAllocatedBlockCount() {
        int count = 0;
        for (MemoryBlock b : blocks) if (b.isAllocated()) count++;
        return count;
    }
    public synchronized boolean canAllocate(int size) {
        for (MemoryBlock b : blocks) if (b.isFree() && b.getSize() >= size) return true;
        return false;
    }
    public synchronized void reset() {
        blocks.clear();
        blocks.add(new MemoryBlock(0, totalSize));
        lastAllocatedIndex = 0;
        log(LogEntry.info("MemoryPool", "Memory pool reset"));
    }
}
