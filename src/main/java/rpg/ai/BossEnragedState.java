package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: boss phase 3, faster ring and charge.
 */
public class BossEnragedState implements EnemyState {

    public static final int RING_BULLETS = 16;
    public static final double RING_COOLDOWN = 0.8;

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        enemy.moveToward(player.getX(), player.getY(), dt);
        if (enemy.canAttack()) {
            enemy.shootRing(RING_BULLETS);
            enemy.startAttackCooldown(RING_COOLDOWN);
        }
    }

    @Override
    public String name() {
        return "Enraged";
    }
}
