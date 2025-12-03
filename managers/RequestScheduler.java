package managers;

import model.FileRequest;
import model.RequestStatus;
import model.LogEntry;

import java.util.*;
import java.util.function.Consumer;

public class RequestScheduler {
    private final LinkedList<FileRequest> queue;
    private SchedulingAlgorithm algorithm;
    private int quantumBytes;
    private int currentQuantumUsed;
    private FileRequest currentRequest;
    private Consumer<LogEntry> logger;
    private int rrIndex = 0;

    public RequestScheduler(int quantumBytes) {
        this.queue = new LinkedList<>();
        this.algorithm = SchedulingAlgorithm.FCFS;
        this.quantumBytes = quantumBytes;
        this.currentQuantumUsed = 0;
        this.currentRequest = null;
    }

    public void setLogger(Consumer<LogEntry> logger) { this.logger = logger; }
    private void log(LogEntry entry) { if (logger != null) logger.accept(entry); }

    public void setAlgorithm(SchedulingAlgorithm algorithm) {
        this.algorithm = algorithm;
        this.currentRequest = null;
        this.rrIndex = 0;
        log(LogEntry.info("Scheduler", "Algorithm changed to: " + algorithm.getDisplayName()));
    }
    public SchedulingAlgorithm getAlgorithm() { return algorithm; }
    public void setQuantumBytes(int q) { quantumBytes = q; }
    public int getQuantumBytes() { return quantumBytes; }

    public synchronized void enqueue(FileRequest request) {
        request.setStatus(RequestStatus.QUEUED);
        queue.add(request);
        log(LogEntry.info("Scheduler", String.format("Enqueued request #%d: %s (%s)",
            request.getId(), request.getFilename(), request.getFormattedSize())));
    }

    public synchronized boolean dequeue(FileRequest request) {
        boolean removed = queue.remove(request);
        if (removed) {
            request.setStatus(RequestStatus.CANCELLED);
            if (currentRequest != null && currentRequest.equals(request)) currentRequest = null;
        }
        return removed;
    }

    public synchronized void removeFromQueue(FileRequest request) {
        queue.remove(request);
        if (currentRequest != null && currentRequest.equals(request)) currentRequest = null;
        if (rrIndex >= queue.size()) rrIndex = 0;
    }

    public synchronized FileRequest getNextRequest() {
        if (queue.isEmpty()) { currentRequest = null; return null; }
        FileRequest next = switch (algorithm) {
            case FCFS -> selectFCFS();
            case SJF -> selectSJF();
            case SRTF -> selectSRTF();
            case ROUND_ROBIN -> selectRoundRobin();
            case SPN -> selectSPN();
        };
        if (next != currentRequest) {
            currentRequest = next;
            currentQuantumUsed = 0;
        }
        return next;
    }

    private FileRequest selectFCFS() {
        return queue.isEmpty() ? null : queue.getFirst();
    }

    private FileRequest selectSJF() {
        FileRequest shortest = null;
        long shortestSize = Long.MAX_VALUE;
        for (FileRequest req : queue) {
            if (req.getBytesRemaining() < shortestSize) {
                shortestSize = req.getBytesRemaining();
                shortest = req;
            }
        }
        return shortest;
    }

    private FileRequest selectSRTF() {
        return selectSJF();  // Same logic - pick shortest remaining
    }

    private FileRequest selectRoundRobin() {
        if (queue.isEmpty()) return null;
        if (rrIndex >= queue.size()) rrIndex = 0;
        return queue.get(rrIndex);
    }

    private FileRequest selectSPN() {
        // Like SJF but respects quantum - stick with current if quantum not expired
        if (currentRequest != null && queue.contains(currentRequest) && currentQuantumUsed < quantumBytes) {
            return currentRequest;
        }
        currentQuantumUsed = 0;
        return selectSJF();
    }

    public synchronized void notifyBytesTransferred(FileRequest request, long bytes) {
        currentQuantumUsed += bytes;
        // For Round Robin, advance to next after quantum
        if (algorithm == SchedulingAlgorithm.ROUND_ROBIN && currentQuantumUsed >= quantumBytes) {
            rrIndex = (rrIndex + 1) % Math.max(1, queue.size());
            currentQuantumUsed = 0;
        }
    }

    public synchronized void completeRequest(FileRequest request) {
        queue.remove(request);
        if (currentRequest != null && currentRequest.equals(request)) currentRequest = null;
        log(LogEntry.info("Scheduler", String.format("Request #%d completed. Wait: %dms, Turnaround: %dms",
            request.getId(), request.getWaitTime(), request.getTurnaroundTime())));
    }

    public synchronized int getQueueSize() { return queue.size(); }
    public synchronized List<FileRequest> getQueueSnapshot() { return new ArrayList<>(queue); }
    public synchronized boolean isEmpty() { return queue.isEmpty(); }
    public synchronized FileRequest getCurrentRequest() { return currentRequest; }

    public synchronized List<FileRequest> getSortedQueue() {
        List<FileRequest> sorted = new ArrayList<>(queue);
        switch (algorithm) {
            case SJF, SRTF, SPN -> sorted.sort(Comparator.comparingLong(FileRequest::getBytesRemaining));
            default -> {}
        }
        return sorted;
    }

    public synchronized void clear() {
        for (FileRequest req : queue) req.setStatus(RequestStatus.CANCELLED);
        queue.clear();
        currentRequest = null;
        rrIndex = 0;
        log(LogEntry.info("Scheduler", "Queue cleared"));
    }
}
