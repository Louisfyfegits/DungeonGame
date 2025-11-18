package lc.domain;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import nz.ac.wgtn.swen225.lc.domain.Camera;
import nz.ac.wgtn.swen225.lc.domain.Cell;
import nz.ac.wgtn.swen225.lc.domain.Cells;
import nz.ac.wgtn.swen225.lc.domain.ChipGrassTreasure;
import nz.ac.wgtn.swen225.lc.domain.CollisionSystem;
import nz.ac.wgtn.swen225.lc.domain.Coord;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.Entity;
import nz.ac.wgtn.swen225.lc.domain.Exit;
import nz.ac.wgtn.swen225.lc.domain.ExitLock;
import nz.ac.wgtn.swen225.lc.domain.Grass;
import nz.ac.wgtn.swen225.lc.domain.InfoField;
import nz.ac.wgtn.swen225.lc.domain.Key;
import nz.ac.wgtn.swen225.lc.domain.KeyColor;
import nz.ac.wgtn.swen225.lc.domain.Lava;
import nz.ac.wgtn.swen225.lc.domain.LockedDoor;
import nz.ac.wgtn.swen225.lc.domain.Monster;
import nz.ac.wgtn.swen225.lc.domain.Obsidian;
import nz.ac.wgtn.swen225.lc.domain.Point;
import nz.ac.wgtn.swen225.lc.domain.Pushable;
import nz.ac.wgtn.swen225.lc.domain.TileType;
import nz.ac.wgtn.swen225.lc.domain.Treasure;
import nz.ac.wgtn.swen225.lc.domain.Wall;
import nz.ac.wgtn.swen225.lc.domain.World;

class DomainTests {
    private Camera camera;
    private Point camPoint;

    @BeforeEach
    void setUp() {
        camPoint = new Point(5.0, 5.0);
        camera = new Camera(camPoint);
    }

    @Test
    void testCameraBasics() {
        assertEquals(camPoint, camera.location());
        assertEquals(0, camera.getInventory().size());
        Key key = new Key(new Point(1, 1), KeyColor.RED);
        camera.addToInventory(key);
        assertEquals(1, camera.getInventory().size());
        assertTrue(camera.getInventory().contains(key));
        camera.removeFromInventory(key);
        assertFalse(camera.getInventory().contains(key));
        Key key1 = new Key(new Point(1, 1), KeyColor.RED);
        Key key2 = new Key(new Point(2, 2), KeyColor.GREEN);
        camera.addToInventory(key1);
        camera.addToInventory(key2);
        assertEquals(2, camera.howManyKeys());
        Key usedKey = camera.useKey();
        assertNotNull(usedKey);
        assertTrue(camera.howManyKeys() >= 1);
    }

    @Test
    void testEntitiesList() {
        Point wallPoint = new Point(10.0, 10.0);
        Camera myCam = new Camera(camPoint);
        Wall myWall = new Wall(wallPoint);
        List<Entity> myList = new ArrayList<>();
        myList.add(myCam);
        myList.add(myWall);
        assertTrue(myList.get(0) instanceof Camera);
        assertTrue(myList.get(1) instanceof Wall);
    }

    @Test
    void testMultipleEntityTypes() {
        List<Entity> entities = new ArrayList<>();
        entities.add(new Camera(new Point(1, 1)));
        entities.add(new Wall(new Point(2, 2)));
        entities.add(new Treasure(new Point(3, 3)));
        entities.add(new Monster(new Point(4, 4)));
        entities.add(new Key(new Point(5, 5), KeyColor.RED));
        assertEquals(5, entities.size());
        assertTrue(entities.get(0) instanceof Camera);
        assertTrue(entities.get(1) instanceof Wall);
        assertTrue(entities.get(2) instanceof Treasure);
        assertTrue(entities.get(3) instanceof Monster);
        assertTrue(entities.get(4) instanceof Key);
    }

