package rpg.flyweight;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight pattern - FlyweightFactory.
 * <p>
 * Creates each EnemyType once and returns the same object on every later call.
 */
public final class EnemyTypeFactory {

    /** Attack range of the boss: longer than the window's diagonal (960x640), so it reaches the whole room. */
    private static final double WHOLE_ROOM = 2000;

    private static final Map<String, EnemyType> cacheByName = new HashMap<>();

    private EnemyTypeFactory() {
    }

    /** Returns the shared EnemyType for this name ("grunt", "shooter", "brute", "warden"). */
    public static EnemyType get(String name) {
        return cacheByName.computeIfAbsent(name, EnemyTypeFactory::createType);
    }

    /** How many EnemyType objects exist. Shown on screen in the demo. */
    public static int count() {
        return cacheByName.size();
    }

    /** Builds a new EnemyType from the values in docs/game-rules.md. Called once per name. */
    private static EnemyType createType(String name) {
        return switch (name) {
            // Arguments: name, max HP, contact damage, speed, size, color, attack range, can flee
            case "grunt" -> new EnemyType("grunt", 30, 10, 110, 24,
                    new Color(76, 175, 80), 40, false);
            case "shooter" -> new EnemyType("shooter", 20, 6, 80, 22,
                    new Color(255, 193, 7), 250, true);
            case "brute" -> new EnemyType("brute", 80, 20, 60, 36,
                    new Color(121, 85, 72), 50, false);
            case "warden" -> new EnemyType("warden", 400, 15, 70, 64,
                    new Color(156, 39, 176), WHOLE_ROOM, false);
            default -> throw new IllegalArgumentException("Unknown enemy type: " + name);
        };
    }
}
