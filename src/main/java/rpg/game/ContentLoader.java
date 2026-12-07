package rpg.game;

import java.util.ArrayList;
import java.util.List;

import rpg.ai.BossPhaseOneState;
import rpg.ai.ChaseState;
import rpg.ai.EnemyState;
import rpg.entity.Enemy;
import rpg.entity.Weapon;
import rpg.flyweight.BulletTypeFactory;
import rpg.flyweight.EnemyTypeFactory;
import rpg.prototype.PrototypeRegistry;
import rpg.world.Dungeon;
import rpg.world.Room;
import rpg.world.SpawnPoint;

/**
 * Creates the game content: the prototype templates and the rooms.
 * The values are in docs/game-rules.md.
 */
public final class ContentLoader {

    private ContentLoader() {
    }

    /**
     * Registers one template per enemy kind. Templates sit at (0, 0); Room.enter
     * moves each copy to its spawn point. Normal enemies start in ChaseState, so every
     * enemy is awake as soon as the player is in the room.
     */
    public static void registerEnemies(PrototypeRegistry<Enemy> registry) {
        registerEnemy(registry, "grunt", new ChaseState());
        registerEnemy(registry, "shooter", new ChaseState());
        registerEnemy(registry, "brute", new ChaseState());
        registerEnemy(registry, "warden", new BossPhaseOneState());
    }

    private static void registerEnemy(PrototypeRegistry<Enemy> registry, String key,
                                      EnemyState startState) {
        registry.register(key, new Enemy(EnemyTypeFactory.get(key), 0, 0, startState));
    }

    /** Registers one template per weapon. Values from the Weapons table in docs/game-rules.md. */
    public static void registerWeapons(PrototypeRegistry<Weapon> registry) {
        // Arguments: name, bullet type, bullets per shot, spread (degrees), cooldown (s),
        //            max ammo, infinite ammo, damage modifier, speed modifier
        registry.register("pistol", new Weapon("pistol", BulletTypeFactory.get("pistol"),
                1, 0, 0.35, 0, true, 1.0, 1.0));
        registry.register("shotgun", new Weapon("shotgun", BulletTypeFactory.get("pellet"),
                5, 30, 0.8, 24, false, 0.9, 0.95));
        registry.register("rifle", new Weapon("rifle", BulletTypeFactory.get("rifle"),
                1, 0, 0.12, 60, false, 1.1, 1.0));
        registry.register("cannon", new Weapon("cannon", BulletTypeFactory.get("cannon"),
                1, 0, 1.2, 10, false, 1.5, 0.75));
        registry.register("blaster", new Weapon("blaster", BulletTypeFactory.get("blaster"),
                3, 10, 0.5, 30, false, 1.2, 0.9));
    }

    // Spawn positions near the edges of the 960x640 window. The player starts in the centre.
    private static final int LEFT = 80;
    private static final int RIGHT = GamePanel.WIDTH - 80;
    private static final int TOP = 80;
    private static final int BOTTOM = GamePanel.HEIGHT - 80;
    private static final int MID_X = GamePanel.WIDTH / 2;
    private static final int MID_Y = GamePanel.HEIGHT / 2;

    /** Builds the five rooms of the Rooms table in docs/game-rules.md. The last one is the boss room. */
    public static Dungeon buildDungeon() {
        List<Room> rooms = new ArrayList<>();

        // Room 1: 4 grunt, one in each corner.
        rooms.add(new Room(List.of(
                new SpawnPoint("grunt", LEFT, TOP),
                new SpawnPoint("grunt", RIGHT, TOP),
                new SpawnPoint("grunt", LEFT, BOTTOM),
                new SpawnPoint("grunt", RIGHT, BOTTOM)),
                "shotgun", false));

        // Room 2: 3 grunt, 2 shooter.
        rooms.add(new Room(List.of(
                new SpawnPoint("grunt", LEFT, TOP),
                new SpawnPoint("grunt", RIGHT, TOP),
                new SpawnPoint("grunt", MID_X, BOTTOM),
                new SpawnPoint("shooter", LEFT, BOTTOM),
                new SpawnPoint("shooter", RIGHT, BOTTOM)),
                "rifle", false));

        // Room 3: 2 brute, 3 shooter.
        rooms.add(new Room(List.of(
                new SpawnPoint("brute", LEFT, MID_Y),
                new SpawnPoint("brute", RIGHT, MID_Y),
                new SpawnPoint("shooter", LEFT, TOP),
                new SpawnPoint("shooter", RIGHT, TOP),
                new SpawnPoint("shooter", MID_X, BOTTOM)),
                "cannon", false));

        // Room 4: 3 grunt, 2 brute, 2 shooter.
        rooms.add(new Room(List.of(
                new SpawnPoint("grunt", LEFT, TOP),
                new SpawnPoint("grunt", RIGHT, TOP),
                new SpawnPoint("grunt", MID_X, BOTTOM),
                new SpawnPoint("brute", LEFT, BOTTOM),
                new SpawnPoint("brute", RIGHT, BOTTOM),
                new SpawnPoint("shooter", LEFT, MID_Y),
                new SpawnPoint("shooter", RIGHT, MID_Y)),
                "blaster", false));

        // Room 5: the boss, at the top centre. No weapon on the floor.
        rooms.add(new Room(List.of(
                new SpawnPoint("warden", MID_X, TOP)),
                null, true));

        return new Dungeon(rooms);
    }
}
