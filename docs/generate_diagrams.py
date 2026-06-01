"""
Generates PlantUML diagram source files that reflect the actual implemented code.

Produces four .puml files inside docs/diagrams/:
  1. class_diagram.puml       — full class hierarchy with fields and methods
  2. package_diagram.puml     — package-level dependency graph
  3. domain_model.puml        — domain-concept relationships (no methods)
  4. sequence_diagrams.puml   — key system sequence diagrams (UC#5, #6, #7, #16, #17, #18, #19)

Run with:
    python3 docs/generate_diagrams.py

To render:
  - VS Code: install the "PlantUML" extension (jebbs.plantuml), open a .puml file, Alt+D
  - Online:  paste content into https://www.plantuml.com/plantuml/uml/
  - CLI:     java -jar plantuml.jar docs/diagrams/*.puml
"""

import os

BASE = os.path.dirname(os.path.abspath(__file__))
OUT  = os.path.join(BASE, "diagrams")
os.makedirs(OUT, exist_ok=True)

def write(filename, content):
    path = os.path.join(OUT, filename)
    with open(path, "w") as f:
        f.write(content)
    print(f"  Written: {path}")


# ═══════════════════════════════════════════════════════════════════════════
# 1. CLASS DIAGRAM
# ═══════════════════════════════════════════════════════════════════════════

