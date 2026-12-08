package rpg.ai;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import rpg.entity.Bullet;
import rpg.entity.Enemy;
import rpg.entity.Player;
import rpg.flyweight.EnemyTypeFactory;
import rpg.game.ContentLoader;
import rpg.prototype.PrototypeRegistry;

class EnemyStateTest {

    @Test
    void setStateUpdatesCurrentStateAndResetsStateTimer() {
        Enemy shooter = new Enemy(EnemyTypeFactory.get("shooter"), 100, 100, new ChaseState());
        Player farPlayer = new Player(800, 800, null); // far outside the 250 px attack range

        shooter.update(farPlayer, 0.5);
        assertEquals("Chase", shooter.getState().name());
        assertEquals(0.5, shooter.getStateTimer(), 1e-6);

        shooter.setState(new FleeState());
        assertEquals("Flee", shooter.getState().name());
        assertEquals(0.0, shooter.getStateTimer(), 1e-6);
    }

    @Test
    void normalEnemiesStartInChaseAndTheBossInPhaseOne() {
        PrototypeRegistry<Enemy> registry = new PrototypeRegistry<>();
        ContentLoader.registerEnemies(registry);

        // Every normal enemy is awake as soon as the room starts, even far from the player.
        for (String kind : List.of("grunt", "shooter", "brute")) {
            Enemy enemy = registry.create(kind);
            enemy.setPosition(80, 80);
            Player farPlayer = new Player(880, 560, null); // the opposite corner
            assertEquals("Chase", enemy.getState().name());
            double before = enemy.distanceTo(farPlayer);
            enemy.update(farPlayer, 0.1);
            assertTrue(enemy.distanceTo(farPlayer) < before, kind + " should move toward the player");
        }
        assertEquals("PhaseOne", registry.create("warden").getState().name());
    }

    @Test
    void chaseMovesTowardPlayerAndTransitionsToAttackInRangeAndBackWhenOutOfRange() {
        // Shooter attack range is 250 px, speed is 80 px/s.
        Enemy shooter = new Enemy(EnemyTypeFactory.get("shooter"), 100, 100, new ChaseState());
        Player player = new Player(360, 100, null); // initial distance 260 > 250

        shooter.update(player, 0.25); // moves 20 px -> x = 120, distance = 240 <= 250
        assertTrue(shooter.getX() > 100);
        assertEquals("Attack", shooter.getState().name());

        // Next frame in AttackState: fires an enemy bullet toward the player
        shooter.update(player, 0.1);
        List<Bullet> bullets = shooter.takeFiredBullets();
        assertEquals(1, bullets.size());
        assertFalse(bullets.get(0).isFromPlayer());

        // Player moves outside 250 px range -> Attack transitions back to Chase
        Player farAgain = new Player(500, 100, null);
        shooter.update(farAgain, 0.1);
        assertEquals("Chase", shooter.getState().name());
    }

    @Test
    void meleeEnemyWalksIntoContactAndDamagesPlayerWithCooldown() {
        // Grunt attack range is 40 px (< 100 -> melee), contact damage is 10, size is 24.
        Enemy grunt = new Enemy(EnemyTypeFactory.get("grunt"), 100, 100, new AttackState());
        Player player = new Player(120, 100, null); // distance 20 <= touchDistance (24 + 28)/2 = 26

        int startHp = player.getHp();
        grunt.update(player, 0.1);
        assertEquals(startHp - 10, player.getHp());

        // Immediate next frame is on cooldown, so no second hit yet
        grunt.update(player, 0.1);
        assertEquals(startHp - 10, player.getHp());
    }

    @Test
    void lowHpShooterFleesOnceForThreeSecondsAndNeverFleesAgain() {
        // Shooter max HP is 20; 4 HP is 20% (< 60% LOW_HP_RATIO) and canFlee is true.
        Enemy shooter = new Enemy(EnemyTypeFactory.get("shooter"), 300, 300, new ChaseState());
        Player player = new Player(350, 300, null);

        shooter.takeDamage(16); // 20 -> 4 HP (0.20 ratio)
        shooter.update(player, 0.1);
        assertEquals("Flee", shooter.getState().name());
        assertTrue(shooter.hasFled());

        double distAtFleeStart = shooter.distanceTo(player);
        shooter.update(player, 1.5);
        assertEquals("Flee", shooter.getState().name());
        assertTrue(shooter.distanceTo(player) > distAtFleeStart);

        // Reaching FLEE_SECONDS (3.0 s total) returns the enemy to Chase
        shooter.update(player, 1.5);
        assertEquals("Chase", shooter.getState().name());

        // Still at low HP (4/20), but hasFled is true -> must NOT flee a second time
        shooter.update(player, 0.1);
        assertTrue(!"Flee".equals(shooter.getState().name()));
    }

    @Test
    void shooterFleesAfterOneTenDamageHit() {
        // The pistol, rifle and blaster all hit for 10, so one hit must be enough to see Flee in play.
        Enemy shooter = new Enemy(EnemyTypeFactory.get("shooter"), 300, 300, new ChaseState());
        Player player = new Player(400, 300, null);

        shooter.takeDamage(10); // 20 -> 10 HP (50% < 60%)
        shooter.update(player, 0.1);
        assertEquals("Flee", shooter.getState().name());
    }

    @Test
    void nonFleeingEnemyDoesNotFleeAtLowHp() {
        // Grunt has canFlee = false
        Enemy grunt = new Enemy(EnemyTypeFactory.get("grunt"), 100, 100, new ChaseState());
        Player player = new Player(250, 100, null);

        grunt.takeDamage(25); // 30 -> 5 HP (~16.7% < 60%)
        grunt.update(player, 0.1);
        assertEquals("Chase", grunt.getState().name());
        assertFalse(grunt.hasFled());
    }

    @Test
    void bossTransitionsThroughPhaseOnePhaseTwoAndEnraged() {
        // Warden max HP is 400
        Enemy boss = new Enemy(EnemyTypeFactory.get("warden"), 480, 80, new BossPhaseOneState());
        Player player = new Player(480, 320, null);

        // Above 60% HP: stays in PhaseOne and fires aimed shot
        boss.update(player, 0.1);
        assertEquals("PhaseOne", boss.getState().name());
        assertEquals(1, boss.takeFiredBullets().size());

        // Drop to 60% HP (240 / 400 = 0.60) -> PhaseTwo
        boss.takeDamage(160);
        assertEquals(0.60, boss.hpRatio(), 1e-6);
        boss.update(player, 0.1);
        assertEquals("PhaseTwo", boss.getState().name());

        // Wait out previous attack cooldown so PhaseTwo fires its 16-bullet ring
        boss.update(player, 1.5);
        List<Bullet> ring = boss.takeFiredBullets();
        assertEquals(BossPhaseTwoState.RING_BULLETS, ring.size());

        // Drop to 25% HP (100 / 400 = 0.25) -> Enraged
        boss.takeDamage(140);
        assertEquals(0.25, boss.hpRatio(), 1e-6);
        boss.update(player, 0.1);
        assertEquals("Enraged", boss.getState().name());

        // In Enraged, boss charges toward the player and fires faster bullet rings
        double distBeforeCharge = boss.distanceTo(player);
        boss.update(player, 1.5);
        assertTrue(boss.distanceTo(player) < distBeforeCharge);
        assertEquals(BossEnragedState.RING_BULLETS, boss.takeFiredBullets().size());
    }
}
