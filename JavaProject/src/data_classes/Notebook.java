package data_classes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

import org.json.JSONObject;

public class Notebook {

	public static final String DIRECTORY = "notebook_data/";
	public static final String EXTENSION = ".nb";
	
	private ArrayList<NotebookEntry> entries;
	
	public Notebook()
	{
		entries = new ArrayList<NotebookEntry>();
	}
	
	public void readFromDisk()
	{
		entries.clear();
		File dir = new File(DIRECTORY);
		File[] files = dir.listFiles();
		for (int i = 0; i < files.length; i ++)
		{
			try {
				File f = files[i];
				if(f.getName().endsWith(EXTENSION))
				{
					JSONObject data = new JSONObject(Files.readString(f.toPath()));
					entries.add(new NotebookEntry(data));
				}
			} catch (IOException e) {
				System.out.println("failed to read file");
			}
		}
	}
	
	public static void test()
	{
		NotebookEntry n = new NotebookEntry("test");
		Notebook test = new Notebook();
		test.readFromDisk();
		System.out.println(test.entries.get(0).toString());
	}
	
	public void AddEntry(NotebookEntry entry) {
		entries.add(entry);
	}
	
	public ArrayList<NotebookEntry> GetAllEntries() {
		ArrayList<NotebookEntry> all = (ArrayList<NotebookEntry>) entries.clone();
		return all;
	}
	
	public ArrayList<NotebookEntry> SearchEntries(String key) {
		ArrayList<NotebookEntry> result = new ArrayList<NotebookEntry>();
		for (int i = 0; i < entries.size(); i ++) {
			NotebookEntry e = entries.get(i);
			if (e.name.contains(key)) result.add(e);
		}
		return result;
	}
}
