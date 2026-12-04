# design-patterns-rpg

CSE351 Design Patterns term project (option 8: single-player strategy or RPG game).

A top-down action RPG in Java Swing. The player clears five rooms in order, finds a new weapon in
each room, chooses a buff after every cleared room and fights a boss in the last room.
Graphics are simple coloured shapes for now.

> Status: project skeleton. Classes and method signatures are in place; the logic is marked
> with `TODO(...)` comments.

## Design patterns

| Pattern | Package | Used for |
|---|---|---|
| Flyweight | `rpg.flyweight` | Shared enemy and bullet data (`EnemyType`, `BulletType`) |
| Prototype | `rpg.prototype` | Cloning enemy and weapon templates when a room is entered |
| Decorator | `rpg.stats` | Buffs that wrap the character's stats |
| State | `rpg.ai` | Enemy behaviour and boss phases |

- Game rules and starting values: [docs/game-rules.md](docs/game-rules.md)
- Class diagram: [docs/class-diagram.md](docs/class-diagram.md)

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Build and run

```bash
mvn package
java -jar target/design-patterns-rpg.jar
```

Run the unit tests:

```bash
mvn test
```

## Project structure

```
src/main/java/rpg/
  game/        Main, GamePanel (window and loop), Game, Renderer, InputHandler, ContentLoader, RewardSystem
  world/       Dungeon, Room, SpawnPoint, WeaponPickup
  entity/      Player, Enemy, Weapon, Bullet
  flyweight/   EnemyType, BulletType and their factories
  prototype/   Prototype interface and PrototypeRegistry
  stats/       Stats, CharacterStats, StatsDecorator, the four buffs, BuffType
  ai/          EnemyState and its seven states
src/test/java/rpg/   Unit tests
docs/                Game rules and UML
```

## Finding the work left

Each TODO is tagged with its area: `TODO(flyweight)`, `TODO(prototype)`, `TODO(decorator)`,
`TODO(state)` or `TODO(core)`.

```bash
grep -rn "TODO(" src
```

## Team

To be filled in.

## AI tool usage

To be filled in: which AI tools were used and for what (required by the assignment).
