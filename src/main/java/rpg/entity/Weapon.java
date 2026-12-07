package rpg.entity;

import java.util.ArrayList;
import java.util.List;

import rpg.flyweight.BulletType;
import rpg.prototype.Prototype;
import rpg.stats.Stats;

/**
 * Prototype pattern - ConcretePrototype.
 * <p>
 * Rooms clone weapon templates with copy(), so every weapon has its own ammo.
 * damageModifier and speedModifier change the player's stats while this
 * weapon is held (see CharacterStats).
 */
public class Weapon implements Prototype<Weapon> {

    private final String name;
    private final BulletType bulletType;   // Flyweight, shared
    private final int bulletsPerShot;
    private final double spreadDegrees;
    private final double cooldown;         // seconds between shots
    private final int maxAmmo;
    private final boolean infiniteAmmo;
    private final double damageModifier;
    private final double speedModifier;
    private int ammo;
    private double cooldownLeft;

    public Weapon(String name, BulletType bulletType, int bulletsPerShot, double spreadDegrees,
                  double cooldown, int maxAmmo, boolean infiniteAmmo,
                  double damageModifier, double speedModifier) {
        this.name = name;
        this.bulletType = bulletType;
        this.bulletsPerShot = bulletsPerShot;
        this.spreadDegrees = spreadDegrees;
        this.cooldown = cooldown;
        this.maxAmmo = maxAmmo;
        this.infiniteAmmo = infiniteAmmo;
        this.damageModifier = damageModifier;
        this.speedModifier = speedModifier;
        this.ammo = maxAmmo;
    }

    /**
     * Fires from (x, y) towards angle (radians). Returns the new bullets, or an
     * empty list when the weapon is cooling down or out of ammo.
     */
    public List<Bullet> fire(double x, double y, double angle, Stats stats) {
        if (cooldownLeft > 0 || !hasAmmo()) {
            return new ArrayList<>(); // still cooling down, or empty
        }
        if (!infiniteAmmo) {
            ammo--;
        }
        // Rapid Fire buffs raise fireRateMultiplier, so the wait gets shorter.
        cooldownLeft = cooldown / stats.fireRateMultiplier();

        // The damage is fixed here, when the bullet leaves the gun: base damage x the buff chain.
        int damage = (int) Math.round(bulletType.getBaseDamage() * stats.damageMultiplier());

        // Spread the bullets evenly over spreadDegrees, centred on the aim angle.
        double spread = Math.toRadians(spreadDegrees);
        List<Bullet> bullets = new ArrayList<>();
        for (int i = 0; i < bulletsPerShot; i++) {
            double bulletAngle = angle;
            if (bulletsPerShot > 1) {
                bulletAngle = angle - spread / 2 + spread * i / (bulletsPerShot - 1);
            }
            bullets.add(new Bullet(x, y, Math.cos(bulletAngle), Math.sin(bulletAngle),
                    damage, true, bulletType));
        }
        return bullets;
    }

    /** Counts the cooldown down. dt = seconds since the last frame. */
    public void tick(double dt) {
        cooldownLeft = Math.max(0, cooldownLeft - dt);
    }

    /** Adds ammo, never above maxAmmo. Does nothing for infinite ammo. */
    public void addAmmo(int amount) {
        if (infiniteAmmo) {
            return;
        }
        ammo = Math.min(maxAmmo, ammo + amount);
    }

    /** True for infinite ammo, otherwise when at least one bullet is left. */
    public boolean hasAmmo() {
        return infiniteAmmo || ammo > 0;
    }

    @Override
    public Weapon copy() {
        // bulletType is the shared Flyweight: pass the same object, do not copy it.
        // The constructor fills ammo, so every copy has its own full magazine.
        return new Weapon(name, bulletType, bulletsPerShot, spreadDegrees, cooldown,
                maxAmmo, infiniteAmmo, damageModifier, speedModifier);
    }

    public String getName() { return name; }
    public BulletType getBulletType() { return bulletType; }
    public int getAmmo() { return ammo; }
    public int getMaxAmmo() { return maxAmmo; }
    public boolean isInfiniteAmmo() { return infiniteAmmo; }
    public double getDamageModifier() { return damageModifier; }
    public double getSpeedModifier() { return speedModifier; }
}
