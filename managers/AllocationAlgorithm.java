package managers;

public enum AllocationAlgorithm {
    FIRST_FIT("First Fit", "Allocates first block large enough"),
    BEST_FIT("Best Fit", "Allocates smallest block that fits"),
    WORST_FIT("Worst Fit", "Allocates largest available block"),
    NEXT_FIT("Next Fit", "First Fit starting from last allocation");

    private final String displayName;
    private final String description;

    AllocationAlgorithm(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    @Override public String toString() { return displayName; }
}
