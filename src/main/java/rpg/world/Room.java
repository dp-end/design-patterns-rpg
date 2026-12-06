package rpg.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import rpg.entity.Bullet;
import rpg.entity.Enemy;
import rpg.entity.Player;
import rpg.entity.Weapon;
import rpg.prototype.PrototypeRegistry;

/**
 * One room of the dungeon. Prototype pattern - client: when the player
 * enters, enemies and the weapon are cloned from the registries.
 */
public class Room {

    private final List<SpawnPoint> spawns;
    private final String weaponKey;   // null for the boss room
    private final boolean bossRoom;
    private final List<Enemy> enemies = new ArrayList<>();
    private WeaponPickup weaponPickup;
    private boolean entered;

    public Room(List<SpawnPoint> spawns, String weaponKey, boolean bossRoom) {
        this.spawns = List.copyOf(spawns);
        this.weaponKey = weaponKey;
        this.bossRoom = bossRoom;
    }

    /** Called once when the player walks in. */
    public void enter(PrototypeRegistry<Enemy> enemyRegistry, PrototypeRegistry<Weapon> weaponRegistry) {
        // TODO(prototype): for each spawn: enemy = enemyRegistry.create(key), then setPosition(x, y).
        //   If weaponKey != null: weaponPickup = new WeaponPickup(x, y, weaponRegistry.create(weaponKey)).
        //   Set entered = true.
        throw new UnsupportedOperationException("TODO: Room.enter");
    }

    /** Updates every enemy and returns the bullets they fired this frame. */
    public List<Bullet> update(Player player, double dt) {
        List<Bullet> firedBullets = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (!enemy.isDead()) {
                enemy.update(player, dt);
                firedBullets.addAll(enemy.takeFiredBullets());
            }
        }
        enemies.removeIf(Enemy::isDead);
        return firedBullets;
    }

    /** True when the room was entered and every enemy is dead. */
    public boolean isCleared() {
        // TODO(core): entered && enemies.isEmpty().
        throw new UnsupportedOperationException("TODO: Room.isCleared");
    }

    public void removeWeaponPickup() {
        weaponPickup = null;
    }

    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    public WeaponPickup getWeaponPickup() { return weaponPickup; }
    public boolean isBossRoom() { return bossRoom; }
    public boolean isEntered() { return entered; }
}
