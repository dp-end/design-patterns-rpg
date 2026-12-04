package rpg.stats;

import rpg.entity.Weapon;

/**
 * Decorator pattern - ConcreteComponent.
 * <p>
 * The innermost object of the buff chain: base values multiplied by the
 * current weapon's modifiers. Changing the weapon only calls setWeapon(),
 * so the buffs wrapped around this object stay in place.
 */
public class CharacterStats implements Stats {

    private final double baseMoveSpeed;
    private final int baseMaxHp;
    private Weapon weapon;

    public CharacterStats(double baseMoveSpeed, int baseMaxHp, Weapon weapon) {
        this.baseMoveSpeed = baseMoveSpeed;
        this.baseMaxHp = baseMaxHp;
        this.weapon = weapon;
    }

    public void setWeapon(Weapon weapon) {
        this.weapon = weapon;
    }

    public Weapon getWeapon() {
        return weapon;
    }

    @Override
    public double damageMultiplier() {
        // TODO(decorator): the weapon's damage modifier (e.g. Cannon 1.5).
        throw new UnsupportedOperationException("TODO: CharacterStats.damageMultiplier");
    }

    @Override
    public double moveSpeed() {
        // TODO(decorator): baseMoveSpeed x the weapon's speed modifier (e.g. Cannon 0.75).
        throw new UnsupportedOperationException("TODO: CharacterStats.moveSpeed");
    }

    @Override
    public int maxHp() {
        return baseMaxHp;
    }

    @Override
    public double fireRateMultiplier() {
        return 1.0;
    }

    @Override
    public String describe() {
        return "Base";
    }
}
