package rpg.game;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers which keys are down and where the mouse is. Swing writes these
 * values, the game loop reads them.
 */
public class InputHandler implements KeyListener, MouseListener, MouseMotionListener {

    private final Set<Integer> keysDown = ConcurrentHashMap.newKeySet();
    private volatile int mouseX;
    private volatile int mouseY;
    private volatile boolean firing;

    /** keyCode is a KeyEvent constant, e.g. KeyEvent.VK_W. */
    public boolean isDown(int keyCode) {
        return keysDown.contains(keyCode);
    }

    public int mouseX() { return mouseX; }
    public int mouseY() { return mouseY; }
    public boolean isFiring() { return firing; }

    @Override
    public void keyPressed(KeyEvent e) {
        keysDown.add(e.getKeyCode());
    }

    @Override
    public void keyReleased(KeyEvent e) {
        keysDown.remove(e.getKeyCode());
    }

    @Override
    public void mousePressed(MouseEvent e) {
        firing = true;
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        firing = false;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override public void keyTyped(KeyEvent e) { }
    @Override public void mouseClicked(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { }
}
