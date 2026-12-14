
package data_classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Represents a game's details and completion progress.
 */
public final class NotebookEntry {

    private final String name;
    private final String description;
    private final double playtime;
    private final List<String> tags;
    private final List<ChecklistEntry> checklist;

    public NotebookEntry(String name) {
        this(
            name, "", 0,
            List.of(),
            List.of(new ChecklistEntry("Beat the game"))
        );
    }

    public NotebookEntry(String name, String description,
                         double playtime, List<String> tags,
                         List<ChecklistEntry> checklist) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Enter a game name."
            );
        }

        if (!Double.isFinite(playtime) || playtime < 0) {
            throw new IllegalArgumentException(
                "Invalid playtime."
            );
        }

        this.name = name.trim();
        this.description = Objects.requireNonNull(description);
        this.playtime = playtime;
        this.tags = List.copyOf(tags);
        this.checklist = List.copyOf(checklist);
    }

    public NotebookEntry(JSONObject json) {
        this(
            json.getString("name"),
            json.optString("description", ""),
            json.optDouble("playtime", 0),
            readTags(json),
            readChecklist(json)
        );
    }

    private static List<String> readTags(JSONObject json) {

        List<String> tags = new ArrayList<>();
        JSONArray array = json.optJSONArray("tags");

        if (array != null) {
            for (int i = 0; i < array.length(); i++) {
                tags.add(array.getString(i));
            }
        }

        return tags;
    }

    private static List<ChecklistEntry> readChecklist(
            JSONObject json) {

        List<ChecklistEntry> objectives = new ArrayList<>();
        JSONArray array = json.getJSONArray("checklist");

        for (int i = 0; i < array.length(); i++) {
            objectives.add(
                new ChecklistEntry(array.getJSONObject(i))
            );
        }

        return objectives;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPlaytime() {
        return playtime;
    }

    public List<String> getTags() {
        return tags;
    }

    public List<ChecklistEntry> getChecklist() {
        return checklist;
    }

    public int getCompletedCount() {

        int completed = 0;

        for (ChecklistEntry objective : checklist) {
            if (objective.isChecked()) {
                completed++;
            }
        }

        return completed;
    }

    public double getCompletionPercentage() {

        if (checklist.isEmpty()) {
            return 0;
        }

        return 100.0 * getCompletedCount() / checklist.size();
    }

    public boolean isComplete() {
        return !checklist.isEmpty()
            && getCompletedCount() == checklist.size();
    }

    public JSONObject toJSON() {

        JSONArray objectives = new JSONArray();

        for (ChecklistEntry objective : checklist) {
            objectives.put(objective.toJSON());
        }

        JSONArray tagArray = new JSONArray();

        for (String tag : tags) {
            tagArray.put(tag);
        }

        return new JSONObject()
            .put("name", name)
            .put("description", description)
            .put("playtime", playtime)
            .put("tags", tagArray)
            .put("checklist", objectives);
    }

    @Override
    public String toString() {
        return String.format(
            Locale.ROOT,
            "%s | %.1f hrs | %.0f%% complete",
            name, playtime, getCompletionPercentage()
        );
    }
}
