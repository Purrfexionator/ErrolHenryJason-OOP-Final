package data_classes;

import org.json.JSONObject;

public class ChecklistEntry {

    public String name;
    public boolean checked;
    public String description;
    public String difficulty;
    public double timeSpent;

    public ChecklistEntry(String name) {

        this.name = name;
        this.checked = false;
        this.description = "";
        this.difficulty = "Medium";
        this.timeSpent = 0;
    }

    public ChecklistEntry(JSONObject json) {

        this.name = json.getString("name");
        this.checked = json.getBoolean("checked");

        this.description = json.optString("description", "");
        this.difficulty = json.optString("difficulty", "Medium");
        this.timeSpent = json.optDouble("timeSpent", 0);
    }

    public JSONObject toJSON() {

        JSONObject json = new JSONObject();

        json.put("name", name);
        json.put("checked", checked);
        json.put("description", description);
        json.put("difficulty", difficulty);
        json.put("timeSpent", timeSpent);

        return json;
    }
}