package rpg.stats;

/**
 * The buffs offered after a room is cleared. wrap() puts the matching
 * decorator around the current Stats object.
 */
public enum BuffType {

    DAMAGE("Damage +30%"),
    SPEED("Speed +20%"),
    VITALITY("Max HP +25"),
    RAPID_FIRE("Fire rate +25%");

    private final String label;

    BuffType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Returns the matching buff wrapped around the given stats. */
    public Stats wrap(Stats stats) {
        switch (this) {
            case DAMAGE:
                return new DamageBuff(stats);
            case SPEED:
                return new SpeedBuff(stats);
            case VITALITY:
                return new VitalityBuff(stats);
            case RAPID_FIRE:
                return new RapidFireBuff(stats);
            default:
                throw new IllegalStateException("Unknown buff: " + this);
        }
    }
}
