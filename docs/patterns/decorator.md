# Decorator

Package: `rpg.stats` (used by `rpg.entity.Player`, `rpg.game.RewardSystem` and `Game.chooseBuff`)

## Problem

After every cleared room the player chooses one of three buffs: Damage (damage x1.3), Speed (move
speed x1.2), Vitality (max HP +25) or Rapid Fire (fire rate x1.25). The same buff can be chosen
again, so after four rooms the player may have, for example, Damage, Damage, Speed and Vitality.

The held weapon changes the same numbers: a cannon multiplies damage by 1.5 and move speed by 0.75.
The player picks up a new weapon in almost every room and goes back to the pistol when its ammo
runs out. The buffs must survive every one of these swaps.

So the player's final numbers come from the current weapon plus a growing list of buffs, in any
order and with repeats. A class for each combination is impossible, and the code that reads the
numbers (`Weapon.fire` for damage and cooldown, `Player.move` for speed, `Player.heal` for the HP
limit, the HUD for the buff list) should not have to know how many buffs there are.

## Solution

Every buff is a small object that **wraps** the previous one, like the condiments around a coffee
in the Starbuzz example: `CharacterStats` is the coffee, each buff is a Mocha or a Whip, and
`damageMultiplier()` works like `cost()`.

- `Stats` is the interface every layer implements: `damageMultiplier()`, `moveSpeed()`, `maxHp()`,
  `fireRateMultiplier()` and `describe()`.
- `CharacterStats` is the innermost object. It returns the base values (200 px/s, 100 HP)
  multiplied by the held weapon's modifiers. The weapon lives here and is changed with
  `setWeapon()`.
- `StatsDecorator` is abstract. It holds the wrapped `Stats` and passes every call on to it.
- `DamageBuff`, `SpeedBuff`, `VitalityBuff` and `RapidFireBuff` each override only the value they
  change: they ask the wrapped object first and then multiply or add their own effect.
  `describe()` adds the buff's name, so the chain can be shown as text.
- `Player` keeps two references: `baseStats` (the `CharacterStats` at the centre) and `stats` (the
  outermost layer). `addBuff(type)` puts one more layer around `stats`; `equip(weapon)` only calls
  `baseStats.setWeapon(weapon)`, so the buff chain is not touched when the weapon changes.
- `BuffType` is the list of buffs for the selection screen; `wrap(stats)` creates the matching
  decorator. `RewardSystem.offerBuffs()` picks three different ones and `Game.chooseBuff(index)`
  adds the chosen one.

| Role | Class | What it does |
|---|---|---|
| Component | `Stats` (interface) | Declares the five values every layer returns |
| ConcreteComponent | `CharacterStats` | Base values x the held weapon's modifiers; the centre of the chain |
| Decorator | `StatsDecorator` (abstract) | Holds the wrapped `Stats` and passes every call on |
| ConcreteDecorator | `DamageBuff`, `SpeedBuff`, `VitalityBuff`, `RapidFireBuff` | Change one value on the way back |
| Client | `Player` | Wraps `stats` in `addBuff`, swaps the weapon inside in `equip`, reads `stats` to move, heal and shoot |
| Helper | `BuffType` (enum) | Screen label and `wrap(stats)`, used by `RewardSystem` and `Game.chooseBuff` |

Example: a player who chose Damage and then Speed and holds a cannon has the chain
`SpeedBuff -> DamageBuff -> CharacterStats(cannon)`.

| Call | SpeedBuff | DamageBuff | CharacterStats | Result |
|---|---|---|---|---|
| `damageMultiplier()` | passes on | x1.3 | 1.5 (cannon) | 1.95 |
| `moveSpeed()` | x1.2 | passes on | 200 x 0.75 = 150 | 180 |
| `maxHp()` | passes on | passes on | 100 | 100 |
| `describe()` | + " + Speed" | + " + Damage" | "Base" | "Base + Damage + Speed" |

## Sequence diagram

The player above fires the cannon. The weapon asks the buff chain for the damage multiplier; the
call travels inwards through every layer, and each layer adds its effect on the way back.

```mermaid
sequenceDiagram
    participant P as Player
    participant W as cannon (Weapon)
    participant S as SpeedBuff
    participant D as DamageBuff
    participant C as CharacterStats

    P->>W: fire(x, y, angle, stats)
    Note over P,W: stats is the outermost layer (SpeedBuff)
    W->>S: damageMultiplier()
    S->>D: wrapped.damageMultiplier()
    D->>C: wrapped.damageMultiplier()
    C->>W: getDamageModifier()
    W-->>C: 1.5
    C-->>D: 1.5
    Note over D: 1.5 x 1.3
    D-->>S: 1.95
    Note over S: Speed does not change damage
    S-->>W: 1.95
    Note over W: damage = round(30 x 1.95) = 59
    W-->>P: one Bullet with damage 59
```

When the player later picks up a rifle, `equip(rifle)` only calls `baseStats.setWeapon(rifle)`.
The two buffs stay where they are, and the same call now returns 1.1 x 1.3 = 1.43.

## Trade-offs

**Alternative considered: a subclass for every combination** (for example `DamageSpeedStats`).
With four buffs that can be taken any number of times, the number of classes has no limit. This
is the "class explosion" the pattern is meant to avoid.

**Alternative considered: a list of buffs inside `Player`.** `Player` would keep a
`List<BuffType>`, and one method per value would loop over the list with a `switch`. This needs
fewer classes and makes it easy to remove a buff. But every new buff means changing those methods
in `Player`, and the rules of all buffs end up mixed in one place. With Decorator a new buff is one
new class, and `Player`, `CharacterStats` and `Weapon` stay unchanged.

**Alternative considered: decorating the weapon instead of the character.** The buffs would wrap
the `Weapon`. Because the weapon changes in almost every room and falls back to the pistol, the
buffs would be lost with the old weapon or would have to be moved to the new one each time, and
Speed and Vitality are not weapon properties anyway. So the buffs wrap the character's stats and
the weapon sits in the innermost object, where swapping it does not touch the chain.

**Why Decorator was chosen:** buffs can be stacked in any number and any order, the same buff can
be taken again, a weapon swap leaves them in place, and the code that reads the numbers only sees
the `Stats` interface. Each buff is a small class with one job.

**Costs:**
- **Removing one buff is hard.** A layer in the middle of the chain cannot simply be taken out; the
  chain would have to be rebuilt. The game never removes buffs, so this does not matter here.
- **More classes and indirection.** One interface, one abstract class and four buffs were added,
  and one value is now found by passing the call through every layer. `describe()` helps to see
  the chain while debugging.
- **The order could matter for future buffs.** All current buffs only multiply or add, so their
  order does not change the result (the unit tests check this). A buff such as "move speed is
  always 300" would give different results depending on where it sits in the chain.
- **`Player` must keep two references.** The outermost layer is used for reading values and the
  innermost `CharacterStats` for changing the weapon. Replacing the chain by mistake, for example
  `stats = baseStats` in `equip`, would silently drop every buff; a unit test checks this as well.
