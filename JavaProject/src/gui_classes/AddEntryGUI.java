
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
 * Window for creating a new game entry.
 */
public final class AddEntryGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    private final MainGUI main;
    private final EntryForm form;

    public AddEntryGUI(MainGUI main) {

        super("Add game");

        this.main = main;

        form = new EntryForm(null, true);

        add(form, BorderLayout.CENTER);

        // Navigation buttons

        JButton save = new JButton("Save game");
        JButton cancel = new JButton("Cancel");

        save.setForeground(EntryForm.PURPLE);

        save.addActionListener(
            event -> saveEntry()
        );

        cancel.addActionListener(
            event -> main.refresh()
        );

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        buttons.setBackground(
            EntryForm.BACKGROUND
        );

        buttons.add(cancel);
        buttons.add(save);

        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(save);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                main.refresh();
            }
        });

        setSize(880, 700);

        setMinimumSize(
            new Dimension(780, 620)
        );
    }

    /**
     * Saves a new game and opens its overview.
     */
    public void saveEntry() {

        try {

            NotebookEntry entry = form.buildEntry();

            main.getNotebook().saveNewEntry(entry);

            main.showWindow(
                new ViewEntryGUI(main, entry)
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
}
