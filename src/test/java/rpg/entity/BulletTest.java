package rpg.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.flyweight.BulletType;
import rpg.flyweight.BulletTypeFactory;
import rpg.game.GamePanel;

/** Tests for Bullet.update: movement uses the shared BulletType's speed. */
class BulletTest {

    private static final double DELTA = 1e-9;

    private final BulletType pistol = BulletTypeFactory.get("pistol"); // 500 px/s, radius 4

    @Test
    void aBulletMovesAtItsTypeSpeedAlongItsDirection() {
        Bullet bullet = new Bullet(100, 100, 1, 0, 10, true, pistol);

        bullet.update(0.1);

        assertEquals(150, bullet.getX(), DELTA);
        assertEquals(100, bullet.getY(), DELTA);
        assertTrue(bullet.isAlive());
    }

    @Test
    void aBulletMovesDiagonallyWithAUnitDirection() {
        double d = Math.sqrt(0.5);
        Bullet bullet = new Bullet(200, 200, d, -d, 10, true, pistol);

        bullet.update(0.2); // 100 px along the direction

        assertEquals(200 + 100 * d, bullet.getX(), DELTA);
        assertEquals(200 - 100 * d, bullet.getY(), DELTA);
    }

    @Test
    void differentBulletTypesMoveAtDifferentSpeeds() {
        Bullet rifle = new Bullet(0, 300, 1, 0, 9, true, BulletTypeFactory.get("rifle"));
        Bullet cannon = new Bullet(0, 300, 1, 0, 30, true, BulletTypeFactory.get("cannon"));

        rifle.update(0.5);
        cannon.update(0.5);

        assertEquals(350, rifle.getX(), DELTA);
        assertEquals(150, cannon.getX(), DELTA);
    }

    @Test
    void aBulletLeavingTheWindowOnAnySideIsKilled() {
        Bullet right = new Bullet(GamePanel.WIDTH - 1, 300, 1, 0, 10, true, pistol);
        Bullet left = new Bullet(1, 300, -1, 0, 10, true, pistol);
        Bullet top = new Bullet(300, 1, 0, -1, 10, true, pistol);
        Bullet bottom = new Bullet(300, GamePanel.HEIGHT - 1, 0, 1, 10, true, pistol);

        for (Bullet bullet : new Bullet[] {right, left, top, bottom}) {
            bullet.update(0.1); // 50 px: far past every edge
            assertFalse(bullet.isAlive());
        }
    }

    @Test
    void aBulletStillTouchingTheEdgeStaysAlive() {
        // Moves 1 px past the right edge; its radius (4 px) still overlaps the window.
        Bullet bullet = new Bullet(GamePanel.WIDTH - 4, 300, 1, 0, 10, true, pistol);

        bullet.update(0.01); // 5 px

        assertTrue(bullet.isAlive());
    }
}