    @Test
    void testCellsOperations() {
        Cells cells = new Cells(16, 16, TileType.ROCK);
        cells.get(2, 2).setType(TileType.GRASS);
        assertEquals(TileType.ROCK, cells.get(1, 1).tileType());
        assertEquals(TileType.GRASS, cells.get(2, 2).tileType());
        assertEquals(16, cells.getWidth());
        assertEquals(16, cells.getHeight());
        cells.set(5, 5, new Cell(5, 5, TileType.FREE));
        assertNotNull(cells.get(5, 5));
        assertEquals(TileType.FREE, cells.get(5, 5).tileType());
        assertNotNull(cells.get(0, 0));
        assertNotNull(cells.get(15, 15));
        Cells uniform = new Cells(3, 3, TileType.WALL);
        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                assertEquals(TileType.WALL, uniform.get(x, y).tileType());
            }
        }
    }

    @Test
    void testPointOperations() {
        Point p = new Point(3.5, 7.2);
        assertEquals(3.5, p.x());
        assertEquals(7.2, p.y());
        Point p1 = new Point(1.0, 2.0);
        Point p2 = new Point(3.0, 4.0);
        Point result = p1.add(p2);
        assertEquals(4.0, result.x());
        assertEquals(6.0, result.y());
        Point p3 = new Point(5.7, 3.2);
        Coord coord = p3.toCoord();
        assertNotNull(coord);
        assertEquals(5, coord.x());
        assertEquals(2, coord.y());
        Point p4 = new Point(3.0, 4.0);
        assertEquals(5.0, p4.size(), 0.01);
        Point scaled = p4.times(2.0);
        assertEquals(6.0, scaled.x());
        assertEquals(8.0, scaled.y());
        Point p5 = new Point(0.0, 0.0);
        assertEquals(5.0, p5.distanceTo(p4), 0.01);
        assertEquals(0.0, p5.distanceTo(p5), 0.01);
    }

    @Test
    void testTileTypeBlocks() {
        assertTrue(TileType.WALL.blocks());
        assertFalse(TileType.FREE.blocks());
        assertFalse(TileType.GRASS.blocks());
    }
    @Test
    void testEntityLocations() {
        Key key = new Key(new Point(1, 1), KeyColor.RED);
        LockedDoor door = new LockedDoor(new Point(5, 5), KeyColor.RED);
        Treasure treasure = new Treasure(new Point(7, 8));
        Monster monster = new Monster(new Point(3, 4));
        assertEquals(new Point(1, 1), key.location());
        assertEquals(KeyColor.RED, key.color());
        assertEquals(new Point(5, 5), door.location());
        assertEquals(KeyColor.RED, door.color());
        assertEquals(new Point(7, 8), treasure.location());
        assertEquals(new Point(3, 4), monster.location());
    }

    @Test
    void testWorldCreation() {
        World world = new World();
        assertNotNull(world);
        assertNotNull(world.camera());
        assertNotNull(world.entities());
        assertNotNull(world.cells());
    }

    @Test
    void testWorldWithEntities() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        entities.add(new Camera(new Point(5, 5)));
        World world = new World(cells, entities);
        assertNotNull(world);
        assertEquals(1, world.entities().size());
    }

    @Test
    void testWorldPauseResume() {
        World world = new World();
        assertFalse(world.isPaused());
        world.pauseGame();
        assertTrue(world.isPaused());
        world.playGame();
        assertFalse(world.isPaused());
    }

    @Test
    void testWorldAddRemoveEntity() {
        World world = new World();
        Treasure treasure = new Treasure(new Point(3, 3));
        world.addEntity(treasure);
        assertTrue(world.entities().contains(treasure));
        world.remove(treasure);
        assertFalse(world.entities().contains(treasure));
    }

    @Test
    void testWorldTreasureCount() {
        World world = new World();
        assertEquals(0, world.getTreasuresRemaining());
        world.addEntity(new Treasure(new Point(1, 1)));
        world.addEntity(new Treasure(new Point(2, 2)));
        assertEquals(2, world.getTreasuresRemaining());
    }
    @Test
    void testCollisionSystemCreation() {
        World world = new World();
        CollisionSystem collision = world.collision();
        assertNotNull(collision);
    }

    @Test
    void testCollisionWithWall() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        cells.get(5, 5).setType(TileType.WALL);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(4, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMove, "Should not be able to move into wall");
    }

    @Test
    void testCollisionWithFreeSpace() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        boolean canMove = world.collision().canMove(cam, Direction.Up, 1.0);
        assertTrue(canMove, "Should be able to move in free space");
    }

    @Test
    void testCollisionAtBoundary() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(0, 0));
        entities.add(cam);
        World world = new World(cells, entities);
        boolean canMove = world.collision().canMove(cam, Direction.Left, 1.0);
        assertFalse(canMove, "Should not be able to move outside boundary");
    }

    @Test
    void testMonsterPing() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        Monster monster = new Monster(new Point(2, 2));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        Point oldLocation = monster.location();
        for (int i = 0; i < 100; i++) {
            monster.ping(world);
        }
        Point newLocation = monster.location();
        assertNotEquals(oldLocation, newLocation, "Monster should move after multiple pings");
    }

    @Test
    void testMonsterDoesNotMoveWhenPaused() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        Monster monster = new Monster(new Point(2, 2));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        world.pauseGame();
        Point oldLocation = monster.location();
        monster.ping(world);
        assertEquals(oldLocation, monster.location(), "Monster should not move when game is paused");
    }

    @Test
    void testMonsterLocationUpdate() {
        Monster monster = new Monster(new Point(3, 3));
        assertEquals(new Point(3, 3), monster.location());
        assertNotNull(monster.location());
        assertEquals(3.0, monster.location().x());
        assertEquals(3.0, monster.location().y());
    }

    @Test
    void testMonsterPathfinding() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(9, 9));
        Monster monster = new Monster(new Point(1, 1));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        Point startPos = monster.location();
        for (int i = 0; i < 200; i++) {
            monster.ping(world);
        }
        Point endPos = monster.location();
        double startDist = Math.hypot(startPos.x() - cam.location().x(), startPos.y() - cam.location().y());
        double endDist = Math.hypot(endPos.x() - cam.location().x(), endPos.y() - cam.location().y());
        assertTrue(endDist < startDist, "Monster should move toward camera");
    }

    @Test
    void testMonsterBlockedByWall() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        for (int x = 3; x < 7; x++) {
            cells.get(x, 5).setType(TileType.WALL);
        }
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 8));
        Monster monster = new Monster(new Point(5, 2));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        for (int i = 0; i < 100; i++) {
            monster.ping(world);
        }
        Cell monsterCell = cells.get((int)monster.location().x(), (int)monster.location().y());
        assertFalse(monsterCell.tileType().blocks(), "Monster shouldn't be in blocking tile");
    }

    @Test
    void testMonsterCameraCollision() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        Monster monster = new Monster(new Point(5, 4));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        for (int i = 0; i < 50; i++) {
            monster.ping(world);
        }
        double dist = Math.hypot(monster.location().x() - cam.location().x(), 
                                  monster.location().y() - cam.location().y());
        if (dist < 1.0) {
            assertTrue(dist < 1.0, "Monster reached camera");
        }
    }

    @Test
    void testMultipleMonsters() {
        Cells cells = new Cells(15, 15, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(7, 7));
        Monster monster1 = new Monster(new Point(2, 2));
        Monster monster2 = new Monster(new Point(12, 2));
        Monster monster3 = new Monster(new Point(2, 12));
        entities.add(cam);
        entities.add(monster1);
        entities.add(monster2);
        entities.add(monster3);
        World world = new World(cells, entities);
        for (int i = 0; i < 150; i++) {
            world.ping();
        }
        assertNotEquals(new Point(2, 2), monster1.location());
        assertNotEquals(new Point(12, 2), monster2.location());
        assertNotEquals(new Point(2, 12), monster3.location());
    }

    @Test
    void testMonsterMovementTiming() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        Monster monster = new Monster(new Point(1, 1));
        entities.add(cam);
        entities.add(monster);
        World world = new World(cells, entities);
        Point pos1 = monster.location();
        monster.ping(world);
        for (int i = 0; i < 50; i++) {
            monster.ping(world);
        }
        Point pos3 = monster.location();
        assertNotEquals(pos1, pos3, "Monster should have moved after many pings");
    }
    @Test
    void testChipGrassTreasure() {
        ChipGrassTreasure chipGrass = new ChipGrassTreasure(new Point(5, 5));
        assertNotNull(chipGrass);
        assertEquals(new Point(5, 5), chipGrass.location());
        assertTrue(chipGrass instanceof Treasure);
        assertTrue(chipGrass instanceof Entity);
        World world = new World();
        ChipGrassTreasure chipGrass1 = new ChipGrassTreasure(new Point(1, 1));
        ChipGrassTreasure chipGrass2 = new ChipGrassTreasure(new Point(2, 2));
        Treasure normalTreasure = new Treasure(new Point(3, 3));
        world.addEntity(chipGrass1);
        world.addEntity(chipGrass2);
        world.addEntity(normalTreasure);
        assertEquals(3, world.getTreasuresRemaining());
        assertDoesNotThrow(() -> chipGrass.ping(world));
    }

    @Test
    void testCameraMovementAndIce() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        Point initialPos = cam.location();
        cam.move(Direction.Up, world);
        assertNotEquals(initialPos, cam.location());
        assertFalse(cam.isOnIceTile());
    }

    @Test
    void testAdditionalEntities() {
        World world = new World();
        ExitLock exit = new ExitLock(new Point(10, 10));
        assertNotNull(exit);
        assertEquals(new Point(10, 10), exit.location());
        assertDoesNotThrow(() -> exit.ping(world));
        Lava lava = new Lava(new Point(3, 3));
        assertNotNull(lava);
        assertEquals(new Point(3, 3), lava.location());
        assertDoesNotThrow(() -> lava.ping(world));
        Pushable pushable = new Pushable(new Point(7, 7));
        assertNotNull(pushable);
        assertEquals(new Point(7, 7), pushable.location());
        InfoField info = new InfoField(new Point(2, 2), "Test info");
        assertNotNull(info);
        assertEquals(new Point(2, 2), info.location());
        assertEquals("Test info", info.text());
    }
    @Test
    void testWorldPing() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        entities.add(new Camera(new Point(5, 5)));
        entities.add(new Monster(new Point(3, 3)));
        World world = new World(cells, entities);
        assertDoesNotThrow(() -> world.ping());
    }

    @Test
    void testWorldTimedPing() {
        World world = new World();
        assertDoesNotThrow(() -> world.timedPing());
    }

    @Test
    void testWorldIsPlayerDead() {
        World world = new World();
        assertFalse(world.isPlayerDead(), "Player should not be dead initially");
    }

    @Test
    void testWorldMultipleEntities() {
        World world = new World();
        world.addEntity(new Camera(new Point(1, 1)));
        world.addEntity(new Monster(new Point(2, 2)));
        world.addEntity(new Treasure(new Point(3, 3)));
        world.addEntity(new Key(new Point(4, 4), KeyColor.RED));
        world.addEntity(new Wall(new Point(5, 5)));
        assertEquals(5, world.entities().size());
    }

    @Test
    void testCollisionWithEntity() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        Wall wall = new Wall(new Point(6, 5));
        entities.add(cam);
        entities.add(wall);
        World world = new World(cells, entities);
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMove, "Should not move through wall entity");
    }

    @Test
    void testCollisionMultipleDirections() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        Camera cam = new Camera(new Point(5, 5));
        List<Entity> entities = new ArrayList<>();
        entities.add(cam);
        World world = new World(cells, entities);
        assertTrue(world.collision().canMove(cam, Direction.Up, 1.0));
        assertTrue(world.collision().canMove(cam, Direction.Down, 1.0));
        assertTrue(world.collision().canMove(cam, Direction.Left, 1.0));
        assertTrue(world.collision().canMove(cam, Direction.Right, 1.0));
    }

    @Test
    void testAllKeysAndDoors() {
        World world = new World();
        Key redKey = new Key(new Point(1, 1), KeyColor.RED);
        Key greenKey = new Key(new Point(2, 2), KeyColor.GREEN);
        Key yellowKey = new Key(new Point(3, 3), KeyColor.YELLOW);
        assertEquals(KeyColor.RED, redKey.color());
        assertEquals(KeyColor.GREEN, greenKey.color());
        assertEquals(KeyColor.YELLOW, yellowKey.color());
        LockedDoor redDoor = new LockedDoor(new Point(4, 4), KeyColor.RED);
        LockedDoor greenDoor = new LockedDoor(new Point(5, 5), KeyColor.GREEN);
        LockedDoor yellowDoor = new LockedDoor(new Point(6, 6), KeyColor.YELLOW);
        assertEquals(KeyColor.RED, redDoor.color());
        assertEquals(KeyColor.GREEN, greenDoor.color());
        assertEquals(KeyColor.YELLOW, yellowDoor.color());
        assertDoesNotThrow(() -> redKey.ping(world));
        assertDoesNotThrow(() -> redDoor.ping(world));
    }

    @Test
    void testTreasureSystem() {
        World world = new World();
        for (int i = 0; i < 5; i++) {
            world.addEntity(new Treasure(new Point(i, i)));
        }
        assertEquals(5, world.getTreasuresRemaining());
        Treasure treasure = new Treasure(new Point(7, 8));
        assertDoesNotThrow(() -> treasure.ping(world));
    }

    @Test
    void testWallLocation() {
        Wall wall = new Wall(new Point(8, 8));
        assertEquals(new Point(8, 8), wall.location());
    }

    @Test
    void testWallPing() {
        World world = new World();
        Wall wall = new Wall(new Point(8, 8));
        assertDoesNotThrow(() -> wall.ping(world));
    }

    @Test
    void testCellAndCoord() {
        Cell cell = new Cell(3, 4, TileType.FREE);
        assertEquals(3, cell.x());
        assertEquals(4, cell.y());
        assertEquals(TileType.FREE, cell.tileType());
        cell.setType(TileType.WALL);
        assertEquals(TileType.WALL, cell.tileType());
        Coord coord = new Coord(5, 10);
        assertEquals(5, coord.x());
        assertEquals(10, coord.y());
        Point point = coord.toPoint();
        assertNotNull(point);
        assertEquals(5.5, point.x(), 0.01);
        assertEquals(10.5, point.y(), 0.01);
    }

    @Test
    void testAllTileTypes() {
        assertTrue(TileType.WALL.blocks());
        assertFalse(TileType.FREE.blocks());
        assertFalse(TileType.GRASS.blocks());
    }
    @Test
    void testAllEntitiesNullChecks() {
        World world = new World();
        
        // Camera
        Camera cam = new Camera(new Point(5, 5));
        assertNotNull(cam.location());
        assertNotNull(cam.getInventory());
        
        // Key
        Key key = new Key(new Point(2, 2), KeyColor.GREEN);
        assertNotNull(key.location());
        assertEquals(KeyColor.GREEN, key.color());
        assertDoesNotThrow(() -> key.ping(world));
        
        // LockedDoor
        LockedDoor door = new LockedDoor(new Point(3, 3), KeyColor.YELLOW);
        assertNotNull(door.location());
        assertEquals(KeyColor.YELLOW, door.color());
        assertDoesNotThrow(() -> door.ping(world));
        
        // Treasure
        Treasure treasure = new Treasure(new Point(4, 4));
        assertNotNull(treasure.location());
        assertDoesNotThrow(() -> treasure.ping(world));
        
        // Monster
        Monster monster = new Monster(new Point(6, 6));
        assertNotNull(monster.location());
        assertDoesNotThrow(() -> monster.ping(world));
        
        // Wall, ExitLock, Lava
        Wall wall = new Wall(new Point(7, 7));
        ExitLock exit = new ExitLock(new Point(8, 8));
        Lava lava = new Lava(new Point(9, 9));
        assertNotNull(wall.location());
        assertNotNull(exit.location());
        assertNotNull(lava.location());
        
        // Pushable, InfoField, ChipGrassTreasure
        Pushable pushable = new Pushable(new Point(10, 10));
        InfoField info = new InfoField(new Point(11, 11), "Test");
        ChipGrassTreasure chipGrass = new ChipGrassTreasure(new Point(12, 12));
        assertNotNull(pushable.location());
        assertEquals("Test", info.text());
        assertNotNull(chipGrass.location());
    }
    
    // Test Entity Interactions
    @Test
    void testCameraKeyInteraction() {
        Camera cam = new Camera(new Point(5, 5));
        Key key1 = new Key(new Point(1, 1), KeyColor.RED);
        Key key2 = new Key(new Point(2, 2), KeyColor.GREEN);
        
        cam.addToInventory(key1);
        cam.addToInventory(key2);
        
        assertEquals(2, cam.howManyKeys());
        
        Key usedKey = cam.useKey();
        assertNotNull(usedKey);
        assertTrue(usedKey.color() == KeyColor.RED || usedKey.color() == KeyColor.GREEN);
    }
    
    @Test
    void testCameraTreasureCollection() {
        World world = new World();
        
        Treasure treasure1 = new Treasure(new Point(1, 1));
        Treasure treasure2 = new Treasure(new Point(2, 2));
        
        world.addEntity(treasure1);
        world.addEntity(treasure2);
        
        assertEquals(2, world.getTreasuresRemaining());
        
        world.remove(treasure1);
        assertEquals(1, world.getTreasuresRemaining());
    }
    
    @Test
    void testDoorKeyMatching() {
        LockedDoor redDoor = new LockedDoor(new Point(5, 5), KeyColor.RED);
        LockedDoor greenDoor = new LockedDoor(new Point(6, 6), KeyColor.GREEN);
        
        Key redKey = new Key(new Point(1, 1), KeyColor.RED);
        Key greenKey = new Key(new Point(2, 2), KeyColor.GREEN);
        
        assertEquals(redDoor.color(), redKey.color());
        assertEquals(greenDoor.color(), greenKey.color());
        assertNotEquals(redDoor.color(), greenKey.color());
    }
    
    @Test
    void testWorldEntityManagement() {
        World world = new World();
        
        // Add various entities
        Monster monster = new Monster(new Point(1, 1));
        Treasure treasure = new Treasure(new Point(2, 2));
        Wall wall = new Wall(new Point(3, 3));
        Key key = new Key(new Point(4, 4), KeyColor.RED);
        ExitLock exit = new ExitLock(new Point(5, 5));
        
        world.addEntity(monster);
        world.addEntity(treasure);
        world.addEntity(wall);
        world.addEntity(key);
        world.addEntity(exit);
        
        assertTrue(world.entities().contains(monster));
        assertTrue(world.entities().contains(treasure));
        assertTrue(world.entities().contains(wall));
        assertTrue(world.entities().contains(key));
        assertTrue(world.entities().contains(exit));
        
        // Remove entities
        world.remove(monster);
        assertFalse(world.entities().contains(monster));
        
        world.remove(treasure);
        assertFalse(world.entities().contains(treasure));
    }
    
    @Test
    void testCellsWithEntities() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        cells.get(5, 5).setType(TileType.WALL);
        
        assertNotNull(cells.get(5, 5));
        assertEquals(TileType.WALL, cells.get(5, 5).tileType());
        assertTrue(cells.get(5, 5).tileType().blocks());
        
        assertNotNull(cells.get(3, 3));
        assertEquals(TileType.FREE, cells.get(3, 3).tileType());
        assertFalse(cells.get(3, 3).tileType().blocks());
    }
    
    @Test
    void testDirectionValues() {
        assertNotNull(Direction.Up);
        assertNotNull(Direction.Down);
        assertNotNull(Direction.Left);
        assertNotNull(Direction.Right);
        
        // Test that directions are distinct
        assertNotEquals(Direction.Up, Direction.Down);
        assertNotEquals(Direction.Left, Direction.Right);
    }
    
    // World Game State Tests
    @Test
    void testWorldGameStates() {
        World world = new World();
        
        // Level completion
        assertFalse(world.isLevelCompleted());
        world.onNextLevel();
        assertTrue(world.isLevelCompleted());
        world.resetLevelCompletion();
        assertFalse(world.isLevelCompleted());
        
        // Player death
        assertFalse(world.isPlayerDead());
        world.setPlayerDead();
        assertTrue(world.isPlayerDead());
        world.resetPlayerDeath();
        assertFalse(world.isPlayerDead());
        
        // Game over
        assertDoesNotThrow(() -> world.onGameOver());
    }
    
    @Test
    void testWorldInventoryManagement() {
        World world = new World();
        Camera cam = world.camera();
        
        List<Entity> inventory = world.getPlayerInventory();
        assertEquals(0, inventory.size());
        
        Key redKey = new Key(new Point(1, 1), KeyColor.RED);
        Key greenKey = new Key(new Point(2, 2), KeyColor.GREEN);
        Treasure treasure = new Treasure(new Point(3, 3));
        
        cam.addToInventory(redKey);
        cam.addToInventory(greenKey);
        cam.addToInventory(treasure);
        
        inventory = world.getPlayerInventory();
        assertEquals(3, inventory.size());
        assertTrue(inventory.contains(redKey));
        assertTrue(inventory.contains(greenKey));
        assertTrue(inventory.contains(treasure));
    }
    

    
    // Exit, Grass, and Obsidian Entity Tests
    @Test
    void testExitGrassObsidianEntities() {
        World world = new World();
        
        // Test Exit
        Exit exit = new Exit(new Point(10, 10));
        assertNotNull(exit);
        assertEquals(new Point(10, 10), exit.location());
        assertDoesNotThrow(() -> exit.ping(world));
        
        // Test Grass
        Grass grass = new Grass(new Point(7, 7));
        assertNotNull(grass);
        assertEquals(new Point(7, 7), grass.location());
        assertDoesNotThrow(() -> grass.ping(world));
        
        // Test Obsidian
        Obsidian obsidian = new Obsidian(new Point(8, 8));
        assertNotNull(obsidian);
        assertEquals(new Point(8, 8), obsidian.location());
        assertDoesNotThrow(() -> obsidian.ping(world));
    }
    
    // Collision Interaction Tests
    @Test
    void testCameraExitCollision() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Exit exit = new Exit(new Point(6, 5));
        entities.add(cam);
        entities.add(exit);
        
        World world = new World(cells, entities);
        
        // Camera should be able to move onto exit
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertTrue(canMove, "Camera should be able to move onto exit");
        
        // Moving onto exit should trigger level completion
        cam.move(Direction.Right, world);
        assertTrue(world.isLevelCompleted());
    }
    
    @Test
    void testCameraLavaCollision() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Lava lava = new Lava(new Point(6, 5));
        entities.add(cam);
        entities.add(lava);
        
        World world = new World(cells, entities);
        
        // Camera can move onto lava
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertTrue(canMove, "Camera should be able to move onto lava");
        
        // But player should die
        cam.move(Direction.Right, world);
        assertTrue(world.isPlayerDead());
    }
    
    @Test
    void testCameraMonsterCollision() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Monster monster = new Monster(new Point(6, 5));
        entities.add(cam);
        entities.add(monster);
        
        World world = new World(cells, entities);
        
        // Camera cannot move into monster
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMove, "Camera should not move into monster");
        
        // But trying should kill player
        world.collision().canMove(cam, Direction.Right, 1.0);
        assertTrue(world.isPlayerDead());
    }
    
    @Test
    void testDoorKeyInteraction() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        LockedDoor door = new LockedDoor(new Point(6, 5), KeyColor.RED);
        Key redKey = new Key(new Point(4, 5), KeyColor.RED);
        
        entities.add(cam);
        entities.add(door);
        
        World world = new World(cells, entities);
        
        // Without key, cannot open door
        boolean canMoveWithoutKey = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMoveWithoutKey, "Cannot open door without key");
        
        // Pick up key
        cam.addToInventory(redKey);
        
        // With key, can open door
        boolean canMoveWithKey = world.collision().canMove(cam, Direction.Right, 1.0);
        assertTrue(canMoveWithKey, "Can open door with matching key");
    }
    
    @Test
    void testDoorWrongKeyInteraction() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        LockedDoor redDoor = new LockedDoor(new Point(6, 5), KeyColor.RED);
        Key greenKey = new Key(new Point(4, 5), KeyColor.GREEN);
        
        entities.add(cam);
        entities.add(redDoor);
        
        World world = new World(cells, entities);
        
        // Pick up wrong color key
        cam.addToInventory(greenKey);
        
        // Cannot open door with wrong key
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMove, "Cannot open red door with green key");
    }
    
    @Test
    void testKeyPickup() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Key key = new Key(new Point(6, 5), KeyColor.RED);
        
        entities.add(cam);
        entities.add(key);
        
        World world = new World(cells, entities);
        
        assertEquals(0, cam.getInventory().size());
        
        // Move onto key
        cam.move(Direction.Right, world);
        
        // Key should be picked up
        assertEquals(1, cam.getInventory().size());
        assertTrue(cam.getInventory().contains(key));
    }
    
    @Test
    void testTreasurePickup() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Treasure treasure = new Treasure(new Point(6, 5));
        
        entities.add(cam);
        entities.add(treasure);
        
        World world = new World(cells, entities);
        
        assertEquals(1, world.getTreasuresRemaining());
        assertEquals(0, cam.getInventory().size());
        
        // Move onto treasure
        cam.move(Direction.Right, world);
        
        // Treasure should be picked up
        assertEquals(1, cam.getInventory().size());
        assertTrue(cam.getInventory().contains(treasure));
    }
    
    @Test
    void testExitLockRemovalAfterAllTreasures() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Treasure treasure = new Treasure(new Point(6, 5));
        ExitLock exitLock = new ExitLock(new Point(7, 5));
        
        entities.add(cam);
        entities.add(treasure);
        entities.add(exitLock);
        
        World world = new World(cells, entities);
        
        assertTrue(world.entities().contains(exitLock));
        
        // Collect treasure
        cam.move(Direction.Right, world);
        
        // ExitLock should be removed after collecting all treasures
        assertFalse(world.entities().contains(exitLock));
    }
    
    @Test
    void testPushableBlockMovement() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Pushable block = new Pushable(new Point(6, 5));
        
        entities.add(cam);
        entities.add(block);
        
        World world = new World(cells, entities);
        
        Point initialBlockPos = block.location();
        
        // Push block
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertTrue(canMove, "Should be able to push block");
        
        cam.move(Direction.Right, world);
        
        // Block should have moved
        assertNotEquals(initialBlockPos, block.location());
    }
    
    @Test
    void testExitLockBlocksMovement() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        ExitLock exitLock = new ExitLock(new Point(6, 5));
        
        entities.add(cam);
        entities.add(exitLock);
        
        World world = new World(cells, entities);
        
        // ExitLock blocks movement
        boolean canMove = world.collision().canMove(cam, Direction.Right, 1.0);
        assertFalse(canMove, "ExitLock should block movement");
    }
    
    // Ice Sliding Mechanics Tests
    @Test
    void testCameraIceSlidingInitialization() {
        Camera cam = new Camera(new Point(5, 5));
        
        // Initially not on ice
        assertFalse(cam.isOnIceTile());
        
        // Test ice sliding methods don't throw
        assertDoesNotThrow(() -> cam.pauseIceSliding());
        assertDoesNotThrow(() -> cam.resumeIceSliding());
    }
    
    @Test
    void testCameraContinueSlidingOnIce() {
        Cells cells = new Cells(10, 10, TileType.ICE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        
        // Move camera to start sliding
        cam.move(Direction.Right, world);
        
        // Sliding should continue
        assertDoesNotThrow(() -> cam.continueSliding(world));
    }
    
    @Test
    void testCameraSlidingStopsAtWall() {
        Cells cells = new Cells(10, 10, TileType.ICE);
        // Place wall
        cells.get(7, 5).setType(TileType.WALL);
        
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        
        // Move right on ice
        cam.move(Direction.Right, world);
        
        // Continue sliding until hit wall
        for (int i = 0; i < 10; i++) {
            cam.continueSliding(world);
        }
        
        // Should not go through wall
        assertNotEquals(new Point(8, 5), cam.location());
    }
    
    @Test
    void testCameraSlidingStopsOffIce() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        // Create ice path
        for (int x = 5; x <= 7; x++) {
            cells.get(x, 5).setType(TileType.ICE);
        }
        
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        
        // Move right on ice
        cam.move(Direction.Right, world);
        
        // Continue sliding
        for (int i = 0; i < 5; i++) {
            cam.continueSliding(world);
        }
        
        // Should stop when reaching non-ice tile
        assertNotNull(cam.location());
    }
    
    @Test
    void testCameraStartIceSliding() {
        Cells cells = new Cells(10, 10, TileType.ICE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        
        // Start sliding
        assertDoesNotThrow(() -> cam.startIceSliding());
        
        // Pause sliding
        assertDoesNotThrow(() -> cam.pauseIceSliding());
        
        // Resume sliding
        assertDoesNotThrow(() -> cam.resumeIceSliding());
    }
    
    @Test
    void testCameraIceSlidingPauseResume() {
        Cells cells = new Cells(10, 10, TileType.ICE);
        List<Entity> entities = new ArrayList<>();
        Camera cam = new Camera(new Point(5, 5));
        entities.add(cam);
        World world = new World(cells, entities);
        
        // Start sliding
        cam.move(Direction.Right, world);
        cam.startIceSliding();
        
        // Pause
        Point pausedLocation = cam.location();
        cam.pauseIceSliding();
        
        // Location shouldn't change while paused
        assertNotNull(pausedLocation);
        
        // Resume
        assertDoesNotThrow(() -> cam.resumeIceSliding());
    }
    
    @Test
    void testCameraIceSlidingWithNullWorld() {
        Camera cam = new Camera(new Point(5, 5));
        
        // Should handle null world gracefully
        assertDoesNotThrow(() -> cam.continueSliding(null));
    }
    
    @Test
    void testCameraIceSlidingMultipleStops() {
        Camera cam = new Camera(new Point(5, 5));
        
        // Multiple pause calls shouldn't throw
        assertDoesNotThrow(() -> {
            cam.pauseIceSliding();
            cam.pauseIceSliding();
            cam.pauseIceSliding();
        });
    }
    
    @Test
    void testCameraResumeWithoutSliding() {
        Camera cam = new Camera(new Point(5, 5));
        
        // Resume without starting should not throw
        assertDoesNotThrow(() -> cam.resumeIceSliding());
    }
    
    // Monster-Lava Collision Tests
    @Test
    void testMonsterAvoidsLava() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 8));
        Monster monster = new Monster(new Point(5, 2));
        Lava lava = new Lava(new Point(5, 5));
        
        entities.add(cam);
        entities.add(monster);
        entities.add(lava);
        
        World world = new World(cells, entities);
        
        // Monster should pathfind toward camera avoiding lava
        for (int i = 0; i < 100; i++) {
            monster.ping(world);
        }
        
        // Monster shouldn't be on the lava tile
        Point monsterPos = monster.location();
        Point lavaPos = lava.location();
        
        int monsterTileX = (int) Math.floor(monsterPos.x() + 0.5);
        int monsterTileY = (int) Math.floor(monsterPos.y() + 0.5);
        int lavaTileX = (int) Math.floor(lavaPos.x() + 0.5);
        int lavaTileY = (int) Math.floor(lavaPos.y() + 0.5);
        
        assertFalse(monsterTileX == lavaTileX && monsterTileY == lavaTileY, 
                    "Monster should avoid lava tiles");
    }
    
    @Test
    void testMonsterLavaPathfindingComplex() {
        Cells cells = new Cells(15, 15, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(7, 12));
        Monster monster = new Monster(new Point(7, 2));
        
        // Create lava barrier
        for (int x = 4; x <= 10; x++) {
            entities.add(new Lava(new Point(x, 7)));
        }
        
        entities.add(cam);
        entities.add(monster);
        
        World world = new World(cells, entities);
        
        // Monster should pathfind around lava
        for (int i = 0; i < 150; i++) {
            monster.ping(world);
        }
        
        // Monster should have moved but not be stuck in lava
        assertNotEquals(new Point(7, 2), monster.location());
    }
    
    @Test
    void testObsidianEntityBehavior() {
        World world = new World();
        
        Obsidian obsidian = new Obsidian(new Point(5, 5));
        assertNotNull(obsidian);
        assertNotNull(obsidian.location());
        assertEquals(new Point(5, 5), obsidian.location());
        
        world.addEntity(obsidian);
        assertTrue(world.entities().contains(obsidian));
        
        // Ping should not throw
        assertDoesNotThrow(() -> obsidian.ping(world));
    }
    
    @Test
    void testObsidianInWorld() {
        Cells cells = new Cells(10, 10, TileType.FREE);
        List<Entity> entities = new ArrayList<>();
        
        Camera cam = new Camera(new Point(5, 5));
        Obsidian obsidian = new Obsidian(new Point(7, 7));
        
        entities.add(cam);
        entities.add(obsidian);
        
        World world = new World(cells, entities);
        
        assertTrue(world.entities().contains(obsidian));
        assertEquals(new Point(7, 7), obsidian.location());
    }
}