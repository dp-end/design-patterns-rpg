package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: attacks while the player is in range.
 */
public class AttackState implements EnemyState {

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): melee enemies hit on contact, ranged ones call enemy.shootAt(player).
        //   low HP and type.canFlee() and not hasFled -> FleeState (call enemy.markFled()).
        //   player out of range -> ChaseState.
        throw new UnsupportedOperationException("TODO: AttackState.update");
    }

    @Override
    public String name() {
        return "Attack";
    }
}
