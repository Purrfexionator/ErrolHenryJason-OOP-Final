package gui_classes;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;

public class ViewEntryGUI extends JFrame{
	private JButton bEdit;
	private JButton bClose;

	public ViewEntryGUI() {
		this.setSize(400,400);
		getContentPane().setLayout(null);
		
		bEdit = new JButton("Edit");
		bEdit.setBounds(35, 321, 84, 20);
		
		bClose = new JButton("Close");
		bClose.setBounds(292, 321, 84, 20);	
		
		getContentPane().add(bEdit);
		getContentPane().add(bClose);
		
		JLabel lblNewLabel = new JLabel("Viewing entry");
		lblNewLabel.setBounds(45, 30, 103, 12);
		getContentPane().add(lblNewLabel);
		
		ActionListener actions = new ActionListener() {

			public void actionPerformed(ActionEvent e) 
			{
				if (e.getSource()==bEdit)
				{
					EditEntry();
				}
				else if (e.getSource()==bClose)
				{
					MainGUI.mainGUI.refresh();
				}
			}
		};
		bEdit.addActionListener(actions);
		bClose.addActionListener(actions);
		
		this.setVisible(true);
	}
	
	public void EditEntry() {
		//new EditEntryGUI();
		this.setVisible(false);
	}
}
