package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: wanders until the player comes close.
 */
public class IdleState implements EnemyState {

    public static final double DETECT_RANGE = 300; // pixels

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): wander slowly.
        //   enemy.distanceTo(player) <= DETECT_RANGE -> enemy.setState(new ChaseState()).
        throw new UnsupportedOperationException("TODO: IdleState.update");
    }

    @Override
    public String name() {
        return "Idle";
    }
}
