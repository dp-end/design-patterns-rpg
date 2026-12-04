package rpg.entity;

import rpg.flyweight.BulletType;

/**
 * Flyweight pattern - client (holds the extrinsic state).
 * <p>
 * Shared data (speed, radius, colour, base damage) lives in BulletType.
 * A bullet only keeps its own position, direction and final damage.
 */
public class Bullet {

    private double x;
    private double y;
    private final double dx;          // unit direction
    private final double dy;
    private final int damage;         // baseDamage x stats.damageMultiplier(), fixed when fired
    private final boolean fromPlayer;
    private final BulletType type;    // shared
    private boolean alive = true;

    public Bullet(double x, double y, double dx, double dy, int damage, boolean fromPlayer, BulletType type) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.damage = damage;
        this.fromPlayer = fromPlayer;
        this.type = type;
    }

    /** Moves the bullet. dt = seconds since the last frame. */
    public void update(double dt) {
        // TODO(flyweight): move by direction x type.getSpeed() x dt; kill() when it leaves the screen.
        throw new UnsupportedOperationException("TODO: Bullet.update");
    }

    public void kill() {
        alive = false;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getDamage() { return damage; }
    public boolean isFromPlayer() { return fromPlayer; }
    public BulletType getType() { return type; }
    public boolean isAlive() { return alive; }
}
