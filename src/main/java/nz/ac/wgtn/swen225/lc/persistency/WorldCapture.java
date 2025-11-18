package nz.ac.wgtn.swen225.lc.persistency;

import nz.ac.wgtn.swen225.lc.domain.World;

/**
 * Author: Benjamin Khokgawe (Student ID: 300665373)
 * Used as a snapshot of the world when resuming a saved game.
 * @param world the reconstructed World
 * @param timeRemaining the time left
 * @param level the level number to resume on load.
 */
public record WorldCapture(World world, int timeRemaining, int level){ }

