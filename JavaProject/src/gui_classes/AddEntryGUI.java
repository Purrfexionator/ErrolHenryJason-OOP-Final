package gui_classes;
import data_classes.*;

import javax.swing.*;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AddEntryGUI extends JFrame{
	
	private JTextField entryName;
	
	private JButton bSave;
	private JButton bCancel;

	public AddEntryGUI() {
		this.setSize(400,400);
		getContentPane().setLayout(null);
		
		entryName = new JTextField();
		entryName.setBounds(43, 77, 96, 18);
		
		bSave = new JButton("Save");
		bSave.setBounds(35, 321, 84, 20);
		
		bCancel = new JButton("Cancel");
		bCancel.setBounds(292, 321, 84, 20);	
		
		getContentPane().add(bSave);
		getContentPane().add(bCancel);
		getContentPane().add(entryName);
		
		ActionListener actions = new ActionListener() {

			public void actionPerformed(ActionEvent e) 
			{
				if (e.getSource()==bSave)
				{
					//save to disc individual entry
					MainGUI.notebook.AddEntry(new NotebookEntry(entryName.getText()) );
					System.out.println(MainGUI.notebook.GetAllEntries());
					MainGUI.mainGUI.refresh();
				}
				else if (e.getSource()==bCancel)
				{
					MainGUI.mainGUI.refresh();
				}
			}
		};
		bSave.addActionListener(actions);
		bCancel.addActionListener(actions);
		
		this.setVisible(true);
	}
	
}
