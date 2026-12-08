package rpg.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.entity.Bullet;
import rpg.entity.Player;
import rpg.entity.Weapon;
import rpg.game.ContentLoader;
import rpg.prototype.PrototypeRegistry;

/**
 * Tests for the Decorator part: the buff chain around CharacterStats.
 * The weapons come from ContentLoader, so the values are the ones in docs/game-rules.md.
 */
class StatsDecoratorTest {

    private static final double DELTA = 1e-9;

    private PrototypeRegistry<Weapon> weapons;

    @BeforeEach
    void setUp() {
        weapons = new PrototypeRegistry<>();
        ContentLoader.registerWeapons(weapons);
    }

    private Stats base(String weaponKey) {
        return new CharacterStats(Player.BASE_MOVE_SPEED, Player.BASE_MAX_HP, weapons.create(weaponKey));
    }

    @Test
    void baseStatsUseOnlyTheWeaponModifiers() {
        Stats stats = base("cannon");
        assertEquals(1.5, stats.damageMultiplier(), DELTA);
        assertEquals(150, stats.moveSpeed(), DELTA); // 200 x 0.75
        assertEquals(100, stats.maxHp());
        assertEquals(1.0, stats.fireRateMultiplier(), DELTA);
        assertEquals("Base", stats.describe());
    }

    @Test
    void cannonWithOneDamageBuffGives1point95() {
        Stats stats = new DamageBuff(base("cannon"));
        assertEquals(1.95, stats.damageMultiplier(), DELTA); // 1.5 x 1.3
    }

    @Test
    void cannonWithOneDamageBuffFiresA59DamageBullet() {
        Stats stats = new DamageBuff(base("cannon"));
        List<Bullet> bullets = weapons.create("cannon").fire(0, 0, 0, stats);
        assertEquals(1, bullets.size());
        assertEquals(59, bullets.get(0).getDamage()); // 30 x 1.95 = 58.5, rounded
    }

    @Test
    void eachBuffChangesOnlyItsOwnValue() {
        Stats stats = base("pistol");
        assertEquals(1.3, new DamageBuff(stats).damageMultiplier(), DELTA);
        assertEquals(240, new SpeedBuff(stats).moveSpeed(), DELTA);
        assertEquals(125, new VitalityBuff(stats).maxHp());
        assertEquals(1.25, new RapidFireBuff(stats).fireRateMultiplier(), DELTA);

        // A Damage buff passes every other call on to the object it wraps.
        Stats damage = new DamageBuff(stats);
        assertEquals(200, damage.moveSpeed(), DELTA);
        assertEquals(100, damage.maxHp());
        assertEquals(1.0, damage.fireRateMultiplier(), DELTA);
    }

    @Test
    void vitalityAdds25MaxHpAndStacks() {
        Stats once = new VitalityBuff(base("pistol"));
        Stats twice = new VitalityBuff(once);
        assertEquals(125, once.maxHp());
        assertEquals(150, twice.maxHp());
    }

    @Test
    void theSameBuffStacks() {
        Stats stats = new DamageBuff(new DamageBuff(base("pistol")));
        assertEquals(1.69, stats.damageMultiplier(), DELTA); // 1.3 x 1.3
    }

    @Test
    void buffOrderDoesNotChangeTheResult() {
        Stats oneWay = new RapidFireBuff(new VitalityBuff(new SpeedBuff(new DamageBuff(base("blaster")))));
        Stats otherWay = new DamageBuff(new SpeedBuff(new VitalityBuff(new RapidFireBuff(base("blaster")))));

        assertEquals(oneWay.damageMultiplier(), otherWay.damageMultiplier(), DELTA);
        assertEquals(oneWay.moveSpeed(), otherWay.moveSpeed(), DELTA);
        assertEquals(oneWay.maxHp(), otherWay.maxHp());
        assertEquals(oneWay.fireRateMultiplier(), otherWay.fireRateMultiplier(), DELTA);
    }

    @Test
    void describeListsTheChainFromTheInside() {
        Stats stats = BuffType.SPEED.wrap(BuffType.DAMAGE.wrap(base("pistol")));
        assertEquals("Base + Damage + Speed", stats.describe());
    }

    @Test
    void buffTypeWrapsTheMatchingDecorator() {
        Stats stats = base("pistol");
        assertEquals(DamageBuff.class, BuffType.DAMAGE.wrap(stats).getClass());
        assertEquals(SpeedBuff.class, BuffType.SPEED.wrap(stats).getClass());
        assertEquals(VitalityBuff.class, BuffType.VITALITY.wrap(stats).getClass());
        assertEquals(RapidFireBuff.class, BuffType.RAPID_FIRE.wrap(stats).getClass());
    }

    @Test
    void buffsStayWhenTheWeaponChanges() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        player.addBuff(BuffType.DAMAGE);
        player.addBuff(BuffType.SPEED);
        assertEquals(1.3, player.getStats().damageMultiplier(), DELTA);   // 1.0 x 1.3
        assertEquals(240, player.getStats().moveSpeed(), DELTA);          // 200 x 1.0 x 1.2

        player.equip(weapons.create("cannon"));
        assertEquals(1.95, player.getStats().damageMultiplier(), DELTA);  // 1.5 x 1.3
        assertEquals(180, player.getStats().moveSpeed(), DELTA);          // 200 x 0.75 x 1.2
        assertEquals("Base + Damage + Speed", player.getStats().describe());
    }

    @Test
    void rapidFireShortensTheCooldown() {
        Weapon pistol = weapons.create("pistol");
        Stats stats = new RapidFireBuff(base("pistol"));
        pistol.fire(0, 0, 0, stats);
        pistol.tick(0.27);   // 0.35 / 1.25 = 0.28 s, not over yet
        assertEquals(0, pistol.fire(0, 0, 0, stats).size());
        pistol.tick(0.02);   // 0.29 s in total
        assertEquals(1, pistol.fire(0, 0, 0, stats).size());
    }

    @Test
    void vitalityRaisesTheHealLimit() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        player.heal(50);
        assertEquals(100, player.getHp());   // already full
        player.addBuff(BuffType.VITALITY);
        player.heal(50);
        assertEquals(125, player.getHp());   // the new max HP
    }
}
