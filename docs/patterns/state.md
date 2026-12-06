# State Pattern (`rpg.ai`)

## Problem

In our top-down action RPG, every enemy behaves differently from frame to frame depending on the combat situation:

- Normal enemies (`grunt`, `shooter`, `brute`) wait while the player is far away, chase when the player comes within 300 px, attack once inside their `attackRange` (melee contact damage for `grunt`/`brute`, aimed projectiles for `shooter`), and — if the enemy type supports fleeing (`shooter`) and has not fled before — run away for 3 seconds once HP drops below 25%.
- The boss (`warden`) progresses through three distinct combat phases as its HP drops: aimed shots (`PhaseOne`), 16-bullet radial rings every 1.5 s at `<= 60%` HP (`PhaseTwo`), and faster 0.8 s radial rings while charging directly at the player at `<= 25%` HP (`Enraged`).

Putting all of these behaviours and transition checks inside `Enemy.update()` would create a large `switch` / `if-else` block over state enums, enemy kinds, timers, HP thresholds, and `hasFled` flags. Every new enemy behaviour or boss phase would force modifications to `Enemy`, making it brittle and hard to test in isolation.

## Solution

We apply the **State** pattern (just like the classic Gumball Machine example): `Enemy` does not decide how to act on its own. Instead, it holds a reference to its current `EnemyState` and delegates `update()` to that state object. Each concrete state encapsulates both a single behaviour and the transition rules leaving that state.

### Roles and Classes

| Pattern Role | Class / Interface | Responsibility |
|---|---|---|
| **Context** | `rpg.entity.Enemy` | Stores per-enemy state (`x`, `y`, `hp`, `stateTimer`, `attackTimer`, `hasFled`, `firedBullets`) and the current `EnemyState`. Advances timers and delegates `update(player, dt)` to `state.update(this, player, dt)`. Resets `stateTimer` inside `setState(next)`. |
| **State** | `rpg.ai.EnemyState` | Interface declaring `update(Enemy enemy, Player player, double dt)` and `name()` (rendered above each enemy on screen). |
| **ConcreteState** (normal enemies) | `IdleState` | Stands guard until the player enters `DETECT_RANGE` (300 px), then switches the enemy to `ChaseState`. |
| **ConcreteState** (normal enemies) | `ChaseState` | Moves toward the player; transitions to `FleeState` (calling `markFled()`) on low HP if `canFlee()` and not yet fled, or to `AttackState` when within `attackRange`. |
| **ConcreteState** (normal enemies) | `AttackState` | Melee enemies (`attackRange < 100`) close in and deal contact damage on cooldown; ranged enemies call `shootAt(player)`. Transitions to `FleeState` on low HP or back to `ChaseState` if the player leaves range. |
| **ConcreteState** (normal enemies) | `FleeState` | Moves directly away from the player until `stateTimer >= 3.0` s (`FLEE_SECONDS`), then returns to `ChaseState`. |
| **ConcreteState** (boss) | `BossPhaseOneState` | Fires aimed shots at the player; transitions to `BossPhaseTwoState` when `hpRatio() <= 0.60`. |
| **ConcreteState** (boss) | `BossPhaseTwoState` | Fires a 16-bullet ring every 1.5 s via `shootRing(16)`; transitions to `BossEnragedState` when `hpRatio() <= 0.25`. |
| **ConcreteState** (boss) | `BossEnragedState` | Charges toward the player while firing a 16-bullet ring every 0.8 s. Terminal phase. |

All concrete states are **stateless** (per-enemy timers and flags live on `Enemy`), which also lets `Prototype` clones safely share their template's initial `EnemyState` instance.

### State Transitions

```mermaid
stateDiagram-v2
    direction LR
    [*] --> IdleState : grunt / shooter / brute
    IdleState --> ChaseState : distance <= 300 px
    ChaseState --> AttackState : distance <= attackRange
    AttackState --> ChaseState : distance > attackRange
    ChaseState --> FleeState : hpRatio < 0.25 and canFlee and !hasFled
    AttackState --> FleeState : hpRatio < 0.25 and canFlee and !hasFled
    FleeState --> ChaseState : stateTimer >= 3 s

    [*] --> BossPhaseOneState : warden (boss)
    BossPhaseOneState --> BossPhaseTwoState : hpRatio <= 0.60
    BossPhaseTwoState --> BossEnragedState : hpRatio <= 0.25
```

