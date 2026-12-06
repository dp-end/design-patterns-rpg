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
    private GameScreen screen = GameScreen.PLAYING;

    public Game(InputHandler input) {
        this.input = input;
        ContentLoader.registerEnemies(enemyRegistry);
        ContentLoader.registerWeapons(weaponRegistry);
        this.dungeon = ContentLoader.buildDungeon();
        // TODO(core): sidearm = weaponRegistry.create("pistol") once PrototypeRegistry works,
        //   then call dungeon.currentRoom().enter(enemyRegistry, weaponRegistry).
        this.player = new Player(GamePanel.WIDTH / 2.0, GamePanel.HEIGHT / 2.0, null);
    }

    /** One frame. dt = seconds since the last frame. */
    public void update(double dt) {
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
        // TODO(decorator): player.addBuff(buffOffer.get(index)), then dungeon.advance(),
        //   enter the new room and go back to PLAYING.
        throw new UnsupportedOperationException("TODO: Game.chooseBuff");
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
            rewardSystem.rollRewards(player);
            buffOffer = rewardSystem.offerBuffs();
            screen = GameScreen.BUFF_SELECTION;
        }
    }

    public Player getPlayer() { return player; }
    public Dungeon getDungeon() { return dungeon; }
    public List<Bullet> getBullets() { return Collections.unmodifiableList(bullets); }
    public List<BuffType> getBuffOffer() { return Collections.unmodifiableList(buffOffer); }
    public GameScreen getScreen() { return screen; }
}
