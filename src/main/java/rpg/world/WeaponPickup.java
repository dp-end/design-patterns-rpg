package rpg.world;

import rpg.entity.Player;
import rpg.entity.Weapon;

/** A weapon lying on the floor of a room, waiting to be picked up. */
public class WeaponPickup {

    public static final int SIZE = 24; // pixels

    private final int x;
    private final int y;
    private final Weapon weapon;

    public WeaponPickup(int x, int y, Weapon weapon) {
        this.x = x;
        this.y = y;
        this.weapon = weapon;
    }

    /**
     * True when the player's box overlaps this pickup's box. Both positions are centres,
     * so the boxes overlap when the centres are closer than half the two sizes added together.
     */
    public boolean isTouching(Player player) {
        double reach = (Player.SIZE + SIZE) / 2.0;
        return Math.abs(player.getX() - x) < reach
                && Math.abs(player.getY() - y) < reach;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Weapon getWeapon() { return weapon; }
}
