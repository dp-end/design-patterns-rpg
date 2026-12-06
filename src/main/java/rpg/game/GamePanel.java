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
        long lastTime = System.nanoTime();
        while (!Thread.currentThread().isInterrupted()) {
            long now = System.nanoTime();
            double dt = (now - lastTime) / 1_000_000_000.0;
            lastTime = now;

            game.update(dt);
            repaint();

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderer.draw((Graphics2D) g, game);
    }
}
