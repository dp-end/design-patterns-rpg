package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import rpg.flyweight.EnemyTypeFactory;

/** Tests for the end of a game and starting a new one (GamePanel creates a new Game on R). */
class GameRestartTest {

    @Test
    void aNewGameIsNotOver() {
        Game game = new Game(new InputHandler());

        assertFalse(game.isOver());
        assertEquals(GameScreen.PLAYING, game.getScreen());
    }

    @Test
    void theGameIsOverWhenThePlayerDies() {
        Game game = new Game(new InputHandler());

        game.getPlayer().takeDamage(1000);
        game.update(0.016);

        assertEquals(GameScreen.GAME_OVER, game.getScreen());
        assertTrue(game.isOver());
    }

    @Test
    void aRestartedGameStartsFreshInTheFirstRoomAndReusesTheFlyweights() {
        Game finished = new Game(new InputHandler());
        finished.getPlayer().takeDamage(1000);
        finished.update(0.016);
        int enemyTypesBefore = EnemyTypeFactory.count();

        Game restarted = new Game(new InputHandler());

        assertFalse(restarted.isOver());
        assertEquals(0, restarted.getDungeon().getCurrentIndex());
        assertEquals(4, restarted.getDungeon().currentRoom().getEnemies().size());
        assertTrue(restarted.getPlayer().getHp() > 0);
        // New templates are registered, but the shared EnemyType objects are reused.
        assertEquals(enemyTypesBefore, EnemyTypeFactory.count());
    }
}
