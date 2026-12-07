package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import rpg.entity.Player;
import rpg.entity.Weapon;
import rpg.prototype.PrototypeRegistry;
import rpg.stats.BuffType;

/** Tests for RewardSystem: the buff offer and the heal and ammo rewards. */
class RewardSystemTest {

    private PrototypeRegistry<Weapon> weapons;

    @BeforeEach
    void setUp() {
        weapons = new PrototypeRegistry<>();
        ContentLoader.registerWeapons(weapons);
    }

    /** A Random whose nextDouble() is always 0, so every chance roll succeeds. */
    private static Random alwaysLucky() {
        return new Random() {
            @Override
            public double nextDouble() {
                return 0.0;
            }
        };
    }

    /** A Random whose nextDouble() is always just below 1, so every chance roll fails. */
    private static Random neverLucky() {
        return new Random() {
            @Override
            public double nextDouble() {
                return 0.999;
            }
        };
    }

    @Test
    void offerHasThreeDifferentBuffsWithSeed42() {
        List<BuffType> offer = new RewardSystem(new Random(42)).offerBuffs();
        assertEquals(RewardSystem.BUFF_CHOICES, offer.size());
        assertEquals(3, new HashSet<>(offer).size());
    }

    @Test
    void offerIsAlwaysThreeDifferentBuffs() {
        RewardSystem rewards = new RewardSystem(new Random(42));
        for (int i = 0; i < 100; i++) {
            assertEquals(3, new HashSet<>(rewards.offerBuffs()).size());
        }
    }

    @Test
    void sameSeedGivesTheSameOffer() {
        assertEquals(new RewardSystem(new Random(42)).offerBuffs(),
                new RewardSystem(new Random(42)).offerBuffs());
    }

    @Test
    void healNeverGoesAboveMaxHp() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        player.takeDamage(5);   // 95 HP
        List<String> messages = new RewardSystem(alwaysLucky()).rollRewards(player);
        assertEquals(100, player.getHp());
        assertTrue(messages.contains("+5 HP"));   // only what was really healed
    }

    @Test
    void healAddsTwentyWhenThereIsRoom() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        player.takeDamage(50);  // 50 HP
        new RewardSystem(alwaysLucky()).rollRewards(player);
        assertEquals(70, player.getHp());
    }

    @Test
    void healAtFullHpShowsNoMessage() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        List<String> messages = new RewardSystem(alwaysLucky()).rollRewards(player);
        assertEquals(100, player.getHp());
        assertTrue(messages.stream().noneMatch(m -> m.endsWith("HP")));
    }

    @Test
    void ammoRewardIsThirtyPercentOfMaxAmmo() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        Weapon shotgun = weapons.create("shotgun");   // 24 max ammo
        player.equip(shotgun);
        for (int i = 0; i < 10; i++) {
            shotgun.fire(0, 0, 0, player.getStats());
            shotgun.tick(1.0);
        }
        assertEquals(14, shotgun.getAmmo());

        List<String> messages = new RewardSystem(alwaysLucky()).rollRewards(player);
        assertEquals(21, shotgun.getAmmo());          // + round(24 x 0.3) = 7
        assertTrue(messages.contains("+7 ammo"));
    }

    @Test
    void ammoRewardNeverGoesAboveMaxAmmo() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        Weapon rifle = weapons.create("rifle");       // 60 max ammo, still full
        player.equip(rifle);
        new RewardSystem(alwaysLucky()).rollRewards(player);
        assertEquals(60, rifle.getAmmo());
    }

    @Test
    void ammoRewardIsWastedWithOnlyThePistol() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        List<String> messages = new RewardSystem(alwaysLucky()).rollRewards(player);
        assertTrue(messages.stream().noneMatch(m -> m.endsWith("ammo")));
    }

    @Test
    void failedRollsGiveNothing() {
        Player player = new Player(0, 0, weapons.create("pistol"));
        player.takeDamage(50);
        List<String> messages = new RewardSystem(neverLucky()).rollRewards(player);
        assertEquals(50, player.getHp());
        assertTrue(messages.isEmpty());
    }
}
