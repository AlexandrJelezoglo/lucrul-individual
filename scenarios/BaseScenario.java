package scenarios;

import model.FileRequest;
import model.FileType;
import model.User;

import java.util.List;
import java.util.Random;

public abstract class BaseScenario implements Scenario {
    protected final Random random = new Random();
    protected int tickCount = 0;
    protected int totalRequestsGenerated = 0;

    protected static final String[] IMAGE_NAMES = {"photo_%d.jpg", "screenshot_%d.png", "banner_%d.gif", "avatar_%d.png"};
    protected static final String[] BINARY_NAMES = {"app_%d.exe", "library_%d.dll", "module_%d.so", "patch_%d.bin"};
    protected static final String[] SOURCE_NAMES = {"Main_%d.java", "utils_%d.py", "config_%d.js", "index_%d.html"};
    protected static final String[] DOC_NAMES = {"report_%d.pdf", "manual_%d.doc", "readme_%d.txt", "notes_%d.md"};
    protected static final String[] ARCHIVE_NAMES = {"backup_%d.zip", "project_%d.tar.gz", "data_%d.7z"};

    protected String generateFilename(FileType type) {
        String[] templates = switch (type) {
            case IMAGE -> IMAGE_NAMES;
            case BINARY -> BINARY_NAMES;
            case SOURCE -> SOURCE_NAMES;
            case DOCUMENT -> DOC_NAMES;
            case ARCHIVE -> ARCHIVE_NAMES;
            default -> new String[]{"file_%d.dat"};
        };
        return String.format(templates[random.nextInt(templates.length)], random.nextInt(10000));
    }

    protected long generateFileSize(long min, long max) { return min + (long) (random.nextDouble() * (max - min)); }

    protected long generateTypicalFileSize(FileType type) {
        return switch (type) {
            case IMAGE -> generateFileSize(50 * 1024, 5 * 1024 * 1024);
            case BINARY -> generateFileSize(100 * 1024, 50 * 1024 * 1024);
            case SOURCE -> generateFileSize(1024, 500 * 1024);
            case DOCUMENT -> generateFileSize(10 * 1024, 10 * 1024 * 1024);
            case ARCHIVE -> generateFileSize(1024 * 1024, 100 * 1024 * 1024);
            default -> generateFileSize(1024, 1024 * 1024);
        };
    }

    protected User pickRandomUser(List<User> users) {
        return users.isEmpty() ? null : users.get(random.nextInt(users.size()));
    }

    protected FileType pickRandomFileType(double img, double bin, double src, double doc, double arch) {
        double total = img + bin + src + doc + arch;
        double roll = random.nextDouble() * total;
        if (roll < img) return FileType.IMAGE;
        roll -= img;
        if (roll < bin) return FileType.BINARY;
        roll -= bin;
        if (roll < src) return FileType.SOURCE;
        roll -= src;
        if (roll < doc) return FileType.DOCUMENT;
        return FileType.ARCHIVE;
    }

    protected FileRequest createRequest(User user, FileType type) {
        totalRequestsGenerated++;
        return new FileRequest(user, generateFilename(type), generateTypicalFileSize(type));
    }

    protected FileRequest createRequest(User user, FileType type, long minSize, long maxSize) {
        totalRequestsGenerated++;
        return new FileRequest(user, generateFilename(type), generateFileSize(minSize, maxSize));
    }

    @Override public void reset() { tickCount = 0; totalRequestsGenerated = 0; }
    public int getTotalRequestsGenerated() { return totalRequestsGenerated; }
}
