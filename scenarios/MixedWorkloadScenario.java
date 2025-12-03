package scenarios;

import model.FileRequest;
import model.FileType;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class MixedWorkloadScenario extends BaseScenario {
    private final int durationTicks;
    private double currentIntensity = 0.3;

    public MixedWorkloadScenario() { this(800); }
    public MixedWorkloadScenario(int durationTicks) { this.durationTicks = durationTicks; }

    @Override public String getName() { return "Mixed Workload"; }
    @Override public String getDescription() { return "Varied traffic - tests Round Robin fairness"; }

    @Override
    public List<FileRequest> tick(List<User> users) {
        List<FileRequest> requests = new ArrayList<>();
        tickCount++;
        if (tickCount > durationTicks || users.isEmpty()) return requests;

        currentIntensity = 0.2 + 0.4 * Math.sin(tickCount * 0.02) + 0.4 * Math.abs(Math.sin(tickCount * 0.005));
        currentIntensity = Math.max(0.1, Math.min(0.9, currentIntensity));

        if (random.nextDouble() < currentIntensity) {
            User user = pickWeightedUser(users);
            FileType type = pickTypeForUser(user);
            FileRequest req = createRequest(user, type);
            if (user.getActiveConnections() == 0) req.setPriority(req.getPriority() + 10);
            requests.add(req);
        }

        if (random.nextDouble() < 0.03) {
            int burstSize = 2 + random.nextInt(3);
            for (int i = 0; i < burstSize && !users.isEmpty(); i++) {
                User user = pickRandomUser(users);
                requests.add(createRequest(user, FileType.SOURCE, 1024, 100 * 1024));
            }
        }
        return requests;
    }

    private User pickWeightedUser(List<User> users) {
        List<User> weighted = new ArrayList<>();
        for (User user : users) {
            int weight = switch (user.getGroup()) {
                case ADMIN -> 4; case VIP -> 3; case STANDARD -> 2; case GUEST -> 1;
            };
            for (int i = 0; i < weight; i++) weighted.add(user);
        }
        return weighted.isEmpty() ? pickRandomUser(users) : weighted.get(random.nextInt(weighted.size()));
    }

    private FileType pickTypeForUser(User user) {
        if (user == null) return FileType.OTHER;
        return switch (user.getGroup()) {
            case ADMIN -> pickRandomFileType(0.1, 0.3, 0.2, 0.2, 0.2);
            case VIP -> pickRandomFileType(0.3, 0.1, 0.3, 0.2, 0.1);
            case STANDARD -> pickRandomFileType(0.3, 0.05, 0.4, 0.2, 0.05);
            case GUEST -> pickRandomFileType(0.4, 0.0, 0.3, 0.3, 0.0);
        };
    }

    @Override public boolean isComplete() { return tickCount >= durationTicks; }
    @Override public int getProgress() { return Math.min(100, (tickCount * 100) / durationTicks); }
}
