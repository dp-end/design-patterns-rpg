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
        double dx = enemy.getX() - player.getX();
        double dy = enemy.getY() - player.getY();
        if (dx == 0 && dy == 0) {
            dx = 1;
        }
        enemy.moveToward(enemy.getX() + dx, enemy.getY() + dy, dt);

        if (enemy.getStateTimer() >= FLEE_SECONDS) {
            enemy.setState(new ChaseState());
        }
    }

    @Override
    public String name() {
        return "Flee";
    }
}
