package rpg.game;

import java.util.ArrayList;
import java.util.List;

import rpg.entity.Enemy;
import rpg.entity.Weapon;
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

    public static void registerEnemies(PrototypeRegistry<Enemy> registry) {
        // TODO(prototype): register "grunt", "shooter", "brute" and "warden".
        //   Template: new Enemy(EnemyTypeFactory.get(key), 0, 0, startState).
        //   Normal enemies start in IdleState, the boss in BossPhaseOneState.
    }

    public static void registerWeapons(PrototypeRegistry<Weapon> registry) {
        // TODO(prototype): register "pistol", "shotgun", "rifle", "cannon" and "blaster".
        //   Bullet types come from BulletTypeFactory.get(...).
    }

    public static Dungeon buildDungeon() {
        List<Room> rooms = new ArrayList<>();
        // TODO(core): add the 5 rooms of the room plan. The last one is the boss room.
        return new Dungeon(rooms);
    }
}
