package rpg.flyweight;

import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight pattern - FlyweightFactory.
 * <p>
 * Creates each BulletType once and returns the same object on every later call.
 */
public final class BulletTypeFactory {

    private static final Map<String, BulletType> cacheByName = new HashMap<>();

    private BulletTypeFactory() {
    }

    /** Returns the shared BulletType for this name, e.g. "pistol", "pellet", "enemy". */
    public static BulletType get(String name) {
        // TODO(flyweight): return the cached object; call createType(name) only the first time.
        throw new UnsupportedOperationException("TODO: BulletTypeFactory.get");
    }

    /** How many BulletType objects exist. Shown on screen in the demo. */
    public static int count() {
        return cacheByName.size();
    }

    private static BulletType createType(String name) {
        // TODO(flyweight): build the BulletType from the values in docs/game-rules.md.
        //   Unknown name -> IllegalArgumentException.
        throw new UnsupportedOperationException("TODO: BulletTypeFactory.createType");
    }
}
