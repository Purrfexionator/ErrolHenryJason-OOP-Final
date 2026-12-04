package gui_classes;
import java.io.IOException;

import data_classes.*;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.Font;

public class MainGUI extends JFrame{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	private JButton bNew;
	private JButton bView;
	private JButton bEdit;

	public MainGUI(){
		getContentPane().setLayout(null);
		
		bNew = new JButton("+");
		bNew.setFont(new Font("Tahoma", Font.PLAIN, 11));
		bNew.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				CreateNewEntry();
			}
		});
		bNew.setBounds(428, 10, 50, 50);
		
		
		//add all buttons
		getContentPane().add(bNew);
		
		this.setSize(500,500);
		
	}
	
	public void CreateNewEntry() {
		AddEntryGUI adder = new AddEntryGUI();
		adder.setVisible(true);
		//this.setVisible(false);
	}

}
