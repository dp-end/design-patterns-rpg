package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: runs towards the player.
 */
public class ChaseState implements EnemyState {

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): enemy.moveToward(player).
        //   low HP and type.canFlee() and not hasFled -> FleeState (call enemy.markFled()).
        //   distance <= type.getAttackRange() -> AttackState.
        throw new UnsupportedOperationException("TODO: ChaseState.update");
    }

    @Override
    public String name() {
        return "Chase";
    }
}
