package data_classes;

import java.io.File;
import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.ArrayList;

import org.json.JSONObject;
import org.json.JSONException;

public class Notebook {

    public static final String DIRECTORY = "notebook_data/";
    public static final String EXTENSION = ".nb";

    private ArrayList<NotebookEntry> entries;

    public Notebook() {

        entries = new ArrayList<NotebookEntry>();
    }

    public void readFromDisk() {

        entries.clear();

        File dir = new File(DIRECTORY);

        if (!dir.exists()) {
            dir.mkdirs();
        }

        File[] files = dir.listFiles();

        if (files == null) {
            return;
        }

        for (int i = 0; i < files.length; i++) {

            try {

                File f = files[i];

                if (f.isFile() &&
                    f.getName().endsWith(EXTENSION)) {

                    JSONObject data = new JSONObject(
                        Files.readString(f.toPath())
                    );

                    entries.add(new NotebookEntry(data));
                }

            } catch (IOException | JSONException e) {

                System.out.println("Failed to read file");
            }
        }
    }

    public void AddEntry(NotebookEntry entry) {

        entries.add(entry);
    }

    public ArrayList<NotebookEntry> GetAllEntries() {

        return new ArrayList<NotebookEntry>(entries);
    }

    // Check for invalid or duplicate game names
    private void validateName(String name, NotebookEntry original) {

        if (name == null || name.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Game name cannot be empty."
            );
        }

        String invalid = "\\/:*?\"<>|";

        for (int i = 0; i < name.length(); i++) {

            if (invalid.indexOf(name.charAt(i)) != -1 ||
                Character.isISOControl(name.charAt(i))) {

                throw new IllegalArgumentException(
                    "Game name contains invalid characters."
                );
            }
        }

        if (name.endsWith(".")) {

            throw new IllegalArgumentException(
                "Game name cannot end with a period."
            );
        }

        for (int i = 0; i < entries.size(); i++) {

            NotebookEntry entry = entries.get(i);

            if (entry != original &&
                entry.name.trim().equalsIgnoreCase(name.trim())) {

                throw new IllegalArgumentException(
                    "This game already exists."
                );
            }
        }
    }

    // Save and add a new game
    public void saveNewEntry(NotebookEntry entry)
        throws IOException {

        validateName(entry.name, null);

        Path path = Paths.get(
            DIRECTORY, entry.name + EXTENSION
        );

        if (Files.exists(path)) {

            throw new IllegalArgumentException(
                "This game already exists."
            );
        }

        entry.saveToDisk();

        AddEntry(entry);
    }

    // Update an existing game
    public void updateEntry(NotebookEntry original,
                            NotebookEntry updated)
        throws IOException {

        int index = entries.indexOf(original);

        if (index == -1) {

            throw new IllegalArgumentException(
                "Entry not found."
            );
        }

        validateName(updated.name, original);

        Path oldPath = Paths.get(
            DIRECTORY, original.name + EXTENSION
        );

        Path newPath = Paths.get(
            DIRECTORY, updated.name + EXTENSION
        );

        boolean sameFile = oldPath.equals(newPath);

        if (Files.exists(oldPath) && Files.exists(newPath)) {

            sameFile = Files.isSameFile(oldPath, newPath);
        }

        if (!sameFile && Files.exists(newPath)) {

            throw new IllegalArgumentException(
                "This game already exists."
            );
        }

        updated.saveToDisk();

        // Remove old file if the game was renamed
        if (!sameFile) {

            try {

                Files.deleteIfExists(oldPath);

            } catch (IOException e) {

                // Undo the new file if deleting the old one failed
                Files.deleteIfExists(newPath);

                throw e;
            }
        }

        entries.set(index, updated);
    }

    // Delete an existing game
    public void deleteEntry(NotebookEntry entry)
        throws IOException {

        if (!entries.contains(entry)) {

            throw new IllegalArgumentException(
                "Entry not found."
            );
        }

        Path path = Paths.get(
            DIRECTORY, entry.name + EXTENSION
        );

        Files.deleteIfExists(path);

        entries.remove(entry);
    }
}