package gui_classes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

import data_classes.NotebookEntry;

public class EditEntryGUI extends JFrame{
	
	private JButton bSave;
	private JButton bCancel;

	public EditEntryGUI() {
		this.setSize(400,400);
		getContentPane().setLayout(null);
		
		bSave = new JButton("Save");
		bSave.setBounds(35, 321, 84, 20);
		
		bCancel = new JButton("Cancel");
		bCancel.setBounds(292, 321, 84, 20);	
		
		JLabel lblNewLabel = new JLabel("Editing entry");
		lblNewLabel.setBounds(45, 30, 103, 12);
		getContentPane().add(lblNewLabel);
		
		getContentPane().add(bSave);
		getContentPane().add(bCancel);
		
		ActionListener actions = new ActionListener() {

			public void actionPerformed(ActionEvent e) 
			{
				if (e.getSource()==bSave)
				{
					//TODO: resave entry with new data
				}
				else if (e.getSource()==bCancel)
				{
					//TODO: do not save the changed data
				}
				MainGUI.mainGUI.openFrame.setVisible(true);
				dispose();
			}
		};
		bSave.addActionListener(actions);
		bCancel.addActionListener(actions);
		
		this.setVisible(true);
	}
	
}
