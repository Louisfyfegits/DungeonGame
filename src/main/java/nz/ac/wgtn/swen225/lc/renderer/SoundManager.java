package nz.ac.wgtn.swen225.lc.renderer;


import java.util.Map;
import java.util.stream.Stream;

/**
 * SoundManager handles playing, stopping and looping of sound effects in the game.
 * For Background music (Bgm), only one instance can be playing at a given time, and needs to be looped to run until
 * stop has been called on it.
 * For in-game sound effects (Sfx), multiple can run simultaneously but should only run for a set time before stopping,
 *
 * @author Hriday Patel
 */
public enum SoundManager {
  INSTANCE;
  private final AssetManager assets = AssetManager.ASSETS;

  //Maps level number to corresponding Bgm enum
  final Map<Integer, String> levelBgms = Map.of(
          1, Bgm.LEVEL1.name(),
          2, Bgm.LEVEL2.name()
  );


  /**
   * Plays the Lobby Bgm.
   */
  public void playLobbyBgm() {
    playBgm(Bgm.LOBBY.name());
  }

  /**
   * Retrieves and plays bgm for specified level.
   *
   * @param level identifies current level being loaded
   */
  public void playLevelBgm(int level) {
    playBgm(levelBgms.getOrDefault(level, "LOBBY"));
  }

  /**
   * Play victory background music after stopping any running BGMs.
   */
  public void playVictory() {
    stopAllBgm();
    playBgm(Bgm.VICTORY.name());
  }

  /**
   * Play game over background music after stopping any running BGMs.
   */
  public void playGameOver() {
    stopAllBgm();
    playBgm(Bgm.GAME_OVER.name());
  }

  /**
   * Play item door unlocking sound effect for approximately 200ms.
   */
  public void doorSound() {
    playSfx(Sfx.UNLOCK_DOOR.name());
    try {
      Thread.sleep(200);
    } catch (Exception e) {
      throw new IllegalStateException("Error during door sound", e);
    }
    stop(Sfx.UNLOCK_DOOR.name());
  }

  /**
   * Play item pick-up sound effect for approximately 30ms.
   */
  public void itemPickup() {
    playSfx(Sfx.ITEM_PICKUP.name());
    try {
      Thread.sleep(30);
    } catch (Exception e) {
      throw new IllegalStateException("Error during item pickup sound", e);
    }
    stop(Sfx.ITEM_PICKUP.name());
  }

  /**
   * Play death sound effect.
   */
  public void playDeath() {
    stopAllBgm();
    playSfx(Sfx.DEATH.name());
  }

  /**
   * Stop death sound effect.
   */
  public void stopDeath() {
    stop(Sfx.DEATH.name());
  }

  //Helper methods play and stop music/sound effects
  private void playBgm(String sound) {
    stopAllBgm();
    assets.getSound(sound).play();
  }

  private void stopAllBgm() {
    Stream.of(Bgm.values()).forEach(m -> this.stop(m.name()));
  }

  private void stop(String sound) {
    assets.getSound(sound).stop();
  }

  private void playSfx(String sound) {
    assets.getSound(sound).play();
  }
}
