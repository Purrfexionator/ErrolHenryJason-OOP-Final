
package data_classes;

import java.io.IOException;
import java.util.List;

/**
 * Defines the operations required for notebook storage.
 */
public interface NotebookRepository {

    List<NotebookEntry> loadAll(List<String> warnings)
        throws IOException;

    boolean exists(String name)
        throws IOException;

    boolean sameFile(String firstName, String secondName)
        throws IOException;

    void save(NotebookEntry entry, boolean replace)
        throws IOException;

    void delete(String name)
        throws IOException;
}
