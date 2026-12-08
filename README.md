# design-patterns-rpg

CSE351 Design Patterns term project (option 8: single-player strategy or RPG game).

A top-down action RPG in Java Swing. The player clears five rooms in order, finds a new weapon in
each room, chooses a buff after every cleared room and fights a boss in the last room.
Graphics are simple coloured shapes.

> Status: complete and playable from the first room to the boss.

## Design patterns

| Pattern | Package | Used for |
|---|---|---|
| Flyweight | `rpg.flyweight` | Shared enemy and bullet data (`EnemyType`, `BulletType`) |
| Prototype | `rpg.prototype` | Cloning enemy and weapon templates when a room is entered |
| Decorator | `rpg.stats` | Buffs that wrap the character's stats |
| State | `rpg.ai` | Enemy behaviour and boss phases |

### Pattern mapping

For each pattern: the problem it solves in this game, its participant roles and the classes that
play them. Each pattern's document explains the design, shows a sequence diagram and discusses the
trade-offs.

| Pattern | Problem it solves | Role | Class(es) |
|---|---|---|---|
| [Flyweight](docs/patterns/flyweight.md) | Many enemies and bullets of a few kinds would each repeat the same data (HP, speed, colour, damage) | Flyweight | `EnemyType`, `BulletType` |
| | | FlyweightFactory | `EnemyTypeFactory`, `BulletTypeFactory` |
| | | Client | `Enemy`, `Bullet` |
| [Prototype](docs/patterns/prototype.md) | Every room needs fresh, independent enemies and a new weapon without repeating their setup code | Prototype | `Prototype<T>` |
| | | ConcretePrototype | `Enemy`, `Weapon` |
| | | Registry | `PrototypeRegistry<T>` |
| | | Client | `ContentLoader` (registers templates), `Room`, `Game` (create copies) |
| [Decorator](docs/patterns/decorator.md) | Buffs stack on the player's stats in any combination and must stay when the weapon changes | Component | `Stats` |
| | | ConcreteComponent | `CharacterStats` |
| | | Decorator | `StatsDecorator` |
| | | ConcreteDecorator | `DamageBuff`, `SpeedBuff`, `VitalityBuff`, `RapidFireBuff` |
| | | Client | `Player` |
| [State](docs/patterns/state.md) | An enemy's behaviour depends on its situation (chasing, attacking, fleeing, boss phases) and changes over time | Context | `Enemy` |
| | | State | `EnemyState` |
| | | ConcreteState | `ChaseState`, `AttackState`, `FleeState`, `BossPhaseOneState`, `BossPhaseTwoState`, `BossEnragedState` |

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
  ai/          EnemyState and its six states
src/test/java/rpg/   Unit tests
docs/                Game rules, class diagram and one document per pattern (docs/patterns/)
```

## Workflow

`main` is protected: nobody pushes to it directly.

1. Pull the latest `main`: `git checkout main && git pull`
2. Create a branch for your task: `git checkout -b feature/<short-name>` (e.g. `feature/flyweight-factories`)
3. Commit your work and push the branch: `git push -u origin feature/<short-name>`
4. Open a pull request into `main` on GitHub.
5. The repository owner reviews it; after approval it is merged.

Make sure `mvn package` succeeds before opening a pull request.

## Team

| Member | GitHub | Part |
|---|---|---|
| Habib Vural | [@dp-end](https://github.com/dp-end) | Decorator (`rpg.stats`), player, weapon firing, rewards, buff selection screen; repository owner and reviewer |
| Elif Buse Çınar | [@elifbusecinar](https://github.com/elifbusecinar) | Flyweight (`rpg.flyweight`) and Prototype (`rpg.prototype`), room content (`ContentLoader`, `Room.enter`), game start |
| Alperen İnaç | [@Alperen-Inac](https://github.com/Alperen-Inac) | State (`rpg.ai`), enemy behaviour, game loop, collisions and drawing |

## AI tool usage

As the assignment allows, AI tools were used as support. Every member reviewed the code in their
part and can explain it.

| Member | Tool | Used for |
|---|---|---|
| Elif Buse Çınar | Claude Code (Anthropic) | Writing the Flyweight and Prototype code and room content from the task list, the unit tests for them, first drafts of `docs/patterns/flyweight.md` and `prototype.md`, pull request descriptions, and preparing the video presentation |
| Habib Vural | To be filled in | To be filled in |
| Alperen İnaç | To be filled in | To be filled in |
