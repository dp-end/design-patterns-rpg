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
        // TODO(prototype): store the template.
        throw new UnsupportedOperationException("TODO: PrototypeRegistry.register");
    }

    /** Returns a copy of the template with this key. */
    public T create(String key) {
        // TODO(prototype): find the template and return template.copy().
        //   Unknown key -> IllegalArgumentException.
        throw new UnsupportedOperationException("TODO: PrototypeRegistry.create");
    }
}
