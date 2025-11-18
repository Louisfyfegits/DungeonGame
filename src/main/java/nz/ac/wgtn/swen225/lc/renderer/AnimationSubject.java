package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * Handles animation direction changes for the game character.
 * Acts as the subject to an observer pattern, notifying the hero animation manager
 * when the characters direction changes.
 *
 * @author Hriday Patel
 */
public enum AnimationSubject {
  HERO(Animation.INSTANCE);

  //Animation manager to be updated
  private final AnimationManager ob;

  AnimationSubject(AnimationManager anim) {
    ob = anim;
  }

  /**
   * Updates the observer with a new direction.
   *
   * @param d the new direction to update to
   */
  public final void onChange(Direction d) {
    ob.update(d);
  }
}
