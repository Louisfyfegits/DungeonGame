package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static java.util.Collections.emptyList;
import static org.junit.jupiter.api.Assertions.*;

class GameStateLoaderTest {

    @Test
    public void shouldThrowIfChapIsNotInEntity() {
        // set up
        List<Entity> entities = List.of(
                new Key(new Point(1,1), KeyColor.YELLOW),
                new Treasure(new Point(2,4))
        );
        SaveData saveData = new SaveData(2, 3, emptyList(), emptyList());

        // then: because chap is not in entities list
        assertThrows(IllegalStateException.class, () -> GameStateLoader.restoreInventory(entities, saveData));
    }

}