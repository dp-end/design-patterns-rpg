# Class diagram

Overall structure of the game: 38 classes in 7 packages. Each design pattern has its own package
(`flyweight`, `prototype`, `stats` for Decorator, `ai` for State).

GitHub draws the diagram below. To export it as PNG or SVG for the report, paste the code into
https://mermaid.live.

```mermaid
classDiagram
direction TB
namespace game {
  class Main {
    +main(args)$
  }
  class GamePanel {
    -game: Game
    -renderer: Renderer
    -input: InputHandler
    +start()
    -tick()
    #paintComponent(g)
  }
  class Game {
    -screen: GameScreen
    -bullets: List~Bullet~
    -buffOffer: List~BuffType~
    +update(dt)
    +chooseBuff(index)
    -handleCollisions()
    -onRoomCleared()
  }
  class GameScreen {
    <<enumeration>>
    PLAYING
    BUFF_SELECTION
    GAME_OVER
    VICTORY
  }
  class Renderer {
    +draw(g, game)
  }
  class InputHandler {
    +isDown(key) boolean
    +mouseX() int
    +mouseY() int
    +isFiring() boolean
  }
  class ContentLoader {
    +registerEnemies(registry)$
    +registerWeapons(registry)$
    +buildDungeon() Dungeon$
  }
  class RewardSystem {
    -random: Random
    +rollRewards(player) List~String~
    +offerBuffs() List~BuffType~
  }
}
namespace world {
  class Dungeon {
    -rooms: List~Room~
    -currentIndex: int
    +currentRoom() Room
    +advance() boolean
    +isLastRoom() boolean
  }
  class Room {
    -spawns: List~SpawnPoint~
    -enemies: List~Enemy~
    -weaponPickup: WeaponPickup
    -bossRoom: boolean
    +enter(enemyRegistry, weaponRegistry)
    +update(player, dt) List~Bullet~
    +isCleared() boolean
  }
  class SpawnPoint {
    +enemyKey: String
    +x: int
    +y: int
  }
  class WeaponPickup {
    -x: int
    -y: int
    -weapon: Weapon
    +isTouching(player) boolean
  }
}
namespace entity {
  class Player {
    -x: double
    -y: double
    -hp: int
    -baseStats: CharacterStats
    -stats: Stats
    -sidearm: Weapon
    +move(dirX, dirY, dt)
    +equip(weapon)
    +addBuff(type)
    +heal(amount)
    +addAmmo(amount)
    +shoot(angle) List~Bullet~
    +takeDamage(amount)
    +currentWeapon() Weapon
  }
  class Enemy {
    -type: EnemyType
    -x: double
    -y: double
    -hp: int
    -state: EnemyState
    -stateTimer: double
    -hasFled: boolean
    +update(player, dt)
    +setState(state)
    +takeDamage(amount)
    +hpRatio() double
    +distanceTo(player) double
    +moveToward(x, y, dt)
    +shootAt(player) List~Bullet~
    +copy() Enemy
  }
  class Weapon {
    -name: String
    -bulletType: BulletType
    -bulletsPerShot: int
    -spreadDegrees: double
    -cooldown: double
    -ammo: int
    -maxAmmo: int
    -infiniteAmmo: boolean
    -damageModifier: double
    -speedModifier: double
    +fire(x, y, angle, stats) List~Bullet~
    +tick(dt)
    +addAmmo(amount)
    +hasAmmo() boolean
    +copy() Weapon
  }
  class Bullet {
    -x: double
    -y: double
    -dx: double
    -dy: double
    -damage: int
    -fromPlayer: boolean
    -type: BulletType
    +update(dt)
  }
}
namespace flyweight {
  class EnemyType {
    -name: String
    -maxHp: int
    -contactDamage: int
    -speed: double
    -size: int
    -color: Color
    -attackRange: double
    -canFlee: boolean
  }
  class BulletType {
    -speed: double
    -baseDamage: int
    -radius: int
    -color: Color
  }
  class EnemyTypeFactory {
    -cacheByName: Map~EnemyType~
    +get(name) EnemyType$
    +count() int$
  }
  class BulletTypeFactory {
    -cacheByName: Map~BulletType~
    +get(name) BulletType$
    +count() int$
  }
}
namespace prototype {
  class Prototype~T~ {
    <<interface>>
    +copy() T
  }
  class PrototypeRegistry~T~ {
    -prototypes: Map~T~
    +register(key, prototype)
    +create(key) T
  }
}
namespace stats {
  class Stats {
    <<interface>>
    +damageMultiplier() double
    +moveSpeed() double
    +maxHp() int
    +fireRateMultiplier() double
    +describe() String
  }
  class CharacterStats {
    -baseMoveSpeed: double
    -baseMaxHp: int
    -weapon: Weapon
    +setWeapon(weapon)
    +getWeapon() Weapon
  }
  class StatsDecorator {
    <<abstract>>
    #wrapped: Stats
  }
  class DamageBuff {
    +damageMultiplier() double
  }
  class SpeedBuff {
    +moveSpeed() double
  }
  class VitalityBuff {
    +maxHp() int
  }
  class RapidFireBuff {
    +fireRateMultiplier() double
  }
  class BuffType {
    <<enumeration>>
    DAMAGE
    SPEED
    VITALITY
    RAPID_FIRE
    +wrap(stats) Stats
  }
}
namespace ai {
  class EnemyState {
    <<interface>>
    +update(enemy, player, dt)
    +name() String
  }
  class IdleState
  class ChaseState
  class AttackState
  class FleeState
  class BossPhaseOneState
  class BossPhaseTwoState
  class BossEnragedState
}
Main ..> GamePanel : creates
GamePanel *-- Game
GamePanel *-- Renderer
GamePanel *-- InputHandler
Game --> GameScreen
Game *-- Player
Game *-- Dungeon
Game *-- RewardSystem
Game "1" o-- "*" Bullet : active bullets
Game --> PrototypeRegistry : enemies and weapons
ContentLoader ..> PrototypeRegistry : fills
ContentLoader ..> Dungeon : builds
Dungeon "1" *-- "5" Room
Room "1" *-- "*" SpawnPoint
Room "1" o-- "*" Enemy
Room "1" *-- "0..1" WeaponPickup
Room ..> PrototypeRegistry : create
WeaponPickup --> Weapon
Player *-- CharacterStats
Player --> Stats : top of buff chain
Player --> Weapon : sidearm
Stats <|.. CharacterStats
Stats <|.. StatsDecorator
StatsDecorator o-- Stats : wraps
StatsDecorator <|-- DamageBuff
StatsDecorator <|-- SpeedBuff
StatsDecorator <|-- VitalityBuff
StatsDecorator <|-- RapidFireBuff
CharacterStats --> Weapon : current weapon
BuffType ..> StatsDecorator : creates
RewardSystem ..> BuffType
RewardSystem ..> Player : heal and ammo
Prototype <|.. Enemy
Prototype <|.. Weapon
PrototypeRegistry o-- Prototype : stores
Enemy --> EnemyType : shared
Enemy --> EnemyState : current
EnemyState <|.. IdleState
EnemyState <|.. ChaseState
EnemyState <|.. AttackState
EnemyState <|.. FleeState
EnemyState <|.. BossPhaseOneState
EnemyState <|.. BossPhaseTwoState
EnemyState <|.. BossEnragedState
Weapon --> BulletType
Bullet --> BulletType : shared
EnemyTypeFactory ..> EnemyType : creates and caches
BulletTypeFactory ..> BulletType : creates and caches
```
