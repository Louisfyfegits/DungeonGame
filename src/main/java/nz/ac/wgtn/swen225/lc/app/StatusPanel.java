package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Entity;
import nz.ac.wgtn.swen225.lc.renderer.Sprite;
import nz.ac.wgtn.swen225.lc.renderer.SpriteAtlas;

import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Panel displaying game status including timer, chips collected, inventory, and logs.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class StatusPanel extends JPanel {

    private final GameStateCoordinator gsc;
    private JTextArea logTextArea;
    private JLabel chipsField;
    private JPanel inventoryPanel;

    /**
     * Constructs a StatusPanel with the given GameStateCoordinator.
     *
     * @param gsc the GameStateCoordinator for retrieving game data
     */
    public StatusPanel(GameStateCoordinator gsc) {
        this.gsc = gsc;
        setBackground(UI.DARK_GRAY);
        setPreferredSize(new Dimension(250, 500));

        add(createTimerPanel());
        add(createChipsPanel());
        add(createInventoryPanel());
        add(createLogPanel());
    }

    /**
     * Updates the chips remaining display.
     *
     * @param remaining the number of chips left to collect
     */
    public void updateChipsRemaining(int remaining) {
        chipsField.setText(String.valueOf(remaining));
    }

    /**
     * Updates the inventory panel with the given items.
     *
     * @param items list of Entity items to display in inventory
     */
    public void updateInventory(List<Entity> items) {
        Component[] slots = inventoryPanel.getComponents();
        for (int i = 0; i < slots.length && i < 6; i++) {
            JLabel label = (JLabel) slots[i];
            if (i < items.size()) {
                Sprite sprite = SpriteAtlas.SPRITES.spriteFor(items.get(i));
                label.setIcon(new ImageIcon(sprite.image().img()));
            } else {
                label.setIcon(null);
            }
        }
    }

    /**
     * Adds a message to the log panel.
     *
     * @param message the message to add
     */
    public void addLog(String message) {
        logTextArea.insert(message + "\n", 0);
    }



    // Creates the timer display panel
    private JPanel createTimerPanel() {
        JPanel timerPanel = new JPanel(new BorderLayout());
        JLabel timerLabel = UI.createImageLabel("/imgs/buttons/timelabel.png", 150, 36);
        JLabel timerField = gsc.getGameTimer();

        timerLabel.setFont(UI.FONT_SMALL);
        timerField.setFont(UI.FONT_LARGE);

        timerPanel.setBackground(UI.DARK_GRAY);
        timerLabel.setForeground(UI.RED);
        timerField.setForeground(UI.RED);

        timerPanel.add(timerLabel, BorderLayout.NORTH);
        timerPanel.add(timerField, BorderLayout.CENTER);

        return timerPanel;
    }

    // Creates the chips display panel
    private JPanel createChipsPanel() {
        JPanel chipsPanel = new JPanel(new BorderLayout());
        JLabel chipsLabel = UI.createImageLabel("/imgs/buttons/chipslabel.png", 150, 36);
        chipsField = new JLabel("0");

        chipsLabel.setFont(UI.FONT_SMALL);
        chipsField.setFont(UI.FONT_LARGE);

        chipsPanel.setBackground(UI.DARK_GRAY);
        chipsLabel.setForeground(UI.RED);
        chipsField.setForeground(UI.RED);

        chipsPanel.add(chipsLabel, BorderLayout.NORTH);
        chipsPanel.add(chipsField, BorderLayout.CENTER);

        return chipsPanel;
    }

    // Creates the inventory panel with empty slots
    private JPanel createInventoryPanel() {
        inventoryPanel = new JPanel(new GridLayout(2, 3));
        inventoryPanel.setBackground(UI.DARK_GRAY);
        inventoryPanel.setBorder(BorderFactory.createLineBorder(UI.RED));

        for (int i = 0; i < 6; i++) {
            inventoryPanel.add(createEmptySlot());
        }

        return inventoryPanel;
    }

    // Creates a single empty inventory slot
    private JLabel createEmptySlot() {
        JLabel slot = new JLabel("", JLabel.CENTER);
        slot.setBorder(BorderFactory.createLineBorder(UI.RED));
        slot.setPreferredSize(new Dimension(40, 40));
        slot.setBackground(UI.DARK_GRAY);
        slot.setOpaque(true);
        return slot;
    }

    // Creates the log panel for displaying messages
    private JPanel createLogPanel() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(UI.DARK_GRAY);
        logPanel.setBorder(BorderFactory.createLineBorder(UI.RED, 2));
        logPanel.setPreferredSize(new Dimension(150, 240));

        logTextArea = new JTextArea();
        logTextArea.setEditable(false);
        logTextArea.setBackground(UI.DARK_GRAY);
        logTextArea.setForeground(UI.RED);

        logPanel.add(logTextArea, BorderLayout.CENTER);
        return logPanel;
    }
}