CLASS_DIAGRAM = """\
@startuml class_diagram
title Dungeon KUrawler — Class Diagram (Final Implementation)
skinparam classAttributeIconSize 0
skinparam classFontSize 12
skinparam packageStyle rectangle
hide empty members

' ── Interfaces ──────────────────────────────────────────────────────────────

interface Targetable {
    +getInteractions() : List<Action>
    +addAction(Action) : void
}

interface Action {
    +getActionName() : String
    +canExecute(ActionContext) : boolean
    +execute(ActionContext) : void
}

interface Effect {
    +canApply(ActionContext) : boolean
    +apply(ActionContext) : void
}

interface AIStrategy {
    +updateAI(Enemy, World) : void
}

interface World {
    +getMap() : Map
    +getHero() : Hero
    +getEnemies() : List<Enemy>
    +getClones() : List<ShadowClone>
    +spawnEntity(Character) : void
    +removeEntity(Character) : void
    +moveCharacter(Character, double) : void
    +spawnHitbox(Hitbox) : void
    +getAllCharacters() : List<Character>
    +getHitboxes() : List<Hitbox>
    +getPursueTargets() : List<Character>
    +getCurrentMap() : Map
    +removeMapObject(int, int) : void
}

interface MotionObserver {
    +onHeroMotion(double, double, double) : void
}

interface Status {
    +tick(double, Character, World) : void
    +isExpired() : boolean
    +onExpire(Character, World) : void
}

' ── Action layer ────────────────────────────────────────────────────────────

class CompositeAction implements Action {
    -name : String
    -effects : List<Effect>
    +CompositeAction(String, List<Effect>)
    +getActionName() : String
    +canExecute(ActionContext) : boolean
    +execute(ActionContext) : void
}

class ActionContext {
    -target : Targetable
    -source : Character
    -world : World
    -clickX : double
    -clickY : double
    +getTarget() : Targetable
    +getSource() : Character
    +getWorld() : World
    +getClickX() : double
    +getClickY() : double
    +hasClickPosition() : boolean
}

class Actions <<utility>> {
    +{static} TAKE : Action
    +{static} EAT : Action
    +{static} EQUIP : Action
    +{static} EQUIP_ARMOR : Action
    +{static} EQUIP_RING : Action
    +{static} OPEN_CHEST : Action
    +{static} READ_SHADOW_SCROLL : Action
    +{static} UNEQUIP : Action
    +{static} DISCARD : Action
    +{static} DRINK_SPEED_POTION : Action
    +{static} HERO_ATTACK : Action
    +{static} SEARCH : Action
}

' ── Effect implementations ───────────────────────────────────────────────────

class AddToInventoryEffect implements Effect
class RemoveFromInventoryEffect implements Effect
class RemoveItemFromWorldEffect implements Effect
class RemoveItemFromAnywhereEffect implements Effect
class EnsureInInventoryEffect implements Effect
class EquipWeaponEffect implements Effect
class EquipArmorEffect implements Effect
class EquipRingEffect implements Effect
class UnequipEffect implements Effect
class ConsumeStatBonusEffect implements Effect
class DiscardEffect implements Effect
class OpenChestEffect implements Effect
class SpawnCloneEffect implements Effect
class AttackEffect implements Effect
class SearchEffect implements Effect
class SpeedBoostEffect implements Effect

' ── Character hierarchy ──────────────────────────────────────────────────────

abstract class Character implements Targetable {
    -id : int
    -stats : Stats
    -x : double
    -y : double
    -Vx : double
    -Vy : double
    -speed : double
    -statusContainer : StatusContainer
    -actions : List<Action>
    -facing : Direction
    +placeAtTile(int, int) : void
    +getTileX() : int
    +getTileY() : int
    +getStats() : Stats
    +getSpeed() : double
    +getVx() : double
    +getVy() : double
    +setVx(double) : void
    +setVy(double) : void
    +getFacing() : Direction
    +getStatusContainer() : StatusContainer
    +getInteractions() : List<Action>
    +addAction(Action) : void
}

class Hero extends Character {
    -inventory : Inventory
    -equippedWeapon : Weapon
    -equippedArmor : Armor
    -equippedRing : Ring
    -motionObservers : List<MotionObserver>
    -energyAccumulator : double
    -energy_drain_per_sec : double
    +placeInventory(Item) : boolean
    +updateStats(Stats) : boolean
    +removeFromInventory(Item) : boolean
    +addMotionObserver(MotionObserver) : void
    +removeMotionObserver(MotionObserver) : void
    +notifyMotion(double, double, double) : void
    +onTick(double) : void
    +getInventory() : Inventory
    +getEquippedWeapon() : Weapon
    +getEquippedArmor() : Armor
    +getEquippedRing() : Ring
}

class ShadowClone extends Character implements MotionObserver {
    -hero : Hero
    -world : World
    +ShadowClone(Hero, World)
    +onHeroMotion(double, double, double) : void
    +attach() : void
    +detach() : void
    +getHero() : Hero
}

class Enemy extends Character {
    -type : String
    -aiStrategy : AIStrategy
    +getType() : String
    +setAIStrategy(AIStrategy) : void
    +updateAI(World) : void
}

class Knight extends Enemy
class Sorcerer extends Enemy

class KnightMeleeStrategy implements AIStrategy
class SorcererStrategy implements AIStrategy

' ── Stats ────────────────────────────────────────────────────────────────────

class Stats {
    -hp : int
    -mana : int
    -str : int
    -def : int
    -energy : int
    +get(StatType) : int
    +set(StatType, int) : void
    +modifyBy(StatType, int) : void
}

enum StatType {
    HP
    MANA
    STR
    DEF
    ENERGY
}

' ── Status layer ─────────────────────────────────────────────────────────────

class StatusContainer {
    -statuses : List<Status>
    +add(Status) : void
    +tickAll(double, Character, World) : void
    +getStatus(Class<T>) : Optional<T>
    +hasStatus(Class) : boolean
}

class LifetimeStatus implements Status {
    -timeRemaining : double
    +LifetimeStatus(double)
    +tick(double, Character, World) : void
    +isExpired() : boolean
    +onExpire(Character, World) : void
}

class AttackCooldownStatus implements Status
class SpeedBoostStatus implements Status

' ── GameObject hierarchy ─────────────────────────────────────────────────────

class GameObject implements Targetable {
    -name : String
    -type : String
    -x : int
    -y : int
    -actions : List<Action>
    +getInteractions() : List<Action>
    +addAction(Action) : void
    +removeAction(Action) : void
    +getName() : String
    +getType() : String
    +getTileX() : int
    +getTileY() : int
}

abstract class Item extends GameObject
abstract class Weapon extends Item {
    -atk : int
    -cooldownSeconds : double
    +getAtk() : int
    +getCooldownSeconds() : double
    +{abstract} createAttackHitbox(Character, double, double) : Hitbox
}

class MeleeWeapon extends Weapon {
    -arcRadius : double
    -arcHalfAngleDeg : double
    +createAttackHitbox(Character, double, double) : Hitbox
}

class RangedWeapon extends Weapon {
    -projectileSpeed : double
    -maxRangePx : double
    +createAttackHitbox(Character, double, double) : Hitbox
}

class ThrustWeapon extends Weapon {
    +createAttackHitbox(Character, double, double) : Hitbox
}

class Armor extends Item {
    -defBonus : int
    +getDefBonus() : int
}

class Ring extends Item {
    -strBonus : int
    -defBonus : int
    +getStrBonus() : int
    +getDefBonus() : int
}

class Consumable extends Item {
    -restoreStats : Stats
    +getRestoreStats() : Stats
}

class Scroll extends Item
class Key extends Item {
    -unlocks : String
    +getUnlocks() : String
}
class GenericItem extends Item
class Obstacle extends GameObject

class Chest extends GameObject {
    -items : List<Item>
    -lockId : String
    -open : boolean
    +getItems() : List<Item>
    +getLockId() : String
    +isLocked() : boolean
    +isOpen() : boolean
    +requestView() : void
}

class SearchableLocation extends GameObject {
    -items : List<Item>
    -searched : boolean
    +getItems() : List<Item>
    +isSearched() : boolean
    +requestView() : void
}

class Inventory {
    -size : int
    -items : List<Item>
    +addItem(Item) : boolean
    +removeItem(Item) : boolean
    +isFull() : boolean
    +isEmpty() : boolean
    +getItem(int) : Item
}

' ── World / Map ──────────────────────────────────────────────────────────────

class Map {
    -width : int
    -height : int
    -grid : GameObject[][]
    +addObject(GameObject) : void
    +getObject(int, int) : GameObject
    +removeObject(int, int) : void
    +isWalkable(int, int) : boolean
    +getEmptyTiles() : List<int[]>
    +{static} pixelToTile(double) : int
    +{static} tileToPixelCenter(int) : double
}

' ── Controller layer ─────────────────────────────────────────────────────────

class PlayManager implements World {
    -currentMap : Map
    -hero : Hero
    -enemies : List<Enemy>
    -clones : List<ShadowClone>
    -hitboxes : List<Hitbox>
    -movementManager : MovementManager
    -enemySpawner : EnemySpawner
    +loadGame(Map, Hero) : void
    +startGame(String) : void
    +moveHero(double) : void
    +updateEnemies(double) : void
    +clickObject(int, int) : ClickResult
    +heroAttackToward(int, int) : void
    +clickInventoryItem(int) : ClickResult
    +spawnEntity(Character) : void
    +removeEntity(Character) : void
    +moveCharacter(Character, double) : void
    +spawnHitbox(Hitbox) : void
}

class GameManager {
    -playManager : PlayManager
    -statusTickSystem : StatusTickSystem
    -screenManager : ScreenManager
    -levelEditor : LevelEditor
    +startGame() : void
    +saveGame(String) : void
    +loadGame(String) : void
    +mouseClicked(int, int) : ClickResult
    +keyPressed(int) : void
    +tick() : void
}

' ── Persistence layer ────────────────────────────────────────────────────────

class PersistenceManager {
    +saveMap(Map, String) : void
    +loadMap(String) : Map
    +saveGame(Map, Hero, String) : void
    +loadGame(String) : SaveData
    +listGameSaves() : List<String>
    +listMapDesigns() : List<String>
}

' ── Factories ────────────────────────────────────────────────────────────────

class GameObjectFactory {
    +createMap() : Map
    +createObject(String) : GameObject
    +lockChestWithKey(Chest) : Key
    +createRandomItem(int) : List<GameObject>
}

class CharacterFactory {
    +createEnemy() : Enemy
    +initializeCharacters() : List<Character>
}

' ── Relationships ─────────────────────────────────────────────────────────────

' Action
CompositeAction "1" *-- "1..*" Effect : effects

' Character hierarchy (extends handled by declarations above)
Hero "1" o-- "0..*" MotionObserver : motionObservers
Enemy "1" --> "1" AIStrategy

' Stats / Status
Character "1" *-- "1" Stats
Character "1" *-- "1" StatusContainer
StatusContainer "1" o-- "0..*" Status

' Hero equipment / inventory
Hero "1" *-- "1" Inventory
Hero "1" --> "0..1" Weapon : equippedWeapon
Hero "1" --> "0..1" Armor  : equippedArmor
Hero "1" --> "0..1" Ring   : equippedRing
Inventory "1" o-- "0..8" Item

' ShadowClone
ShadowClone --> Hero
ShadowClone --> World

' World / Map
PlayManager "1" *-- "1" Map
PlayManager "1" *-- "1" Hero
PlayManager "1" o-- "0..5" Enemy
PlayManager "1" o-- "0..*" ShadowClone
Map "1" *-- "0..*" GameObject

' Controller
GameManager "1" *-- "1" PlayManager
GameManager "1" *-- "1" PersistenceManager

' Persistence
PersistenceManager ..> Map  : builds/serialises
PersistenceManager ..> Hero : builds/serialises

' Factories
GameObjectFactory ..> GameObject : creates
GameObjectFactory ..> Map        : creates
CharacterFactory  ..> Enemy      : creates
CharacterFactory  ..> Hero       : creates

@enduml
"""

