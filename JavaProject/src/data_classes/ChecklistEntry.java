package data_classes;

import org.json.JSONObject;
import org.json.JSONArray;

public class ChecklistEntry {
	
	public String name;
	public boolean checked;
	
	public ChecklistEntry(String name)
	{
		this.name = name;
		this.checked = false;
	}
	
	public ChecklistEntry(JSONObject json)
	{
		this.name = json.getString("name");
		this.checked = json.getBoolean("checked");
	}

	public JSONObject toJSON()
	{
		JSONObject json = new JSONObject();
		json.put("name", name);
		json.put("checked", checked);
		return json;
	}
}
