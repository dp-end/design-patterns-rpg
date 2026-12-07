# Flyweight

Package: `rpg.flyweight`

## Problem

A room holds up to seven enemies, and during a fight the screen fills with bullets: one shotgun
shot alone creates five. Every grunt has the same max HP, contact damage, speed, size, colour,
attack range and "can flee" flag. Every pistol bullet has the same speed, base damage, radius and
colour. If each object stored all of this itself, the same values would be copied into hundreds
of objects, and changing a value from `docs/game-rules.md` would mean finding every place that
sets it.

What really differs between two grunts is only their position, their current HP and their
behaviour state. What differs between two bullets is their position, direction, final damage and
who fired them.

## Solution

The data is split in two:

- **Intrinsic state** (shared, never changes): kept in one `EnemyType` or `BulletType` object per
  kind. These classes are immutable and their constructors are package-private, so only the
  factories can create them.
- **Extrinsic state** (different for each object): kept in `Enemy` and `Bullet`, which only hold a
  reference to their type.

The factories keep a map from name to type. `get(name)` creates a type the first time with
`computeIfAbsent` and returns the cached object on every later call. An unknown name throws
`IllegalArgumentException` and is not cached. `count()` tells how many types exist. It is meant for
the HUD in the demo: it stays at 4 enemy types however many enemies are spawned.

| Role | Class | What it does |
|---|---|---|
| Flyweight | `EnemyType`, `BulletType` | Shared, immutable data: HP, speed, colour, damage, radius |
| FlyweightFactory | `EnemyTypeFactory`, `BulletTypeFactory` | Creates each type once, then always returns the same object |
| Client | `Enemy`, `Bullet` | Holds only its own data (position, HP, direction) plus a reference to its type |
| Client (caller) | `ContentLoader`, `Enemy.shootAt` | Asks the factories for types by name |

## Sequence diagram

`ContentLoader` asks for the grunt type when it builds the enemy templates. The first call creates
the type; every later call, for example when another class needs the same type, gets the cached
object. Enemies cloned from the template (see [Prototype](prototype.md)) all point to this one
object.

```mermaid
sequenceDiagram
    participant CL as ContentLoader
    participant F as EnemyTypeFactory
    participant M as cacheByName (Map)
    participant T as EnemyType (grunt)

    CL->>F: get("grunt")
    F->>M: computeIfAbsent("grunt", createType)
    alt first call: not in the cache
        M->>F: createType("grunt")
        F->>T: new EnemyType("grunt", 30, 10, 110, ...)
        F-->>M: store the new EnemyType
    else later calls: already cached
        Note over M: no new object is created
    end
    M-->>F: the EnemyType for "grunt"
    F-->>CL: the same EnemyType object every time

    Note over CL,T: get("grunt") == get("grunt") is true, and count() does not grow
```

`BulletTypeFactory` works the same way. For example, every time an enemy shoots,
`Enemy.shootAt` calls `BulletTypeFactory.get("enemy")` and receives the one shared `BulletType`.

## Trade-offs

**Alternative considered: every unit keeps all of its own data.** `Enemy` would have fields for max
HP, speed, colour and so on, set in its constructor. This is the simplest design and needs no
extra classes, but the same values are repeated in every object, and the numbers from the rules
end up scattered wherever enemies or bullets are created.

**Why Flyweight was chosen:** the game creates many objects of a few kinds. With Flyweight the
values of each kind live in exactly one place, the memory per object is small (a bullet only stores
a position, a direction, a damage value and a reference), and it is easy to show in the demo that
the number of type objects stays the same while the number of units grows.

**Costs:**
- **The data is split in two.** To read an enemy's speed you go through `enemy.getType().getSpeed()`
  instead of `enemy.getSpeed()`. Every developer must know which data is shared and which is not.
- **Extra classes.** Two type classes and two factories were added.
- **Shared data must never change.** If one enemy could modify its `EnemyType`, every enemy of that
  kind would change. The type classes are therefore `final` with only `final` fields and getters.
- **A static cache** lives for the whole program. In tests it is shared between test methods, so
  the tests check that `count()` does not grow instead of comparing it with a fixed number.
