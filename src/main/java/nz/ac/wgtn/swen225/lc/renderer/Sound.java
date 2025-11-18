package nz.ac.wgtn.swen225.lc.renderer;

import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;

/**
 * Store a clip for the sound being loaded.
 * Opens the clip when instantiated.
 * Contains methods to play, stop and loop the sound.
 *
 * @param clip the audio managed by this record
 *
 * @author Hriday Patel
 */

public record Sound(Clip clip) {

  public Sound {
    try {
      clip.open();
    } catch (LineUnavailableException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * Play the sound.
   */
  public void play() {
    try {
      clip.start();
      loop();
    } catch (Exception e) {
      System.err.println(e);
    }
  }

  /**
   * Stops the playback of the sound.
   */
  public void stop() {
    clip.stop();
  }

  //Loops sound until stopped
  private void loop() {
    clip.setFramePosition(0);
    clip.loop(Clip.LOOP_CONTINUOUSLY);//Loop infinitely until clip is stopped
  }
}
