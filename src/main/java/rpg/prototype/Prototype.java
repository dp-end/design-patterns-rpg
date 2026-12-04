package rpg.prototype;

/**
 * Prototype pattern - Prototype.
 * <p>
 * An object that can make a copy of itself.
 *
 * @param <T> the type of the copy
 */
public interface Prototype<T> {

    /** Returns a new object with the same settings as this one. */
    T copy();
}
