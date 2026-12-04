package rpg.game;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

/** The window's drawing area. Runs the game loop on its own thread. */
public class GamePanel extends JPanel implements Runnable {

    public static final int WIDTH = 960;
    public static final int HEIGHT = 640;

    private final InputHandler input;
    private final Game game;
    private final Renderer renderer;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        input = new InputHandler();
        addKeyListener(input);
        addMouseListener(input);
        addMouseMotionListener(input);
        game = new Game(input);
        renderer = new Renderer();
    }

    /** Starts the game loop thread. */
    public void start() {
        requestFocusInWindow();
        new Thread(this, "game-loop").start();
    }

    @Override
    public void run() {
        // TODO(core): loop until the window closes: dt = seconds since the last frame,
        //   game.update(dt), repaint(), sleep about 16 ms (about 60 frames per second).
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.draw((Graphics2D) g, game);
    }
}
