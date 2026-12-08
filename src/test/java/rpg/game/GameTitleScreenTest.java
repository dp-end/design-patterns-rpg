package rpg.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.awt.Label;
import java.awt.event.KeyEvent;

import org.junit.jupiter.api.Test;

/** Tests for the start screen shown when the window opens. */
class GameTitleScreenTest {

    private static void press(InputHandler input, int keyCode) {
        input.keyPressed(new KeyEvent(new Label(), KeyEvent.KEY_PRESSED, 0, 0, keyCode, KeyEvent.CHAR_UNDEFINED));
    }

    @Test
    void theGameWaitsOnTheStartScreen() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        game.showTitleScreen();
        double x = game.getPlayer().getX();

        press(input, KeyEvent.VK_D);
        for (int i = 0; i < 30; i++) {
            game.update(0.016);
        }

        assertEquals(GameScreen.TITLE, game.getScreen());
        assertEquals(x, game.getPlayer().getX());
    }

    @Test
    void enterStartsTheGame() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        game.showTitleScreen();

        press(input, KeyEvent.VK_ENTER);
        game.update(0.016);

        assertEquals(GameScreen.PLAYING, game.getScreen());
    }

    @Test
    void spaceAlsoStartsTheGame() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        game.showTitleScreen();

        press(input, KeyEvent.VK_SPACE);
        game.update(0.016);

        assertEquals(GameScreen.PLAYING, game.getScreen());
    }

    @Test
    void pCannotPauseOnTheStartScreen() {
        InputHandler input = new InputHandler();
        Game game = new Game(input);
        game.showTitleScreen();

        press(input, KeyEvent.VK_P);
        game.update(0.016);

        assertFalse(game.isPaused());
    }
}
