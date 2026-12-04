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
        // TODO(decorator): the wrapped value x MULTIPLIER.
        throw new UnsupportedOperationException("TODO: SpeedBuff.moveSpeed");
    }

    @Override
    public String describe() {
        // TODO(decorator): wrapped text + " + Speed".
        throw new UnsupportedOperationException("TODO: SpeedBuff.describe");
    }
}
