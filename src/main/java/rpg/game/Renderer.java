package rpg.game;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.util.List;

import rpg.entity.Bullet;
import rpg.entity.Enemy;
import rpg.entity.Player;
import rpg.flyweight.BulletType;
import rpg.flyweight.EnemyType;
import rpg.stats.BuffType;
import rpg.world.Dungeon;
import rpg.world.Room;
import rpg.world.WeaponPickup;

/**
 * Draws the game with simple coloured shapes. When sprites are added later,
 * only this class needs to change.
 */
public class Renderer {

    private static final Color BACKGROUND = new Color(30, 28, 26);
    private static final Color WALL_COLOR = new Color(90, 84, 78);
    private static final Color DOOR_CLOSED_COLOR = new Color(140, 70, 60);
    private static final Color DOOR_OPEN_COLOR = new Color(76, 175, 80);
    private static final Color PICKUP_COLOR = new Color(255, 213, 79);
    private static final Color PLAYER_COLOR = new Color(66, 165, 245);
    private static final int WALL_THICKNESS = 6;
    private static final int DOOR_WIDTH = 80;
    private static final Color OVERLAY = new Color(0, 0, 0, 170); // see-through black
    private static final Color TITLE = new Color(240, 200, 90);
    private static final Color REWARD = new Color(129, 199, 132);  // light green

    public void draw(Graphics2D g, Game game) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(BACKGROUND);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        Dungeon dungeon = game.getDungeon();
        Room room = (dungeon.getRoomCount() > 0) ? dungeon.currentRoom() : null;

        drawRoomBorder(g, room);
        if (room != null) {
            drawWeaponPickup(g, room.getWeaponPickup());
            drawEnemies(g, room);
        }
        drawPlayer(g, game.getPlayer());
        drawBullets(g, game);

        // TODO(core): HUD: hp, weapon and ammo, stats.describe(),
        //   EnemyTypeFactory.count() and BulletTypeFactory.count() for the Flyweight demo.
        if (game.getScreen() == GameScreen.BUFF_SELECTION) {
            drawBuffSelection(g, game);
        }
    }

    private void drawRoomBorder(Graphics2D g, Room room) {
        Stroke oldStroke = g.getStroke();
        g.setStroke(new BasicStroke(WALL_THICKNESS));
        g.setColor(WALL_COLOR);
        int half = WALL_THICKNESS / 2;
        g.drawRect(half, half, GamePanel.WIDTH - WALL_THICKNESS, GamePanel.HEIGHT - WALL_THICKNESS);

        boolean doorOpen = room != null && room.isEntered() && room.getEnemies().isEmpty();
        g.setColor(doorOpen ? DOOR_OPEN_COLOR : DOOR_CLOSED_COLOR);
        int doorX = (GamePanel.WIDTH - DOOR_WIDTH) / 2;
        g.fillRect(doorX, 0, DOOR_WIDTH, WALL_THICKNESS + 2);
        g.setStroke(oldStroke);
    }

    private void drawWeaponPickup(Graphics2D g, WeaponPickup pickup) {
        if (pickup == null) {
            return;
        }
        int size = WeaponPickup.SIZE;
        int left = pickup.getX() - size / 2;
        int top = pickup.getY() - size / 2;

        g.setColor(PICKUP_COLOR);
        g.fillRect(left, top, size, size);
        g.setColor(Color.WHITE);
        g.drawRect(left, top, size, size);

        Font oldFont = g.getFont();
        g.setFont(oldFont.deriveFont(Font.PLAIN, 12f));
        String label = pickup.getWeapon().getName();
        int textWidth = g.getFontMetrics().stringWidth(label);
        g.drawString(label, pickup.getX() - textWidth / 2, top - 6);
        g.setFont(oldFont);
    }

    private void drawPlayer(Graphics2D g, Player player) {
        int size = Player.SIZE;
        int left = (int) Math.round(player.getX() - size / 2.0);
        int top = (int) Math.round(player.getY() - size / 2.0);

        g.setColor(PLAYER_COLOR);
        g.fillOval(left, top, size, size);
        g.setColor(Color.WHITE);
        g.drawOval(left, top, size, size);
    }

    private void drawEnemies(Graphics2D g, Room room) {
        Font oldFont = g.getFont();
        g.setFont(oldFont.deriveFont(Font.BOLD, 12f));

        for (Enemy enemy : room.getEnemies()) {
            EnemyType type = enemy.getType();
            int size = type.getSize();
            int left = (int) Math.round(enemy.getX() - size / 2.0);
            int top = (int) Math.round(enemy.getY() - size / 2.0);

            g.setColor(type.getColor());
            g.fillOval(left, top, size, size);
            g.setColor(Color.BLACK);
            g.drawOval(left, top, size, size);

            if (enemy.getState() != null) {
                String stateName = enemy.getState().name();
                int textWidth = g.getFontMetrics().stringWidth(stateName);
                g.setColor(Color.WHITE);
                g.drawString(stateName, (int) Math.round(enemy.getX()) - textWidth / 2, top - 6);
            }
        }
        g.setFont(oldFont);
    }

    private void drawBullets(Graphics2D g, Game game) {
        for (Bullet bullet : game.getBullets()) {
            BulletType type = bullet.getType();
            int radius = type.getRadius();
            int left = (int) Math.round(bullet.getX() - radius);
            int top = (int) Math.round(bullet.getY() - radius);

            g.setColor(type.getColor());
            g.fillOval(left, top, radius * 2, radius * 2);
        }
    }

    /** Decorator demo: the three buffs offered after a room is cleared, over the dimmed room. */
    private void drawBuffSelection(Graphics2D g, Game game) {
        Font oldFont = g.getFont();

        g.setColor(OVERLAY);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setFont(oldFont.deriveFont(Font.BOLD, 28f));
        g.setColor(TITLE);
        drawCenteredText(g, "Room cleared! Choose a buff", 200);

        // The heal and ammo rewards given for this room, e.g. "Rewards: +20 HP, +7 ammo".
        List<String> rewards = game.getRewardMessages();
        if (!rewards.isEmpty()) {
            g.setFont(oldFont.deriveFont(Font.PLAIN, 18f));
            g.setColor(REWARD);
            drawCenteredText(g, "Rewards: " + String.join(", ", rewards), 235);
        }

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
