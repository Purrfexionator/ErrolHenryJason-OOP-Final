
package gui_classes;

import data_classes.ChecklistEntry;
import data_classes.NotebookEntry;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

/**
 * Shared game form and read-only dashboard.
 */
public final class EntryForm extends JPanel {

    private static final long serialVersionUID = 1L;

    // Application colors

    static final Color BACKGROUND = new Color(20, 20, 30);
    static final Color SURFACE = new Color(34, 34, 48);
    static final Color INPUT = new Color(25, 25, 38);
    static final Color TRACK = new Color(54, 54, 70);
    static final Color TEXT = new Color(244, 242, 255);
    static final Color MUTED = new Color(165, 161, 189);
    static final Color GREEN = new Color(74, 222, 128);
    static final Color PURPLE = new Color(167, 139, 250);
    static final Color GOLD = new Color(245, 196, 81);
    static final Color RED = new Color(248, 113, 113);

    private static final int[] PLAYTIME_MILESTONES = {
        10, 25, 50, 100, 250, 500, 1000
    };

    private final boolean fullEdit;

    // Editable game information

    private final JTextField nameField =
        new JTextField(28);

    private final JTextArea descriptionArea =
        new JTextArea(3, 28);

    private final JTextField playtimeField =
        new JTextField(10);

    private final JTextField tagsField =
        new JTextField(28);

    // Header

    private final JLabel gameTitle = new JLabel();
    private final JLabel achievementCount = new JLabel();

    // Objective checklist

    private final DefaultTableModel model;
    private final JTable checklist;

    // Progress indicators

    private final JProgressBar progress =
        new JProgressBar(0, 100);

    private final JProgressBar timeProgress =
        new JProgressBar(0, 100);

    public EntryForm(NotebookEntry entry, boolean fullEdit) {

        super(new BorderLayout(10, 10));

        this.fullEdit = fullEdit;

        if (!fullEdit && entry == null) {
            throw new IllegalArgumentException(
                "A saved game is required in view mode."
            );
        }

        setBackground(BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(16, 16, 10, 16)
        );

        // Initialize fields

        nameField.setText(
            entry == null ? "" : entry.getName()
        );

        descriptionArea.setText(
            entry == null ? "" : entry.getDescription()
        );

        playtimeField.setText(
            entry == null
                ? "0"
                : String.valueOf(entry.getPlaytime())
        );

        tagsField.setText(
            entry == null
                ? ""
                : String.join(", ", entry.getTags())
        );

        nameField.setEditable(fullEdit);
        descriptionArea.setEditable(fullEdit);
        playtimeField.setEditable(fullEdit);
        tagsField.setEditable(fullEdit);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        styleInput(nameField, nameField);
        styleInput(playtimeField, playtimeField);
        styleInput(tagsField, tagsField);

        playtimeField.setToolTipText(
            "Enter your total hours played."
        );

        tagsField.setToolTipText(
            "Separate tags with commas."
        );

        // Game title and achievement counter

        JPanel header = new JPanel(
            new BorderLayout(10, 10)
        );

        header.setOpaque(false);

        JPanel titlePanel = new JPanel(
            new BorderLayout(0, 4)
        );

        titlePanel.setOpaque(false);

        JLabel modeLabel = new JLabel(
            !fullEdit
                ? "GAME OVERVIEW"
                : entry == null
                    ? "CREATE GAME"
                    : "EDIT GAME"
        );

        modeLabel.setForeground(MUTED);

        modeLabel.setFont(
            modeLabel.getFont().deriveFont(Font.BOLD, 11f)
        );

        gameTitle.setFont(
            gameTitle.getFont().deriveFont(Font.BOLD, 26f)
        );

        gameTitle.setForeground(TEXT);

        titlePanel.add(modeLabel, BorderLayout.NORTH);
        titlePanel.add(gameTitle, BorderLayout.CENTER);

        achievementCount.setFont(
            achievementCount.getFont()
                .deriveFont(Font.BOLD, 18f)
        );

        achievementCount.setForeground(GOLD);

        header.add(titlePanel, BorderLayout.CENTER);

        // Objective table

        String[] columns = {
            fullEdit ? "Completed" : "Status",
            "Objective",
            "Description",
            "Difficulty"
        };

        model = new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 0 && fullEdit) {
                    return Boolean.class;
                }

