package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: boss phase 2, bullet ring.
 */
public class BossPhaseTwoState implements EnemyState {

    public static final double NEXT_PHASE_AT = 0.25; // HP ratio

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): fire a ring of bullets in every direction (many bullets: Flyweight demo).
        //   enemy.hpRatio() <= NEXT_PHASE_AT -> BossEnragedState.
        throw new UnsupportedOperationException("TODO: BossPhaseTwoState.update");
    }

    @Override
    public String name() {
        return "PhaseTwo";
    }
}
