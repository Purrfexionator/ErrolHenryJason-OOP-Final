package data_classes;

import org.json.JSONObject;
import org.json.JSONArray;
import java.io.FileWriter;
import java.io.IOException;

public class NotebookEntry {

	public String name;
	private ChecklistEntry[] entries;
	
	public NotebookEntry(String name)
	{
		this.name = name;
	}
	
	public NotebookEntry(JSONObject json)
	{
		this.name = json.getString("name");
	}
	
	public String toString()
	{
		JSONObject json = new JSONObject();
		json.put("name", name);
		return json.toString();
	}
	
	public void saveToDisk() throws IOException
	{
		String path = "notebook_data/" + name + ".nb";
		try (FileWriter f = new FileWriter(path))
		{
			f.write(this.toString());
		}
	}
	
	public static void test()
	{
		NotebookEntry n = new NotebookEntry("test");
		try
		{
			n.saveToDisk();
		}
		catch (IOException e)
		{
			System.out.println("uh oh!");
		}
	}
}