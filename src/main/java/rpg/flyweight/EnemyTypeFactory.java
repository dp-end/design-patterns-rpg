package rpg.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight pattern - FlyweightFactory.
 * <p>
 * Creates each EnemyType once and returns the same object on every later call.
 */
public final class EnemyTypeFactory {

    private static final Map<String, EnemyType> cacheByName = new HashMap<>();

    private EnemyTypeFactory() {
    }

    /** Returns the shared EnemyType for this name ("grunt", "shooter", "brute", "warden"). */
    public static EnemyType get(String name) {
        // TODO(flyweight): return the cached object; call createType(name) only the first time.
        throw new UnsupportedOperationException("TODO: EnemyTypeFactory.get");
    }

    /** How many EnemyType objects exist. Shown on screen in the demo. */
    public static int count() {
        return cacheByName.size();
    }

    private static EnemyType createType(String name) {
        // TODO(flyweight): build the EnemyType from the values in docs/game-rules.md.
        //   Unknown name -> IllegalArgumentException.
        throw new UnsupportedOperationException("TODO: EnemyTypeFactory.createType");
    }
}
