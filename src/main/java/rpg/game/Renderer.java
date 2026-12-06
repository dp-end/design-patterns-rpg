package rpg.game;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

import rpg.stats.BuffType;

/**
 * Draws the game with simple coloured shapes. When sprites are added later,
 * only this class needs to change.
 */
public class Renderer {

    private static final Color BACKGROUND = new Color(30, 28, 26);
    private static final Color OVERLAY = new Color(0, 0, 0, 170); // see-through black
    private static final Color TITLE = new Color(240, 200, 90);

    public void draw(Graphics2D g, Game game) {
        g.setColor(BACKGROUND);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        // TODO(core): draw the room walls and door, the weapon pickup, enemies, bullets and the player.
        // TODO(core): HUD: hp, weapon and ammo, stats.describe(), each enemy's state name,
        //   EnemyTypeFactory.count() and BulletTypeFactory.count() for the Flyweight demo.
        if (game.getScreen() == GameScreen.BUFF_SELECTION) {
            drawBuffSelection(g, game);
        }

        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Skeleton is running. Nothing is drawn yet.", 20, 30);
    }

    /** Decorator demo: the three buffs offered after a room is cleared, over the dimmed room. */
    private void drawBuffSelection(Graphics2D g, Game game) {
        Font oldFont = g.getFont();

        g.setColor(OVERLAY);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setFont(oldFont.deriveFont(Font.BOLD, 28f));
        g.setColor(TITLE);
        drawCenteredText(g, "Room cleared! Choose a buff", 200);

        g.setFont(oldFont.deriveFont(Font.PLAIN, 22f));
        g.setColor(Color.WHITE);
        List<BuffType> offer = game.getBuffOffer();
        for (int i = 0; i < offer.size(); i++) {
            drawCenteredText(g, (i + 1) + ")  " + offer.get(i).getLabel(), 270 + i * 45);
        }

        g.setFont(oldFont.deriveFont(Font.PLAIN, 16f));
        g.setColor(Color.LIGHT_GRAY);
        drawCenteredText(g, "Press 1, 2 or 3", 430);
        // The current buff chain, e.g. "Base + Damage + Speed".
        drawCenteredText(g, "Current: " + game.getPlayer().getStats().describe(), 460);

        g.setFont(oldFont);
    }

    private void drawCenteredText(Graphics2D g, String text, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (GamePanel.WIDTH - width) / 2, y);
    }
}
