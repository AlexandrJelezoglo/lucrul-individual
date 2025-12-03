package scenarios;

import model.FileRequest;
import model.FileType;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class RushHourScenario extends BaseScenario {
    private final int durationTicks;
    private final int peakStart, peakEnd;

    public RushHourScenario() { this(600, 100, 400); }
    public RushHourScenario(int durationTicks, int peakStart, int peakEnd) {
        this.durationTicks = durationTicks;
        this.peakStart = peakStart;
        this.peakEnd = peakEnd;
    }

    @Override public String getName() { return "Rush Hour"; }
    @Override public String getDescription() { return "High volume of small requests - tests SJF"; }

    @Override
    public List<FileRequest> tick(List<User> users) {
        List<FileRequest> requests = new ArrayList<>();
        tickCount++;
        if (tickCount > durationTicks || users.isEmpty()) return requests;

        double rate;
        if (tickCount < peakStart) rate = 0.2 + (0.6 * tickCount / peakStart);
        else if (tickCount <= peakEnd) rate = 0.8;
        else {
            int remaining = durationTicks - tickCount;
            int declineLength = durationTicks - peakEnd;
            rate = 0.2 + (0.6 * remaining / declineLength);
        }

        while (random.nextDouble() < rate) {
            User user = pickRandomUser(users);
            FileType type = pickRandomFileType(0.15, 0.05, 0.4, 0.35, 0.05);
            requests.add(createRequest(user, type, 1024, 200 * 1024));
            rate -= 0.5;
        }
        return requests;
    }

    @Override public boolean isComplete() { return tickCount >= durationTicks; }
    @Override public int getProgress() { return Math.min(100, (tickCount * 100) / durationTicks); }
}
