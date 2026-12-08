package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Label;
import java.awt.event.KeyEvent;

import org.junit.jupiter.api.Test;

/** Tests for pausing with P. */
class GamePauseTest {

    private static final Label SOURCE = new Label();

    private static void press(InputHandler input, int keyCode) {
        input.keyPressed(new KeyEvent(SOURCE, KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    private static void release(InputHandler input, int keyCode) {
        input.keyReleased(new KeyEvent(SOURCE, KeyEvent.KEY_RELEASED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    @Test
    void pressingPPausesAndPressingItAgainContinues() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);

        press(input, KeyEvent.VK_P);
        game.update(0.016);
        assertTrue(game.isPaused());

        release(input, KeyEvent.VK_P);
        game.update(0.016);
        assertTrue(game.isPaused());

        press(input, KeyEvent.VK_P);
        game.update(0.016);
        assertFalse(game.isPaused());
    }

    @Test
    void holdingPDoesNotToggleEveryFrame() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);

        press(input, KeyEvent.VK_P);
        for (int i = 0; i < 10; i++) {
            game.update(0.016);
        }

        assertTrue(game.isPaused());
    }

    @Test
    void nothingMovesWhilePaused() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        press(input, KeyEvent.VK_P);
        game.update(0.016);
        release(input, KeyEvent.VK_P);
        double x = game.getPlayer().getX();
        double y = game.getPlayer().getY();

        press(input, KeyEvent.VK_D);
        press(input, KeyEvent.VK_S);
        for (int i = 0; i < 30; i++) {
            game.update(0.016);
        }

        assertEquals(x, game.getPlayer().getX());
        assertEquals(y, game.getPlayer().getY());
    }

    @Test
    void theDeadPlayerCannotPause() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        game.getPlayer().takeDamage(1000);
        game.update(0.016);

        press(input, KeyEvent.VK_P);
        game.update(0.016);

        assertFalse(game.isPaused());
        assertEquals(GameScreen.GAME_OVER, game.getScreen());
    }
}
