package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: runs away for a few seconds, used only once per enemy.
 */
public class FleeState implements EnemyState {

    public static final double FLEE_SECONDS = 3;

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): move away from the player.
        //   enemy.getStateTimer() >= FLEE_SECONDS -> ChaseState.
        throw new UnsupportedOperationException("TODO: FleeState.update");
    }

    @Override
    public String name() {
        return "Flee";
    }
}
