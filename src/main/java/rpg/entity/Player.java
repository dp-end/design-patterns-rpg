package rpg.entity;

import java.util.List;

import rpg.stats.BuffType;
import rpg.stats.CharacterStats;
import rpg.stats.Stats;

/**
 * The hero. Decorator pattern - client: stats points to the outermost buff,
 * baseStats is the innermost CharacterStats that holds the current weapon.
 */
public class Player {

    public static final double BASE_MOVE_SPEED = 200; // pixels per second
    public static final int BASE_MAX_HP = 100;
    public static final int SIZE = 28;                // pixels

    private double x;
    private double y;
    private int hp;
    private final CharacterStats baseStats; // innermost object of the buff chain
    private Stats stats;                    // outermost object of the buff chain
    private final Weapon sidearm;           // pistol, infinite ammo

    public Player(double x, double y, Weapon sidearm) {
        this.x = x;
        this.y = y;
        this.sidearm = sidearm;
        this.baseStats = new CharacterStats(BASE_MOVE_SPEED, BASE_MAX_HP, sidearm);
        this.stats = baseStats;
        this.hp = BASE_MAX_HP;
    }

    /** Moves in direction (dirX, dirY), each -1, 0 or 1. dt = seconds since the last frame. */
    public void move(double dirX, double dirY, double dt) {
        // TODO(core): speed = stats.moveSpeed(); keep the player inside the room.
        throw new UnsupportedOperationException("TODO: Player.move");
    }

    /** Picks up a new weapon. Buffs stay because only the innermost object changes. */
    public void equip(Weapon weapon) {
        // TODO(decorator): baseStats.setWeapon(weapon).
        throw new UnsupportedOperationException("TODO: Player.equip");
    }

    /** Adds one more layer to the buff chain. */
    public void addBuff(BuffType type) {
        // TODO(decorator): stats = type.wrap(stats).
        throw new UnsupportedOperationException("TODO: Player.addBuff");
    }

    public void heal(int amount) {
        // TODO(core): hp + amount, never above stats.maxHp().
        throw new UnsupportedOperationException("TODO: Player.heal");
    }

    public void addAmmo(int amount) {
        // TODO(core): give ammo to the current weapon.
        throw new UnsupportedOperationException("TODO: Player.addAmmo");
    }

    /** Fires the current weapon; falls back to the sidearm when it is out of ammo. */
    public List<Bullet> shoot(double angle) {
        // TODO(core): weapon = currentWeapon(); return weapon.fire(x, y, angle, stats).
        throw new UnsupportedOperationException("TODO: Player.shoot");
    }

    public void takeDamage(int amount) {
        // TODO(core): hp - amount, never below 0.
        throw new UnsupportedOperationException("TODO: Player.takeDamage");
    }

    /** The weapon that will fire: the picked-up weapon, or the sidearm when it has no ammo. */
    public Weapon currentWeapon() {
        // TODO(core): baseStats.getWeapon() if it has ammo, otherwise sidearm.
        throw new UnsupportedOperationException("TODO: Player.currentWeapon");
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getHp() { return hp; }
    public Stats getStats() { return stats; }
    public boolean isDead() { return hp <= 0; }
}