# ═══════════════════════════════════════════════════════════════════════════
# 2. PACKAGE DIAGRAM
# ═══════════════════════════════════════════════════════════════════════════

PACKAGE_DIAGRAM = """\
@startuml package_diagram
title Dungeon KUrawler — Package Diagram (Final Implementation)
skinparam packageStyle rectangle
skinparam ArrowColor #555555
skinparam PackageBorderColor #555555

package "UI" #cfe2f3 {
    [Screens]
    [renderers]
    [hitboxrenderers]
    [managers]
}

package "controller" #cfe2f3 {
    [GameManager]
    [PlayManager]
    [MovementManager]
    [EnemySpawner]
    [HitboxCollisionSystem]
    [InputHandler]
    [LevelEditor]
    [StatusTickSystem]
}

package "domain.action" #dce6f1 {
    [Action]
    [CompositeAction]
    [ActionContext]
    [Actions]
    [ClickResult]
}

package "domain.action.effects" #dce6f1 {
    [Effect]
    [16 Effect implementations]
}

package "domain.character" #e2efda {
    [Character]
    [Hero]
    [ShadowClone]
    [Stats]
    [StatType]
}

package "domain.character.enemy" #e2efda {
    [Enemy]
    [Knight]
    [Sorcerer]
}

package "domain.character.enemy.ai" #e2efda {
    [AIStrategy]
    [KnightMeleeStrategy]
    [SorcererStrategy]
}

package "domain.combat" #fce4d6 {
    [Hitbox]
    [DamageCalculator]
    [HitboxShape]
    [HitboxMotion]
    [HitPolicy]
}

package "domain.gameobjects" #fff2cc {
    [GameObject]
    [Item]
    [Weapon / Armor / Ring]
    [Consumable / Scroll / Key]
    [Chest / SearchableLocation]
    [Inventory]
}

package "domain.world" #f4ccff {
    [World interface]
    [Map]
    [GameState]
    [Targetable]
}

package "domain.motion" #f4ccff {
    [MotionObserver]
}

package "domain.status" #ffe6cc {
    [Status]
    [LifetimeStatus]
    [AttackCooldownStatus]
    [SpeedBoostStatus]
    [StatusContainer]
}

package "persistance" #ffd966 {
    [PersistenceManager]
    [SaveDTOs]
}

package "factory" #ffd966 {
    [GameObjectFactory]
    [CharacterFactory]
}

package "config" #dddddd {
    [GameConfig]
    [InventoryLayout]
}

' ── Dependencies ──────────────────────────────────────────────────────────

[UI]           --> [controller]
[UI]           --> [domain.action]
[UI]           --> [domain.character]
[UI]           --> [domain.gameobjects]

[controller]   --> [domain.action]
[controller]   --> [domain.character]
[controller]   --> [domain.character.enemy]
[controller]   --> [domain.gameobjects]
[controller]   --> [domain.world]
[controller]   --> [domain.combat]
[controller]   --> [persistance]
[controller]   --> [factory]
[controller]   --> [domain.status]
[controller]   --> [config]

[domain.action]         --> [domain.character]
[domain.action]         --> [domain.world]
[domain.action]         --> [domain.gameobjects]
[domain.action]         --> [domain.combat]

[domain.action.effects] --> [domain.action]
[domain.action.effects] --> [domain.character]
[domain.action.effects] --> [domain.gameobjects]
[domain.action.effects] --> [domain.world]
[domain.action.effects] --> [domain.combat]
[domain.action.effects] --> [domain.status]

[domain.character]      --> [domain.gameobjects]
[domain.character]      --> [domain.status]
[domain.character]      --> [domain.motion]
[domain.character]      --> [domain.action]
[domain.character]      --> [domain.world]

[domain.character.enemy] --> [domain.character.enemy.ai]
[domain.character.enemy] --> [domain.character]
[domain.character.enemy] --> [domain.world]

[domain.character.enemy.ai] --> [domain.character.enemy]
[domain.character.enemy.ai] --> [domain.world]

[domain.combat]         --> [domain.character]
[domain.combat]         --> [domain.gameobjects]
[domain.combat]         --> [domain.world]

[domain.gameobjects]    --> [domain.action]
[domain.gameobjects]    --> [domain.character]

[domain.status]         --> [domain.character]
[domain.status]         --> [domain.world]

[persistance]           --> [domain.gameobjects]
[persistance]           --> [domain.character]
[persistance]           --> [domain.world]
[persistance]           --> [factory]

[factory]               --> [domain.gameobjects]
[factory]               --> [domain.character]
[factory]               --> [domain.action]
[factory]               --> [domain.world]

[domain.motion]         ..> [domain.character]

@enduml
"""

