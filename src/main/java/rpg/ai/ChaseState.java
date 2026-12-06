package rpg.ai;

import rpg.entity.Enemy;
import rpg.entity.Player;

/**
 * State pattern - ConcreteState: runs towards the player.
 */
public class ChaseState implements EnemyState {

    @Override
    public void update(Enemy enemy, Player player, double dt) {
        enemy.moveToward(player.getX(), player.getY(), dt);

        if (enemy.hpRatio() < Enemy.LOW_HP_RATIO
                && enemy.getType().canFlee()
                && !enemy.hasFled()) {
            enemy.markFled();
            enemy.setState(new FleeState());
        } else if (enemy.distanceTo(player) <= enemy.getType().getAttackRange()) {
            enemy.setState(new AttackState());
        }
    }

    @Override
    public String name() {
        return "Chase";
    }
}
