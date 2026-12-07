package rpg.prototype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.ai.ChaseState;
import rpg.entity.Enemy;
import rpg.entity.Weapon;
import rpg.flyweight.BulletTypeFactory;
import rpg.flyweight.EnemyTypeFactory;
import rpg.game.ContentLoader;
import rpg.stats.CharacterStats;

/** Tests for PrototypeRegistry and the copy() methods of Enemy and Weapon. */
class PrototypeRegistryTest {

    private PrototypeRegistry<Enemy> enemies;
    private PrototypeRegistry<Weapon> weapons;
    private Enemy gruntTemplate;
    private Weapon shotgunTemplate;

    @BeforeEach
    void setUp() {
        enemies = new PrototypeRegistry<>();
        gruntTemplate = new Enemy(EnemyTypeFactory.get("grunt"), 0, 0, new ChaseState());
        enemies.register("grunt", gruntTemplate);

        weapons = new PrototypeRegistry<>();
        shotgunTemplate = new Weapon("shotgun", BulletTypeFactory.get("pellet"),
                5, 30, 0.8, 24, false, 0.9, 0.95);
        weapons.register("shotgun", shotgunTemplate);
    }

    @Test
    void createReturnsANewObjectEveryTime() {
        Enemy first = enemies.create("grunt");
        Enemy second = enemies.create("grunt");

        assertNotSame(first, second);
    }

    @Test
    void createNeverReturnsTheTemplateItself() {
        assertNotSame(gruntTemplate, enemies.create("grunt"));
        assertNotSame(shotgunTemplate, weapons.create("shotgun"));
    }

    @Test
    void enemyCopiesShareTheFlyweightType() {
        Enemy first = enemies.create("grunt");
        Enemy second = enemies.create("grunt");

        assertSame(gruntTemplate.getType(), first.getType());
        assertSame(first.getType(), second.getType());
    }

    @Test
    void weaponCopiesShareTheFlyweightBulletType() {
        assertSame(shotgunTemplate.getBulletType(), weapons.create("shotgun").getBulletType());
    }

    @Test
    void enemyCopyStartsWithFullHp() {
        assertEquals(EnemyTypeFactory.get("grunt").getMaxHp(), enemies.create("grunt").getHp());
    }

    @Test
    void movingACopyDoesNotMoveTheTemplate() {
        Enemy copy = enemies.create("grunt");

        copy.setPosition(300, 200);

        assertEquals(0, gruntTemplate.getX());
        assertEquals(0, gruntTemplate.getY());
    }

    @Test
    void spendingAmmoOfOneWeaponCopyDoesNotChangeAnother() {
        Weapon used = weapons.create("shotgun");
        Weapon unused = weapons.create("shotgun");

        used.fire(0, 0, 0, new CharacterStats(200, 100, used));

        assertEquals(23, used.getAmmo());
        assertEquals(24, unused.getAmmo());
        assertEquals(24, shotgunTemplate.getAmmo());
    }

    @Test
    void createRejectsAnUnknownKey() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> enemies.create("dragon"));

        assertEquals("Unknown prototype: dragon", error.getMessage());
    }

    @Test
    void contentLoaderRegistersEveryEnemyAndWeapon() {
        PrototypeRegistry<Enemy> enemyRegistry = new PrototypeRegistry<>();
        PrototypeRegistry<Weapon> weaponRegistry = new PrototypeRegistry<>();
        ContentLoader.registerEnemies(enemyRegistry);
        ContentLoader.registerWeapons(weaponRegistry);

        for (String key : new String[] {"grunt", "shooter", "brute", "warden"}) {
            assertEquals(key, enemyRegistry.create(key).getType().getName());
        }
        for (String key : new String[] {"pistol", "shotgun", "rifle", "cannon", "blaster"}) {
            assertEquals(key, weaponRegistry.create(key).getName());
        }
    }
}
