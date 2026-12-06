package rpg.stats;

/**
 * Decorator pattern - ConcreteDecorator: move speed x1.2.
 */
public class SpeedBuff extends StatsDecorator {

    public static final double MULTIPLIER = 1.2;

    public SpeedBuff(Stats wrapped) {
        super(wrapped);
    }

    @Override
    public double moveSpeed() {
        return wrapped.moveSpeed() * MULTIPLIER;
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + Speed";
    }
}
