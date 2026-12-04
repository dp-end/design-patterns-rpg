package rpg.stats;

/**
 * Decorator pattern - Decorator.
 * <p>
 * Wraps another Stats object and passes every call to it. A concrete buff
 * overrides only the value it changes.
 */
public abstract class StatsDecorator implements Stats {

    protected final Stats wrapped;

    protected StatsDecorator(Stats wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public double damageMultiplier() {
        return wrapped.damageMultiplier();
    }

    @Override
    public double moveSpeed() {
        return wrapped.moveSpeed();
    }

    @Override
    public int maxHp() {
        return wrapped.maxHp();
    }

    @Override
    public double fireRateMultiplier() {
        return wrapped.fireRateMultiplier();
    }

    @Override
    public String describe() {
        return wrapped.describe();
    }
}
