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
        return wrapped.maxHp() + BONUS;
    }

    @Override
    public String describe() {
        return wrapped.describe() + " + Vitality";
    }
}
