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

    public boolean isTouching(Player player) {
        // TODO(core): true when the player's box overlaps this pickup.
        throw new UnsupportedOperationException("TODO: WeaponPickup.isTouching");
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public Weapon getWeapon() { return weapon; }
}
