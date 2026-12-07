package data_classes;

import org.json.JSONObject;
import org.json.JSONArray;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class NotebookEntry {

	public String name;
	public float playtime;
	public ArrayList<String> tags;
	private ArrayList<ChecklistEntry> checklist;
	
	public NotebookEntry(String name)
	{
		this.name = name;
		this.playtime = 0;
		
		this.tags = new ArrayList<String>();
		this.checklist = new ArrayList<ChecklistEntry>();
		this.checklist.add(new ChecklistEntry("win"));
	}
	
	public NotebookEntry(JSONObject json)
	{
		this.name = json.getString("name");
		this.playtime = json.getFloat("playtime");
		
		this.tags = new ArrayList<String>();
		this.checklist = new ArrayList<ChecklistEntry>();
		
		JSONArray tagArray = json.getJSONArray("tags");
		for (int i = 0; i < tagArray.length(); i ++)
		{
			this.tags.add(tagArray.getString(i));
		}
		
		JSONArray checkArray = json.getJSONArray("checklist");
		for (int i = 0; i < checkArray.length(); i ++)
		{
			JSONObject checkData = checkArray.getJSONObject(i);
			this.checklist.add(new ChecklistEntry(checkData));
		}
	}
	
	public JSONObject toJSON()
	{
		JSONObject json = new JSONObject();
		json.put("name", name);
		json.put("playtime", playtime);
		
		JSONArray tagArray = new JSONArray();
		for (int i = 0; i < tags.size(); i ++)
		{
			tagArray.put(tags.get(i));
		}
		json.put("tags", tagArray);
		
		JSONArray checkArray = new JSONArray();
		for (int i = 0; i < checklist.size(); i ++)
		{
			checkArray.put(checklist.get(i).toJSON());
		}
		json.put("checklist", checkArray);
		
		return json;
	}
	
	public void saveToDisk() throws IOException
	{
		String path = Notebook.DIRECTORY + name + Notebook.EXTENSION;
		try (FileWriter f = new FileWriter(path))
		{
			f.write(this.toJSON().toString(4));
		}
	}
}