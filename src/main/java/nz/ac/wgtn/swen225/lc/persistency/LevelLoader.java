package nz.ac.wgtn.swen225.lc.persistency;
import com.google.gson.Gson;
import nz.ac.wgtn.swen225.lc.domain.Cells;
import nz.ac.wgtn.swen225.lc.domain.Entity;
import nz.ac.wgtn.swen225.lc.domain.World;

import java.io.*;
import java.nio.file.Path;
import java.util.List;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)

 * Parses level JSON (level1.json, level2.json) into MapData
 * Then constructs a world (containing tiles and entities).
 * This class is responsible for loading the initial state of each level in the game.
 */
public class LevelLoader {
    private static final Gson GSON = new Gson();

    /**
     * Loads a level JSON file and constructs the World.
     * This includes parsing the tiles and entities, converting them into domain objects
     *
     * @param level the level number to load (1 for level1.json)
     * @return a World representing the loaded level
     */
    public static World load(int level) {
        // open file
        File file = getFile("level"+level+".json");
        try (Reader r = new FileReader(file)) {
            MapData data = GSON.fromJson(r, MapData.class);
            Cells cells = MapConverter.cellsFromJson(data);
            List<Entity> entities = EntityFactory.fromJson(data.entities());
            World world = new World(cells, entities);

            return world;
        } catch (IOException ex) {
            throw new UncheckedIOException("Error loading file", ex);
        }
    }

    /**
     * Gets a  File pointing to the specified level file inside the project's resources directory.
     *
     * @param fileName the file name of the level ("level1.json")
     * @return a File pointing to the level JSON file
     */
    static File getFile(String fileName) {
        return new File(Path.of(System.getProperty("user.dir"), "src",
                "main", "resources", "levels", fileName).toString());
    }

    /**
     * Reads a level JSON file and returns its data as a MapData.
     * Used internally by GameStateLoader when resuming a saved game.
     *
     * @param level the level number to read (1 for level1.json)
     * @return the parsed MapData for this level
     */
    public static MapData readMapData(int level) {
        File file = getFile("level" + level + ".json");
        try (Reader r = new FileReader(file)) {
            return GSON.fromJson(r, MapData.class);
        } catch (IOException ex) { // if there is an error reading the file
            throw new UncheckedIOException("Error reading map data", ex);
        }
    }

}
