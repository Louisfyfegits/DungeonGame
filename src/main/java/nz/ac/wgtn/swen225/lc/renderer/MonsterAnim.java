package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.Monster;

/**
 * Monster Animation class to handle animation for each instance of Monster.
 * Stores reference to a single Monster object and gets the proper image to render based on its movement direction.
 * Super class handles logic for storing images and calculating frames.
 *
 * @author Hriday Patel
 */
public class MonsterAnim extends Animation {
  private final Monster monster;

  /**
   * Instantiate a MonsterAnim object, storing a monster as reference.
   * Superclass Animation initializes the rest.
   *
   * @param m the monster being stored
   */
  public MonsterAnim(Monster m) {
    super("Monster", 32, 10);
    monster = m;
  }

  /**
   * Updates the direction based on the current movement direction of the monster.
   * Gets a sprite based on the new direction of movement for monster.
   *
   * @return Sprite of the monster based on direction of movement.
   */
  @Override
  public Sprite get() {
    super.update(monster.currentDirection());
    return super.get();
  }
}
