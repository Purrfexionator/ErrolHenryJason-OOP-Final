package gui_classes;
import java.io.IOException;

import data_classes.*;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.*;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class MainGUI extends JFrame{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	
	static MainGUI mainGUI;
	public static Notebook notebook;
	JFrame openFrame;
	
	private JButton bAdd;
	private JButton bView;
	private JButton bEdit;
	
	private JPanel scrollArea;

	public MainGUI(){
		getContentPane().setLayout(null);
		this.setSize(500,500);
		
		//buttons
		bAdd = new JButton("+");
		bAdd.setBounds(428, 10, 50, 50);
		
		bView = new JButton("View Entry");
		bView.setBounds(381, 269, 84, 20);
		
		bEdit = new JButton("Edit Entry");
		bEdit.setBounds(381, 323, 84, 20);
		
		getContentPane().add(bAdd);
		getContentPane().add(bView);
		getContentPane().add(bEdit);

		//scroll panel
		scrollArea = new JPanel();
		
		
		
		JScrollPane scrollPane = new JScrollPane(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

		scrollArea.setBounds(40, 40, 50, 500);
		scrollPane.setBounds(63, 79, 300, 50);
		
		
			
		getContentPane().add(scrollPane);
		scrollArea.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

		scrollPane.setViewportView(scrollArea);
		
		//action listener
		ActionListener actions = new ActionListener() {

			public void actionPerformed(ActionEvent e) 
			{
				if (e.getSource()==bAdd)
				{
					CreateNewEntry();
				}
				else if (e.getSource()==bView)
				{
					ViewEntry();
				}
				else if (e.getSource()==bEdit)
				{
					EditEntry();
				}
			}
		};
		
		bAdd.addActionListener(actions);
		bView.addActionListener(actions);
		bEdit.addActionListener(actions);
		
		this.setVisible(true);
		
	}
	
	public void CreateNewEntry() {
		openFrame = new AddEntryGUI();
		mainGUI.setVisible(false);
	}
	
	public void ViewEntry() {
		openFrame = new ViewEntryGUI();
		mainGUI.setVisible(false);
	}
	
	public void EditEntry() {
		openFrame = new EditEntryGUI();
		mainGUI.setVisible(false);
	}
	
	public void refresh() {
		if (openFrame != null) {
			openFrame.dispose();
			openFrame = null;
		}
		mainGUI.setVisible(true);
	}
	

	public static void main(String[] args) {
		
		mainGUI = new MainGUI();
		
		notebook = new Notebook();
		notebook.readFromDisk();
	}
}


