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
        return wrapped.fireRateMultiplier() * MULTIPLIER;
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + Rapid Fire";
    }
}
