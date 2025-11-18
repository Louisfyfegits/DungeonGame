package nz.ac.wgtn.swen225.lc.recorder; 

import java.io.*;
import javax.swing.JFileChooser;
import nz.ac.wgtn.swen225.lc.persistency.*;

/**
 * A class dedicated to saving and loading Recorders, for use by the Recorder package
 */
public class ReplayIO {
	/**
	 * Saves a given recorder in a json file
	 * @param data is the data from the recorder to be saved
	 */
    public static void save(RecorderData data) {
    	JFileChooser chooser = new JFileChooser();
	    chooser.setDialogTitle("Save Recording");
	    int result = chooser.showSaveDialog(null);
	    File file = (result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null);
    	if(file == null) throw new IllegalArgumentException("Recorder saving error.");
        GameStateSaver.saveJson(data,file);
    }

    /**
     * Loads a recorder's information from a json file
     * @return the loaded recorder's data
     */
    public static RecorderData load() {
    	JFileChooser chooser = new JFileChooser();
	    chooser.setDialogTitle("Load Recording");
	    int result = chooser.showOpenDialog(null);
	    File file = (result == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null);
    	if(file == null) throw new IllegalArgumentException("Recorder loading error.");
        return GameStateLoader.read(file,RecorderData.class);
    }
}