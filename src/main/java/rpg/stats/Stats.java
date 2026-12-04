package rpg.stats;

/**
 * Decorator pattern - Component.
 * <p>
 * The player's final numbers. CharacterStats gives the base values; every buff
 * wraps the previous object and changes one value.
 */
public interface Stats {

    /** Multiplies the bullet's base damage. */
    double damageMultiplier();

    /** Pixels per second. */
    double moveSpeed();

    int maxHp();

    /** Bigger value = shorter weapon cooldown. */
    double fireRateMultiplier();

    /** Short text for the HUD, e.g. "Base + Damage + Speed". */
    String describe();
}
