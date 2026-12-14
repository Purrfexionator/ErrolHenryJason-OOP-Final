
package gui_classes;

import data_classes.NotebookEntry;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Dimension;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import java.io.IOException;

import javax.swing.*;

/**
 * Window for editing or deleting an existing game.
 */
public final class EditEntryGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final MainGUI main;
    private final NotebookEntry entry;
    private final EntryForm form;

    public EditEntryGUI(
            MainGUI main, NotebookEntry entry) {

        super("Edit game - " + entry.getName());

        this.main = main;
        this.entry = entry;

        form = new EntryForm(entry, true);

        add(form, BorderLayout.CENTER);

        // Navigation and editing buttons

        JButton save =
            new JButton("Save changes");

        JButton cancel =
            new JButton("Cancel");

        JButton delete =
            new JButton("Delete game");

        save.setForeground(EntryForm.PURPLE);
        delete.setForeground(EntryForm.RED);

        save.addActionListener(
            event -> saveEntry()
        );

        cancel.addActionListener(
            event -> cancelEdit()
        );

        delete.addActionListener(
            event -> deleteEntry()
        );

        // Separate deletion from ordinary navigation.

        JPanel buttons = new JPanel(
            new BorderLayout()
        );

        buttons.setBackground(
            EntryForm.BACKGROUND
        );

        buttons.setBorder(
            BorderFactory.createEmptyBorder(
                8, 16, 8, 16
            )
        );

        JPanel rightButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        rightButtons.setOpaque(false);

        rightButtons.add(cancel);
        rightButtons.add(save);

        buttons.add(delete, BorderLayout.WEST);

        buttons.add(
            rightButtons, BorderLayout.EAST
        );

        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(save);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                cancelEdit();
            }
        });

        setSize(880, 700);

        setMinimumSize(
            new Dimension(780, 620)
        );
    }

    /**
     * Saves the updated game and opens its overview.
     */
    public void saveEntry() {

        try {

            NotebookEntry updated =
                form.buildEntry();

            main.getNotebook().updateEntry(
                entry, updated
            );

            main.showWindow(
                new ViewEntryGUI(main, updated)
            );

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Unable to save",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Discards unsaved edits and restores the original view.
     */
    private void cancelEdit() {

        main.showWindow(
            new ViewEntryGUI(main, entry)
        );
    }

    /**
     * Deletes the game after user confirmation.
     */
    public void deleteEntry() {

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Permanently delete " + entry.getName() + "?",
            "Confirm deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (answer != JOptionPane.YES_OPTION) {

            return;
        }

        try {

            main.getNotebook().deleteEntry(entry);

            main.refresh();

        } catch (IOException | IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Unable to delete",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}