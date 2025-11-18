package nz.ac.wgtn.swen225.lc.app;

import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;
import nz.ac.wgtn.swen225.lc.domain.World;
import nz.ac.wgtn.swen225.lc.renderer.Viewport;

/**
 * Handles the layout and setup of the main game window.
 * Organizes UI components (menu, viewport, status) and keeps them
 * separate from the main application logic.
 *
 * @author Louis Fyfe-Gits
 * @student-id 300666062
 */
public class GameWindow {

    private final GameStateCoordinator gameStateCoordinator;
    private final World currentWorld;

    // UI panels
    private JPanel backgroundPanel;
    private Viewport viewport;
    private MenuPanel menuPanel;
    private StatusPanel statusPanel;

    /**
     * Creates a new game window. The gameWindow is the three main panels
     * you interact with when actually playing the game, it does not include the lobby
     *
     * @param gameStateCoordinator manages state between game phases
     * @param currentWorld the world currently being played
     */
    public GameWindow(GameStateCoordinator gameStateCoordinator, World currentWorld) {
        this.gameStateCoordinator = gameStateCoordinator;
        this.currentWorld = currentWorld;
    }

    /**
     * Creates and returns the main game panel.
     * Used when only the panel is needed (e.g. by PhaseManager).
     *
     * @return the fully setup background panel
     */
    public JPanel createGamePanel() {
        createGamePanels();
        layoutPanels();
        return backgroundPanel;
    }

    //Create the three main UI components
    private void createGamePanels() {
        backgroundPanel = new JPanel();
        viewport = new Viewport(currentWorld);
        menuPanel = new MenuPanel(gameStateCoordinator);
        statusPanel = new StatusPanel(gameStateCoordinator);
    }

    //Layout all panels using border layout
    private void layoutPanels() {
        backgroundPanel.setBackground(Color.BLACK);
        backgroundPanel.setLayout(new BorderLayout());

        backgroundPanel.add(menuPanel, BorderLayout.WEST);
        backgroundPanel.add(viewport, BorderLayout.CENTER);
        backgroundPanel.add(statusPanel, BorderLayout.EAST);
    }

    /** @return the central viewport panel */
    public Viewport getViewport() {
        return viewport;
    }

    /** @return the left-side menu panel */
    public MenuPanel getMenuPanel() {
        return menuPanel;
    }

    /** @return the right-side status panel */
    public StatusPanel getStatusPanel() {
        return statusPanel;
    }
}