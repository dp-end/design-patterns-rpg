package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - State.
 * <p>
 * One behaviour of an enemy. A state decides what the enemy does this frame
 * and switches the enemy to another state with enemy.setState(...).
 * States hold no data of their own, so cloned enemies can share them.
 */
public interface EnemyState {

    void update(Enemy enemy, Player player, double dt);

    /** Shown on screen in the demo, e.g. "Chase". */
    String name();
}
