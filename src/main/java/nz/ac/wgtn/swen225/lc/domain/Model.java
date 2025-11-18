package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

public interface Model{
    Camera camera();
    List<Entity> entities();
    void remove(Entity e);
    void addEntity(Entity e);
    Cells cells();
    void onGameOver();
    void onNextLevel();
    
    // Pause/Play functionality
    void pauseGame();
    void playGame();
    boolean isPaused();

    default public void ping() {
        // Only update entities if game is not paused
        if (!isPaused()) {
            entities().forEach(e -> e.ping(this));
        }
    }


}
