package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;

/**
 * Represents a static image sprite that can be drawn on the game grid.
 * Provides functionality for positioning and rending game elements at specific
 * cell positions in the world.
 *
 * @author Hriday Patel
 */
public class Sprite {
  final ImageRef image;
  protected static final int TILE_SIZE = 64;


  public Sprite(ImageRef image) {
    this.image = image;
  }

  /**
   * gets the image reference for the sprite.
   *
   * @return the sprite's image reference
   */
  public ImageRef image() {
    return image;
  }

  /**
   * Gets the standard tile size used for rendering.
   *
   * @return the tile size
   */
  public static int tileSize() {
    return TILE_SIZE;
  }

  /**
   * Draws the sprite at specified world grid coordinate.
   * The sprite is drawn within the tile area.
   *
   * @param g       the graphics to draw
   * @param gridX   the x coordinate
   * @param gridY   the y coordinate
   * @param offsetX the offset in the x direction
   * @param offsetY the offset in the y direction
   */
  public void draw(Graphics g, double gridX, double gridY,
                   double offsetX, double offsetY) {
    int px = (int) (gridX * TILE_SIZE + offsetX);
    int py = (int) (gridY * TILE_SIZE + offsetY);
    g.drawImage(image.img(), px, py, TILE_SIZE, TILE_SIZE, null);
  }
}


/**
 * Represents a sprite sheet that of an object needing to be animated.
 * Provides functionality that is the same as a Sprite, but instead draws a segment
 * of the image representing a frame instead of the whole thing.
 */
class AnimSprite extends Sprite {
  //Animation sprite properties
  final int frameWidth;
  private final int frameHeight;
  private final int columns;
  private final Animation anim;

  public AnimSprite(ImageRef image, int frameWidth, int frameHeight, int columns, Animation animation) {
    super(image);
    this.frameWidth = frameWidth;
    this.frameHeight = frameHeight;
    this.columns = columns;
    anim = animation;
  }


  /**
   * Draws the sprite at specified world grid coordinate.
   * The correct frame offsets for the image is calculated based on the number of
   * frames, and the current frame to draw.
   *
   * @param g       the graphics to draw
   * @param gridX   the x coordinate
   * @param gridY   the y coordinate
   * @param offsetX the offset in the x direction
   * @param offsetY the offset in the y direction
   */
  @Override
  public void draw(Graphics g, double gridX, double gridY,
                   double offsetX, double offsetY) {

    int px = (int) (gridX * TILE_SIZE + offsetX);
    int py = (int) (gridY * TILE_SIZE + offsetY);

    // Calculate source coordinates for the current frame
    int frameX = (anim.currentFrame % columns) * frameWidth;
    int frameY = (anim.currentFrame / columns) * frameHeight;

    // Draw only the specific frame from the sprite sheet
    g.drawImage(image.img(),
            px, py, px + TILE_SIZE, py + TILE_SIZE,
            frameX, frameY, frameX + frameWidth, frameY + frameHeight,
            null);
  }
}
