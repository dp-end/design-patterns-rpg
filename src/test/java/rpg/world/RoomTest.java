package rpg.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.entity.Enemy;
import rpg.entity.Weapon;
import rpg.flyweight.EnemyTypeFactory;
import rpg.game.ContentLoader;
import rpg.prototype.PrototypeRegistry;

/** Tests for Room.enter and Room.isCleared: room content is cloned from the templates. */
class RoomTest {

    private PrototypeRegistry<Enemy> enemies;
    private PrototypeRegistry<Weapon> weapons;

    @BeforeEach
    void setUp() {
        enemies = new PrototypeRegistry<>();
        weapons = new PrototypeRegistry<>();
        ContentLoader.registerEnemies(enemies);
        ContentLoader.registerWeapons(weapons);
    }

    @Test
    void aRoomHasNoEnemiesBeforeItIsEntered() {
        Room room = new Room(List.of(new SpawnPoint("grunt", 100, 100)), "shotgun", false);

        assertFalse(room.isEntered());
        assertTrue(room.getEnemies().isEmpty());
        assertNull(room.getWeaponPickup());
    }

    @Test
    void enterClonesOneEnemyPerSpawnPointAtItsPosition() {
        Room room = new Room(List.of(
                new SpawnPoint("grunt", 100, 120),
                new SpawnPoint("shooter", 800, 500)), null, false);

        room.enter(enemies, weapons);

        assertTrue(room.isEntered());
        assertEquals(2, room.getEnemies().size());
        Enemy grunt = room.getEnemies().get(0);
        assertEquals("grunt", grunt.getType().getName());
        assertEquals(100, grunt.getX());
        assertEquals(120, grunt.getY());
        Enemy shooter = room.getEnemies().get(1);
        assertEquals("shooter", shooter.getType().getName());
        assertEquals(800, shooter.getX());
        assertEquals(500, shooter.getY());
    }

    @Test
    void enemiesOfTheSameKindAreSeparateObjectsSharingOneType() {
        Room room = new Room(List.of(
                new SpawnPoint("grunt", 80, 80),
                new SpawnPoint("grunt", 880, 80)), null, false);

        room.enter(enemies, weapons);

        Enemy first = room.getEnemies().get(0);
        Enemy second = room.getEnemies().get(1);
        assertNotSame(first, second);
        assertSame(first.getType(), second.getType());
        assertSame(EnemyTypeFactory.get("grunt"), first.getType());
    }

    @Test
    void enterPlacesACopyOfTheRoomWeapon() {
        Room room = new Room(List.of(), "rifle", false);

        room.enter(enemies, weapons);

        WeaponPickup pickup = room.getWeaponPickup();
        assertEquals("rifle", pickup.getWeapon().getName());
        assertEquals(pickup.getWeapon().getMaxAmmo(), pickup.getWeapon().getAmmo());
    }

    @Test
    void enteringTwiceDoesNotSpawnTheContentAgain() {
        Room room = new Room(List.of(new SpawnPoint("grunt", 80, 80)), "shotgun", false);
        room.enter(enemies, weapons);
        WeaponPickup firstPickup = room.getWeaponPickup();

        room.enter(enemies, weapons);

        assertEquals(1, room.getEnemies().size());
        assertSame(firstPickup, room.getWeaponPickup());
    }

    @Test
    void aRoomIsNotClearedBeforeItIsEntered() {
        Room emptyRoom = new Room(List.of(), null, false);

        assertFalse(emptyRoom.isCleared());
    }

    @Test
    void aRoomWithEnemiesLeftIsNotCleared() {
        Room room = new Room(List.of(new SpawnPoint("grunt", 80, 80)), null, false);

        room.enter(enemies, weapons);

        assertFalse(room.isCleared());
    }

    @Test
    void anEnteredRoomWithNoEnemiesIsCleared() {
        Room emptyRoom = new Room(List.of(), null, false);

        emptyRoom.enter(enemies, weapons);

        assertTrue(emptyRoom.isCleared());
    }

    @Test
    void enterFailsForAnUnknownEnemyKey() {
        Room room = new Room(List.of(new SpawnPoint("dragon", 80, 80)), null, false);

        assertThrows(IllegalArgumentException.class, () -> room.enter(enemies, weapons));
    }
}
