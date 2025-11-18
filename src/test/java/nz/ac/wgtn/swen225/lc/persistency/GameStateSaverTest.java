package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

class GameStateSaverTest {
    /**
     * Verifies that saving and loading the game provide the correct world state.
     * Scenario:
     * The player picks up one treasure and adds it to Chap’s inventory.
     * The game is saved and then reloaded from the saved file
     * Expected:
     * The reloaded world contains one fewer treasure
     * Chap’s inventory contains the collected treasure
     * @throws IOException if saving or loading the temporary file fails
     */
    @Test
    public void testIfPlayerPlayTheGameThenSaveWillLoadWorksAsExcepted() throws IOException {
        File tempFile = File.createTempFile("world-test", ".json");
        tempFile.deleteOnExit(); // ensure it’s cleaned up

        World world = LevelLoader.load(2);
        long NoOfTreasureBefore = world.entities().stream().filter(entity -> entity instanceof Treasure).count();

        // pick up one treasure
        Treasure treasure = (Treasure) world.entities.stream().filter(entity -> entity instanceof Treasure && !(entity instanceof ChipGrassTreasure)).findFirst().get();
        world.remove(treasure);
        world.camera.addToInventory(treasure);

        // then: save to file
        GameStateSaver.save(world, 2, tempFile, 30);

        // verify: One treasure should be in chap's inventory and the time remaining should be 30
        WorldCapture worldCapture = GameStateLoader.load(tempFile);
        World worldFromSaveFile = worldCapture.world();
        int timeRemaining = worldCapture.timeRemaining();
        long NoOfTreasureAfter = worldFromSaveFile.entities().stream().filter(entity -> entity instanceof Treasure).count();
        int NoOFInventory = worldFromSaveFile.camera.getInventory().size();

        assertEquals(NoOfTreasureBefore - 1, NoOfTreasureAfter);
        assertEquals(1, NoOFInventory);
        assertEquals(30, timeRemaining);
    }
}