# ═══════════════════════════════════════════════════════════════════════════
# 3. DOMAIN MODEL
# ═══════════════════════════════════════════════════════════════════════════

DOMAIN_MODEL = """\
@startuml domain_model
title Dungeon KUrawler — Domain Model (Final Implementation)
skinparam classAttributeIconSize 0
skinparam classFontSize 12
hide empty methods

class Hero {
    hp : int
    mana : int
    str : int
    def : int
    energy : int
    tileX : int
    tileY : int
}

class ShadowClone {
    lifetime : 7 seconds
    mirrors hero motion inverted
}

class Enemy {
    type : String
    hp : int
    str : int
    def : int
}

class Knight {
    pursues hero within 5 tiles
    melee attack
}

class Sorcerer {
    teleports every 7s
    projectile every 5s
}

class Inventory {
    size : 8 slots
}

class Item {
    name : String
    type : String
}

class Weapon {
    atk : int
    cooldown : double
}

class MeleeWeapon
class RangedWeapon
class ThrustWeapon

class Armor {
    defBonus : int
}

class Ring {
    strBonus : int
    defBonus : int
}

class Consumable {
    restores hp/mana/energy
}

class Scroll {
    single-use
}

class Key {
    unlocks : lockId
}

class Chest {
    lockId : String
    open : boolean
}

class SearchableLocation {
    searched : boolean
    may contain hidden item
}

class Map {
    width : int
    height : int
    grid of tiles
}

class SaveFile {
    saveName : String
    savedAt : UTC timestamp
    full game snapshot
}

class Action {
    name : String
    all-or-nothing precondition check
}

class Effect {
    atomic state change
    reusable across actions
}

' ── Hero relationships ─────────────────────────────────────────────────────
Hero "1" *-- "1"     Inventory           : carries
Hero "1" --> "0..1"  Weapon              : equips
Hero "1" --> "0..1"  Armor               : equips
Hero "1" --> "0..1"  Ring                : equips
Hero "1" --> "0..*"  ShadowClone         : observes via MotionObserver
Inventory "1" o-- "0..8" Item            : holds

' ── Enemy hierarchy ───────────────────────────────────────────────────────
Enemy <|-- Knight
Enemy <|-- Sorcerer

' ── Item hierarchy ────────────────────────────────────────────────────────
Item <|-- Weapon
Item <|-- Armor
Item <|-- Ring
Item <|-- Consumable
Item <|-- Scroll
Item <|-- Key
Weapon <|-- MeleeWeapon
Weapon <|-- RangedWeapon
Weapon <|-- ThrustWeapon

' ── Map contents ──────────────────────────────────────────────────────────
Map "1" *-- "0..*" Chest              : placed on
Map "1" *-- "0..*" SearchableLocation : placed on
Map "1" *-- "0..*" Item               : placed on
Map "1" *-- "1"    Hero               : contains
Map "1" *-- "0..5" Enemy              : contains
Map "1" *-- "0..*" ShadowClone        : contains

' ── Chest and Key ─────────────────────────────────────────────────────────
Key "1" --> "1" Chest                 : unlocks
Chest "1" o-- "0..*" Item             : contains
SearchableLocation "1" o-- "0..1" Item : hides

' ── Action–Effect ─────────────────────────────────────────────────────────
Action "1" *-- "1..*" Effect          : composed of
Hero               ..> Action         : invokes
Item               "1" o-- "1..*" Action  : exposes
Chest              "1" o-- "1..*" Action  : exposes
SearchableLocation "1" o-- "1..*" Action  : exposes

' ── Persistence ───────────────────────────────────────────────────────────
SaveFile ..> Map  : snapshots
SaveFile ..> Hero : snapshots

@enduml
"""

