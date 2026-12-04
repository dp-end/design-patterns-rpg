package rpg.entity;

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
        // TODO(core): respect cooldownLeft (cooldown / stats.fireRateMultiplier()), use one ammo,
        //   create bulletsPerShot bullets spread over spreadDegrees,
        //   damage = bulletType.getBaseDamage() x stats.damageMultiplier().
        throw new UnsupportedOperationException("TODO: Weapon.fire");
    }

    /** Counts the cooldown down. dt = seconds since the last frame. */
    public void tick(double dt) {
        // TODO(core): cooldownLeft = max(0, cooldownLeft - dt).
        throw new UnsupportedOperationException("TODO: Weapon.tick");
    }

    public void addAmmo(int amount) {
        // TODO(core): add ammo, never above maxAmmo. Does nothing for infinite ammo.
        throw new UnsupportedOperationException("TODO: Weapon.addAmmo");
    }

    public boolean hasAmmo() {
        // TODO(core): true for infinite ammo or when ammo > 0.
        throw new UnsupportedOperationException("TODO: Weapon.hasAmmo");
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
