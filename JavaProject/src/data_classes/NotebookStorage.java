
package data_classes;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Stores and retrieves notebook entries using JSON files.
 */
public final class NotebookStorage
        implements NotebookRepository {

    public static final String EXTENSION = ".nb";

    private final Path directory;

    public NotebookStorage(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    private Path pathFor(String name) {

        Path path = directory.resolve(
            name + EXTENSION
        ).normalize();

        if (!directory.equals(path.getParent())) {
            throw new IllegalArgumentException(
                "Invalid game name."
            );
        }

        return path;
    }

    @Override
    public List<NotebookEntry> loadAll(List<String> warnings)
            throws IOException {

        Files.createDirectories(directory);

        List<NotebookEntry> entries = new ArrayList<>();

        try (Stream<Path> files = Files.list(directory)) {

            for (Path file : (Iterable<Path>) files.sorted()::iterator) {

                if (!Files.isRegularFile(file)
                        || !file.toString().endsWith(EXTENSION)) {
                    continue;
                }

                try {

                    NotebookEntry entry = new NotebookEntry(
                        new JSONObject(Files.readString(file))
                    );

                    if (!file.getFileName().toString().equals(
                            entry.getName() + EXTENSION)) {

                        throw new IllegalArgumentException(
                            "File name and game name differ."
                        );
                    }

                    entries.add(entry);

                } catch (IOException | JSONException
                        | IllegalArgumentException e) {

                    warnings.add(
                        file.getFileName() + ": " + e.getMessage()
                    );
                }
            }
        }

        return entries;
    }

    @Override
    public boolean exists(String name) {
        return Files.exists(pathFor(name));
    }

    @Override
    public boolean sameFile(String firstName, String secondName)
            throws IOException {

        Path first = pathFor(firstName);
        Path second = pathFor(secondName);

        return first.equals(second)
            || (Files.exists(first)
                && Files.exists(second)
                && Files.isSameFile(first, second));
    }

    @Override
    public void save(NotebookEntry entry, boolean replace)
            throws IOException {

        Files.createDirectories(directory);

        Path target = pathFor(entry.getName());

        Path temp = Files.createTempFile(
            directory, "entry-", ".tmp"
        );

        try {

            Files.writeString(temp, entry.toJSON().toString(4));

            if (!replace) {

                Files.move(temp, target);

            } else {

                try {

                    Files.move(
                        temp, target,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                    );

                } catch (AtomicMoveNotSupportedException e) {

                    Files.move(
                        temp, target,
                        StandardCopyOption.REPLACE_EXISTING
                    );
                }
            }

        } finally {

            Files.deleteIfExists(temp);
        }
    }

    @Override
    public void delete(String name) throws IOException {
        Files.deleteIfExists(pathFor(name));
    }
}
