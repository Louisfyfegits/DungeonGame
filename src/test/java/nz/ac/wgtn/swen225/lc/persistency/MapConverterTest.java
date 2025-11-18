package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.Cell;
import nz.ac.wgtn.swen225.lc.domain.Cells;
import nz.ac.wgtn.swen225.lc.domain.TileType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapConverterTest {

    @Test
    public void testMapDataSuccessfullyConvertToCellsForLevel1() {
        // set up
        MapData mapData = LevelLoader.readMapData(1);

        // execute
        Cells cells = MapConverter.cellsFromJson(mapData);

        // verify
        assertEquals(cells.getWidth(), 11);
        assertEquals(cells.getHeight(), 11);

        // verify that exit is at the expected position
        Cell cell = cells.get(5,1);
        assertEquals(cell.tileType(), TileType.EXIT);
    }

    @Test
    public void testMapDataSuccessfullyConvertToCellsForLevel2() {
        // set up
        MapData mapData = LevelLoader.readMapData(2);

        // execute
        Cells cells = MapConverter.cellsFromJson(mapData);

        // verify
        assertEquals(cells.getWidth(), 39);
        assertEquals(cells.getHeight(), 29);

        // verify that exit is at the expected position
        Cell cell = cells.get(22,1);
        assertEquals(cell.tileType(), TileType.EXIT);
    }

}