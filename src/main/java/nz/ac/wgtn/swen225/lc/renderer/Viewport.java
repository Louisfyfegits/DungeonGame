package nz.ac.wgtn.swen225.lc.renderer;

import nz.ac.wgtn.swen225.lc.domain.TileType;
import nz.ac.wgtn.swen225.lc.domain.World;

import javax.swing.*;
import java.awt.*;


/**
 * The JPanel that will display the players view of the world, this is a snapshot
 * of the level.
 * Only objects within the camera get rendered into WorldView panel.
 *
 * @author Hriday Patel.
 */

public class Viewport extends JPanel {

  private World world;
  private static final SpriteAtlas spriteAtlas = SpriteAtlas.SPRITES;

  /**
   * Creates new viewport with specified game world.
   *
   * @param model the game world to display
   */
  public Viewport(World model) {
    this.world = model;
  }

  /**
   * Set the game world model and repaint.
   *
   * @param world the new game world to render
   */
  public void setWorld(World world) {
    this.world = world;
    repaint();
  }

  /**
   * Gets the current game world being rendered.
   *
   * @return world the current world being rendered
   */
  public World getWorld() {
    return world;
  }

  /**
   * Return the dimensions for the viewport.
   *
   * @return Dimension of the viewport 800x500
   */
  @Override
  public Dimension getPreferredSize() {
    return new Dimension(800, 500);// Keeps window size
  }

  /**
   * Renders game world, drawing all entities and tiles within the camera view.
   *
   * @param g the <code>Graphics</code> object to protect
   */
  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Dimension size = getSize();

    //calculate camera positions
    double camX = world.camera().location().x() * Sprite.tileSize();
    double camY = world.camera().location().y() * Sprite.tileSize();

    //calculate screen center
    double screenCenterX = size.width / 2.0;
    double screenCenterY = size.height / 2.0;

    //calculate offsets
    double offsetX = screenCenterX - camX;
    double offsetY = screenCenterY - camY;


    //render all the tiles
    world.cells().forAll(world.camera().location().toCoord(), 10, cell -> {
      TileType type = cell.tileType();
      Sprite sprite = spriteAtlas.tileFor(type);
      sprite.draw(g, cell.x(), cell.y(), offsetX, offsetY);
    });

    //render all the entities
    world.entities().forEach(e -> {
      Sprite sprite = spriteAtlas.spriteFor(e);
      sprite.draw(g, e.location().x(), e.location().y(), offsetX, offsetY);
    });
  }
}