## Sequence Diagram

The diagram below shows two consecutive frames as an enemy in `ChaseState` steps into attack range, switches itself to `AttackState`, and attacks on the following frame:

```mermaid
sequenceDiagram
    participant Game
    participant Room
    participant Enemy
    participant ChaseState
    participant AttackState

    Note over Game,AttackState: Frame N - Enemy is in ChaseState and enters attack range
    Game->>Room: update(player, dt)
    Room->>Enemy: update(player, dt)
    Enemy->>ChaseState: update(this, player, dt)
    ChaseState->>Enemy: moveToward(playerX, playerY, dt)
    ChaseState->>Enemy: distanceTo(player)
    Enemy-->>ChaseState: distance <= attackRange
    ChaseState->>Enemy: setState(new AttackState())
    Note right of Enemy: state = AttackState, stateTimer = 0
    Room->>Enemy: takeFiredBullets()
    Enemy-->>Room: []

    Note over Game,AttackState: Frame N+1 - Enemy now delegates to AttackState
    Game->>Room: update(player, dt)
    Room->>Enemy: update(player, dt)
    Enemy->>AttackState: update(this, player, dt)
    AttackState->>Enemy: shootAt(player)
    Note right of Enemy: Bullet added to firedBullets, cooldown started
    Room->>Enemy: takeFiredBullets()
    Enemy-->>Room: [Bullet]
```

## Trade-offs

### Considered Alternative: `enum` + `switch` / `if-else` in `Enemy`
A simpler starting approach would be an `enum EnemyMode { IDLE, CHASE, ATTACK, FLEE, PHASE_ONE, PHASE_TWO, ENRAGED }` field inside `Enemy` with a `switch (mode)` statement in `Enemy.update()`.

### Why State Was Chosen
- **Single Responsibility & Clean Context:** `Enemy` only manages its data, timers, and movement/shooting primitives (`moveToward`, `shootAt`, `shootRing`); it contains zero branching logic about AI behaviour.
- **Open-Closed Principle:** Adding a new behaviour (such as `PatrolState`, `StunnedState`, or a fourth boss phase) only requires adding a new `EnemyState` implementation without modifying `Enemy` or unrelated states.
- **Easy Visual Debugging & Unit Testing:** Rendering `enemy.getState().name()` above every enemy makes runtime behaviour immediately visible on screen, and each state transition can be tested directly in `EnemyStateTest` without spinning up the Swing UI or full dungeon.

### Cost of Using State
- **More Classes and Indirection:** Seven small `ConcreteState` classes plus the `EnemyState` interface replace what could otherwise sit in a single file, and reading `Enemy.update()` requires jumping to the state implementations to see what happens.
- **Distributed Transitions:** Because concrete states call `enemy.setState(...)` themselves, the full transition graph is spread across multiple state classes rather than visible in one central table.
- **Output Buffering (`firedBullets`):** Because `EnemyState.update(...)` returns `void`, projectiles created by ranged states cannot be returned directly up the call chain and are instead buffered on `Enemy` and drained via `takeFiredBullets()`.

### Difference from the Strategy Pattern
Although State and Strategy share a similar class structure (a context delegating to a polymorphic interface), their **intent and control of transitions** differ:
- In **Strategy**, an external client configures the context with an algorithm (e.g., choosing a pathfinding or targeting algorithm from outside), and that algorithm typically stays fixed unless replaced externally.
- In **State**, the states represent stages of an internal lifecycle and **trigger transitions themselves** (`ChaseState` switches the `Enemy` to `AttackState` or `FleeState`, and `BossPhaseOneState` promotes the boss to `BossPhaseTwoState`) without `Game` or `Room` knowing which state comes next.
