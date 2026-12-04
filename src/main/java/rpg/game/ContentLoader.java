package rpg.game;

import java.util.ArrayList;
import java.util.List;

import rpg.ai.BossPhaseOneState;
import rpg.ai.EnemyState;
import rpg.ai.IdleState;
import rpg.entity.Enemy;
import rpg.entity.Weapon;
import rpg.flyweight.BulletTypeFactory;
import rpg.flyweight.EnemyTypeFactory;
import rpg.prototype.PrototypeRegistry;
import rpg.world.Dungeon;
import rpg.world.Room;

/**
 * Creates the game content: the prototype templates and the rooms.
 * The values are in docs/game-rules.md.
 */
public final class ContentLoader {

    private ContentLoader() {
    }

    /**
     * Registers one template per enemy kind. Templates sit at (0, 0); Room.enter
     * moves each copy to its spawn point.
     */
    public static void registerEnemies(PrototypeRegistry<Enemy> registry) {
        registerEnemy(registry, "grunt", new IdleState());
        registerEnemy(registry, "shooter", new IdleState());
        registerEnemy(registry, "brute", new IdleState());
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

    public static Dungeon buildDungeon() {
        List<Room> rooms = new ArrayList<>();
        // TODO(core): add the 5 rooms of the room plan. The last one is the boss room.
        return new Dungeon(rooms);
    }
}
