package rpg.game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * The window's drawing area. A Swing Timer runs the game loop on Swing's event thread, so
 * updating, painting and input happen one after another and never touch the same lists at
 * the same time.
 */
public class GamePanel extends JPanel {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    /** Milliseconds between two frames: about 60 frames per second. */
    private static final int FRAME_MS = 16;

    private final InputHandler input;
    private Game game; // replaced by a new Game when the player restarts
    private final Renderer renderer;
    private final Timer timer;
    private long lastTime;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        input = new InputHandler();
        addKeyListener(input);
        addMouseListener(input);
        addMouseMotionListener(input);
        game = new Game(input);
        game.showTitleScreen(); // only when the window opens; R after a game goes straight back in
        renderer = new Renderer();
        timer = new Timer(FRAME_MS, e -> tick());
    }

    /** Starts the game loop. */
    public void start() {
        requestFocusInWindow();
        lastTime = System.nanoTime();
        timer.start();
    }

    /** One frame: dt = seconds since the last frame, update the game, then ask Swing to repaint. */
    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        if (game.isOver() && input.isDown(KeyEvent.VK_R)) {
            game = new Game(input); // a fresh dungeon, starting again from room 1
        }
        game.update(dt);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.draw((Graphics2D) g, game);
    }
}
