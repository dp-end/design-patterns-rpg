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
import rpg.entity.Weapon;
import rpg.flyweight.BulletType;
import rpg.flyweight.BulletTypeFactory;
import rpg.flyweight.EnemyType;
import rpg.flyweight.EnemyTypeFactory;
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
    private static final Color HUD_BG = new Color(0, 0, 0, 120);
    private static final Color HP_BAR_BG = new Color(70, 30, 30);
    private static final Color HP_BAR_FILL = new Color(229, 57, 53);
    private static final Color END_SCREEN_OVERLAY = new Color(0, 0, 0, 185);
    private static final Color GAME_OVER_COLOR = new Color(239, 83, 80);
    private static final Color VICTORY_COLOR = new Color(102, 187, 106);
    private static final int WALL_THICKNESS = 6;
    private static final int DOOR_WIDTH = 80;
    private static final Color OVERLAY = new Color(0, 0, 0, 170); // see-through black
    private static final Color TITLE = new Color(240, 200, 90);
    private static final Color TITLE_SCREEN_BG = new Color(18, 18, 24);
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
        drawHud(g, game);

        if (game.getScreen() == GameScreen.TITLE) {
            drawTitleScreen(g);
        }
        if (game.getScreen() == GameScreen.BUFF_SELECTION) {
            drawBuffSelection(g, game);
        }
        if (game.getScreen() == GameScreen.GAME_OVER) {
            drawEndBanner(g, "GAME OVER", "You fell in the dungeon.", GAME_OVER_COLOR);
        } else if (game.getScreen() == GameScreen.VICTORY) {
            drawEndBanner(g, "VICTORY!", "All rooms cleared - the Warden is defeated!", VICTORY_COLOR);
        } else if (game.isPaused()) {
            drawPauseBanner(g);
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

    private void drawHud(Graphics2D g, Game game) {
        Font oldFont = g.getFont();
        Player player = game.getPlayer();
        Dungeon dungeon = game.getDungeon();

        int maxHp = Math.max(1, player.getStats().maxHp());
        int hp = player.getHp();
        int barWidth = 110;
        int filledWidth = (int) Math.round(barWidth * Math.max(0.0, Math.min(1.0, (double) hp / maxHp)));

        Weapon weapon = player.currentWeapon();
        String weaponText;
        if (weapon == null) {
            weaponText = "Weapon: none";
        } else if (weapon.isInfiniteAmmo()) {
            weaponText = "Weapon: " + weapon.getName() + " (\u221E)";
        } else {
            weaponText = "Weapon: " + weapon.getName() + " (" + weapon.getAmmo() + "/" + weapon.getMaxAmmo() + ")";
        }

        String hpText = "HP: " + hp + "/" + maxHp;
        Font topFont = oldFont.deriveFont(Font.BOLD, 13f);
        g.setFont(topFont);
        int hpTextWidth = g.getFontMetrics().stringWidth(hpText);
        Font weaponFont = oldFont.deriveFont(Font.PLAIN, 13f);
        g.setFont(weaponFont);
        int weaponTextWidth = g.getFontMetrics().stringWidth(weaponText);

        int topLeftWidth = 10 + barWidth + 8 + hpTextWidth + 14 + weaponTextWidth + 12;
        g.setColor(HUD_BG);
        g.fillRoundRect(12, 10, topLeftWidth, 28, 8, 8);

        g.setColor(HP_BAR_BG);
        g.fillRect(22, 17, barWidth, 14);
        g.setColor(HP_BAR_FILL);
        g.fillRect(22, 17, filledWidth, 14);
        g.setColor(Color.WHITE);
        g.drawRect(22, 17, barWidth, 14);

        g.setFont(topFont);
        int hpTextX = 22 + barWidth + 8;
        g.drawString(hpText, hpTextX, 29);

        g.setFont(weaponFont);
        g.setColor(Color.LIGHT_GRAY);
        int dividerX = hpTextX + hpTextWidth + 7;
        g.drawLine(dividerX, 16, dividerX, 32);
        g.setColor(Color.WHITE);
        g.drawString(weaponText, dividerX + 7, 29);

        String roomText = (dungeon.getRoomCount() > 0)
                ? "Room " + (dungeon.getCurrentIndex() + 1) + "/" + dungeon.getRoomCount()
                : "Room 0/0";
        g.setFont(oldFont.deriveFont(Font.BOLD, 15f));
        int roomTextWidth = g.getFontMetrics().stringWidth(roomText);
        g.setColor(HUD_BG);
        g.fillRoundRect(GamePanel.WIDTH - roomTextWidth - 32, 10, roomTextWidth + 20, 28, 8, 8);
        g.setColor(Color.WHITE);
        g.drawString(roomText, GamePanel.WIDTH - roomTextWidth - 22, 29);

        // Controls, in the free space of the top bar between the HP/weapon box and the room box.
        drawControlsHint(g, oldFont, 12 + topLeftWidth, GamePanel.WIDTH - roomTextWidth - 32);

        g.setFont(oldFont.deriveFont(Font.PLAIN, 12f));
        String buffsText = "Buffs: " + player.getStats().describe();
        int buffsWidth = g.getFontMetrics().stringWidth(buffsText);
        g.setColor(HUD_BG);
        g.fillRoundRect(12, GamePanel.HEIGHT - 32, buffsWidth + 18, 22, 6, 6);
        g.setColor(Color.LIGHT_GRAY);
        g.drawString(buffsText, 21, GamePanel.HEIGHT - 17);

        String flyweightText = "Flyweights - EnemyType: " + EnemyTypeFactory.count()
                + ", BulletType: " + BulletTypeFactory.count()
                + " | Active bullets: " + game.getBullets().size();
        int fwWidth = g.getFontMetrics().stringWidth(flyweightText);
        g.setColor(HUD_BG);
        g.fillRoundRect(GamePanel.WIDTH - fwWidth - 30, GamePanel.HEIGHT - 32, fwWidth + 18, 22, 6, 6);
        g.setColor(Color.LIGHT_GRAY);
        g.drawString(flyweightText, GamePanel.WIDTH - fwWidth - 21, GamePanel.HEIGHT - 17);

        g.setFont(oldFont);
    }

    /**
     * A small reminder of the controls, centred in the gap between left and right
     * (the inner edges of the two top HUD boxes). Skipped if the gap is too narrow.
     */
    private void drawControlsHint(Graphics2D g, Font baseFont, int left, int right) {
        String text = "WASD: move   Mouse: aim   Hold left click: shoot   P: pause";
        g.setFont(baseFont.deriveFont(Font.PLAIN, 11f));
        int textWidth = g.getFontMetrics().stringWidth(text);
        int boxWidth = textWidth + 18;
        int gap = 10;
        if (boxWidth > right - left - 2 * gap) {
            return;
        }
        int boxX = left + (right - left - boxWidth) / 2;
        g.setColor(HUD_BG);
        g.fillRoundRect(boxX, 13, boxWidth, 22, 6, 6);
        g.setColor(Color.LIGHT_GRAY);
        g.drawString(text, boxX + 9, 28);
    }

    private void drawEndBanner(Graphics2D g, String title, String subtitle, Color titleColor) {
        Font oldFont = g.getFont();

        g.setColor(END_SCREEN_OVERLAY);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setFont(oldFont.deriveFont(Font.BOLD, 44f));
        g.setColor(titleColor);
        drawCenteredBannerLine(g, title, GamePanel.HEIGHT / 2 - 15);

        g.setFont(oldFont.deriveFont(Font.PLAIN, 18f));
        g.setColor(Color.LIGHT_GRAY);
        drawCenteredBannerLine(g, subtitle, GamePanel.HEIGHT / 2 + 25);

        g.setFont(oldFont.deriveFont(Font.BOLD, 16f));
        g.setColor(Color.WHITE);
        drawCenteredBannerLine(g, "Press R to play again", GamePanel.HEIGHT / 2 + 65);

        g.setFont(oldFont);
    }

    /** The start screen: the game's name, the goal and the controls, on a plain background. */
    private void drawTitleScreen(Graphics2D g) {
        Font oldFont = g.getFont();

        g.setColor(TITLE_SCREEN_BG);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setFont(oldFont.deriveFont(Font.BOLD, 44f));
        g.setColor(TITLE);
        drawCenteredBannerLine(g, "DESIGN PATTERNS RPG", 190);

        g.setFont(oldFont.deriveFont(Font.PLAIN, 18f));
        g.setColor(Color.LIGHT_GRAY);
        drawCenteredBannerLine(g, "Clear the five rooms and defeat the Warden.", 235);

        String[] controls = {
            "WASD: move",
            "Mouse: aim, hold left click: shoot",
            "Walk over a weapon to pick it up",
            "1, 2, 3: choose a buff after a room",
            "P: pause",
        };
        g.setFont(oldFont.deriveFont(Font.PLAIN, 16f));
        g.setColor(Color.WHITE);
        for (int i = 0; i < controls.length; i++) {
            drawCenteredBannerLine(g, controls[i], 300 + i * 28);
        }

        g.setFont(oldFont.deriveFont(Font.BOLD, 20f));
        g.setColor(TITLE);
        drawCenteredBannerLine(g, "Press ENTER to start", 480);

        g.setFont(oldFont);
    }

    private void drawPauseBanner(Graphics2D g) {
        Font oldFont = g.getFont();

        g.setColor(END_SCREEN_OVERLAY);
        g.fillRect(0, 0, GamePanel.WIDTH, GamePanel.HEIGHT);

        g.setFont(oldFont.deriveFont(Font.BOLD, 44f));
        g.setColor(Color.WHITE);
        drawCenteredBannerLine(g, "PAUSED", GamePanel.HEIGHT / 2 - 15);

        g.setFont(oldFont.deriveFont(Font.PLAIN, 18f));
        g.setColor(Color.LIGHT_GRAY);
        drawCenteredBannerLine(g, "Press P to continue", GamePanel.HEIGHT / 2 + 25);

        g.setFont(oldFont);
    }

    private void drawCenteredBannerLine(Graphics2D g, String text, int y) {
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, (GamePanel.WIDTH - width) / 2, y);
    }
}