                return String.class;
            }

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return fullEdit;
            }
        };

        checklist = new JTable(model);

        checklist.setRowHeight(29);
        checklist.setFillsViewportHeight(true);
        checklist.setBackground(SURFACE);
        checklist.setForeground(TEXT);
        checklist.setGridColor(TRACK);

        checklist.setShowVerticalLines(false);
        checklist.setShowHorizontalLines(true);

        checklist.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        checklist.setSelectionBackground(
            new Color(85, 65, 135)
        );

        checklist.setSelectionForeground(TEXT);

        checklist.getTableHeader()
            .setReorderingAllowed(false);

        checklist.getTableHeader()
            .setBackground(TRACK);

        checklist.getTableHeader()
            .setForeground(TEXT);

        checklist.putClientProperty(
            "terminateEditOnFocusLost", Boolean.TRUE
        );

        checklist.getColumnModel()
            .getColumn(0)
            .setPreferredWidth(fullEdit ? 55 : 95);

        checklist.getColumnModel()
            .getColumn(0)
            .setMaxWidth(fullEdit ? 65 : 110);

        checklist.getColumnModel()
            .getColumn(1).setPreferredWidth(185);

        checklist.getColumnModel()
            .getColumn(2).setPreferredWidth(280);

        checklist.getColumnModel()
            .getColumn(3).setPreferredWidth(90);

        if (fullEdit) {

            JComboBox<String> difficultyBox =
                new JComboBox<>(
                    new String[] {
                        "Easy", "Medium", "Hard"
                    }
                );

            styleComboBox(difficultyBox);

            checklist.getColumnModel()
                .getColumn(3).setCellEditor(
                    new DefaultCellEditor(difficultyBox)
                );

            JTextField cellField = new JTextField();

            styleInput(cellField, cellField);

            checklist.setDefaultEditor(
                String.class,
                new DefaultCellEditor(cellField)
            );

        } else {

            // Color completed and pending objectives.

            checklist.getColumnModel()
                .getColumn(0).setCellRenderer(
                    new javax.swing.table
                        .DefaultTableCellRenderer() {

                    private static final long
                        serialVersionUID = 1L;

                    @Override
                    public Component
                        getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean selected,
                            boolean focus,
                            int row,
                            int column) {

                        super.getTableCellRendererComponent(
                            table, value, selected,
                            focus, row, column
                        );

                        setForeground(
                            "Completed".equals(value)
                                ? GOLD
                                : MUTED
                        );

                        setHorizontalAlignment(
                            SwingConstants.CENTER
                        );

                        return this;
                    }
                });
        }

        List<ChecklistEntry> objectives = entry == null
            ? List.of(new ChecklistEntry("Beat the game"))
            : entry.getChecklist();

        for (ChecklistEntry objective : objectives) {

            Object status = fullEdit
                ? Boolean.valueOf(objective.isChecked())
                : objective.isChecked()
                    ? "Completed"
                    : "Pending";

            model.addRow(new Object[] {
                status,
                objective.getName(),
                objective.getDescription(),
                objective.getDifficulty()
            });
        }

        // Build objective card

        JPanel objectiveCard = roundedPanel(
            new BorderLayout(8, 8)
        );

        objectiveCard.add(
            sectionTitle("Objective checklist"),
            BorderLayout.NORTH
        );

        JScrollPane checklistScroll =
            new JScrollPane(checklist);

        styleScrollPane(checklistScroll);

        objectiveCard.add(
            checklistScroll, BorderLayout.CENTER
        );

        if (fullEdit) {

            JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0)
            );

            actions.setOpaque(false);

            JButton add =
                new JButton("+ Add objective");

            JButton remove =
                new JButton("Remove objective");

            add.setForeground(PURPLE);

            add.addActionListener(
                event -> addObjective()
            );

            remove.addActionListener(
                event -> removeObjective()
            );

            actions.add(add);
            actions.add(remove);

            objectiveCard.add(
                actions, BorderLayout.SOUTH
            );
        }


        // Build the progress cards

        configureProgressBar(progress, GOLD);
        configureProgressBar(timeProgress, PURPLE);

        // Achievement card

        JPanel completionPanel = roundedPanel(
            new BorderLayout(8, 8)
        );

        completionPanel.add(
            achievementCount, BorderLayout.NORTH
        );

        completionPanel.add(
            progress, BorderLayout.CENTER
        );

        // Playtime card

        JPanel timePanel = roundedPanel(
            new BorderLayout(8, 8)
        );

        JLabel timeTitle = new JLabel(
            "\uD83D\uDD52 Playtime Milestones"
        );

        timeTitle.setForeground(PURPLE);

        timeTitle.setFont(
            timeTitle.getFont().deriveFont(Font.BOLD, 18f)
        );

        timePanel.add(
            timeTitle, BorderLayout.NORTH
        );

        timePanel.add(
            timeProgress, BorderLayout.CENTER
        );

        // Combine both progress cards

        JPanel progressPanel = new JPanel(
            new GridLayout(1, 2, 10, 0)
        );

        progressPanel.setOpaque(false);

        progressPanel.add(completionPanel);
        progressPanel.add(timePanel);


        // Assemble the appropriate page layout

        JPanel top = new JPanel(
            new BorderLayout(8, 10)
        );

        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);

        if (fullEdit) {

            // ADD / EDIT:
            // Editable information above the checklist.

            top.add(
                createEditableFields(),
                BorderLayout.CENTER
            );

            add(top, BorderLayout.NORTH);
            add(objectiveCard, BorderLayout.CENTER);
            add(progressPanel, BorderLayout.SOUTH);

        } else {

            // VIEW:
            // Read-only information and progress dashboard.

            JPanel overview = new JPanel(
                new BorderLayout(8, 10)
            );

            overview.setOpaque(false);

            overview.add(
                progressPanel, BorderLayout.NORTH
            );

            overview.add(
                createOverview(entry),
                BorderLayout.CENTER
            );

            top.add(overview, BorderLayout.CENTER);

            add(top, BorderLayout.NORTH);
            add(objectiveCard, BorderLayout.CENTER);
        }

        // Live updates for Add and Edit

        if (fullEdit) {

            model.addTableModelListener(
                event -> refreshProgress()
            );

            onTextChange(
                nameField, this::refreshTitle
            );

            onTextChange(
                playtimeField, this::refreshPlaytime
            );
        }

        refreshTitle();
        refreshProgress();
        refreshPlaytime();
    }

    /**
     * Builds editable information fields.
     */
    private JPanel createEditableFields() {

        JPanel fields = roundedPanel(
            new GridBagLayout()
        );

        addField(fields, 0, "Game name", nameField);

        // Match the description border to other inputs.

        JScrollPane descriptionScroll =
            new JScrollPane(descriptionArea);

        styleScrollPane(descriptionScroll);

        styleInput(
            descriptionArea, descriptionScroll
        );

        addField(
            fields, 1, "Description", descriptionScroll
        );

        // Playtime and quick-add buttons

        JPanel playtimeControls = new JPanel(
            new BorderLayout(8, 0)
        );

        playtimeControls.setOpaque(false);

        playtimeControls.add(
            playtimeField, BorderLayout.CENTER
        );

        JPanel quickButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 4, 0)
        );

        quickButtons.setOpaque(false);

        double[] increments = {0.5, 1, 2, 5};

        String[] labels = {
            "+0.5h", "+1h", "+2h", "+5h"
        };

        for (int i = 0; i < increments.length; i++) {

            double increment = increments[i];

            JButton button = new JButton(labels[i]);

            button.setForeground(PURPLE);

            button.setToolTipText(
                "Add " + increment + " hours"
            );

            button.addActionListener(
                event -> addPlaytime(increment)
            );

            quickButtons.add(button);
        }

        playtimeControls.add(
            quickButtons, BorderLayout.EAST
        );

        addField(
            fields, 2, "Playtime (hours)", playtimeControls
        );

        addField(
            fields, 3, "Tags (comma-separated)", tagsField
        );

        return fields;
    }

    /**
     * Builds a read-only game overview.
     */
    private JPanel createOverview(NotebookEntry entry) {

        JPanel overview = roundedPanel(
            new BorderLayout(8, 8)
        );

        JLabel hours = new JLabel(
            String.format(
                Locale.ROOT,
                "%.1f hours played",
                entry.getPlaytime()
            )
        );

        hours.setForeground(PURPLE);

        hours.setFont(
            hours.getFont().deriveFont(Font.BOLD, 18f)
        );

        JTextArea description = new JTextArea(
            entry.getDescription().isBlank()
                ? "No description provided."
                : entry.getDescription(),
            3, 30
        );

        description.setEditable(false);
        description.setFocusable(false);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setBackground(SURFACE);
        description.setForeground(TEXT);

        description.setBorder(
            BorderFactory.createEmptyBorder()
        );

        JScrollPane descriptionScroll =
            new JScrollPane(description);

        styleScrollPane(descriptionScroll);

        JPanel descriptionPanel = new JPanel(
            new BorderLayout(0, 6)
        );

        descriptionPanel.setOpaque(false);

        descriptionPanel.add(
            sectionTitle("Description"),
            BorderLayout.NORTH
        );

        descriptionPanel.add(
            descriptionScroll, BorderLayout.CENTER
        );

        JTextArea tags = new JTextArea(
            entry.getTags().isEmpty()
                ? "Tags: None"
                : "Tags: " + String.join(
                    "  |  ", entry.getTags()
                ),
            1, 30
        );

        tags.setEditable(false);
        tags.setFocusable(false);
        tags.setLineWrap(true);
        tags.setWrapStyleWord(true);
        tags.setBackground(SURFACE);
        tags.setForeground(MUTED);

        tags.setBorder(
            BorderFactory.createEmptyBorder()
        );

        JScrollPane tagScroll = new JScrollPane(tags);

        styleScrollPane(tagScroll);

        overview.add(hours, BorderLayout.NORTH);

        overview.add(
            descriptionPanel, BorderLayout.CENTER
        );

        overview.add(tagScroll, BorderLayout.SOUTH);

        return overview;
    }

    /**
     * Creates a styled section heading.
     */
    private JLabel sectionTitle(String text) {

        JLabel title = new JLabel(text);

        title.setForeground(TEXT);

        title.setFont(
            title.getFont().deriveFont(Font.BOLD, 15f)
        );

        return title;
    }

    /**
     * Creates a rounded background card.
     */
    static JPanel roundedPanel(LayoutManager layout) {

        JPanel panel = new JPanel(layout) {

            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(getBackground());

                g2.fillRoundRect(
                    0, 0,
                    getWidth(), getHeight(),
                    24, 24
                );

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setBackground(SURFACE);

        panel.setBorder(
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );

        return panel;
    }

    /**
     * Creates an inset input border.
     */
    private static Border inputBorder(boolean focused) {

        Color outline = focused ? PURPLE : TRACK;

        Border outer = BorderFactory.createLineBorder(
            outline, 1
        );

        Border shadow = BorderFactory.createMatteBorder(
            2, 1, 0, 0,
            new Color(12, 12, 20)
        );

        Border padding =
            BorderFactory.createEmptyBorder(5, 8, 5, 8);

        return BorderFactory.createCompoundBorder(
            outer,
            BorderFactory.createCompoundBorder(
                shadow, padding
            )
        );
    }

    /**
     * Applies matching input styling and focus outlines.
     */
    static void styleInput(
            JTextComponent input, JComponent borderOwner) {

        input.setBackground(INPUT);
        input.setForeground(TEXT);
        input.setCaretColor(TEXT);

        input.setSelectionColor(
            new Color(85, 65, 135)
        );

        input.setSelectedTextColor(TEXT);

        if (input != borderOwner) {

            input.setBorder(
                BorderFactory.createEmptyBorder()
            );
        }

        borderOwner.setBorder(inputBorder(false));

        input.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent event) {

                borderOwner.setBorder(inputBorder(true));
            }

            @Override
            public void focusLost(FocusEvent event) {

                borderOwner.setBorder(inputBorder(false));
            }
        });
    }

    /**
     * Applies flat dark dropdown styling.
     */
    static void styleComboBox(JComboBox<?> combo) {

        combo.setUI(new BasicComboBoxUI() {

            @Override
            protected JButton createArrowButton() {

                JButton arrow = new JButton("\u25BE");

                arrow.setBackground(SURFACE);
                arrow.setForeground(PURPLE);
                arrow.setFocusable(false);

                arrow.setBorder(
                    BorderFactory.createEmptyBorder(
                        2, 8, 2, 8
                    )
                );

                arrow.setPreferredSize(
                    new Dimension(28, 25)
                );

                return arrow;
            }
        });

        combo.setBackground(SURFACE);
        combo.setForeground(TEXT);

        combo.setBorder(
            BorderFactory.createLineBorder(TRACK)
        );
    }

    /**
     * Applies thin, flat scrollbars.
     */
    static void styleScrollPane(JScrollPane scroll) {

        scroll.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scroll.setBackground(SURFACE);

        scroll.getViewport().setBackground(SURFACE);

        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
    }

    /**
     * Draws a rectangular scrollbar without arrow buttons.
     */
    private static void styleScrollBar(JScrollBar bar) {

        bar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                trackColor = INPUT;
                thumbColor = new Color(100, 91, 130);
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation) {

                return invisibleScrollButton();
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation) {

                return invisibleScrollButton();
            }

            private JButton invisibleScrollButton() {

                JButton button = new JButton();

                Dimension zero = new Dimension(0, 0);

                button.setPreferredSize(zero);
                button.setMinimumSize(zero);
                button.setMaximumSize(zero);
                button.setFocusable(false);

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g, JComponent c,
                    Rectangle bounds) {

                g.setColor(trackColor);

                g.fillRect(
                    bounds.x, bounds.y,
                    bounds.width, bounds.height
                );
            }

            @Override
            protected void paintThumb(
                    Graphics g, JComponent c,
                    Rectangle bounds) {

                if (bounds.isEmpty()
                        || !scrollbar.isEnabled()) {
                    return;
                }

                g.setColor(
                    isThumbRollover()
                        ? PURPLE
                        : thumbColor
                );

                if (scrollbar.getOrientation()
                        == JScrollBar.VERTICAL) {

                    g.fillRect(
                        bounds.x + 2,
                        bounds.y,
                        Math.max(1, bounds.width - 4),
                        bounds.height
                    );

                } else {

                    g.fillRect(
                        bounds.x,
                        bounds.y + 2,
                        bounds.width,
                        Math.max(1, bounds.height - 4)
                    );
                }
            }
        });

        bar.setPreferredSize(new Dimension(10, 10));
        bar.setUnitIncrement(16);
    }

    /**
     * Configures a flat progress bar.
     */
    private void configureProgressBar(
            JProgressBar bar, Color color) {

        bar.setUI(new BasicProgressBarUI());

        bar.setStringPainted(true);
        bar.setForeground(color);
        bar.setBackground(TRACK);
        bar.setBorderPainted(false);

        bar.setPreferredSize(
            new Dimension(200, 24)
        );
    }

    private void addField(
            JPanel panel, int row,
            String label, JComponent component) {

        GridBagConstraints c =
            new GridBagConstraints();

        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.NORTHWEST;

        c.insets = new Insets(4, 0, 4, 12);

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setForeground(TEXT);

        panel.add(fieldLabel, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);

        panel.add(component, c);
    }

    private void onTextChange(
            JTextField field, Runnable action) {

        field.getDocument().addDocumentListener(
            new DocumentListener() {

                @Override
                public void insertUpdate(DocumentEvent e) {
                    action.run();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    action.run();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    action.run();
                }
            }
        );
    }

    private void refreshTitle() {

        String name = nameField.getText().trim();

        gameTitle.setText(
            name.isEmpty() ? "New game" : name
        );

        gameTitle.setToolTipText(name);
    }

    private void addObjective() {

        if (!finishEditing()) {
            return;
        }

        model.addRow(new Object[] {
            false, "", "", "Medium"
        });

        int row = model.getRowCount() - 1;

        checklist.setRowSelectionInterval(row, row);

        checklist.scrollRectToVisible(
            checklist.getCellRect(row, 1, true)
        );

        checklist.editCellAt(row, 1);

        if (checklist.getEditorComponent() != null) {

            checklist.getEditorComponent()
                .requestFocusInWindow();
        }
    }

    private void removeObjective() {

        int row = checklist.getSelectedRow();

        if (row < 0) {
            return;
        }

        if (checklist.isEditing()) {

            checklist.getCellEditor()
                .cancelCellEditing();
        }

        model.removeRow(row);
    }

    private boolean finishEditing() {

        return !checklist.isEditing()
            || checklist.getCellEditor().stopCellEditing();
    }

    /**
     * Updates the completion bar and trophy counter.
     */
    private void refreshProgress() {

        int done = 0;
        int total = model.getRowCount();

        for (int i = 0; i < total; i++) {

            Object status = model.getValueAt(i, 0);

            if (Boolean.TRUE.equals(status)
                    || "Completed".equals(status)) {

                done++;
            }
        }

        double percentage = total == 0
            ? 0
            : 100.0 * done / total;

        progress.setValue(
            (int) Math.round(percentage)
        );

        progress.setString(
            String.format(
                Locale.ROOT,
                "%.0f%% Complete",
                percentage
            )
        );

        String trophy = achievementCount.getFont()
            .canDisplay(0x1F3C6)
                ? "\uD83C\uDFC6 "
                : "";

        achievementCount.setText(
            trophy + done + "/" + total + " Achievements"
        );
    }

    private int getPlaytimeMilestone(double hours) {

        for (int milestone : PLAYTIME_MILESTONES) {

            if (hours <= milestone) {
                return milestone;
            }
        }

        return PLAYTIME_MILESTONES[
            PLAYTIME_MILESTONES.length - 1
        ];
    }

    private void refreshPlaytime() {

        try {

            double hours = parseHours(
                playtimeField.getText()
            );

            int milestone = getPlaytimeMilestone(hours);

            double percentage = Math.min(
                100, hours / milestone * 100
            );

            timeProgress.setValue(
                (int) Math.round(percentage)
            );

            if (hours >= 1000) {

                timeProgress.setString(
                    String.format(
                        Locale.ROOT,
                        "%.1f hrs - Final milestone!",
                        hours
                    )
                );

            } else {

                timeProgress.setString(
                    String.format(
                        Locale.ROOT,
                        "%.1f / %d hrs",
                        hours, milestone
                    )
                );
            }

        } catch (IllegalArgumentException e) {

            timeProgress.setValue(0);

            timeProgress.setString(
                "Enter valid playtime"
            );
        }
    }

    private void addPlaytime(double increment) {

        try {

            double current = parseHours(
                playtimeField.getText()
            );

            BigDecimal updated =
                BigDecimal.valueOf(current)
                    .add(BigDecimal.valueOf(increment));

            if (!Double.isFinite(updated.doubleValue())) {

                throw new IllegalArgumentException(
                    "Playtime is too large."
                );
            }

            playtimeField.setText(
                updated.stripTrailingZeros()
                    .toPlainString()
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                "Enter valid playtime before adding hours.",
                "Invalid playtime",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private double parseHours(String value) {

        try {

            double hours = Double.parseDouble(
                value.trim()
            );

            if (Double.isFinite(hours) && hours >= 0) {
                return hours;
            }

        } catch (NumberFormatException e) {
            // Display validation error below.
        }

        throw new IllegalArgumentException(
            "Playtime must be a nonnegative number."
        );
    }

    /**
     * Constructs a new entry from an editable form.
     */
    public NotebookEntry buildEntry() {

        if (!fullEdit) {

            throw new IllegalStateException(
                "The View page is read-only."
            );
        }

        if (!finishEditing()) {

            throw new IllegalArgumentException(
                "Finish editing the selected objective."
            );
        }

        double hours = parseHours(
            playtimeField.getText()
        );

        List<String> tags = new ArrayList<>();

        for (String tag : tagsField.getText().split(",")) {

            String clean = tag.trim();

            if (!clean.isEmpty()
                    && tags.stream().noneMatch(
                        clean::equalsIgnoreCase)) {

                tags.add(clean);
            }
        }

        List<ChecklistEntry> objectives =
            new ArrayList<>();

        for (int i = 0; i < model.getRowCount(); i++) {

            objectives.add(
                new ChecklistEntry(
                    String.valueOf(model.getValueAt(i, 1)),
                    String.valueOf(model.getValueAt(i, 2)),
                    String.valueOf(model.getValueAt(i, 3)),
                    Boolean.TRUE.equals(model.getValueAt(i, 0))
                )
            );
        }

        return new NotebookEntry(
            nameField.getText(),
            descriptionArea.getText(),
            hours,
            tags,
            objectives
        );
    }
}