package gui_classes;

import data_classes.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.event.*;
import java.io.IOException;

public class ViewEntryGUI extends JFrame {

    private NotebookEntry entry;

    private JTextField entryName;
    private JTextArea description;
    private JTextField playtime;
    private JTextField tags;

    private JTable checklist;
    private DefaultTableModel model;

    private JButton bEdit;
    private JButton bClose;
    private JButton bSave;

    public ViewEntryGUI(NotebookEntry entry) {

        this.entry = entry;

        this.setTitle("View Entry");
        this.setSize(700, 500);
        getContentPane().setLayout(null);

        // Name
        JLabel lName = new JLabel("Game Name:");
        lName.setBounds(30, 20, 120, 20);

        entryName = new JTextField(entry.name);
        entryName.setBounds(150, 20, 500, 25);
        entryName.setEditable(false);

        // Description
        JLabel lDescription = new JLabel("Description:");
        lDescription.setBounds(30, 60, 120, 20);

        description = new JTextArea(entry.description);
        description.setEditable(false);
        description.setLineWrap(true);

        JScrollPane descriptionScroll = new JScrollPane(description);
        descriptionScroll.setBounds(150, 60, 500, 60);

        // Playtime
        JLabel lPlaytime = new JLabel("Playtime (hours):");
        lPlaytime.setBounds(30, 135, 120, 20);

        playtime = new JTextField(String.valueOf(entry.playtime));
        playtime.setBounds(150, 135, 500, 25);

        // Tags
        JLabel lTags = new JLabel("Tags:");
        lTags.setBounds(30, 175, 120, 20);

        tags = new JTextField(String.join(", ", entry.tags));
        tags.setBounds(150, 175, 500, 25);
        tags.setEditable(false);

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

            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        for (ChecklistEntry objective : entry.getChecklist()) {

            model.addRow(new Object[]{
                objective.checked,
                objective.name,
                objective.description,
                objective.difficulty,
                String.valueOf(objective.timeSpent)
            });
        }

        checklist = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(checklist);
        scrollPane.setBounds(30, 240, 620, 150);

        // Buttons
        bEdit = new JButton("Edit");
        bEdit.setBounds(30, 420, 100, 25);

        bSave = new JButton("Save Progress");
        bSave.setBounds(270, 420, 150, 25);

        bClose = new JButton("Close");
        bClose.setBounds(550, 420, 100, 25);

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

        getContentPane().add(bEdit);
        getContentPane().add(bSave);
        getContentPane().add(bClose);

        // Action listener
        ActionListener actions = new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                if (e.getSource() == bEdit) {
                    EditEntry();
                }

                else if (e.getSource() == bSave) {
                    SaveProgress();
                }

                else if (e.getSource() == bClose) {
                    MainGUI.mainGUI.refresh();
                }
            }
        };

        bEdit.addActionListener(actions);
        bSave.addActionListener(actions);
        bClose.addActionListener(actions);

        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.setResizable(false);
        this.setVisible(true);
    }

    public void EditEntry() {

        MainGUI.mainGUI.openFrame = new EditEntryGUI(entry);

        this.dispose();
    }

    public void SaveProgress() {

        try {

            if (checklist.isEditing()) {
                if (!checklist.getCellEditor().stopCellEditing()) {
                    return;
                }
            }

            double hours = Double.parseDouble(playtime.getText());

            if (!Double.isFinite(hours) || hours < 0) {
                throw new IllegalArgumentException("Invalid playtime.");
            }

            // Make a separate copy of the entry
            NotebookEntry updated = new NotebookEntry(entry.toJSON());

            updated.playtime = hours;

            for (int i = 0; i < model.getRowCount(); i++) {

                updated.getChecklist().get(i).checked =
                    (boolean) model.getValueAt(i, 0);
            }

            MainGUI.notebook.updateEntry(entry, updated);

            entry = updated;

            JOptionPane.showMessageDialog(this, "Progress saved.");

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}