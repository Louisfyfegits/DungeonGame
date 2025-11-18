package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.renderer.Viewport;

import java.awt.*;
import javax.swing.*;

/**
 * Panel containing game control buttons: pause/play, save/load, record/replay,
 * step replay, select replay, help, and speed input.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class MenuPanel extends JPanel {

    private final GameStateCoordinator gsc;
    private final JButton pauseButton;

    /**
     * Constructs a MenuPanel with the given GameStateCoordinator.
     *
     * @param gsc the GameStateCoordinator to control game state
     */
    public MenuPanel(GameStateCoordinator gsc) {
        this.gsc = gsc;

        setBackground(UI.DARK_GRAY);
        setPreferredSize(new Dimension(250, 500));

        pauseButton = createPauseButton();
        add(pauseButton);

        addControlButtons();
        addSpeedPanel();
        add(createHelpButton());
    }

    /**
     * Updates the pause button icon based on current paused state.
     *
     * @param isPaused true if the game is paused, false otherwise
     */
    public void updatePauseButtonState(boolean isPaused) {
        if (isPaused) {
            UI.setToggleIcons(pauseButton, "/imgs/buttons/paused.png", "/imgs/buttons/paused.png", 100, 40);
        } else {
            UI.setToggleIcons(pauseButton, "/imgs/buttons/pause.png", "/imgs/buttons/pausehover.png", 100, 40);
        }
    }

    // Adds all control buttons grouped by functionality
    private void addControlButtons() {
        add(createSaveLoadPanel());
        add(createRecordSelectRow());
        add(createReplayStepRow());
    }

    // Creates the pause/play button
    private JButton createPauseButton() {
        JButton button = UI.createImageButton("/imgs/buttons/pause.png", "/imgs/buttons/pausehover.png", 100, 40);
        button.addActionListener(e -> gsc.pauseGame());
        return button;
    }

    // Creates the help button
    private JButton createHelpButton() {
        JButton button = UI.createImageButton("/imgs/buttons/help.png", "/imgs/buttons/helphover.png", 100, 40);
        button.addActionListener(e -> gsc.showHelp());
        return button;
    }

    // Creates the record button with toggle behavior
    private JButton createRecordButton() {
        JButton button = UI.createImageButton("/imgs/buttons/record.png", "/imgs/buttons/recordhover.png", 100, 40);
        button.addActionListener(e -> {
            if (!gsc.isRecording()) {
                gsc.recordGame();
                UI.setToggleIcons(button, "/imgs/buttons/recording.png", "/imgs/buttons/recordinghover.png", 100, 40);
            } else {
                gsc.stopRecording();
                UI.setToggleIcons(button, "/imgs/buttons/record.png", "/imgs/buttons/recordhover.png", 100, 40);
            }
        });
        return button;
    }

    // Creates the replay button
    private JButton createReplayButton() {
        JButton button = UI.createImageButton("/imgs/buttons/replay.png", "/imgs/buttons/replayhover.png", 100, 40);
        button.addActionListener(e -> gsc.replayGame());
        return button;
    }

    // Creates the step button for stepping through replay
    private JButton createStepButton() {
        JButton button = UI.createImageButton("/imgs/buttons/step.png", "/imgs/buttons/stephover.png", 100, 40);
        button.addActionListener(e -> gsc.stepReplay());
        return button;
    }

    // Creates the select replay button
    private JButton createSelectReplayButton() {
        JButton button = UI.createImageButton("/imgs/buttons/selectreplay.png", "/imgs/buttons/selectreplayhover.png", 100, 40);
        button.addActionListener(e -> gsc.selectReplay());
        return button;
    }

    // Creates the save button
    private JButton createSaveButton() {
        JButton button = UI.createImageButton("/imgs/buttons/save.png", "/imgs/buttons/savehover.png", 100, 40);
        button.addActionListener(e -> gsc.saveGame());
        return button;
    }

    // Creates the load button
    private JButton createLoadButton() {
        JButton button = UI.createImageButton("/imgs/buttons/load.png", "/imgs/buttons/loadhover.png", 100, 40);
        button.addActionListener(e -> gsc.loadGame());
        return button;
    }

    // Creates a panel containing save and load buttons
    private JPanel createSaveLoadPanel() {
        JPanel panel = new JPanel();
        panel.add(createSaveButton());
        panel.add(createLoadButton());
        panel.setBackground(UI.DARK_GRAY);
        return panel;
    }

    // Creates a row with record and select replay buttons
    private JPanel createRecordSelectRow() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(createRecordButton());
        panel.add(createSelectReplayButton());
        panel.setBackground(UI.DARK_GRAY);
        return panel;
    }

    // Creates a row with replay and step buttons
    private JPanel createReplayStepRow() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(createReplayButton());
        panel.add(createStepButton());
        panel.setBackground(UI.DARK_GRAY);
        return panel;
    }

    // Adds the speed input panel to the MenuPanel
    private void addSpeedPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(UI.DARK_GRAY);

        mainPanel.add(createSpeedInputPanel());
        mainPanel.add(createSpeedInstructionLabel());

        add(mainPanel);
    }

    // Creates the panel containing the speed label and input field
    private JPanel createSpeedInputPanel() {
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.setBackground(UI.DARK_GRAY);

        inputPanel.add(UI.createImageLabel("/imgs/buttons/speedlabel.png", 150, 30));

        JTextField speedField = new JTextField("10", 5);
        speedField.setBackground(UI.DARK_GRAY);
        speedField.setForeground(UI.RED);
        speedField.setBorder(BorderFactory.createLineBorder(UI.RED, 2));
        speedField.setCaretColor(UI.RED);

        speedField.addActionListener(e -> {
            Viewport viewport = gsc.getPhaseManager().getViewport();
            if (viewport != null) {
                gsc.setReplaySpeed(Integer.parseInt(speedField.getText()));
                viewport.requestFocusInWindow();
            }
        });

        inputPanel.add(speedField);
        return inputPanel;
    }

    // Creates the instruction label for the speed input
    private JLabel createSpeedInstructionLabel() {
        JLabel instructionLabel = new JLabel("Press Enter to confirm speed");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        instructionLabel.setForeground(UI.RED);
        instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return instructionLabel;
    }
}
