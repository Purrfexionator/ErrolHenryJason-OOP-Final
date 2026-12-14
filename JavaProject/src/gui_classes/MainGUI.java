
package gui_classes;

import data_classes.Notebook;
import data_classes.NotebookEntry;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.io.IOException;

import java.util.List;
import java.util.Locale;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.ColorUIResource;

/**
 * Main application window and navigation coordinator.
 */
public final class MainGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final Notebook notebook;

    private JFrame openFrame;

    private final JTextField searchField =
        new JTextField(18);

    private final JComboBox<String> sortBox =
        new JComboBox<>(
            new String[] {
                "Alphabetical",
                "Most Playtime",
                "Completion"
            }
        );

    private final JComboBox<String> filterBox =
        new JComboBox<>(
            new String[] {
                "All games",
                "Not started",
                "In progress",
                "Completed",
                "Unfinished"
            }
        );

    private final DefaultListModel<NotebookEntry> listModel =
        new DefaultListModel<>();

    private final JList<NotebookEntry> entryList =
        new JList<>(listModel);

    private final JLabel stats = new JLabel();

    private final JLabel resultCount = new JLabel();

    public MainGUI(Notebook notebook) {

        super("Personal Video Game Notebook");

        this.notebook = notebook;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMinimumSize(new Dimension(800, 460));
        setSize(900, 580);
        setLocationRelativeTo(null);

        // Main background

        JPanel content = new JPanel(
            new BorderLayout(12, 12)
        );

        content.setBackground(EntryForm.BACKGROUND);

        content.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        setContentPane(content);

        // Header

        JPanel header = new JPanel(
            new BorderLayout(8, 8)
        );

        header.setOpaque(false);

        JLabel title = new JLabel("My Game Notebook");

        title.setFont(
            title.getFont().deriveFont(Font.BOLD, 28f)
        );

        title.setForeground(EntryForm.TEXT);

        JButton add = new JButton("+ Add game");

        add.setForeground(EntryForm.PURPLE);

        add.addActionListener(
            event -> createNewEntry()
        );

        header.add(title, BorderLayout.WEST);
        header.add(add, BorderLayout.EAST);

        JPanel top = new JPanel(
            new BorderLayout(8, 10)
        );

        top.setOpaque(false);

        top.add(header, BorderLayout.NORTH);

        // Notebook statistics

        JPanel statsCard = EntryForm.roundedPanel(
            new BorderLayout()
        );

        stats.setFont(
            stats.getFont().deriveFont(Font.BOLD, 15f)
        );

        stats.setForeground(EntryForm.TEXT);

        statsCard.add(stats, BorderLayout.CENTER);

        top.add(statsCard, BorderLayout.CENTER);

        // Search, sorting and filtering

        JPanel controls = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 7, 4)
        );

        controls.setOpaque(false);

        controls.add(new JLabel("Search"));

        EntryForm.styleInput(searchField, searchField);

        searchField.setToolTipText(
            "Search by game name or tag"
        );

        controls.add(searchField);

        JButton clear = new JButton("Clear");

        clear.addActionListener(
            event -> searchField.setText("")
        );

        EntryForm.styleComboBox(sortBox);
        EntryForm.styleComboBox(filterBox);

        sortBox.setToolTipText(
            "Choose how games are sorted"
        );

        filterBox.setToolTipText(
            "Filter games by completion status"
        );

        controls.add(clear);
        controls.add(sortBox);
        controls.add(filterBox);

        top.add(controls, BorderLayout.SOUTH);

        content.add(top, BorderLayout.NORTH);

        // Game library

        entryList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        entryList.setFixedCellHeight(42);

        entryList.setFont(
            entryList.getFont().deriveFont(14f)
        );

        entryList.setBackground(EntryForm.SURFACE);
        entryList.setForeground(EntryForm.TEXT);

        entryList.setSelectionBackground(
            new Color(85, 65, 135)
        );

        entryList.setSelectionForeground(
            EntryForm.TEXT
        );

        JPanel gameCard = EntryForm.roundedPanel(
            new BorderLayout(8, 8)
        );

        JLabel libraryTitle =
            new JLabel("My game library");

        libraryTitle.setFont(
            libraryTitle.getFont()
                .deriveFont(Font.BOLD, 17f)
        );

        JScrollPane gameScroll =
            new JScrollPane(entryList);

        EntryForm.styleScrollPane(gameScroll);

        gameCard.add(
            libraryTitle, BorderLayout.NORTH
        );

        gameCard.add(
            gameScroll, BorderLayout.CENTER
        );

        content.add(
            gameCard, BorderLayout.CENTER
        );

        // View selected game

        JButton view = new JButton("View game");

        view.setForeground(EntryForm.PURPLE);

        view.setEnabled(false);

        entryList.addListSelectionListener(
            event -> view.setEnabled(
                entryList.getSelectedValue() != null
            )
        );

        view.addActionListener(
            event -> viewEntry()
        );

        entryList.addMouseListener(
            new MouseAdapter() {

                @Override
                public void mouseClicked(MouseEvent event) {

                    int index =
                        entryList.getSelectedIndex();

                    if (event.getClickCount() == 2
                            && index >= 0
                            && entryList.getCellBounds(
                                index, index
                            ).contains(event.getPoint())) {

                        viewEntry();
                    }
                }
            }
        );

        // Bottom navigation

        JPanel bottom = new JPanel(
            new BorderLayout()
        );

        bottom.setOpaque(false);

        resultCount.setForeground(EntryForm.MUTED);

        bottom.add(
            resultCount, BorderLayout.WEST
        );

        bottom.add(
            view, BorderLayout.EAST
        );

        content.add(
            bottom, BorderLayout.SOUTH
        );

        // Live search

        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    refreshList();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    refreshList();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    refreshList();
                }
            }
        );

        sortBox.addActionListener(
            event -> refreshList()
        );

        filterBox.addActionListener(
            event -> refreshList()
        );

        refreshList();
    }

    /**
     * Returns the application's notebook.
     */
    public Notebook getNotebook() {

        return notebook;
    }

    /**
     * Opens another application window.
     */
    public void showWindow(JFrame frame) {

        if (openFrame != null) {
            openFrame.dispose();
        }

        openFrame = frame;

        setVisible(false);

        frame.setLocationRelativeTo(this);
        frame.setVisible(true);
    }

    /**
     * Opens the new game creation page.
     */
    public void createNewEntry() {

        showWindow(new AddEntryGUI(this));
    }

    /**
     * Opens the selected game's read-only overview.
     */
    public void viewEntry() {

        NotebookEntry selected =
            entryList.getSelectedValue();

        if (selected != null) {

            showWindow(
                new ViewEntryGUI(this, selected)
            );
        }
    }

    /**
     * Returns to the notebook.
     */
    public void refresh() {

        if (openFrame != null) {

            openFrame.dispose();
            openFrame = null;
        }

        refreshList();

        setVisible(true);
    }

    /**
     * Updates games and notebook statistics.
     */
    public void refreshList() {

        NotebookEntry selected =
            entryList.getSelectedValue();

        List<NotebookEntry> all =
            notebook.getAllEntries();

        List<NotebookEntry> results =
            notebook.findEntries(
                searchField.getText(),
                String.valueOf(
                    sortBox.getSelectedItem()
                ),
                String.valueOf(
                    filterBox.getSelectedItem()
                )
            );

        listModel.clear();

        for (NotebookEntry entry : results) {

            listModel.addElement(entry);
        }

        if (selected != null) {

            entryList.setSelectedValue(
                selected, true
            );
        }

        double hours = 0;
        int complete = 0;

        for (NotebookEntry entry : all) {

            hours += entry.getPlaytime();

            if (entry.isComplete()) {
                complete++;
            }
        }

        stats.setText(
            String.format(
                Locale.ROOT,
                "%d %s   |   %.1f hours played   |   %d completed",
                all.size(),
                all.size() == 1 ? "game" : "games",
                hours,
                complete
            )
        );

        resultCount.setText(
            results.isEmpty()
                ? "No matching games"
                : results.size() + " of " + all.size()
                    + (all.size() == 1 ? " game" : " games")
        );
    }

    /**
     * Configures the flat dark application theme.
     */
    private static void applyDarkTheme() {

        try {

            UIManager.setLookAndFeel(
                "javax.swing.plaf.metal.MetalLookAndFeel"
            );

        } catch (ReflectiveOperationException
                | UnsupportedLookAndFeelException e) {

            System.out.println(
                "Unable to load preferred theme."
            );
        }

        ColorUIResource background =
            new ColorUIResource(EntryForm.BACKGROUND);

        ColorUIResource surface =
            new ColorUIResource(EntryForm.SURFACE);

        ColorUIResource input =
            new ColorUIResource(EntryForm.INPUT);

        ColorUIResource border =
            new ColorUIResource(EntryForm.TRACK);

        ColorUIResource text =
            new ColorUIResource(EntryForm.TEXT);

        ColorUIResource muted =
            new ColorUIResource(EntryForm.MUTED);

        ColorUIResource accent =
            new ColorUIResource(EntryForm.PURPLE);

        ColorUIResource selection =
            new ColorUIResource(85, 65, 135);

        // Replace metallic component painters with flat ones.

        UIManager.put(
            "ButtonUI",
            "javax.swing.plaf.basic.BasicButtonUI"
        );

        UIManager.put(
            "ComboBoxUI",
            "javax.swing.plaf.basic.BasicComboBoxUI"
        );

        UIManager.put(
            "ScrollBarUI",
            "javax.swing.plaf.basic.BasicScrollBarUI"
        );

        UIManager.put(
            "TableHeaderUI",
            "javax.swing.plaf.basic.BasicTableHeaderUI"
        );

        UIManager.put(
            "TextFieldUI",
            "javax.swing.plaf.basic.BasicTextFieldUI"
        );

        // General theme

        UIManager.put("control", background);
        UIManager.put("info", surface);
        UIManager.put("text", text);
        UIManager.put("textText", text);
        UIManager.put("controlText", text);
        UIManager.put("controlShadow", border);
        UIManager.put("controlDkShadow", input);
        UIManager.put("controlHighlight", border);
        UIManager.put("controlLtHighlight", border);

        UIManager.put("Panel.background", background);
        UIManager.put("Label.foreground", text);

        // Buttons

        UIManager.put("Button.background", surface);
        UIManager.put("Button.foreground", text);
        UIManager.put("Button.disabledText", muted);
        UIManager.put("Button.focus", accent);

        UIManager.put(
            "Button.border",
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(
                    8, 14, 8, 14
                )
            )
        );

        // Input fields

        UIManager.put("TextField.background", input);
        UIManager.put("TextField.foreground", text);
        UIManager.put("TextField.caretForeground", text);

        UIManager.put(
            "TextField.selectionBackground", selection
        );

        UIManager.put(
            "TextField.selectionForeground", text
        );

        UIManager.put("TextArea.background", input);
        UIManager.put("TextArea.foreground", text);
        UIManager.put("TextArea.caretForeground", text);

        UIManager.put(
            "TextArea.selectionBackground", selection
        );

        UIManager.put(
            "TextArea.selectionForeground", text
        );

        // Dark dropdowns

        UIManager.put("ComboBox.background", surface);
        UIManager.put("ComboBox.foreground", text);

        UIManager.put(
            "ComboBox.selectionBackground", selection
        );

        UIManager.put(
            "ComboBox.selectionForeground", text
        );

        UIManager.put(
            "ComboBox.disabledBackground", surface
        );

        UIManager.put(
            "ComboBox.disabledForeground", muted
        );

        UIManager.put(
            "PopupMenu.background", surface
        );

        UIManager.put(
            "PopupMenu.foreground", text
        );

        UIManager.put(
            "PopupMenu.border",
            BorderFactory.createLineBorder(border)
        );

        // Lists

        UIManager.put("List.background", surface);
        UIManager.put("List.foreground", text);
        UIManager.put("List.selectionBackground", selection);
        UIManager.put("List.selectionForeground", text);

        UIManager.put(
            "List.focusCellHighlightBorder",
            BorderFactory.createLineBorder(accent)
        );

        // Tables

        UIManager.put("Table.background", surface);
        UIManager.put("Table.foreground", text);
        UIManager.put("Table.gridColor", border);
        UIManager.put("Table.selectionBackground", selection);
        UIManager.put("Table.selectionForeground", text);

        UIManager.put(
            "TableHeader.background", border
        );

        UIManager.put(
            "TableHeader.foreground", text
        );

        UIManager.put(
            "TableHeader.cellBorder",
            BorderFactory.createEmptyBorder(
                6, 8, 6, 8
            )
        );

        // Checkboxes

        UIManager.put("CheckBox.background", surface);
        UIManager.put("CheckBox.foreground", text);

        // Progress bars

        UIManager.put("ProgressBar.background", border);
        UIManager.put("ProgressBar.foreground", accent);

        UIManager.put(
            "ProgressBar.selectionForeground", background
        );

        UIManager.put(
            "ProgressBar.selectionBackground", text
        );

        // Scrollbars

        UIManager.put("ScrollBar.background", input);
        UIManager.put("ScrollBar.track", input);
        UIManager.put("ScrollBar.thumb", border);

        UIManager.put("ScrollBar.thumbHighlight", border);
        UIManager.put("ScrollBar.thumbShadow", border);
        UIManager.put("ScrollBar.thumbDarkShadow", border);

        UIManager.put("ScrollBar.width", 10);

        UIManager.put("ScrollPane.background", surface);
        UIManager.put("Viewport.background", surface);

        // Dialogs and tooltips

        UIManager.put("OptionPane.background", background);
        UIManager.put("OptionPane.messageForeground", text);

        UIManager.put("ToolTip.background", surface);
        UIManager.put("ToolTip.foreground", text);

        UIManager.put("TitledBorder.titleColor", text);
    }

    /**
     * Application entry point.
     */
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            applyDarkTheme();

            Notebook notebook = new Notebook();

            try {

                List<String> warnings =
                    notebook.readFromDisk();

                MainGUI main =
                    new MainGUI(notebook);

                main.setVisible(true);

                if (!warnings.isEmpty()) {

                    JOptionPane.showMessageDialog(
                        main,
                        String.join("\n", warnings),
                        "Some saved games could not be loaded",
                        JOptionPane.WARNING_MESSAGE
                    );
                }

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                    null,
                    "Cannot open notebook: "
                        + e.getMessage(),
                    "Storage error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
