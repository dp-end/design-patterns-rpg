package rpg.stats;

/**
 * Decorator pattern - ConcreteDecorator: max HP +25.
 */
public class VitalityBuff extends StatsDecorator {

    public static final int BONUS = 25;

    public VitalityBuff(Stats wrapped) {
        super(wrapped);
    }

    @Override
    public int maxHp() {
        // TODO(decorator): the wrapped value + BONUS.
        throw new UnsupportedOperationException("TODO: VitalityBuff.maxHp");
    }

    @Override
    public String describe() {
        // TODO(decorator): wrapped text + " + Vitality".
        throw new UnsupportedOperationException("TODO: VitalityBuff.describe");
    }
}
