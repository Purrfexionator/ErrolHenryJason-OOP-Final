
package gui_classes;

import data_classes.NotebookEntry;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.*;

/**
 * Read-only dashboard for an existing game.
 */
public final class ViewEntryGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final MainGUI main;
    private final NotebookEntry entry;
    private final EntryForm form;

    public ViewEntryGUI(
            MainGUI main, NotebookEntry entry) {

        super("View game - " + entry.getName());

        this.main = main;
        this.entry = entry;

        // False activates the read-only dashboard.

        form = new EntryForm(entry, false);

        add(form, BorderLayout.CENTER);

        // Navigation buttons

        JButton back =
            new JButton("Back to notebook");

        JButton edit =
            new JButton("Edit game");

        edit.setForeground(EntryForm.PURPLE);

        back.addActionListener(
            event -> closeEntry()
        );

        edit.addActionListener(
            event -> editEntry()
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        buttons.setBackground(
            EntryForm.BACKGROUND
        );

        buttons.add(back);
        buttons.add(edit);

        add(buttons, BorderLayout.SOUTH);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                closeEntry();
            }
        });

        setSize(880, 700);

        setMinimumSize(
            new Dimension(780, 620)
        );
    }

    /**
     * Opens the editable version of the game.
     */
    public void editEntry() {

        main.showWindow(
            new EditEntryGUI(main, entry)
        );
    }

    /**
     * Returns to the main notebook.
     */
    private void closeEntry() {

        main.refresh();
    }
}
