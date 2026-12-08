package data_classes;

import org.json.JSONObject;
import org.json.JSONArray;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;

public class NotebookEntry {

    public String name;
    public String description;
    public double playtime;

    public ArrayList<String> tags;

    private ArrayList<ChecklistEntry> checklist;

    public NotebookEntry(String name) {

        this.name = name;
        this.description = "";
        this.playtime = 0;

        this.tags = new ArrayList<String>();

        this.checklist = new ArrayList<ChecklistEntry>();

        this.checklist.add(
            new ChecklistEntry("Beat the game")
        );
    }

    public NotebookEntry(JSONObject json) {

        this.name = json.getString("name");
        this.description = json.optString("description", "");
        this.playtime = json.optDouble("playtime", 0);

        this.tags = new ArrayList<String>();

        JSONArray tagData = json.optJSONArray("tags");

        if (tagData != null) {

            for (int i = 0; i < tagData.length(); i++) {

                tags.add(tagData.getString(i));
            }
        }

        this.checklist = new ArrayList<ChecklistEntry>();

        JSONArray checks = json.getJSONArray("checklist");

        for (int i = 0; i < checks.length(); i++) {

            JSONObject checkData = checks.getJSONObject(i);

            this.checklist.add(
                new ChecklistEntry(checkData)
            );
        }
    }

    public ArrayList<ChecklistEntry> getChecklist() {

        return new ArrayList<ChecklistEntry>(checklist);
    }

    public void setChecklist(ArrayList<ChecklistEntry> objectives) {

        this.checklist = new ArrayList<ChecklistEntry>(objectives);
    }

    public double getCompletionPercentage() {

        if (checklist.size() == 0) {
            return 0;
        }

        int completed = 0;

        for (int i = 0; i < checklist.size(); i++) {

            if (checklist.get(i).checked) {
                completed++;
            }
        }

        return 100.0 * completed / checklist.size();
    }

    public JSONObject toJSON() {

        JSONObject json = new JSONObject();

        json.put("name", name);
        json.put("description", description);
        json.put("playtime", playtime);

        JSONArray tagData = new JSONArray();

        for (int i = 0; i < tags.size(); i++) {

            tagData.put(tags.get(i));
        }

        json.put("tags", tagData);

        JSONArray checks = new JSONArray();

        for (int i = 0; i < checklist.size(); i++) {

            checks.put(checklist.get(i).toJSON());
        }

        json.put("checklist", checks);

        return json;
    }

    public void saveToDisk() throws IOException {

        Path directory = Paths.get(Notebook.DIRECTORY);

        Files.createDirectories(directory);

        Path path = directory.resolve(
            name + Notebook.EXTENSION
        );

        Path temp = Files.createTempFile(directory, "entry", ".tmp");

        try {

            Files.writeString(temp, this.toJSON().toString(4));

            Files.move(temp, path,
                StandardCopyOption.REPLACE_EXISTING);

        } finally {

            Files.deleteIfExists(temp);
        }
    }

    @Override
    public String toString() {

        return name + " | " + playtime + " hrs | "
            + String.format("%.0f", getCompletionPercentage())
            + "% complete";
    }
}