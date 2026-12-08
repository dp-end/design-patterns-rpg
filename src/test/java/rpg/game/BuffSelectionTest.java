package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.entity.Enemy;
import rpg.entity.Player;

/** Tests for what happens between two rooms: the buff selection screen and the next room's start. */
class BuffSelectionTest {

    private static final double FRAME = 1.0 / 60;

    /** Kills every enemy of the current room and runs one frame, so the buff screen opens. */
    private static void clearRoom(Game game) {
        for (Enemy enemy : game.getDungeon().currentRoom().getEnemies()) {
            enemy.takeDamage(10_000);
        }
        game.update(FRAME);
    }

    @Test
    void theNextRoomStartsWithThePlayerInTheCentre() {
        Game game = new Game(new InputHandler());
        Player player = game.getPlayer();
        player.moveTo(100, 100);   // room 1 is cleared in the top-left corner

        clearRoom(game);
        assertEquals(GameScreen.BUFF_SELECTION, game.getScreen());
        game.chooseBuff(0);

        assertEquals(GameScreen.PLAYING, game.getScreen());
        assertEquals(GamePanel.WIDTH / 2.0, player.getX());
        assertEquals(GamePanel.HEIGHT / 2.0, player.getY());
        for (Enemy enemy : game.getDungeon().currentRoom().getEnemies()) {
            double distance = Math.hypot(enemy.getX() - player.getX(), enemy.getY() - player.getY());
            assertTrue(distance >= 200, "an enemy spawned " + distance + " px from the player");
        }
    }

    @Test
    void rewardMessagesStayUntilABuffIsChosen() {
        // The heal reward is random (50 %), so play room 1 several times until one heal happened.
        boolean sawHeal = false;
        for (int run = 0; run < 20 && !sawHeal; run++) {
            Game game = new Game(new InputHandler());
            Player player = game.getPlayer();
            player.takeDamage(50);   // 50 HP, so a heal reward has room

            clearRoom(game);
            // Whatever was given must be in the messages, and nothing else.
            boolean healed = player.getHp() > 50;
            assertEquals(healed, game.getRewardMessages().contains("+20 HP"));
            assertEquals(healed ? 1 : 0, game.getRewardMessages().size()); // the pistol wastes the ammo reward

            game.chooseBuff(0);
            assertTrue(game.getRewardMessages().isEmpty());
            assertFalse(game.getScreen() == GameScreen.BUFF_SELECTION);
            sawHeal = healed;
        }
        assertTrue(sawHeal, "no heal reward in 20 rooms");
    }
}