# ═══════════════════════════════════════════════════════════════════════════
# 4. SEQUENCE DIAGRAMS
# ═══════════════════════════════════════════════════════════════════════════

SEQUENCE_DIAGRAMS = """\
@startuml ssd_uc5_start_gameplay
title SSD UC#5: Start Gameplay
skinparam sequenceMessageAlign center

actor Player
participant "MainMenuScreen" as UI
participant "GameManager" as GM
participant "PlayManager" as PM
participant "GameObjectFactory\\nCharacterFactory" as Factory
participant "Map" as Map

Player -> UI    : click "Start Game"
UI     -> GM    : startGame()
GM     -> PM    : startGame(mapName)
PM     -> Factory : createMap()
Factory --> PM  : map
PM     -> Factory : createRandomItem(5)
Factory --> PM  : items[]
PM     -> Map   : placeItems(items)
PM     -> Factory : initializeCharacters()
Factory --> PM  : hero
PM     -> Map   : placeCharacter([hero])
PM     -> PM    : fillEmptyContainers(map)
GM     -> GM    : startLoop()
GM     --> UI   : game ticking
UI     --> Player : GameScreen displayed

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc6_move_hero
title SSD UC#6: Move Hero
skinparam sequenceMessageAlign center

actor Player
participant "GameScreen / InputHandler" as UI
participant "GameManager" as GM
participant "PlayManager" as PM
participant "MovementManager" as MM
participant "Hero" as Hero

Player -> UI    : press arrow key
UI     -> GM    : keyPressed(keyCode)
GM     -> PM    : handleInput(pressedKeys)
GM     -> PM    : moveHero(deltaTime)
PM     -> Hero  : notifyMotion(Vx, Vy, deltaTime)
Hero   -> Hero  : notify MotionObservers (if any)
PM     -> MM    : moveCharacter(hero, deltaTime)
MM     -> MM    : resolve collision
MM     -> Hero  : setX / setY
PM     -> Hero  : onTick(deltaTime)  [energy drain]
GM     --> UI   : repaint
UI     --> Player : hero position updated

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc7_pick_up_item
title SSD UC#7: Pick Up Item
skinparam sequenceMessageAlign center

actor Player
participant "GameScreen" as UI
participant "GameManager" as GM
participant "PlayManager" as PM
participant "Inventory" as Inv

Player -> UI  : right-click item on map
UI     -> GM  : mouseClicked(x, y)
GM     -> PM  : clickObject(x, y)
PM     -> PM  : isWithinInteractionRange(tileX, tileY)
PM     --> GM : ClickResult(item, [TAKE, EAT, DISCARD, ...])
GM     --> UI : show action menu
Player -> UI  : select "Take <item>"
UI     -> GM  : action.execute(ctx)
GM     -> PM  : Actions.TAKE.execute(ctx)
note over PM  : AddToInventoryEffect.apply()
PM     -> Inv : addItem(item)
note over PM  : RemoveItemFromWorldEffect.apply()
PM     -> PM  : removeMapObject(tileX, tileY)
GM     --> UI : repaint
UI     --> Player : item in inventory

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc16_spawn_shadow_clone
title SSD UC#16: Spawn Shadow Clone
skinparam sequenceMessageAlign center

actor Player
participant "ActionMenuPresenter" as UI
participant "GameManager" as GM
participant "PlayManager" as PM
participant "SpawnCloneEffect" as SE
participant "ShadowClone" as Clone
participant "Hero" as Hero

Player -> UI  : select "Read Shadow Scroll"
UI     -> GM  : Actions.READ_SHADOW_SCROLL.execute(ctx)
note over GM  : CompositeAction.canExecute()
GM     -> SE  : canApply(ctx)  [energy + adjacent tile]
SE     --> GM : true
GM     -> SE  : apply(ctx)
SE     -> Clone : new ShadowClone(hero, world)
SE     -> Clone : placeAtTile(tx, ty)
SE     -> Clone : statusContainer.add(LifetimeStatus(7s))
SE     -> PM  : spawnEntity(clone)
PM     -> PM  : clones.add(clone)
SE     -> Clone : attach()
Clone  -> Hero : addMotionObserver(this)
note over GM  : RemoveFromInventoryEffect removes scroll
GM     --> UI : repaint
UI     --> Player : clone visible on map

...7 seconds later...

PM     -> Clone : statusContainer.tickAll(deltaTime)
Clone  -> PM  : LifetimeStatus.onExpire() -> removeEntity(clone)
PM     -> PM  : clones.remove(clone)
Clone  -> Clone : detach()
Clone  -> Hero : removeMotionObserver(this)

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc17_shadow_clone_movement
title SSD UC#17: Shadow Clone Movement
skinparam sequenceMessageAlign center

actor Player
participant "PlayManager" as PM
participant "Hero" as Hero
participant "ShadowClone" as Clone
participant "MovementManager" as MM

Player -> PM   : moveHero(deltaTime)  [arrow key held]
PM     -> Hero : notifyMotion(Vx, Vy, deltaTime)
loop for each MotionObserver
    Hero   -> Clone : onHeroMotion(Vx, Vy, deltaTime)
    Clone  -> Clone : setVx(-Vx), setVy(-Vy)
    Clone  -> MM    : World.moveCharacter(clone, deltaTime)
    MM     -> MM    : resolve collision independently
    MM     -> Clone : setX / setY
end
PM     --> PM  : hero and clone positions updated

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc18_save_game
title SSD UC#18: Save Gameplay Session
skinparam sequenceMessageAlign center

actor Player
participant "GameScreen\\n(Pause Menu)" as UI
participant "GameManager" as GM
participant "PersistenceManager" as PERSIST
participant "File System" as Disk

Player -> UI     : pause → "Save Game"
UI     -> GM     : saveGame(saveName)
GM     -> PERSIST : saveGame(map, hero, saveName)
PERSIST -> PERSIST : toMapDTO(map)
PERSIST -> PERSIST : toHeroDTO(hero)
PERSIST -> PERSIST : build SaveFileDTO + UTC timestamp
PERSIST -> PERSIST : gson.toJson(saveFileDTO)
PERSIST -> Disk  : write JSON to saves/saveName.json
Disk    --> PERSIST : success
PERSIST --> GM   : done
GM      --> UI   : "Game Saved Successfully"
UI      --> Player : confirmation displayed

@enduml

' ─────────────────────────────────────────────────────────────────────────

@startuml ssd_uc19_load_game
title SSD UC#19: Load Gameplay Session
skinparam sequenceMessageAlign center

actor Player
participant "MainMenuScreen\\nLoadGameScreen" as UI
participant "GameManager" as GM
participant "PersistenceManager" as PERSIST
participant "PlayManager" as PM
participant "File System" as Disk

Player  -> UI      : "Load Game"
UI      -> PERSIST : listGameSaves()
PERSIST -> Disk    : scan saves/ directory
Disk    --> PERSIST : [save1.json, save2.json, ...]
PERSIST --> UI     : list of save names + timestamps
UI      --> Player : display save list
Player  -> UI      : select save file
UI      -> GM      : loadGame(filePath)
GM      -> PERSIST : loadGame(filePath)
PERSIST -> Disk    : read JSON file
Disk    --> PERSIST : JSON string
PERSIST -> PERSIST : gson.fromJson → SaveFileDTO
PERSIST -> PERSIST : rebuildMapFromDTO()
PERSIST -> PERSIST : buildHero(heroDTO)
PERSIST --> GM     : SaveData(map, hero)
GM      -> PM      : loadGame(map, hero)
PM      -> PM      : startGameWithMap(map)
GM      -> GM      : startLoop()
GM      --> UI     : switch to GameScreen
UI      --> Player : game resumed at saved state

@enduml
"""

# ═══════════════════════════════════════════════════════════════════════════
# Write files
# ═══════════════════════════════════════════════════════════════════════════
print("Generating PlantUML diagram files...")
write("class_diagram.puml",     CLASS_DIAGRAM)
write("package_diagram.puml",   PACKAGE_DIAGRAM)
write("domain_model.puml",      DOMAIN_MODEL)
write("sequence_diagrams.puml", SEQUENCE_DIAGRAMS)
print("\nDone. Files are in docs/diagrams/")
print("\nTo render:")
print("  VS Code : install 'PlantUML' extension (jebbs.plantuml), open .puml, press Alt+D")
print("  Online  : paste content into https://www.plantuml.com/plantuml/uml/")
print("  CLI     : java -jar plantuml.jar docs/diagrams/*.puml")
