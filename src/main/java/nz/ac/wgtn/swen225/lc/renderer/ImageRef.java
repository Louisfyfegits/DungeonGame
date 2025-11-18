package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.image.BufferedImage;

/**
 * Object that store a buffered image for each Sprite.
 *
 * @param img the image to store
 *
 * @author Hriday Patel
 */

public record ImageRef(BufferedImage img) {}
