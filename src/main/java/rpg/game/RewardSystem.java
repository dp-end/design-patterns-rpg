package rpg.game;

import java.util.List;
import java.util.Random;

import rpg.entity.Player;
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
        // TODO(core): HEAL_CHANCE -> player.heal(HEAL_AMOUNT);
        //   AMMO_CHANCE -> player.addAmmo(AMMO_FRACTION x maxAmmo of the current weapon).
        throw new UnsupportedOperationException("TODO: RewardSystem.rollRewards");
    }

    /** Picks BUFF_CHOICES different buffs for the selection screen. */
    public List<BuffType> offerBuffs() {
        // TODO(decorator): shuffle BuffType.values() with random and take the first three.
        throw new UnsupportedOperationException("TODO: RewardSystem.offerBuffs");
    }
}
