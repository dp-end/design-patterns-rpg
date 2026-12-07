package rpg.entity;

import rpg.flyweight.BulletType;
import rpg.game.GamePanel;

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
        // The speed is shared data and comes from the Flyweight; the position is this bullet's own.
        double step = type.getSpeed() * dt;
        x += dx * step;
        y += dy * step;

        // Kill the bullet once it is completely outside the window.
        int r = type.getRadius();
        if (x < -r || x > GamePanel.WIDTH + r || y < -r || y > GamePanel.HEIGHT + r) {
            kill();
        }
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
