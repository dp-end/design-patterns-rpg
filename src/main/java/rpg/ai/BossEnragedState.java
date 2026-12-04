package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: boss phase 3, faster ring and charge.
 */
public class BossEnragedState implements EnemyState {

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): faster bullet ring and charge at the player. No further transition.
        throw new UnsupportedOperationException("TODO: BossEnragedState.update");
    }

    @Override
    public String name() {
        return "Enraged";
    }
}
