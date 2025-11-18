package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EntityFactoryTest {
    @Test
    public void shouldCreateEntityKeyFromValidEntityData() {
        // when
        MapData.EntityData entityData = new MapData.EntityData("KEY", 1, 2, "YELLOW", null);

        // then
        List<Entity> entities = EntityFactory.fromJson(List.of(entityData));

        //verify
        assertEquals(entities.size(), 1);
        Entity actual = entities.getFirst();
        Key expected = new Key(new Point(1,2), KeyColor.YELLOW);
        assertInstanceOf(Key.class, actual);
        assertEquals(actual.location(), expected.location());
        assertEquals(((Key) actual).color(), expected.color());
    }

    @Test
    public void shouldThrowWhenEntityDataIsInvalid() {
        // when
        MapData.EntityData invalidData = new MapData.EntityData("INVALID", 1, 2, "YELLOW", null);

        // then // verify
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            EntityFactory.fromJson(List.of(invalidData));
        });

        String expectedMessage = "Unknown entity type: INVALID";
        String actualMessage = exception.getMessage();
        assertEquals(expectedMessage, actualMessage);
    }

    @Test
    public void TestAddedEntitiesFromLevel2(){
        //when
        List<MapData.EntityData> entitiesData = List.of(
                new MapData.EntityData("MONSTER",1,1, null, null),
                new MapData.EntityData("PUSHABLE",2,2,null, null),
                new MapData.EntityData("LAVA",3,3,null, null)
        );

        //then
        List<Entity> entities = EntityFactory.fromJson(entitiesData);

        //verify
        assertEquals(entities.size(), 3);

        assertInstanceOf(Monster.class, entities.get(0), "Expected Monster entity");
        assertInstanceOf(Pushable.class, entities.get(1), "Expected Pushable entity");
        assertInstanceOf(Lava.class, entities.get(2), "Expected Lava entity");

        assertEquals(new Point(1,1), entities.get(0).location(), "Monster should be at (1,1)");
        assertEquals(new Point(2,2), entities.get(1).location(), "Pushable should be at (2,2)");
        assertEquals(new Point(3,3), entities.get(2).location(), "Lava should be at (3,3)");
    }
}