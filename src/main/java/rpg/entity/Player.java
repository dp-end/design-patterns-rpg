package rpg.entity;

import java.util.ArrayList;
import java.util.List;

import rpg.game.GamePanel;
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
        double length = Math.sqrt(dirX * dirX + dirY * dirY);
        if (length == 0) {
            return; // no key pressed
        }
        // Normalise the direction so moving diagonally is not faster than moving straight.
        double speed = stats.moveSpeed();
        x += dirX / length * speed * dt;
        y += dirY / length * speed * dt;

        // (x, y) is the centre, so keep half the player's size away from the window edges.
        double half = SIZE / 2.0;
        x = Math.max(half, Math.min(GamePanel.WIDTH - half, x));
        y = Math.max(half, Math.min(GamePanel.HEIGHT - half, y));
    }

    /** Puts the player at (x, y), for example back in the centre when a new room starts. */
    public void moveTo(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** Picks up a new weapon. Buffs stay because only the innermost object changes. */
    public void equip(Weapon weapon) {
        // Only the innermost object changes; stats (the buff chain) is not touched.
        baseStats.setWeapon(weapon);
    }

    /** Adds one more layer to the buff chain. */
    public void addBuff(BuffType type) {
        stats = type.wrap(stats);
    }

    /** Restores hp, never above the max HP of the buff chain. */
    public void heal(int amount) {
        hp = Math.min(stats.maxHp(), hp + amount);
    }

    /** Gives ammo to the picked-up weapon. Does nothing while only the pistol is held. */
    public void addAmmo(int amount) {
        Weapon held = baseStats.getWeapon();
        if (held != null) {
            held.addAmmo(amount); // the pistol ignores it: infinite ammo
        }
    }

    /** Fires the current weapon; falls back to the sidearm when it is out of ammo. */
    public List<Bullet> shoot(double angle) {
        Weapon weapon = currentWeapon();
        if (weapon == null) {
            return new ArrayList<>(); // no weapon given yet
        }
        List<Bullet> bullets = weapon.fire(x, y, angle, stats);
        if (!weapon.hasAmmo()) {
            // The last bullet was just fired: drop the empty weapon and go back to the pistol,
            // so its x1.0 modifiers apply again. (The pistol itself never runs out.)
            baseStats.setWeapon(sidearm);
        }
        return bullets;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    /** The weapon that will fire: the picked-up weapon, or the sidearm when it has no ammo. */
    public Weapon currentWeapon() {
        Weapon held = baseStats.getWeapon();
        if (held != null && held.hasAmmo()) {
            return held;
        }
        return sidearm;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getHp() { return hp; }
    public Stats getStats() { return stats; }
    public boolean isDead() { return hp <= 0; }
}
