package rpg.game;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import rpg.entity.Bullet;
import rpg.entity.Enemy;
import rpg.entity.Player;
import rpg.entity.Weapon;
import rpg.prototype.PrototypeRegistry;
import rpg.stats.BuffType;
import rpg.world.Dungeon;
import rpg.world.Room;
import rpg.world.WeaponPickup;

/** Holds the whole game state and runs one update step per frame. */
public class Game {

    private final InputHandler input;
    private final PrototypeRegistry<Enemy> enemyRegistry = new PrototypeRegistry<>();
    private final PrototypeRegistry<Weapon> weaponRegistry = new PrototypeRegistry<>();
    private final RewardSystem rewardSystem = new RewardSystem(new Random());
    private final List<Bullet> bullets = new ArrayList<>();
    private final Dungeon dungeon;
    private final Player player;
    private List<BuffType> buffOffer = new ArrayList<>();
    private List<String> rewardMessages = new ArrayList<>(); // shown on the buff selection screen
    private GameScreen screen = GameScreen.PLAYING;
    private boolean paused;
    private boolean pauseKeyWasDown; // P toggles once per press, not every frame it is held

    public Game(InputHandler input) {
        this.input = input;
        ContentLoader.registerEnemies(enemyRegistry);
        ContentLoader.registerWeapons(weaponRegistry);
        this.dungeon = ContentLoader.buildDungeon();

        // The player's pistol is a copy of the "pistol" template, like every other weapon.
        Weapon sidearm = weaponRegistry.create("pistol");
        this.player = new Player(GamePanel.WIDTH / 2.0, GamePanel.HEIGHT / 2.0, sidearm);

        // Spawn the enemies and the weapon of the first room.
        dungeon.currentRoom().enter(enemyRegistry, weaponRegistry);
    }

    /** One frame. dt = seconds since the last frame. */
    public void update(double dt) {
        boolean pauseKeyDown = input.isDown(KeyEvent.VK_P);
        if (pauseKeyDown && !pauseKeyWasDown && screen == GameScreen.PLAYING) {
            paused = !paused;
        }
        pauseKeyWasDown = pauseKeyDown;
        if (paused) {
            return; // nothing moves until P is pressed again
        }

        if (screen == GameScreen.TITLE) {
            if (input.isDown(KeyEvent.VK_ENTER) || input.isDown(KeyEvent.VK_SPACE)) {
                screen = GameScreen.PLAYING;
            }
            return;
        }
        if (screen == GameScreen.BUFF_SELECTION) {
            if (input.isDown(KeyEvent.VK_1)) {
                chooseBuff(0);
            } else if (input.isDown(KeyEvent.VK_2)) {
                chooseBuff(1);
            } else if (input.isDown(KeyEvent.VK_3)) {
                chooseBuff(2);
            }
            return;
        }
        if (screen != GameScreen.PLAYING) {
            return;
        }

        double dirX = 0;
        double dirY = 0;
        if (input.isDown(KeyEvent.VK_W)) {
            dirY -= 1;
        }
        if (input.isDown(KeyEvent.VK_S)) {
            dirY += 1;
        }
        if (input.isDown(KeyEvent.VK_A)) {
            dirX -= 1;
        }
        if (input.isDown(KeyEvent.VK_D)) {
            dirX += 1;
        }
        player.move(dirX, dirY, dt);

        Weapon weapon = player.currentWeapon();
        if (weapon != null) {
            weapon.tick(dt);
        }
        if (input.isFiring()) {
            double angle = Math.atan2(input.mouseY() - player.getY(), input.mouseX() - player.getX());
            bullets.addAll(player.shoot(angle));
        }

        if (dungeon.getRoomCount() == 0) {
            return;
        }

        Room room = dungeon.currentRoom();
        bullets.addAll(room.update(player, dt));

        for (Bullet bullet : bullets) {
            bullet.update(dt);
        }
        handleCollisions();

        if (!room.getEnemies().isEmpty() && room.getEnemies().stream().allMatch(Enemy::isDead)) {
            room.update(player, 0);
        }
        if (screen == GameScreen.PLAYING && room.isCleared()) {
            onRoomCleared();
        }
    }

    /** Called from the buff selection screen with 0, 1 or 2. */
    public void chooseBuff(int index) {
        if (screen != GameScreen.BUFF_SELECTION || index < 0 || index >= buffOffer.size()) {
            return; // 1/2/3 pressed outside the selection screen: ignore
        }
        player.addBuff(buffOffer.get(index)); // Decorator: one more layer around the stats
        bullets.clear();                      // no bullets carried over into the next room
        dungeon.advance();
        dungeon.currentRoom().enter(enemyRegistry, weaponRegistry);
        // Every room starts like the first one: the spawn points are chosen for a player in the centre.
        player.moveTo(GamePanel.WIDTH / 2.0, GamePanel.HEIGHT / 2.0);
        buffOffer = new ArrayList<>();
        rewardMessages = new ArrayList<>();
        screen = GameScreen.PLAYING;
    }

    private void handleCollisions() {
        Room room = dungeon.currentRoom();

        for (Bullet bullet : bullets) {
            if (!bullet.isAlive()) {
                continue;
            }
            if (bullet.isFromPlayer()) {
                for (Enemy enemy : room.getEnemies()) {
                    if (enemy.isDead()) {
                        continue;
                    }
                    double hitDistance = bullet.getType().getRadius() + enemy.getType().getSize() / 2.0;
                    double dist = Math.hypot(bullet.getX() - enemy.getX(), bullet.getY() - enemy.getY());
                    if (dist < hitDistance) {
                        enemy.takeDamage(bullet.getDamage());
                        bullet.kill();
                        break;
                    }
                }
            } else {
                double hitDistance = bullet.getType().getRadius() + Player.SIZE / 2.0;
                double dist = Math.hypot(bullet.getX() - player.getX(), bullet.getY() - player.getY());
                if (dist < hitDistance) {
                    player.takeDamage(bullet.getDamage());
                    bullet.kill();
                }
            }
        }
        bullets.removeIf(bullet -> !bullet.isAlive());

        WeaponPickup pickup = room.getWeaponPickup();
        if (pickup != null && pickup.isTouching(player)) {
            player.equip(pickup.getWeapon());
            room.removeWeaponPickup();
        }

        if (player.isDead()) {
            screen = GameScreen.GAME_OVER;
        }
    }

    private void onRoomCleared() {
        if (dungeon.isLastRoom()) {
            screen = GameScreen.VICTORY;
        } else {
            rewardMessages = rewardSystem.rollRewards(player);
            buffOffer = rewardSystem.offerBuffs();
            screen = GameScreen.BUFF_SELECTION;
        }
    }

    public Player getPlayer() { return player; }
    public Dungeon getDungeon() { return dungeon; }
    public List<Bullet> getBullets() { return Collections.unmodifiableList(bullets); }
    public List<BuffType> getBuffOffer() { return Collections.unmodifiableList(buffOffer); }
    public List<String> getRewardMessages() { return Collections.unmodifiableList(rewardMessages); }
    public GameScreen getScreen() { return screen; }
    public boolean isPaused() { return paused; }

    /** Shows the start screen first; Enter or Space starts the game. Used when the window opens. */
    public void showTitleScreen() {
        screen = GameScreen.TITLE;
    }

    /** True on the GAME_OVER and VICTORY screens, where the player can restart with R. */
    public boolean isOver() {
        return screen == GameScreen.GAME_OVER || screen == GameScreen.VICTORY;
    }
}
