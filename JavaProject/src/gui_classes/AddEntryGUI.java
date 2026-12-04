package gui_classes;

import javax.swing.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class AddEntryGUI extends JFrame{
	private JTextField txtAddable;
	
	private JButton bCancel;

	public AddEntryGUI() {
		this.setSize(200,200);
		getContentPane().setLayout(null);
		
		txtAddable = new JTextField();
		txtAddable.setText("addable");
		txtAddable.setBounds(43, 77, 96, 18);
		getContentPane().add(txtAddable);
		txtAddable.setColumns(10);
		
		bCancel = new JButton("Back plz");
		bCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		bCancel.setBounds(92, 133, 84, 20);
		getContentPane().add(bCancel);
		
		System.out.println("hi i can add things");
	}
	
}
