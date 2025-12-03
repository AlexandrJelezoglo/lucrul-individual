package scenarios;

import model.FileRequest;
import model.FileType;
import model.User;
import java.util.ArrayList;
import java.util.List;

public class BackupScenario extends BaseScenario {
    private final int durationTicks;
    private final int totalBackups;
    private int backupsStarted = 0;

    public BackupScenario() { this(500, 5); }
    public BackupScenario(int durationTicks, int totalBackups) {
        this.durationTicks = durationTicks;
        this.totalBackups = totalBackups;
    }

    @Override public String getName() { return "Backup Window"; }
    @Override public String getDescription() { return "Large file transfers - tests memory allocation"; }

    @Override
    public List<FileRequest> tick(List<User> users) {
        List<FileRequest> requests = new ArrayList<>();
        tickCount++;
        if (tickCount > durationTicks || users.isEmpty()) return requests;

        int interval = durationTicks / (totalBackups + 1);
        if (backupsStarted < totalBackups && tickCount % interval == 0) {
            User user = pickRandomUser(users);
            FileType type = random.nextBoolean() ? FileType.ARCHIVE : FileType.BINARY;
            FileRequest req = createRequest(user, type, 10 * 1024 * 1024, 100 * 1024 * 1024);
            req.setPriority(30);
            requests.add(req);
            backupsStarted++;
        }

        if (random.nextDouble() < 0.1) {
            User user = pickRandomUser(users);
            FileType type = pickRandomFileType(0.3, 0.0, 0.5, 0.2, 0.0);
            FileRequest req = createRequest(user, type, 1024, 50 * 1024);
            req.setPriority(70);
            requests.add(req);
        }
        return requests;
    }

    @Override public boolean isComplete() { return tickCount >= durationTicks; }
    @Override public int getProgress() { return Math.min(100, (tickCount * 100) / durationTicks); }
    @Override public void reset() { super.reset(); backupsStarted = 0; }
}
