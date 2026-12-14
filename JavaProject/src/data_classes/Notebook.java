
package data_classes;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Manages the collection of notebook entries.
 */
public final class Notebook {

    public static final String DIRECTORY = "notebook_data";

    private final List<NotebookEntry> entries = new ArrayList<>();

    private final NotebookRepository storage;

    public Notebook() {
        this(new NotebookStorage(Path.of(DIRECTORY)));
    }

    public Notebook(NotebookRepository storage) {
        this.storage = Objects.requireNonNull(storage);
    }

    public List<String> readFromDisk() throws IOException {

        List<String> warnings = new ArrayList<>();
        List<NotebookEntry> loaded = storage.loadAll(warnings);

        entries.clear();

        for (NotebookEntry entry : loaded) {

            try {

                validateName(entry.getName(), null);
                entries.add(entry);

            } catch (IllegalArgumentException e) {

                warnings.add(
                    entry.getName() + ": " + e.getMessage()
                );
            }
        }

        return warnings;
    }

    public List<NotebookEntry> getAllEntries() {
        return List.copyOf(entries);
    }

    private void validateName(String name, NotebookEntry original) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Game name cannot be empty."
            );
        }

        String invalid = "\\/:*?\"<>|";

        for (int i = 0; i < name.length(); i++) {

            if (invalid.indexOf(name.charAt(i)) >= 0
                    || Character.isISOControl(name.charAt(i))) {

                throw new IllegalArgumentException(
                    "Game name contains invalid characters."
                );
            }
        }

        if (name.endsWith(".")
                || name.getBytes(StandardCharsets.UTF_8).length > 240) {

            throw new IllegalArgumentException(
                "Game name is too long or ends with a period."
            );
        }

        String base = name.split("\\.", 2)[0]
            .toUpperCase(Locale.ROOT);

        if (base.matches("CON|PRN|AUX|NUL|COM[1-9]|LPT[1-9]")) {

            throw new IllegalArgumentException(
                "Game name is reserved by the operating system."
            );
        }

        for (NotebookEntry entry : entries) {

            if (entry != original
                    && entry.getName().equalsIgnoreCase(name)) {

                throw new IllegalArgumentException(
                    "This game already exists."
                );
            }
        }
    }

    public void saveNewEntry(NotebookEntry entry)
            throws IOException {

        validateName(entry.getName(), null);

        if (storage.exists(entry.getName())) {
            throw new IllegalArgumentException(
                "This game already exists on disk."
            );
        }

        storage.save(entry, false);

        entries.add(entry);
    }

    public void updateEntry(NotebookEntry original,
                            NotebookEntry updated)
            throws IOException {

        int index = entries.indexOf(original);

        if (index < 0) {
            throw new IllegalArgumentException("Entry not found.");
        }

        validateName(updated.getName(), original);

        boolean sameFile = storage.sameFile(
            original.getName(), updated.getName()
        );

        if (!sameFile && storage.exists(updated.getName())) {
            throw new IllegalArgumentException(
                "This game already exists on disk."
            );
        }

        if (sameFile
                && !original.getName().equals(updated.getName())) {

            throw new IllegalArgumentException(
                "For a case-only rename, first choose a different name."
            );
        }

        storage.save(updated, sameFile);

        if (!sameFile) {

            try {

                storage.delete(original.getName());

            } catch (IOException e) {

                try {

                    storage.delete(updated.getName());

                } catch (IOException rollback) {

                    e.addSuppressed(rollback);
                }

                throw e;
            }
        }

        entries.set(index, updated);
    }

    public void deleteEntry(NotebookEntry entry)
            throws IOException {

        if (!entries.contains(entry)) {
            throw new IllegalArgumentException("Entry not found.");
        }

        storage.delete(entry.getName());

        entries.remove(entry);
    }

    public List<NotebookEntry> findEntries(
            String query, String sort, String filter) {

        String search = query.trim().toLowerCase(Locale.ROOT);

        List<NotebookEntry> result = new ArrayList<>();

        for (NotebookEntry entry : entries) {

            boolean matches = entry.getName()
                .toLowerCase(Locale.ROOT).contains(search);

            for (String tag : entry.getTags()) {

                if (tag.toLowerCase(Locale.ROOT).contains(search)) {
                    matches = true;
                }
            }

            boolean statusMatches = switch (filter) {

                case "Not started" ->
                    entry.getPlaytime() == 0
                    && entry.getCompletedCount() == 0;

                case "In progress" ->
                    (entry.getPlaytime() > 0
                    || entry.getCompletedCount() > 0)
                    && !entry.isComplete();

                case "Completed" ->
                    entry.isComplete();

                default -> true;
            };

            if (matches && statusMatches) {
                result.add(entry);
            }
        }

        Comparator<NotebookEntry> alphabetical =
            Comparator.comparing(
                NotebookEntry::getName,
                String.CASE_INSENSITIVE_ORDER
            );

        Comparator<NotebookEntry> comparator = switch (sort) {

            case "Most Playtime" ->
                Comparator.comparingDouble(
                    NotebookEntry::getPlaytime
                ).reversed().thenComparing(alphabetical);

            case "Completion" ->
                Comparator.comparingDouble(
                    NotebookEntry::getCompletionPercentage
                ).reversed().thenComparing(alphabetical);

            default -> alphabetical;
        };

        result.sort(comparator);

        return result;
    }
}
