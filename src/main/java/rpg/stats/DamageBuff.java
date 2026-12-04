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
        // TODO(decorator): the wrapped value x MULTIPLIER.
        throw new UnsupportedOperationException("TODO: DamageBuff.damageMultiplier");
    }

    @Override
    public String describe() {
        // TODO(decorator): wrapped text + " + Damage".
        throw new UnsupportedOperationException("TODO: DamageBuff.describe");
    }
}
