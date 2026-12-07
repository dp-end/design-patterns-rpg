package rpg.stats;

/**
 * Decorator pattern - ConcreteDecorator: damage x1.3.
 */
public class DamageBuff extends StatsDecorator {

    public static final double MULTIPLIER = 1.3;

    public DamageBuff(Stats wrapped) {
        super(wrapped);
    }

    @Override
    public double damageMultiplier() {
        return wrapped.damageMultiplier() * MULTIPLIER;
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + Damage";
    }
}
