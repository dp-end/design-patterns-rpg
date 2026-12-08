package rpg.entity;

import java.util.ArrayList;
import java.util.List;

import rpg.ai.EnemyState;
import rpg.flyweight.BulletType;
import rpg.flyweight.BulletTypeFactory;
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
    // 60 %: one 10-damage hit takes a 20 HP shooter to 50 %, so it really flees in play.
    public static final double LOW_HP_RATIO = 0.60;
    private static final double SHOOT_COOLDOWN = 1.2;

    private final EnemyType type;  // shared
    private final List<Bullet> firedBullets = new ArrayList<>();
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
        stateTimer += dt;
        attackTimer = Math.max(0, attackTimer - dt);
        state.update(this, player, dt);
    }

    /** Switches to another state. Called by the states themselves. */
    public void setState(EnemyState next) {
        this.state = next;
        this.stateTimer = 0;
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public double hpRatio() {
        return (double) hp / type.getMaxHp();
    }

    public double distanceTo(Player player) {
        return Math.hypot(player.getX() - x, player.getY() - y);
    }

    /** Moves towards (targetX, targetY) at type.getSpeed(). To flee, pass a point on the far side of the player. */
    public void moveToward(double targetX, double targetY, double dt) {
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.hypot(dx, dy);
        if (distance == 0) {
            return;
        }
        double step = type.getSpeed() * dt;
        x += (dx / distance) * step;
        y += (dy / distance) * step;
    }

    /** Fires at the player when attackTimer allows. Returns the new bullets (may be empty). */
    public List<Bullet> shootAt(Player player) {
        if (!canAttack()) {
            return new ArrayList<>();
        }
        double angle = Math.atan2(player.getY() - y, player.getX() - x);
        BulletType bulletType = BulletTypeFactory.get("enemy");
        Bullet bullet = new Bullet(x, y, Math.cos(angle), Math.sin(angle),
                bulletType.getBaseDamage(), false, bulletType);
        firedBullets.add(bullet);
        startAttackCooldown(SHOOT_COOLDOWN);
        List<Bullet> shot = new ArrayList<>();
        shot.add(bullet);
        return shot;
    }

    /** Fires a ring of evenly spaced boss bullets in all directions. */
    public List<Bullet> shootRing(int count) {
        List<Bullet> ring = new ArrayList<>();
        if (count <= 0) {
            return ring;
        }
        BulletType bulletType = BulletTypeFactory.get("boss");
        for (int i = 0; i < count; i++) {
            double angle = 2 * Math.PI * i / count;
            Bullet bullet = new Bullet(x, y, Math.cos(angle), Math.sin(angle),
                    bulletType.getBaseDamage(), false, bulletType);
            ring.add(bullet);
        }
        firedBullets.addAll(ring);
        return ring;
    }

    /** Returns the bullets fired by states since the last call and clears the buffer. */
    public List<Bullet> takeFiredBullets() {
        List<Bullet> bullets = new ArrayList<>(firedBullets);
        firedBullets.clear();
        return bullets;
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

    public boolean canAttack() {
        return attackTimer == 0;
    }

    public void startAttackCooldown(double seconds) {
        attackTimer = Math.max(0, seconds);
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
