package rpg.game;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Draws the game with simple coloured shapes. When sprites are added later,
 * only this class needs to change.
 */
public class Renderer {

    private static final Color BACKGROUND = new Color(30, 28, 26);

    public void draw(Graphics2D g, Game game) {
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        // TODO(core): draw the room walls and door, the weapon pickup, enemies, bullets and the player.
        // TODO(core): HUD: hp, weapon and ammo, stats.describe(), each enemy's state name,
        //   EnemyTypeFactory.count() and BulletTypeFactory.count() for the Flyweight demo.
        // TODO(decorator): when game.getScreen() == BUFF_SELECTION, draw the three buff choices.

        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Skeleton is running. Nothing is drawn yet.", 20, 30);
    }
}
