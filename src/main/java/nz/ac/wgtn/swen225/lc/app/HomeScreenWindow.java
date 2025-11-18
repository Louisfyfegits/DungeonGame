package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.SoundManager;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * Manages and builds the Home Screen (lobby) UI.
 * Displays the title logo, level selector, and start button.
 * This is the first screen players see before entering the game.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class HomeScreenWindow {

    private JComboBox<Level> levelDropdown;

    /**
     * Creates and returns the complete home screen panel.
     *
     * @param levels list of available levels to display in the dropdown
     * @return a fully constructed home screen panel
     */
    public JPanel createHomeScreenPanel(ArrayList<Level> levels) {
        JPanel panel = new JPanel(new BorderLayout());

        levelDropdown = createLevelDropdown(levels);
        JButton startButton = createStartButton();

        panel.add(createTopPanel(), BorderLayout.NORTH);
        panel.add(createCenterPanel(), BorderLayout.CENTER);
        panel.add(createBottomPanel(startButton), BorderLayout.SOUTH);

        SoundManager.INSTANCE.playLobbyBgm();

        return panel;
    }

    // Builds the top panel with the title logo
    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        JLabel logo = UI.createImageLabel("/imgs/title.png", 350, 150);
        topPanel.add(logo);
        topPanel.setBackground(UI.DARK_GRAY);
        return topPanel;
    }

    // Builds the center panel with the trophy image
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new FlowLayout());
        centerPanel.setBackground(UI.DARK_GRAY);
        JLabel logo = UI.createImageLabel("/imgs/trophy.png", 180, 180);
        centerPanel.add(logo);
        return centerPanel;
    }

    // Builds the bottom section containing the start button and dropdown
    private JPanel createBottomPanel(JButton startButton) {
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(UI.DARK_GRAY);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UI.DARK_GRAY);
        buttonPanel.add(startButton);

        JPanel dropdownPanel = new JPanel();
        dropdownPanel.setBackground(UI.DARK_GRAY);
        dropdownPanel.add(levelDropdown);

        bottomPanel.add(buttonPanel);
        bottomPanel.add(dropdownPanel);

        return bottomPanel;
    }

    // Creates the dropdown menu for selecting a level
    private JComboBox<Level> createLevelDropdown(ArrayList<Level> levels) {
        JComboBox<Level> dropdown = new JComboBox<>();
        levels.forEach(dropdown::addItem);
        dropdown.setFocusable(false);
        dropdown.setBackground(UI.RED);
        dropdown.setForeground(Color.BLACK);
        dropdown.setBorder(null);
        dropdown.setFont(UI.FONT_SMALL);
        return dropdown;
    }

    // Creates the Start button and handles level launching logic
    private JButton createStartButton() {
        JButton startButton = UI.createImageButton(
                "/imgs/buttons/start.png",
                "/imgs/buttons/starthover.png",
                230,
                69
        );

        startButton.addActionListener(e -> {
            Level selectedLevel = (Level)levelDropdown.getSelectedItem(); //get selected item returns type object must cast.
            if (selectedLevel != null) selectedLevel.run();
        });

        return startButton;
    }
}
