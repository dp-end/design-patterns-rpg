package rpg.stats;

/**
 * Decorator pattern - ConcreteDecorator: fire rate x1.25.
 */
public class RapidFireBuff extends StatsDecorator {

    public static final double MULTIPLIER = 1.25;

    public RapidFireBuff(Stats wrapped) {
        super(wrapped);
    }

    @Override
    public double fireRateMultiplier() {
        // TODO(decorator): the wrapped value x MULTIPLIER.
        throw new UnsupportedOperationException("TODO: RapidFireBuff.fireRateMultiplier");
    }

    @Override
    public String describe() {
        // TODO(decorator): wrapped text + " + Rapid Fire".
        throw new UnsupportedOperationException("TODO: RapidFireBuff.describe");
    }
}
