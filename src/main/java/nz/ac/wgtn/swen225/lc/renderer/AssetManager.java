package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.*;

import javax.imageio.ImageIO;
import javax.sound.sampled.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Manges laoding for all sprites and sound.
 * Caches all sound and static sprites when initialized.
 * Eliminates the need for manual image loading across multiple files.
 *
 * @author Hriday Patel
 */
enum AssetManager {
  ASSETS;
  //cache for static images
  private final Map<String, Sprite> images = new HashMap<>();

  //cache for sound
  private final Map<String, Sound> sfx = new HashMap<>();


  AssetManager() {
    loadTiles();
    loadStaticSprites();
    loadSound();
  }

  private void loadStaticSprites() {
    //Colored keys
    saveImg("yellowKey", "yellow_key");
    saveImg("greenKey", "green_key");

    //Colored Locked Doors
    saveImg("yellowLockedDoor", "yellow_locked_door");
    saveImg("greenLockedDoor", "green_locked_door");

    //Other static Entities
    saveImg(Exit.class.getSimpleName(), "exit");
    saveImg(ExitLock.class.getSimpleName(), "exit_lock");
    saveImg(Wall.class.getSimpleName(), "wall");
    saveImg(Treasure.class.getSimpleName(), "treasure");
    saveImg(Monster.class.getSimpleName(), "monster");
    saveImg(Pushable.class.getSimpleName(), "pushable");
    saveImg(Lava.class.getSimpleName(), "lava");
    saveImg(Obsidian.class.getSimpleName(), "obsidian");

    saveImg(ChipGrassTreasure.class.getSimpleName(), "grass");
    saveImg(InfoField.class.getSimpleName(), "info");
  }

  private void loadTiles() {
    for (TileType t : TileType.values()) {
      saveImg(t.name(), t.name().toLowerCase());
    }
  }

  /**
   * Saves image into cache.
   *
   * @param key is a string to be used as the key
   * @param name the filename to be loaded excluding file extension
   */
  private void saveImg(String key, String name) {
    images.put(key, new Sprite(new ImageRef(loadImage(name))));
  }

  /**
   * Find and load images from resources folder.
   *
   * @param name is the name of the image to be loaded.
   * @return BufferedImage the image that was loaded
   * @throws UncheckedIOException if an error occurs during loading
   */
  static BufferedImage loadImage(String name) {
    try (InputStream is = AssetManager.class.getResourceAsStream("/imgs/" + name + ".png")) {
      if (is == null) {
        System.err.println("Can't load image " + name);
        return null;
      }
      return ImageIO.read(is);
    } catch (IOException e) {
      throw new UncheckedIOException("Error loading image: " + name, e);
    }
  }

  private void loadSound() {
    //store background music into sfx map
    for (Bgm s : Bgm.values()) {
      try {
        sfx.put(s.name(), loadSoundAux(s.name().toLowerCase() + "_bgm"));
      } catch (Exception e) {
        throw new IllegalStateException(e.getMessage());
      }
    }

    //store sound effects into sfx map
    for (Sfx s : Sfx.values()) {
      try {
        sfx.put(s.name(), loadSoundAux(s.name().toLowerCase()));
      } catch (Exception e) {
        throw new IllegalStateException(e.getMessage());
      }
    }
  }

  //helper method to find and load a sound file from file path
  private Sound loadSoundAux(String name) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
    String path = "/sound/" + name + ".wav";
    try (InputStream is = AssetManager.class.getResourceAsStream(path)) {
      if (is == null) {
        throw new IOException("Sound file not found: " + path);
      }
      AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(is);
      Clip clip = AudioSystem.getClip();
      clip.open(audioInputStream);
      return new Sound(clip);
    }
  }

  /**
   * Gets a sprite from images.
   *
   * @param name of the sprite being requested
   * @return sprite for the name that was requested
   */
  public Sprite getImg(String name) {
    return images.get(name);
  }

  /**
   * Gets a sound object from sfx.
   *
   * @param name of the sound being requested
   * @return Sound for the name that was requested
   */
  public Sound getSound(String name) {
    return sfx.get(name);
  }
}
