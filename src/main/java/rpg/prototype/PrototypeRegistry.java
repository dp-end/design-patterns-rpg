package rpg.prototype;

import java.util.HashMap;
import java.util.Map;

/**
 * Prototype pattern - prototype registry.
 * <p>
 * Keeps ready-made templates by key. create(key) returns a copy of the
 * template, never the template itself.
 *
 * @param <T> the kind of object stored (Enemy or Weapon)
 */
public class PrototypeRegistry<T extends Prototype<T>> {

    private final Map<String, T> prototypes = new HashMap<>();

    /** Stores a template under a key, e.g. "grunt" or "shotgun". */
    public void register(String key, T prototype) {
        prototypes.put(key, prototype);
    }

    /**
     * Returns a copy of the template with this key. The template itself is never
     * handed out, so changing a copy (moving it, damaging it) cannot change the template.
     */
    public T create(String key) {
        T template = prototypes.get(key);
        if (template == null) {
            throw new IllegalArgumentException("Unknown prototype: " + key);
        }
        return template.copy();
    }
}
