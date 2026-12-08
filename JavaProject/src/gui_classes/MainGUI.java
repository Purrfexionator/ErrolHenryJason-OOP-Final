package gui_classes;

import data_classes.*;

import javax.swing.*;

import java.awt.event.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

public class MainGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    static MainGUI mainGUI;
    public static Notebook notebook;

    JFrame openFrame;

    private JButton bAdd;
    private JButton bView;
    private JButton bSearch;

    private JTextField searchField;
    private JComboBox<String> sortBox;

    private JList<NotebookEntry> entryList;
    private DefaultListModel<NotebookEntry> listModel;

    public MainGUI() {

        this.setTitle("Personal Video Game Notebook");
        this.setSize(700, 500);

        getContentPane().setLayout(null);

        // Title
        JLabel title = new JLabel("My Notebook");
        title.setBounds(30, 20, 200, 30);

        // Add button
        bAdd = new JButton("+");
        bAdd.setBounds(600, 15, 50, 40);

        // Search
        searchField = new JTextField();
        searchField.setBounds(30, 75, 300, 25);

        bSearch = new JButton("Search");
        bSearch.setBounds(340, 75, 100, 25);

        // Sorting
        String[] sortOptions = {
            "Alphabetical",
            "Most Playtime",
            "Completion"
        };

        sortBox = new JComboBox<String>(sortOptions);
        sortBox.setBounds(460, 75, 190, 25);

        // Notebook entry list
        listModel = new DefaultListModel<NotebookEntry>();

        entryList = new JList<NotebookEntry>(listModel);

        entryList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        // Scroll panel
        JScrollPane scrollPane = new JScrollPane(
            entryList,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setBounds(30, 120, 620, 280);

        // View button
        bView = new JButton("View Entry");
        bView.setBounds(500, 420, 150, 25);

        // Add components
        getContentPane().add(title);
        getContentPane().add(bAdd);
        getContentPane().add(searchField);
        getContentPane().add(bSearch);
        getContentPane().add(sortBox);
        getContentPane().add(scrollPane);
        getContentPane().add(bView);

        // Action listener
        ActionListener actions = new ActionListener() {

            public void actionPerformed(ActionEvent e) {

                if (e.getSource() == bAdd) {

                    CreateNewEntry();
                }

                else if (e.getSource() == bView) {

                    ViewEntry();
                }

                else if (e.getSource() == bSearch) {

                    refreshList();
                }

                else if (e.getSource() == searchField) {

                    refreshList();
                }

                else if (e.getSource() == sortBox) {

                    refreshList();
                }
            }
        };

        bAdd.addActionListener(actions);
        bView.addActionListener(actions);
        bSearch.addActionListener(actions);
        searchField.addActionListener(actions);
        sortBox.addActionListener(actions);

        this.setResizable(false);

        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void CreateNewEntry() {

        openFrame = new AddEntryGUI();

        mainGUI.setVisible(false);
    }

    public void ViewEntry() {

        NotebookEntry selected = entryList.getSelectedValue();

        if (selected == null) {

            JOptionPane.showMessageDialog(
                this, "Please select a game."
            );

            return;
        }

        openFrame = new ViewEntryGUI(selected);

        mainGUI.setVisible(false);
    }

    public void refresh() {

        if (openFrame != null) {

            openFrame.dispose();

            openFrame = null;
        }

        refreshList();

        mainGUI.setVisible(true);
    }

    public void refreshList() {

        ArrayList<NotebookEntry> entries =
            notebook.GetAllEntries();

        String search = searchField.getText()
            .trim().toLowerCase(Locale.ROOT);

        // Search by name or tag
        ArrayList<NotebookEntry> results =
            new ArrayList<NotebookEntry>();

        for (int i = 0; i < entries.size(); i++) {

            NotebookEntry entry = entries.get(i);

            boolean match = entry.name
                .toLowerCase(Locale.ROOT).contains(search);

            for (int j = 0; j < entry.tags.size(); j++) {

                if (entry.tags.get(j)
                    .toLowerCase(Locale.ROOT).contains(search)) {

                    match = true;
                }
            }

            if (match) {

                results.add(entry);
            }
        }

        // Sorting
        int sort = sortBox.getSelectedIndex();

        Collections.sort(results, new Comparator<NotebookEntry>() {

            public int compare(NotebookEntry a, NotebookEntry b) {

                if (sort == 1) {

                    return Double.compare(
                        b.playtime, a.playtime
                    );
                }

                else if (sort == 2) {

                    return Double.compare(
                        b.getCompletionPercentage(),
                        a.getCompletionPercentage()
                    );
                }

                else {

                    return a.name.compareToIgnoreCase(b.name);
                }
            }
        });

        // Update displayed list
        listModel.clear();

        for (int i = 0; i < results.size(); i++) {

            listModel.addElement(results.get(i));
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(new Runnable() {

            public void run() {

                notebook = new Notebook();

                notebook.readFromDisk();

                mainGUI = new MainGUI();

                mainGUI.refreshList();

                mainGUI.setVisible(true);
            }
        });
    }
}