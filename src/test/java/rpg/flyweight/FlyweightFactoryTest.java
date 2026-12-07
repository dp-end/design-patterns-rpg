package rpg.flyweight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests for the Flyweight factories.
 * <p>
 * The caches are static and shared by every test, so count() is never compared
 * with a fixed number; the tests only check that it does not grow.
 */
class FlyweightFactoryTest {

    @Test
    void enemyTypeFactoryReturnsTheSameObjectForTheSameName() {
        assertSame(EnemyTypeFactory.get("grunt"), EnemyTypeFactory.get("grunt"));
    }

    @Test
    void enemyTypeFactoryReturnsDifferentObjectsForDifferentNames() {
        assertNotSame(EnemyTypeFactory.get("grunt"), EnemyTypeFactory.get("brute"));
    }

    @Test
    void enemyTypeFactoryDoesNotCreateATypeTwice() {
        EnemyTypeFactory.get("shooter");
        int countAfterFirstCall = EnemyTypeFactory.count();

        EnemyTypeFactory.get("shooter");
        EnemyTypeFactory.get("shooter");

        assertEquals(countAfterFirstCall, EnemyTypeFactory.count());
    }

    @Test
    void enemyTypeFactoryRejectsAnUnknownNameAndDoesNotCacheIt() {
        int countBefore = EnemyTypeFactory.count();

        assertThrows(IllegalArgumentException.class, () -> EnemyTypeFactory.get("dragon"));

        assertEquals(countBefore, EnemyTypeFactory.count());
    }

    @Test
    void enemyTypesUseTheValuesFromTheGameRules() {
        EnemyType warden = EnemyTypeFactory.get("warden");

        assertEquals(400, warden.getMaxHp());
        assertEquals(15, warden.getContactDamage());
        assertEquals(70, warden.getSpeed());
        assertFalse(warden.canFlee());
        assertTrue(EnemyTypeFactory.get("shooter").canFlee());
    }

    @Test
    void bulletTypeFactoryReturnsTheSameObjectForTheSameName() {
        assertSame(BulletTypeFactory.get("pistol"), BulletTypeFactory.get("pistol"));
    }

    @Test
    void bulletTypeFactoryReturnsDifferentObjectsForDifferentNames() {
        assertNotSame(BulletTypeFactory.get("pistol"), BulletTypeFactory.get("enemy"));
    }

    @Test
    void bulletTypeFactoryDoesNotCreateATypeTwice() {
        BulletTypeFactory.get("cannon");
        int countAfterFirstCall = BulletTypeFactory.count();

        BulletTypeFactory.get("cannon");
        BulletTypeFactory.get("cannon");

        assertEquals(countAfterFirstCall, BulletTypeFactory.count());
    }

    @Test
    void bulletTypeFactoryRejectsAnUnknownNameAndDoesNotCacheIt() {
        int countBefore = BulletTypeFactory.count();

        assertThrows(IllegalArgumentException.class, () -> BulletTypeFactory.get("laser"));

        assertEquals(countBefore, BulletTypeFactory.count());
    }

    @Test
    void bulletTypesUseTheValuesFromTheGameRules() {
        BulletType cannon = BulletTypeFactory.get("cannon");

        assertEquals(300, cannon.getSpeed());
        assertEquals(30, cannon.getBaseDamage());
        assertEquals(9, cannon.getRadius());
    }
}
