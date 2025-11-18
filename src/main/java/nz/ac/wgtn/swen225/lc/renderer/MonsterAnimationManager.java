package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.Monster;

import java.util.HashMap;
import java.util.Map;

/**
 * Has a map with a Monster as the key and a MonsterAnim as the value.
 * Allows the rendering for each individual monster based on its mapped animation,
 * while respecting the package requirements between Domain and Renderer.
 * Uses singleton pattern because we only need a single instance.
 *
 * @author Hriday Patel
 */
public enum MonsterAnimationManager {
  MONSTERS;

  //Cache that maps unique Monster to separate animation object
  Map<Monster, MonsterAnim> monsters = new HashMap<>();

  /**
   * Get the sprite to be rendered.
   * If monster is not present in map a new entry is added with the monster and a new Animation object.
   * Sprite for the monster is returned from the MonsterAnim object retrieved from the map.
   *
   * @param m the monster to be rendered
   * @return Sprite the sprite to be drawn
   */
  public Sprite get(Monster m) {
    MonsterAnim temp = monsters.computeIfAbsent(m, MonsterAnim::new);
    return temp.get();
  }
}
