package model;

public enum UserGroup {
    ADMIN(2.0, Integer.MAX_VALUE),
    VIP(1.5, 100),
    STANDARD(1.0, 20),
    GUEST(0.5, 5);

    private final double bandwidthMultiplier;
    private final int maxConcurrentConnections;

    UserGroup(double bandwidthMultiplier, int maxConcurrentConnections) {
        this.bandwidthMultiplier = bandwidthMultiplier;
        this.maxConcurrentConnections = maxConcurrentConnections;
    }

    public double getBandwidthMultiplier() { return bandwidthMultiplier; }
    public int getMaxConcurrentConnections() { return maxConcurrentConnections; }
}
