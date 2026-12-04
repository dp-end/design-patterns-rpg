package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: boss phase 1, aimed shots.
 */
public class BossPhaseOneState implements EnemyState {

    public static final double NEXT_PHASE_AT = 0.60; // HP ratio

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        // TODO(state): fire aimed shots at the player.
        //   enemy.hpRatio() <= NEXT_PHASE_AT -> BossPhaseTwoState.
        throw new UnsupportedOperationException("TODO: BossPhaseOneState.update");
    }

    @Override
    public String name() {
        return "PhaseOne";
    }
}
