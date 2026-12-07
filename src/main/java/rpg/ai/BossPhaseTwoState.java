package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: boss phase 2, bullet ring.
 */
public class BossPhaseTwoState implements EnemyState {

    public static final double NEXT_PHASE_AT = 0.25; // HP ratio
    public static final int RING_BULLETS = 16;
    public static final double RING_COOLDOWN = 1.5;

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        if (enemy.hpRatio() <= NEXT_PHASE_AT) {
            enemy.setState(new BossEnragedState());
            return;
        }
        if (enemy.canAttack()) {
            enemy.shootRing(RING_BULLETS);
            enemy.startAttackCooldown(RING_COOLDOWN);
        }
    }

    @Override
    public String name() {
        return "PhaseTwo";
    }
}
