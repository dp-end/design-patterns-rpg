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

        // The player's pistol is a copy of the "pistol" template, like every other weapon.
        Weapon sidearm = weaponRegistry.create("pistol");
        this.player = new Player(GamePanel.WIDTH / 2.0, GamePanel.HEIGHT / 2.0, sidearm);

        // Spawn the enemies and the weapon of the first room.
        dungeon.currentRoom().enter(enemyRegistry, weaponRegistry);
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
        bullets.removeIf(bullet -> !bullet.isAlive());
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
        buffOffer = new ArrayList<>();
        screen = GameScreen.PLAYING;
    }

    private void handleCollisions() {
        // TODO(core): player bullets vs enemies, enemy bullets vs player, enemy contact vs player,
        //   player vs weapon pickup (player.equip + room.removeWeaponPickup()).
        //   Remove dead bullets. GAME_OVER when the player is dead.
        throw new UnsupportedOperationException("TODO: Game.handleCollisions");
    }

    private void onRoomCleared() {
        // TODO(core): after the boss room -> VICTORY. Otherwise rewardSystem.rollRewards(player),
        //   buffOffer = rewardSystem.offerBuffs(), screen = BUFF_SELECTION.
        throw new UnsupportedOperationException("TODO: Game.onRoomCleared");
    }

    public Player getPlayer() { return player; }
    public Dungeon getDungeon() { return dungeon; }
    public List<Bullet> getBullets() { return Collections.unmodifiableList(bullets); }
    public List<BuffType> getBuffOffer() { return Collections.unmodifiableList(buffOffer); }
    public GameScreen getScreen() { return screen; }
}
