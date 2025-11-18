package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelLoaderTest {
    @Test
    public void endToEndTestLevel1MapShouldLoadCorrectlyWithCorrectEntitiesAndSize() {
        // when , then
        World world = LevelLoader.load(1);

        // verify
        // Assert - all objects are created and not null
        assertNotNull(world);
        assertNotNull(world.camera());
        assertNotNull(world.entities());
        assertNotNull(world.cells());
        assertNotNull(world.collision());

        // Assert - camera location as expected and inventory is empty
        assertEquals(world.camera().location(), new Point(5,5));
        assertEquals(world.camera().getInventory().size(), 0);

        // Assert - Entities Items are as expected
        assertEquals(16, world.entities().size());

        long keys = world.entities().stream().filter(entity -> entity instanceof Key).count();
        long lockedDoors = world.entities().stream().filter(entity -> entity instanceof LockedDoor).count();
        long treasures = world.entities().stream().filter(entity -> entity instanceof Treasure).count();
        long exitLock = world.entities().stream().filter(entity -> entity instanceof ExitLock).count();
        long info = world.entities().stream().filter(entity -> entity instanceof InfoField).count();
        long chap = world.entities().stream().filter(entity -> entity instanceof Camera).count();

        assertEquals(keys, 4);
        assertEquals(lockedDoors, 4);
        assertEquals(treasures, 5);
        assertEquals(exitLock, 1);
        assertEquals(info, 1);
        assertEquals(chap, 1);

        long total = keys + lockedDoors + treasures + exitLock + info + chap;
        assertEquals(world.entities.size(), total);
    }

    @Test
    public void endToEndTestLevel2MapShouldLoadCorrectlyWithCorrectEntitiesAndSize() {
        // when , then
        World world = LevelLoader.load(2);

        // verify
        // Assert - all objects are created and not null
        assertNotNull(world);
        assertNotNull(world.camera());
        assertNotNull(world.entities());
        assertNotNull(world.cells());
        assertNotNull(world.collision());

        // Assert - camera location as expected and inventory is empty
        assertEquals(world.camera().location(), new Point(22,13));
        assertEquals(world.camera().getInventory().size(), 0);

        // Assert - Entities Items are as expected
        assertEquals(74, world.entities().size());

        long keys = world.entities().stream().filter(entity -> entity instanceof Key).count();
        long lockedDoors = world.entities().stream().filter(entity -> entity instanceof LockedDoor).count();
        long treasures = world.entities().stream().filter(entity -> entity instanceof Treasure).count();
        long exitLock = world.entities().stream().filter(entity -> entity instanceof ExitLock).count();
        long info = world.entities().stream().filter(entity -> entity instanceof InfoField).count();
        long chap = world.entities().stream().filter(entity -> entity instanceof Camera).count();
        long monsters = world.entities().stream().filter(entity -> entity instanceof Monster).count();
        long lava = world.entities().stream().filter(entity -> entity instanceof Lava).count();
        long pushable = world.entities().stream().filter(entity -> entity instanceof Pushable).count();

        assertEquals(keys, 6);
        assertEquals(lockedDoors, 6);
        assertEquals(treasures, 5);
        assertEquals(exitLock, 5);
        assertEquals(info, 5);
        assertEquals(chap, 1);
        assertEquals(monsters, 7);
        assertEquals(lava, 37);
        assertEquals(pushable, 2);

        long total = keys + lockedDoors + treasures + exitLock + info + chap + monsters + lava + pushable;
        assertEquals(world.entities.size(), total);
    }

}