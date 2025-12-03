package model;

public enum RequestStatus {
    QUEUED("Queued"),
    WAITING_BUFFER("Waiting for Buffer"),
    TRANSFERRING("Transferring"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled");

    private final String displayName;

    RequestStatus(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
    @Override public String toString() { return displayName; }
}
