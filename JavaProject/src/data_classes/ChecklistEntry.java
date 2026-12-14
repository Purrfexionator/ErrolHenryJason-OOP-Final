package data_classes;

import java.util.Objects;
import org.json.JSONObject;

/**
 * Represents an achievement or objective within a game.
 */
public final class ChecklistEntry {

    private final String name;
    private final String description;
    private final String difficulty;
    private final boolean checked;

    public ChecklistEntry(String name) {
        this(name, "", "Medium", false);
    }

    public ChecklistEntry(String name, String description,
                          String difficulty, boolean checked) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Enter an objective name."
            );
        }

        if (!"Easy".equals(difficulty)
                && !"Medium".equals(difficulty)
                && !"Hard".equals(difficulty)) {

            throw new IllegalArgumentException(
                "Invalid objective difficulty."
            );
        }

        this.name = name.trim();
        this.description = Objects.requireNonNull(description);
        this.difficulty = difficulty;
        this.checked = checked;
    }

    public ChecklistEntry(JSONObject json) {
        this(
            json.getString("name"),
            json.optString("description", ""),
            json.optString("difficulty", "Medium"),
            json.getBoolean("checked")
        );
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public boolean isChecked() {
        return checked;
    }

    public ChecklistEntry withChecked(boolean checked) {
        return new ChecklistEntry(
            name, description, difficulty, checked
        );
    }

    public JSONObject toJSON() {
        return new JSONObject()
            .put("name", name)
            .put("description", description)
            .put("difficulty", difficulty)
            .put("checked", checked);
    }
}