package rpg.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import rpg.entity.Player;
import rpg.entity.Weapon;
import rpg.stats.BuffType;

/** Gives the rewards after a room is cleared. The rules are in docs/game-rules.md. */
public class RewardSystem {

    public static final int BUFF_CHOICES = 3;
    public static final double HEAL_CHANCE = 0.50;
    public static final int HEAL_AMOUNT = 20;
    public static final double AMMO_CHANCE = 0.40;
    public static final double AMMO_FRACTION = 0.30; // of the current weapon's maxAmmo

    private final Random random;

    /** Random is passed in so unit tests can use a fixed seed. */
    public RewardSystem(Random random) {
        this.random = random;
    }

    /** Rolls the HP and ammo rewards and applies them. Returns messages for the screen. */
    public List<String> rollRewards(Player player) {
        List<String> messages = new ArrayList<>();

        if (random.nextDouble() < HEAL_CHANCE) {
            int before = player.getHp();
            player.heal(HEAL_AMOUNT);
            int healed = player.getHp() - before; // less than 20 when close to max HP
            if (healed > 0) {
                messages.add("+" + healed + " HP");
            }
        }

        if (random.nextDouble() < AMMO_CHANCE) {
            Weapon weapon = player.currentWeapon();
            // With only the pistol (infinite ammo) the ammo reward is wasted.
            if (weapon != null && !weapon.isInfiniteAmmo()) {
                int amount = (int) Math.round(weapon.getMaxAmmo() * AMMO_FRACTION);
                player.addAmmo(amount);
                messages.add("+" + amount + " ammo");
            }
        }
        return messages;
    }

    /** Picks BUFF_CHOICES different buffs for the selection screen. */
    public List<BuffType> offerBuffs() {
        List<BuffType> all = new ArrayList<>(Arrays.asList(BuffType.values()));
        Collections.shuffle(all, random);
        return new ArrayList<>(all.subList(0, BUFF_CHOICES));
    }
}
