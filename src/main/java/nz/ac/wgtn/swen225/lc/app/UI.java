package nz.ac.wgtn.swen225.lc.app;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

/**
 * UI styling utility providing consistent visual elements across the application.
 * Contains shared colors, fonts, and factory methods for creating styled components.
 * All methods are static utilities for creating buttons, labels, and dialog panels
 * with consistent appearance.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public class UI {

    // Colors
    public static final Color DARK_GRAY = new Color(31, 31, 33);
    public static final Color RED = new Color(179, 29, 29);

    // Fonts
    public static final Font FONT_SMALL = new Font("FlatLaf", Font.BOLD, 14);
    public static final Font FONT_LARGE = new Font("FlatLaf", Font.BOLD, 24);

    /**
     * Creates an image button with hover effect.
     *
     * @param defaultPath Path to default image resource
     * @param hoverPath Path to hover image resource
     * @param width Button width (must be positive)
     * @param height Button height (must be positive)
     * @return Styled image button
     * @throws IllegalArgumentException if paths are null or dimensions are invalid
     */
    public static JButton createImageButton(String defaultPath, String hoverPath, int width, int height) {
        validatePath(defaultPath, "defaultPath");
        validatePath(hoverPath, "hoverPath");
        validateDimensions(width, height);

        JButton button = new JButton();
        button.setIcon(loadScaledIcon(defaultPath, width, height));
        button.setRolloverIcon(loadScaledIcon(hoverPath, width, height));
        button.setRolloverEnabled(true);
        styleButton(button);
        return button;
    }

    /**
     * Creates a label with a scaled image icon.
     *
     * @param path Path to image resource
     * @param width Desired width (must be positive)
     * @param height Desired height (must be positive)
     * @return JLabel with the scaled image icon
     * @throws IllegalArgumentException if path is null or dimensions are invalid
     */
    public static JLabel createImageLabel(String path, int width, int height) {
        validatePath(path, "path");
        validateDimensions(width, height);

        ImageIcon icon = loadScaledIcon(path, width, height);
        return new JLabel(icon);
    }

    /**
     * Updates button icons for toggle state (e.g., pause/play, record/stop).
     *
     * @param button Button to update
     * @param iconPath Path to new default icon
     * @param hoverPath Path to new hover icon
     * @param width Icon width (must be positive)
     * @param height Icon height (must be positive)
     * @throws IllegalArgumentException if button or paths are null, or dimensions invalid
     */
    public static void setToggleIcons(JButton button, String iconPath, String hoverPath, int width, int height) {
        if (button == null) {
            throw new IllegalArgumentException("Button cannot be null");
        }
        validatePath(iconPath, "iconPath");
        validatePath(hoverPath, "hoverPath");
        validateDimensions(width, height);

        button.setIcon(loadScaledIcon(iconPath, width, height));
        button.setRolloverIcon(loadScaledIcon(hoverPath, width, height));
    }

    /**
     * Creates a dialog panel with an image and message.
     *
     * @param imagePath Path to image resource
     * @param message Message text to display
     * @return Styled dialog panel
     * @throws IllegalArgumentException if imagePath or message is null
     */
    public static JPanel createDialogPanel(String imagePath, String message) {
        validatePath(imagePath, "imagePath");
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }

        // Set JOptionPane background colors
        UIManager.put("OptionPane.background", DARK_GRAY);
        UIManager.put("Panel.background", DARK_GRAY);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(DARK_GRAY);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel image = createImageLabel(imagePath, 150, 150);
        panel.add(image, BorderLayout.CENTER);

        JLabel text = new JLabel(message, JLabel.CENTER);
        text.setFont(FONT_LARGE);
        text.setForeground(RED);
        panel.add(text, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Creates the help dialog panel with game instructions.
     *
     * @return Styled help panel
     */
    public static JPanel createHelpPanel() {
        UIManager.put("OptionPane.background", DARK_GRAY);
        UIManager.put("Panel.background", DARK_GRAY);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(DARK_GRAY);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] helpText = {
                "OBJECTIVE:",
                "• Collect all chips to unlock the exit",
                "• Avoid enemies and watch the timer.",
                "",
                "HINTS:",
                "• Ice blocks make you slip",
                "• Chips hide under grass",
                "• Push blocks to bridge lava",
                "",
                "CONTROLS:",
                "• Pause/Play: Toggle game pause or resume",
                "• Replay: Plays the selected replay",
                "• Select Replay: Choose which replay to play",
                "• Step: Step through replay one action at a time",
                "• Record: Record a replay and save it",
                "• Set Record Speed: Set the speed for auto replay",
                "• Save: Save the current game state",
                "• Load: Load a saved game"
        };

        for (String line : helpText) {
            JLabel label = new JLabel(line);
            label.setFont(FONT_SMALL);
            label.setForeground(RED);
            panel.add(label);
        }
        return panel;
    }

    /**
     * Creates a victory dialog panel.
     *
     * @return Victory panel with trophy image and message
     */
    public static JPanel createVictoryPanel() {
        return createDialogPanel("/imgs/winning.png", "VICTORY!");
    }

    /**
     * Creates an info dialog panel with a message.
     *
     * @param message Info message to display
     * @return Styled info panel
     * @throws IllegalArgumentException if message is null
     */
    public static JPanel createInfoPanel(String message) {
        return createDialogPanel("/imgs/thinking.png", message);
    }

    /**
     * Creates a game over dialog panel.
     *
     * @param message Game over message to display
     * @return Game over panel with image and message
     * @throws IllegalArgumentException if message is null
     */
    public static JPanel createGameOverPanel(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Message cannot be null");
        }
        return createDialogPanel("/imgs/dead.png", message);
    }



    // Loads and scales an image icon from resources.
    private static ImageIcon loadScaledIcon(String path, int width, int height) {
        URL resource = UI.class.getResource(path);
        if (resource == null) {
            throw new IllegalArgumentException("Resource not found: " + path);
        }

        ImageIcon icon = new ImageIcon(resource);
        Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    //Applies consistent styling to buttons.
    private static void styleButton(JButton button) {
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
    }

    // Validates that a resource path is not null.
    private static void validatePath(String path, String paramName) {
        if (path == null) {
            throw new IllegalArgumentException(paramName + " cannot be null");
        }
    }

    // Validates that dimensions are positive.
    private static void validateDimensions(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException(
                    "Width and height must be positive (got width=" + width + ", height=" + height + ")"
            );
        }
    }
}