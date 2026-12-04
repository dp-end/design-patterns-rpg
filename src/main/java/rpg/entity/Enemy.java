package rpg.entity;

import java.util.List;

import rpg.ai.EnemyState;
import rpg.flyweight.EnemyType;
import rpg.prototype.Prototype;

/**
 * An enemy. Plays three roles:
 * <ul>
 *   <li>State pattern - Context: update() is delegated to the current EnemyState.</li>
 *   <li>Prototype pattern - ConcretePrototype: rooms clone templates with copy().</li>
 *   <li>Flyweight pattern - client: shared data is in EnemyType, only per-enemy data is here.</li>
 * </ul>
 */
public class Enemy implements Prototype<Enemy> {

    /** Below this HP ratio an enemy that canFlee starts fleeing (once). */
    public static final double LOW_HP_RATIO = 0.25;

    private final EnemyType type;  // shared
    private double x;
    private double y;
    private int hp;
    private EnemyState state;
    private double stateTimer;     // seconds spent in the current state
    private double attackTimer;    // seconds until the next attack
    private boolean hasFled;

    public Enemy(EnemyType type, double x, double y, EnemyState startState) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.hp = type.getMaxHp();
        this.state = startState;
    }

    /** One frame of behaviour. The current state decides what to do. */
    public void update(Player player, double dt) {
        // TODO(state): add dt to the timers, then state.update(this, player, dt).
        throw new UnsupportedOperationException("TODO: Enemy.update");
    }

    /** Switches to another state. Called by the states themselves. */
    public void setState(EnemyState next) {
        // TODO(state): store next and reset stateTimer.
        throw new UnsupportedOperationException("TODO: Enemy.setState");
    }

    public void takeDamage(int amount) {
        // TODO(core): hp - amount, never below 0.
        throw new UnsupportedOperationException("TODO: Enemy.takeDamage");
    }

    public double hpRatio() {
        // TODO(core): hp / maxHp as a number between 0 and 1.
        throw new UnsupportedOperationException("TODO: Enemy.hpRatio");
    }

    public double distanceTo(Player player) {
        // TODO(core): distance between the two centres.
        throw new UnsupportedOperationException("TODO: Enemy.distanceTo");
    }

    /** Moves towards (targetX, targetY) at type.getSpeed(). To flee, pass a point on the far side of the player. */
    public void moveToward(double targetX, double targetY, double dt) {
        // TODO(core): move along the direction vector.
        throw new UnsupportedOperationException("TODO: Enemy.moveToward");
    }

    /** Fires at the player when attackTimer allows. Returns the new bullets (may be empty). */
    public List<Bullet> shootAt(Player player) {
        // TODO(state): use BulletTypeFactory.get("enemy"); reset attackTimer.
        throw new UnsupportedOperationException("TODO: Enemy.shootAt");
    }

    @Override
    public Enemy copy() {
        // type is the shared Flyweight: pass the same object, do not copy it.
        // The constructor fills hp and starts with fresh timers and hasFled = false.
        // States hold no data, so the copy can share the template's state object.
        return new Enemy(type, x, y, state);
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void markFled() {
        hasFled = true;
    }

    public EnemyType getType() { return type; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getHp() { return hp; }
    public EnemyState getState() { return state; }
    public double getStateTimer() { return stateTimer; }
    public double getAttackTimer() { return attackTimer; }
    public boolean hasFled() { return hasFled; }
    public boolean isDead() { return hp <= 0; }
}
