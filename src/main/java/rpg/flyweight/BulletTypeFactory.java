package rpg.flyweight;

import java.awt.Color;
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
        return cacheByName.computeIfAbsent(name, BulletTypeFactory::createType);
    }

    /** How many BulletType objects exist. Shown on screen in the demo. */
    public static int count() {
        return cacheByName.size();
    }

    /** Builds a new BulletType from the values in docs/game-rules.md. Called once per name. */
    private static BulletType createType(String name) {
        return switch (name) {
            // Arguments: name, speed, base damage, radius, color
            case "pistol" -> new BulletType("pistol", 500, 10, 4, new Color(255, 235, 59));
            case "pellet" -> new BulletType("pellet", 450, 6, 3, new Color(255, 152, 0));
            case "rifle" -> new BulletType("rifle", 700, 9, 3, new Color(224, 224, 224));
            case "cannon" -> new BulletType("cannon", 300, 30, 9, new Color(66, 66, 66));
            case "blaster" -> new BulletType("blaster", 550, 8, 4, new Color(0, 229, 255));
            case "enemy" -> new BulletType("enemy", 260, 6, 5, new Color(244, 67, 54));
            case "boss" -> new BulletType("boss", 240, 8, 6, new Color(233, 30, 99));
            default -> throw new IllegalArgumentException("Unknown bullet type: " + name);
        };
    }
}
