package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * Use sprite images or sprite atlas to moving character animations
 * Interpolates between left and right each frame as object travels new co-ordinate
 * Displays appropriate animation based on direction of travel
 *
 * @author Hriday Patel
 */

public class Animation implements AnimationManager {
  //Single instance for hero animation
  public static final Animation INSTANCE = new Animation("Hero", 24, 12);

  AssetManager assets;

  //entity name and sprite variables
  private final String name;
  private final int size;
  private final int frames;

  int currentFrame = 0;//keep track of frame number
  Direction direction = Direction.Down;//Store current direction of movement
  private boolean isDead = false;

  Animation(String name, int size, int frames) {
    this.name = name.toLowerCase();
    this.size = size;
    this.frames = frames;
    initialize();
  }

  /**
   * Store assetManager and initialize all animation sprite sheets into cache for the instance.
   */
  public void initialize() {
    this.assets = AssetManager.ASSETS;
    loadAnimations(name);
  }

  private void loadAnimations(String name) {
    // Load all animation sprite sheets into cache based on name
    animations.put(name + " Down", createAnimatedSprite(name + "_down", size, size, frames));
    animations.put(name + " Up", createAnimatedSprite(name + "_up", size, size, frames));
    animations.put(name + " Left", createAnimatedSprite(name + "_left", size, size, frames));
    animations.put(name + " Right", createAnimatedSprite(name + "_right", size, size, frames));
  }

  private Sprite createAnimatedSprite(String name, int width, int height, int frames) {
    return new AnimSprite(new ImageRef(AssetManager.loadImage(name)), width, height, frames, this);
  }

  /**
   * Displays the hero death sequence with sound.
   *
   * @param viewport for rendering the word for each frame in the sequence
   */
  public void heroDeathSequence(Viewport viewport) {
    //Set frames for death animation
    int deathFrames = 6;
    currentFrame = 0;

    isDead = true;//so get() returns death sprite

    //Insert death sprite into cache
    animations.put(name + " Death", createAnimatedSprite(name + "_death", size, size, deathFrames));

    //start death sound effect
    SoundManager.INSTANCE.playDeath();

    //create timer for death animation sequence
    javax.swing.Timer timer = new javax.swing.Timer(300, e -> {
      viewport.repaint();
      currentFrame++;

      if (currentFrame == deathFrames) {
        SoundManager.INSTANCE.stopDeath();
        ((javax.swing.Timer) e.getSource()).stop();
        currentFrame = 0;
      }
    });

    timer.start();
  }


  /**
   * Sets isDead to true, and updates the direction with the new direction
   * entity is moving in.
   */
  @Override
  public void update(Direction dir) {
    isDead = false;
    updateFrame();
    direction = dir;
  }

  private void updateFrame() {
    if ((currentFrame += 3) >= frames) { currentFrame = 1; }
  }

  /**
   * Gets the current sprite based on hero direction and if hero
   * is dead or not.
   * @return sprite based of if hero is dead or not
   */
  @Override
  public Sprite get() {
    if (isDead) { return animations.get("hero Death"); }
    return animations.get(name + " " + direction);
  }
}
