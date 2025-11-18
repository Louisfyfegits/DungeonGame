package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.World;
import nz.ac.wgtn.swen225.lc.persistency.GameStateLoader;
import nz.ac.wgtn.swen225.lc.persistency.GameStateSaver;
import nz.ac.wgtn.swen225.lc.persistency.WorldCapture;

import javax.swing.*;
import java.io.File;

/**
 * Handles saving and loading game state, including autosave, manual saves,
 * and loading from files.
 *
 * Author: Louis Fyfe-Gits
 * Student ID: 300666062
 */
public class SaveLoadManager {

    private static final File AUTO_SAVE_FILE = new File("autosave.dat");

    /**
     * Automatically saves the game state to a fixed autosave file.
     *
     * @param level the current level
     * @param world the current game world
     * @param timeRemaining the remaining time on the game timer
     */
    public void autoSave(int level, World world, int timeRemaining) {
        saveToFile(level, world, AUTO_SAVE_FILE, timeRemaining);
        System.out.println("Autosaving to: " + AUTO_SAVE_FILE.getAbsolutePath());
    }

    /**
     * Prompts the user to choose a file and saves the game state.
     *
     * @param level the current level
     * @param world the current game world
     * @param timeRemaining the remaining time on the game timer
     * @return true if the game was saved successfully, false if user canceled
     */
    public boolean saveGame(int level, World world, int timeRemaining) {
        File file = chooseFile("Save Game", true);
        if (file == null) return false;

        saveToFile(level, world, file, timeRemaining);
        return true;
    }

    /**
     * Prompts the user to choose a file and loads a game state.
     *
     * @return the loaded WorldCapture, or null if canceled
     */
    public WorldCapture loadGame() {
        File file = chooseFile("Load Game", false);
        if (file == null) return null;

        return loadFromFile(file);
    }

    // Opens a JFileChooser dialog for save or load and returns the selected file
    private File chooseFile(String title, boolean save) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(title);

        int result = save ? chooser.showSaveDialog(null) : chooser.showOpenDialog(null);
        return result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    // Saves the game state to the specified file
    private void saveToFile(int level, World world, File file, int timeRemaining) {
        System.out.println("Saving to: " + file);
        GameStateSaver.save(world, level, file, timeRemaining);
    }

    // Loads the game state from the specified file
    private WorldCapture loadFromFile(File file) {
        System.out.println("Loading from: " + file);
        return GameStateLoader.load(file);
    }
}
