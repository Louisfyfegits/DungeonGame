package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.Direction;

import java.util.HashMap;
import java.util.Map;

/**
 * Rules for classes with animation .
 * Implementations handel animation state and provide sprites based on
 * entity direction of movement.
 *
 * @author Hriday Patel
 */
public interface AnimationManager {

  //cache to store sprites for animation
  Map<String, Sprite> animations = new HashMap<>();

  /**
   * Updates direction when triggered.
   *
   * @param dir the new direction
   */
  void update(Direction dir);

  /**
   * Retrieves the sprite to be rendered for the current direction.
   *
   * @return the sprite to render, or null if not found
   */
  Sprite get();
}

