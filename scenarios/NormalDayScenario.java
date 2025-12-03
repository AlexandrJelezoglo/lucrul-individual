package scenarios;

import model.FileRequest;
import model.FileType;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class NormalDayScenario extends BaseScenario {
    private final int durationTicks;
    private final double requestsPerTick;

    public NormalDayScenario() { this(1000, 0.3); }
    public NormalDayScenario(int durationTicks, double requestsPerTick) {
        this.durationTicks = durationTicks;
        this.requestsPerTick = requestsPerTick;
    }

    @Override public String getName() { return "Normal Day"; }
    @Override public String getDescription() { return "Steady stream of mixed file requests"; }

    @Override
    public List<FileRequest> tick(List<User> users) {
        List<FileRequest> requests = new ArrayList<>();
        tickCount++;
        if (tickCount > durationTicks || users.isEmpty()) return requests;
        if (random.nextDouble() < requestsPerTick) {
            User user = pickRandomUser(users);
            FileType type = pickRandomFileType(0.3, 0.1, 0.3, 0.2, 0.1);
            requests.add(createRequest(user, type));
        }
        if (random.nextDouble() < 0.05) {
            User user = pickRandomUser(users);
            FileType type = pickRandomFileType(0.3, 0.1, 0.3, 0.2, 0.1);
            requests.add(createRequest(user, type));
        }
        return requests;
    }

    @Override public boolean isComplete() { return tickCount >= durationTicks; }
    @Override public int getProgress() { return Math.min(100, (tickCount * 100) / durationTicks); }
}
