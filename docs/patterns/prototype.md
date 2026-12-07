# Prototype

Package: `rpg.prototype` (with `copy()` in `rpg.entity.Enemy` and `rpg.entity.Weapon`)

## Problem

Every time the player walks into a room, that room's enemies and its weapon must be created:
four grunts in room 1, seven mixed enemies in room 4, a new shotgun, rifle, cannon or blaster on
the floor. Building each of them with `new Enemy(EnemyTypeFactory.get("grunt"), x, y, new
ChaseState())` or with the nine constructor arguments of `Weapon` would repeat the same setup code
in every room, and the rooms would have to know how each kind of enemy and weapon is configured.

Each created object must also be independent: a grunt that takes damage or moves must not change
the other grunts, and spending ammo in one shotgun must not empty another.

## Solution

Ready-made objects are configured once and stored as **templates** under a key. Rooms do not build
enemies or weapons themselves; they ask for a copy of a template by its key.

- `Prototype<T>` is an interface with one method, `T copy()`.
- `Enemy` and `Weapon` implement it. `Enemy.copy()` returns a new enemy with the same `EnemyType`
  and start state; the constructor gives it full HP and fresh timers. `Weapon.copy()` returns a new
  weapon with the same settings; the constructor gives it a full magazine.
- `PrototypeRegistry<T>` maps keys to templates. `register(key, template)` stores a template;
  `create(key)` returns `template.copy()`, never the template itself, and throws
  `IllegalArgumentException("Unknown prototype: " + key)` for an unknown key.
- `ContentLoader` registers the four enemy templates and five weapon templates once at start-up.
  `Room.enter` asks the registries for copies and moves each enemy to its spawn point. `Game` gets
  the player's pistol the same way.

| Role | Class | What it does |
|---|---|---|
| Prototype | `Prototype<T>` (interface) | Declares `copy()` |
| ConcretePrototype | `Enemy`, `Weapon` | Implement `copy()` and return a new object like themselves |
| Registry | `PrototypeRegistry<T>` | Stores templates by key; `create(key)` returns a copy |
| Client | `ContentLoader` | Registers the templates |
| Client | `Room`, `Game` | Ask the registry for copies (`Room.enter`, the `Game` constructor) |

Prototype and [Flyweight](flyweight.md) work together: `copy()` passes the same `EnemyType` or
`BulletType` object to the new enemy or weapon instead of copying it, so every clone still shares
its type.

## Sequence diagram

When the player enters room 1, `Room.enter` asks the enemy registry for a grunt once for each of
the four spawn points.

```mermaid
sequenceDiagram
    participant R as Room
    participant PR as enemyRegistry (PrototypeRegistry)
    participant T as grunt template (Enemy)
    participant E as new Enemy

    Note over R: enter(enemyRegistry, weaponRegistry)
    loop for each SpawnPoint("grunt", x, y)
        R->>PR: create("grunt")
        PR->>PR: prototypes.get("grunt")
        PR->>T: copy()
        T->>E: new Enemy(same type, same start state)
        Note right of E: same EnemyType object (Flyweight),<br/>full HP, fresh timers
        T-->>PR: the new Enemy
        PR-->>R: the new Enemy (never the template)
        R->>E: setPosition(x, y)
        R->>R: enemies.add(enemy)
    end
    Note over R: the same way, weaponRegistry.create("shotgun")<br/>gives a shotgun copy, placed on the floor as a WeaponPickup
```

## Trade-offs

**Alternative considered: call `new` and set everything up every time.** Each room would build its
enemies and weapons directly with their constructors. This is simple and needs no interface or
registry, but the same configuration code is repeated in every room, and every place that creates
an enemy or a weapon has to know all of its settings.

**Alternative considered: a factory method per kind** (for example `createGrunt()`). This removes
the repetition, but adding a new enemy or weapon means adding a new method. With the registry a
new kind only needs one `register(...)` call, and rooms just refer to it by key.

**Why Prototype was chosen:** the rooms only need to say *which* enemy or weapon they want, not how
to build it. All configuration lives in `ContentLoader`, every copy is independent, and the
templates fit naturally with the Flyweight types they share.

**Costs:**
- **`copy()` must decide what is shared and what is copied.** The `EnemyType` and `BulletType`
  must be shared (they are Flyweights), the state objects can be shared because they hold no data,
  but HP, position, timers and ammo must belong to each copy. A mistake here would make clones
  affect each other; the unit tests check this.
- **Extra classes and indirection.** An interface and a registry were added, and creating an enemy
  now goes through `registry.create(key)` and `copy()` instead of one constructor call.
- **Keys are strings.** A typo such as `create("grunnt")` is only found at run time, through the
  `IllegalArgumentException`, not by the compiler.
- **Templates are placed at (0, 0).** A copy must be moved to its spawn point with `setPosition`
  after it is created.
