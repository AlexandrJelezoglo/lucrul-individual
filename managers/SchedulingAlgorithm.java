package managers;

public enum SchedulingAlgorithm {
    FCFS("First Come First Served", "Process requests in order of arrival"),
    SJF("Shortest Job First", "Prioritize smaller files"),
    SRTF("Shortest Remaining Time", "Preemptive SJF - interrupt for shorter requests"),
    ROUND_ROBIN("Round Robin", "Each request gets equal time slices"),
    SPN("Shortest Process Next", "SJF with quantum boundaries");

    private final String displayName;
    private final String description;

    SchedulingAlgorithm(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    @Override public String toString() { return displayName; }
}
