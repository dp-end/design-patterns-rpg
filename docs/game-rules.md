# Game rules

Starting values. Change them while play-testing, but keep this file and the code in sync.

## Goal

The player clears 5 rooms in order. A room's door opens only when every enemy in it is dead.
Room 5 is the boss room. Killing the boss wins the game; reaching 0 HP loses it.

## Controls

| Input | Action |
|---|---|
| W A S D | Move |
| Mouse | Aim |
| Left mouse button (hold) | Shoot |
| 1, 2, 3 | Choose a buff on the buff selection screen |

## Player

| Stat | Value |
|---|---|
| Max HP | 100 |
| Move speed | 200 px/s |
| Sidearm | Pistol, infinite ammo. When the picked-up weapon runs out of ammo, the player drops it and goes back to the pistol (x1.0 modifiers) |

## Weapons

The held weapon changes the player's stats: damage multiplier and move speed are multiplied by the
weapon's modifiers. Buffs stay when the weapon changes.

| Weapon | Found in | Damage modifier | Speed modifier | Ammo | Bullets per shot | Spread | Cooldown | Bullet type |
|---|---|---|---|---|---|---|---|---|
| Pistol | Start | x1.0 | x1.0 | infinite | 1 | 0° | 0.35 s | pistol |
| Shotgun | Room 1 | x0.9 | x0.95 | 24 | 5 (spread) | 30° | 0.8 s | pellet |
| Rifle | Room 2 | x1.1 | x1.0 | 60 | 1 (fast) | 0° | 0.12 s | rifle |
| Cannon | Room 3 | x1.5 | x0.75 | 10 | 1 (slow, big) | 0° | 1.2 s | cannon |
| Blaster | Room 4 | x1.2 | x0.9 | 30 | 3 (burst) | 10° | 0.5 s | blaster |

Cooldown is the time between two shots. Spread is the total angle the bullets of one shot are
spread over.

## Bullet types (Flyweight)

| Name | Speed (px/s) | Base damage | Radius (px) |
|---|---|---|---|
| pistol | 500 | 10 | 4 |
| pellet | 450 | 6 | 3 |
| rifle | 700 | 9 | 3 |
| cannon | 300 | 30 | 9 |
| blaster | 550 | 8 | 4 |
| enemy | 260 | 6 | 5 |
| boss | 240 | 8 | 6 |

Bullet damage = base damage x the player's damage multiplier (weapon modifier x buffs).
Example: Cannon with one Damage buff: 30 x 1.5 x 1.3 = 58.5, rounded to 59.

## Enemy types (Flyweight)

| Name | HP | Contact damage | Speed (px/s) | Size (px) | Attack range (px) | Can flee | Behaviour |
|---|---|---|---|---|---|---|---|
| grunt | 30 | 10 | 110 | 24 | 40 | No | Runs at the player and hits on contact |
| shooter | 20 | 6 | 80 | 22 | 250 | Yes | Shoots from a distance |
| brute | 80 | 20 | 60 | 36 | 50 | No | Slow, hits hard |
| warden (boss) | 400 | 15 | 70 | 64 | whole room (2000) | No | Three phases |

## Enemy behaviour (State)

Normal enemies start in Chase: every enemy in the room runs at the player as soon as the room
starts.

| From | To | When |
|---|---|---|
| Chase | Attack | Player within the enemy's attack range |
| Attack | Chase | Player out of range |
| Chase or Attack | Flee | HP below 25 %, the type can flee and the enemy has not fled before |
| Flee | Chase | After 3 seconds |

An enemy flees only once; otherwise it would switch between Chase and Flee forever.

Boss (warden):

| Phase | Attack | Next phase when |
|---|---|---|
| PhaseOne | Aimed shots | HP at most 60 % |
| PhaseTwo | Ring of bullets in every direction | HP at most 25 % |
| Enraged | Faster ring and charge at the player | (last phase) |

## Rooms (Prototype)

| Room | Enemies | Weapon on the floor |
|---|---|---|
| 1 | 4 grunt | Shotgun |
| 2 | 3 grunt, 2 shooter | Rifle |
| 3 | 2 brute, 3 shooter | Cannon |
| 4 | 3 grunt, 2 brute, 2 shooter | Blaster |
| 5 | warden (boss) | none |

## Rewards after a room is cleared

| Reward | Chance | Effect |
|---|---|---|
| Buff choice | 100 % | Choose 1 of 3 different buffs |
| Heal | 50 % | +20 HP, never above max HP |
| Ammo | 40 % | +30 % of the current weapon's max ammo |

## Buffs (Decorator)

| Buff | Effect |
|---|---|
| Damage | Damage multiplier x1.3 |
| Speed | Move speed x1.2 |
| Vitality | Max HP +25 |
| Rapid Fire | Fire rate x1.25 |

Buffs stack: the same buff can be chosen again. Every buff multiplies or adds, so their order does
not change the result.
