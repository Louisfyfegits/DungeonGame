package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.*;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * SpriteAtlas has access to all sprites required for rendering objects.
 * Static sprites are retrieved from AssetManager.
 * Animation sprite sheets are retrieved from Animation enum.
 * Sprites are retrieved from a map which utilizes dynamic-dispatch on Entity types to get the correct sprite.
 *
 * @author Hriday Patel
 */
public enum SpriteAtlas {
  //Instance
  SPRITES;

  private final AssetManager assets;
  private final Animation heroAnimation = Animation.INSTANCE;
  private final MonsterAnimationManager monsterAnimation = MonsterAnimationManager.MONSTERS;

  //Maps to load Sprites from specific mappings
  private final Map<TileType, Function<TileType, Sprite>> tileSprites = new EnumMap<>(TileType.class);
  private final Map<Class<? extends Entity>, Function<Entity, Sprite>> spriteLoader = new HashMap<>();

  //Mapping for objects with single sprites
  Function<Entity, Sprite> singleSprite;
  Function<TileType, Sprite> tileSprite;


  SpriteAtlas() {
    assets = AssetManager.ASSETS;

    singleSprite = e -> assets.getImg(e.getClass().getSimpleName());
    tileSprite = e -> assets.getImg(e.name());

    addSpriteLoaders();
    addTileLoaders();
  }

  private void addTileLoaders() {
    for (TileType tileType : TileType.values()) {
      tileSprites.put(tileType, tileSprite);
    }
  }

  private void addSpriteLoaders() {
    //add specific mapping for animated entities to animation classes
    spriteLoader.put(Camera.class, e -> heroAnimation.get());
    spriteLoader.put(Monster.class, e -> monsterAnimation.get((Monster) e));

    //map static sprite entities
    spriteLoader.put(Exit.class, singleSprite);
    spriteLoader.put(ExitLock.class, singleSprite);
    spriteLoader.put(InfoField.class, singleSprite);
    spriteLoader.put(Wall.class, singleSprite);
    spriteLoader.put(Treasure.class, singleSprite);
    spriteLoader.put(Pushable.class, singleSprite);
    spriteLoader.put(Lava.class, singleSprite);
    spriteLoader.put(Obsidian.class, singleSprite);
    spriteLoader.put(ChipGrassTreasure.class, singleSprite);

    //map entities with multiple colored sprites
    loadLockedDoors();
    loadKeys();
  }

  private void loadLockedDoors() {
    //return LockedDoor Sprite based on color
    spriteLoader.put(LockedDoor.class, e -> {
      LockedDoor door = (LockedDoor) e;
      return assets.getImg(door.color().name().toLowerCase() + "LockedDoor");
    });
  }

  private void loadKeys() {
    //return key Sprite based on color
    spriteLoader.put(Key.class, e -> {
      Key key = (Key) e;
      return assets.getImg(key.color().name().toLowerCase() + "Key");
    });
  }

  /**
   * Gets sprite for tiles using asset manager.
   *
   * @param t the tile type to get the sprite for
   * @return Sprite object containing tile image
   */
  public Sprite tileFor(TileType t) {
    return tileSprites.get(t).apply(t);
  }


  /**
   * Get appropriate sprite for an entity from AssetManager.
   *
   * @param e entity to be rendered
   * @return Sprite object containing entity image
   */
  public Sprite spriteFor(Entity e) {
    try {
      return spriteLoader.get(e.getClass()).apply(e);
    } catch (Exception ex) {
      throw new IllegalArgumentException("Sprite not found for: " + e.getClass());
    }
  }
}
