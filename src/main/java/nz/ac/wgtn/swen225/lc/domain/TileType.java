// domain/TileType.java
package nz.ac.wgtn.swen225.lc.domain;
//
//public enum TileType {
//    FLOOR, WALL, EXIT,TREE, ROCK, GRASS ,DOOR ,DOORLOCKED
//}
//


public enum TileType {
    FREE(false),
    BLACK(false),
    GRASS(false),
    INFO(false),
    WALL(true),
    EXIT(false),
    ROCK(false),
    ICE(false),
    OBSIDIAN(false);

    private final boolean blocks;

    TileType(boolean blocks) {
        this.blocks = blocks;
    }

    public boolean blocks() {
        return blocks;
    }
}
