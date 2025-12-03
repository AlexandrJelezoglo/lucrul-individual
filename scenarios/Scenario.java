package scenarios;

import model.FileRequest;
import model.User;
import java.util.List;

public interface Scenario {
    String getName();
    String getDescription();
    List<FileRequest> tick(List<User> users);
    boolean isComplete();
    void reset();
    default int getProgress() { return isComplete() ? 100 : 0; }
}
