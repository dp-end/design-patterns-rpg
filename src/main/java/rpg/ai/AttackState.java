package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: attacks while the player is in range.
 */
public class AttackState implements EnemyState {

    private static final double MELEE_RANGE_THRESHOLD = 100;
    private static final double MELEE_COOLDOWN = 1.0;

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        if (enemy.hpRatio() < Enemy.LOW_HP_RATIO
                && enemy.getType().canFlee()
                && !enemy.hasFled()) {
            enemy.markFled();
            enemy.setState(new FleeState());
            return;
        }

        if (enemy.distanceTo(player) > enemy.getType().getAttackRange()) {
            enemy.setState(new ChaseState());
            return;
        }

        if (enemy.getType().getAttackRange() < MELEE_RANGE_THRESHOLD) {
            enemy.moveToward(player.getX(), player.getY(), dt);
            double touchDistance = (enemy.getType().getSize() + Player.SIZE) / 2.0;
            if (enemy.distanceTo(player) <= touchDistance && enemy.canAttack()) {
                player.takeDamage(enemy.getType().getContactDamage());
                enemy.startAttackCooldown(MELEE_COOLDOWN);
            }
        } else {
            enemy.shootAt(player);
        }
    }

    @Override
    public String name() {
        return "Attack";
    }
}
