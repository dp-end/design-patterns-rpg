package rpg.world;

/**
 * Where one enemy appears in a room, and which template it is cloned from.
 *
 * @param enemyKey prototype key, e.g. "grunt"
 * @param x        pixels
 * @param y        pixels
 */
public record SpawnPoint(String enemyKey, int x, int y) {
}
