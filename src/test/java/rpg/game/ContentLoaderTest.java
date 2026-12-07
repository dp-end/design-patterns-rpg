package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.ai.BossPhaseOneState;
import rpg.ai.IdleState;
import rpg.entity.Enemy;
import rpg.entity.Weapon;
import rpg.prototype.PrototypeRegistry;
import rpg.world.Dungeon;
import rpg.world.Room;

/** Tests for the templates and rooms built by ContentLoader, against docs/game-rules.md. */
class ContentLoaderTest {

    private PrototypeRegistry<Enemy> enemies;
    private PrototypeRegistry<Weapon> weapons;
    private Dungeon dungeon;

    @BeforeEach
    void setUp() {
        enemies = new PrototypeRegistry<>();
        weapons = new PrototypeRegistry<>();
        ContentLoader.registerEnemies(enemies);
        ContentLoader.registerWeapons(weapons);
        dungeon = ContentLoader.buildDungeon();
    }

    @Test
    void normalEnemiesStartIdleAndTheBossStartsInPhaseOne() {
        assertTrue(enemies.create("grunt").getState() instanceof IdleState);
        assertTrue(enemies.create("shooter").getState() instanceof IdleState);
        assertTrue(enemies.create("brute").getState() instanceof IdleState);
        assertTrue(enemies.create("warden").getState() instanceof BossPhaseOneState);
    }

    @Test
    void weaponsUseTheValuesFromTheGameRules() {
        Weapon pistol = weapons.create("pistol");
        assertTrue(pistol.isInfiniteAmmo());
        assertEquals("pistol", pistol.getBulletType().getName());

        Weapon cannon = weapons.create("cannon");
        assertFalse(cannon.isInfiniteAmmo());
        assertEquals(10, cannon.getMaxAmmo());
        assertEquals(1.5, cannon.getDamageModifier());
        assertEquals(0.75, cannon.getSpeedModifier());

        assertEquals("pellet", weapons.create("shotgun").getBulletType().getName());
    }

    @Test
    void theDungeonHasFiveRooms() {
        assertEquals(5, dungeon.getRoomCount());
    }

    @Test
    void eachRoomHasTheEnemiesAndWeaponFromTheRoomsTable() {
        assertRoom(Map.of("grunt", 4), "shotgun");
        assertRoom(Map.of("grunt", 3, "shooter", 2), "rifle");
        assertRoom(Map.of("brute", 2, "shooter", 3), "cannon");
        assertRoom(Map.of("grunt", 3, "brute", 2, "shooter", 2), "blaster");
    }

    @Test
    void onlyTheLastRoomIsTheBossRoomAndItHasNoWeapon() {
        for (int i = 0; i < 4; i++) {
            assertFalse(dungeon.currentRoom().isBossRoom());
            dungeon.advance();
        }
        Room bossRoom = dungeon.currentRoom();
        assertTrue(bossRoom.isBossRoom());
        assertTrue(dungeon.isLastRoom());

        bossRoom.enter(enemies, weapons);

        assertEquals(1, bossRoom.getEnemies().size());
        assertEquals("warden", bossRoom.getEnemies().get(0).getType().getName());
        assertNull(bossRoom.getWeaponPickup());
    }

    @Test
    void everyEnemySpawnsInsideTheWindow() {
        do {
            Room room = dungeon.currentRoom();
            room.enter(enemies, weapons);
            for (Enemy enemy : room.getEnemies()) {
                assertTrue(enemy.getX() > 0 && enemy.getX() < GamePanel.WIDTH);
                assertTrue(enemy.getY() > 0 && enemy.getY() < GamePanel.HEIGHT);
            }
        } while (dungeon.advance());
    }

    /** Enters the current room, checks its enemies and weapon, then moves to the next room. */
    private void assertRoom(Map<String, Integer> expectedEnemies, String expectedWeapon) {
        Room room = dungeon.currentRoom();
        room.enter(enemies, weapons);

        Map<String, Integer> actual = new TreeMap<>();
        for (Enemy enemy : room.getEnemies()) {
            actual.merge(enemy.getType().getName(), 1, Integer::sum);
        }
        assertEquals(new TreeMap<>(expectedEnemies), actual);
        assertNotNull(room.getWeaponPickup());
        assertEquals(expectedWeapon, room.getWeaponPickup().getWeapon().getName());

        dungeon.advance();
    }
}
