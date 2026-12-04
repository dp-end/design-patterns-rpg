package rpg.flyweight;

import java.awt.Color;

/**
 * Flyweight pattern - Flyweight.
 * <p>
 * Intrinsic (shared, immutable) data of one enemy kind. Every Enemy of the same
 * kind points to the same EnemyType object. Only EnemyTypeFactory creates it.
 * When sprites are added later, the sprite image belongs here too.
 */
public final class EnemyType {

    private final String name;
    private final int maxHp;
    private final int contactDamage;
    private final double speed;        // pixels per second
    private final int size;            // pixels
    private final Color color;
    private final double attackRange;  // pixels
    private final boolean canFlee;

    EnemyType(String name, int maxHp, int contactDamage, double speed, int size,
              Color color, double attackRange, boolean canFlee) {
        this.name = name;
        this.maxHp = maxHp;
        this.contactDamage = contactDamage;
        this.speed = speed;
        this.size = size;
        this.color = color;
        this.attackRange = attackRange;
        this.canFlee = canFlee;
    }

    public String getName() { return name; }
    public int getMaxHp() { return maxHp; }
    public int getContactDamage() { return contactDamage; }
    public double getSpeed() { return speed; }
    public int getSize() { return size; }
    public Color getColor() { return color; }
    public double getAttackRange() { return attackRange; }
    public boolean canFlee() { return canFlee; }
}
