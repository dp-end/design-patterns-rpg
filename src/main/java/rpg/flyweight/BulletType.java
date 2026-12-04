package rpg.flyweight;

import java.awt.Color;

/**
 * Flyweight pattern - Flyweight.
 * <p>
 * Intrinsic (shared, immutable) data of one bullet kind. Hundreds of Bullet
 * objects share a handful of BulletType objects. Only BulletTypeFactory creates it.
 */
public final class BulletType {

    private final String name;
    private final double speed;   // pixels per second
    private final int baseDamage;
    private final int radius;     // pixels
    private final Color color;

    BulletType(String name, double speed, int baseDamage, int radius, Color color) {
        this.name = name;
        this.speed = speed;
        this.baseDamage = baseDamage;
        this.radius = radius;
        this.color = color;
    }

    public String getName() { return name; }
    public double getSpeed() { return speed; }
    public int getBaseDamage() { return baseDamage; }
    public int getRadius() { return radius; }
    public Color getColor() { return color; }
}
