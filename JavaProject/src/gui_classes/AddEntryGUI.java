package gui_classes;

import data_classes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.event.*;
import java.util.ArrayList;
import java.io.IOException;

public class AddEntryGUI extends JFrame {

    private JTextField entryName;
    private JTextArea description;
    private JTextField playtime;
    private JTextField tags;

    private JTable checklist;
    private DefaultTableModel model;

    private JButton bSave;
    private JButton bCancel;
    private JButton bAdd;
    private JButton bRemove;

    public AddEntryGUI() {

        this.setTitle("Add Entry");
        this.setSize(700, 500);
        getContentPane().setLayout(null);

        // Name
        JLabel lName = new JLabel("Game Name:");
        lName.setBounds(30, 20, 120, 20);

        entryName = new JTextField();
        entryName.setBounds(150, 20, 500, 25);

        // Description
        JLabel lDescription = new JLabel("Description:");
        lDescription.setBounds(30, 60, 120, 20);

        description = new JTextArea();
        description.setLineWrap(true);

        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBounds(150, 60, 500, 60);

        // Playtime
        JLabel lPlaytime = new JLabel("Playtime (hours):");
        lPlaytime.setBounds(30, 135, 120, 20);

        playtime = new JTextField("0");
        playtime.setBounds(150, 135, 500, 25);

        // Tags
        JLabel lTags = new JLabel("Tags:");
        lTags.setBounds(30, 175, 120, 20);

        tags = new JTextField();
        tags.setBounds(150, 175, 500, 25);

        // Checklist
        JLabel lChecklist = new JLabel("Objective Checklist:");
        lChecklist.setBounds(30, 215, 200, 20);

        String[] columns = {
            "Done", "Name", "Description", "Difficulty", "Hours"
        };

        model = new DefaultTableModel(columns, 0) {

            public Class<?> getColumnClass(int column) {

                if (column == 0) {
                    return Boolean.class;
                }

                return String.class;
            }
        };

        model.addRow(new Object[]{
            false, "Beat the game", "", "Medium", "0"
        });

        checklist = new JTable(model);

        String[] difficulties = {"Easy", "Medium", "Hard"};

        checklist.getColumnModel().getColumn(3).setCellEditor(
            new DefaultCellEditor(new JComboBox<>(difficulties))
        );

        JScrollPane scrollPane = new JScrollPane(checklist);
        scrollPane.setBounds(30, 240, 620, 120);

        // Buttons
        bAdd = new JButton("Add Objective");
        bAdd.setBounds(30, 370, 150, 25);

        bRemove = new JButton("Remove Objective");
        bRemove.setBounds(190, 370, 170, 25);

        bSave = new JButton("Save");
        bSave.setBounds(30, 420, 100, 25);

        bCancel = new JButton("Cancel");
        bCancel.setBounds(550, 420, 100, 25);

        // Add components
        getContentPane().add(lName);
        getContentPane().add(entryName);

        getContentPane().add(lDescription);
        getContentPane().add(descriptionScroll);

        getContentPane().add(lPlaytime);
        getContentPane().add(playtime);

        getContentPane().add(lTags);
        getContentPane().add(tags);

        getContentPane().add(lChecklist);
        getContentPane().add(scrollPane);

        getContentPane().add(bAdd);
        getContentPane().add(bRemove);
        getContentPane().add(bSave);
        getContentPane().add(bCancel);

        // Action listener
        ActionListener actions = new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                if (e.getSource() == bSave) {
                    SaveEntry();
                }

                else if (e.getSource() == bCancel) {
                    MainGUI.mainGUI.refresh();
                }

                else if (e.getSource() == bAdd) {

                    model.addRow(new Object[]{
                        false, "", "", "Medium", "0"
                    });
                }

                else if (e.getSource() == bRemove) {

                    int row = checklist.getSelectedRow();

                    if (row != -1) {

                        if (checklist.isEditing()) {
                            checklist.getCellEditor().cancelCellEditing();
                        }

                        model.removeRow(row);
                    }
                }
            }
        };

        bSave.addActionListener(actions);
        bCancel.addActionListener(actions);
        bAdd.addActionListener(actions);
        bRemove.addActionListener(actions);

        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.setResizable(false);
        this.setVisible(true);
    }

    public void SaveEntry() {

        try {

            if (checklist.isEditing()) {
                if (!checklist.getCellEditor().stopCellEditing()) {
                    return;
                }
            }

            String name = entryName.getText().trim();

            if (name.isEmpty()) {
                throw new IllegalArgumentException("Enter a game name.");
            }

            NotebookEntry entry = new NotebookEntry(name);

            entry.description = description.getText();
            entry.playtime = Double.parseDouble(playtime.getText());

            if (!Double.isFinite(entry.playtime) || entry.playtime < 0) {
                throw new IllegalArgumentException("Invalid playtime.");
            }

            // Add tags
            String[] tagList = tags.getText().split(",");

            for (String tag : tagList) {

                if (!tag.trim().isEmpty()) {
                    entry.tags.add(tag.trim());
                }
            }

            // Add objectives
            ArrayList<ChecklistEntry> objectives = new ArrayList<>();

            for (int i = 0; i < model.getRowCount(); i++) {

                String objectiveName = model.getValueAt(i, 1).toString();

                if (objectiveName.trim().isEmpty()) {
                    throw new IllegalArgumentException(
                        "Enter an objective name."
                    );
                }

                ChecklistEntry objective =
                    new ChecklistEntry(objectiveName);

                objective.checked = (boolean) model.getValueAt(i, 0);
                objective.description = model.getValueAt(i, 2).toString();
                objective.difficulty = model.getValueAt(i, 3).toString();

                objective.timeSpent = Double.parseDouble(
                    model.getValueAt(i, 4).toString()
                );

                if (!Double.isFinite(objective.timeSpent) ||
                    objective.timeSpent < 0) {

                    throw new IllegalArgumentException(
                        "Invalid objective time."
                    );
                }

                objectives.add(objective);
            }

            entry.setChecklist(objectives);

            MainGUI.notebook.saveNewEntry(entry);
            MainGUI.mainGUI.refresh();

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}