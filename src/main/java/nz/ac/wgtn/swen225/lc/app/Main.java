package nz.ac.wgtn.swen225.lc.app;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Launch the game application on the Event Dispatch Thread
        SwingUtilities.invokeLater(GameApplication::new);
    }
}
