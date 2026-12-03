package data_classes;

import org.json.JSONObject;
import org.json.JSONArray;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class NotebookEntry {

	public String name;
	private ArrayList<ChecklistEntry> checklist;
	
	public NotebookEntry(String name)
	{
		this.name = name;
		this.checklist = new ArrayList<ChecklistEntry>();
		this.checklist.add(new ChecklistEntry("win"));
	}
	
	public NotebookEntry(JSONObject json)
	{
		this.name = json.getString("name");
		this.checklist = new ArrayList<ChecklistEntry>();
		
		JSONArray checks = json.getJSONArray("checklist");
		for (int i = 0; i < checks.length(); i ++)
		{
			JSONObject checkData = checks.getJSONObject(i);
			this.checklist.add(new ChecklistEntry(checkData));
		}
	}
	
	public JSONObject toJSON()
	{
		JSONObject json = new JSONObject();
		json.put("name", name);
		
		JSONArray checks = new JSONArray();
		for (int i = 0; i < checklist.size(); i ++)
		{
			checks.put(checklist.get(i).toJSON());
		}
		json.put("checklist", checks);
		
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