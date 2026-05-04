# Dungeon KUrawler — Phase 1 Design Document

## 1. Project Overview

Dungeon KUrawler is a dungeon crawler game built for COMP 302 Software Engineering at Koç University. This document covers the **first iteration** of the project, which establishes the core game engine architecture: map design, persistence, gameplay initialization, hero movement, object interaction, inventory management, and item consumption.

No UI or rendering logic is implemented in this iteration. The focus is entirely on the **domain model**, **controller logic**, and **technical infrastructure** that all future features will build upon.

---

## 2. Architecture Overview

The codebase follows a **layered architecture** organized into three packages.

```
Controller/          → Orchestrates operations, receives user input
  ├── LevelEditor        (Design-mode controller)
  ├── PlayManager        (Play-mode controller)
  └── MovementManager    (Dedicated movement delegation)

Domain/              → Core game entities, pure business logic
  ├── GameObject         (Base class for all map objects)
  ├── Item, Obstacle, Chest, Storage, SearchableLocation
  ├── Character          (Base class for all characters)
  ├── Hero, Enemy, Knight, Sorcerer
  ├── Map, Tile, Inventory, Stats
  ├── Action             (Interface for object interactions)
  ├── GameObjectFactory  (Creates game objects)
  └── CharacterFactory   (Creates characters)

Technical/           → Infrastructure and configuration
  ├── PersistenceManager (JSON serialization / file I/O)
  └── GameConfig         (Centralized constants)
```

The dependency flow is strictly **Controller → Domain ← Technical**. The Domain layer has zero outward dependencies, which keeps it testable and portable. The Technical layer depends on Domain only through the factory and Map classes it needs for serialization.

---

## 3. Implemented System Operations

Each operation was derived from a UML interaction (sequence) diagram and implemented method-by-method.

**Diagram 1 — Design Map:** `LevelEditor.startDesign()` creates a Map through `GameObjectFactory`, initializes a 32×32 grid of empty Tiles. `placeObject(type, x, y)` creates the correct GameObject subclass via the factory and places it on the grid.

**Diagram 2 — Save Map:** `LevelEditor.requestSave()` delegates to `PersistenceManager.saveMap()`, which iterates every tile, serializes non-empty occupants into a JSON string (name, type, x, y), and writes to disk via `writeJson()`.

**Diagram 3 — Load Map:** `PlayManager.requestLoad(mapName)` delegates to `PersistenceManager.loadMap()`, which creates a fresh Map, reads the JSON file via `readJson()`, parses it with `GameObjectFactory.createObjects()`, and places all objects via `Map.placeItems()`.

**Diagram 4 — Randomly Place Items:** `LevelEditor.randomlyPlaceItems(count)` queries `Map.getEmptyTiles()`, asks the factory for random items via `createRandomItem(n)`, then assigns each item a random empty tile and places it individually.

**Diagram 5 — Start GamePlay:** `PlayManager.startGame(mapID)` calls `CharacterFactory.initializeCharacters()` to create the Hero with stats from the design doc, loads the map using the Diagram 3 sequence, places characters at random empty positions via `Map.placeCharacter()`, and calls `startGamePlay()`.

**Diagram 6 — Move Hero:** `PlayManager.moveHero(direction)` computes target coordinates, delegates to `MovementManager.move()`, which calls `Map.changePosition()`. The map validates bounds and blocks movement into Obstacles, Chests, and Storage objects while allowing the hero to walk over Items.

**Diagram 7 — Display:** `PlayManager.clickObject(x, y)` calls `Map.getType()` and `Map.getObject()` to retrieve the object, then calls `getInteractions()` to get its action list. The object is stored as `selectedObject` for subsequent operations.

**Diagram 8 — Pick an Item:** `PlayManager.takeItem(x, y)` retrieves the object from the map, verifies it is an Item, calls `Hero.placeInventory()` which delegates to `Inventory.addItem()`, and removes the item from the map on success.

**Diagram 9 — Open Container:** `PlayManager.clickOpen()` casts the previously selected object to Chest and calls `getItems()` to retrieve its contents.

**Diagram 10 — Eat Item:** `PlayManager.clickEat()` retrieves stats from the selected Item via `getStats()`, pipes them to `Hero.updateStats()` which adds each stat value to the hero's current stats, and removes the consumed item from inventory.

---

## 4. Dependency Analysis

### 4.1 Current Dependency Graph

```
PlayManager ──→ Map, Hero, CharacterFactory, GameObjectFactory,
                PersistenceManager, MovementManager, GameObject

LevelEditor ──→ Map, GameObjectFactory, PersistenceManager, Tile, GameObject

MovementManager ──→ Map, Character

PersistenceManager ──→ GameObjectFactory, Map, Tile, GameObject

GameObjectFactory ──→ Map, GameObject, Item, Obstacle, Chest, Storage

CharacterFactory ──→ Hero, Stats, GameConfig

Map ──→ Tile, GameObject, Character, Obstacle, Chest, Storage

Hero ──→ Inventory, Item, Stats
Inventory ──→ Item, GameConfig
Chest ──→ Item
Storage ──→ Item
SearchableLocation ──→ Item
Item ──→ Stats
Character ──→ Stats
GameObject ──→ Action
```

### 4.2 Dependency Risks for Future Iterations

**PlayManager is the highest-risk class.** It currently handles seven distinct responsibilities (load, start, move, display, take, open, eat) and will only grow as combat, enemy AI, spell casting, and equipment systems are added. Without intervention it will become a god class.

**Map.changePosition uses instanceof checks** (`Obstacle`, `Chest`, `Storage`) to decide what blocks movement. Every new blocking object type added in the future will require modifying this method, which violates the Open/Closed principle.

**GameObjectFactory.createObject uses a switch statement** over type strings. Adding a new object type (e.g., "door", "trap", "fountain") requires editing this switch block every time.

**PersistenceManager has no abstraction layer.** It directly reads/writes files and manually builds JSON strings. If the save format needs to change (e.g., to support versioning, or to include character stats), the serialization logic is tightly coupled to the current Map/GameObject structure.

### 4.3 What Will Not Break

**The Action interface** is well-isolated. New actions (WEAR, READ, BREAK, SEARCH, EQUIP, DISCARD) can be implemented as new classes without touching any existing code.

**The Character/Enemy hierarchy** is cleanly separated. Knight and Sorcerer extend Enemy with no coupling to the controller layer, so their AI behaviors can be added without structural changes.

**The Stats class** is a pure value object with no dependencies. Combat formulas, stat modifiers, and buff/debuff systems can all consume Stats objects without altering the class.

---

## 5. SOLID Principles Evaluation

### Single Responsibility Principle (SRP)

**Good compliance:**
- `Stats` — pure data holder, one reason to change
- `Tile` — knows its position and occupant, nothing else
- `Inventory` — manages a fixed-size item list
- `PersistenceManager` — only handles file I/O
- `MovementManager` — only handles position changes
- `GameConfig` — only holds constants

**Violations:**
- `PlayManager` handles seven distinct use cases. It should be decomposed as complexity grows. Consider extracting `CombatManager`, `InteractionManager`, and `SpawnManager` in later iterations.
- `Map` handles grid management, movement validation, object placement, and character placement. Movement validation (the instanceof blocking logic) should arguably live in a dedicated collision system.

### Open/Closed Principle (OCP)

**Good compliance:**
- `Action` interface — new actions can be added as new classes
- `GameObject` subclass hierarchy — new object types extend without modifying the base class
- `Character` subclass hierarchy — same pattern

**Violations:**
- `GameObjectFactory.createObject()` — the switch block must be edited for every new type. **Fix:** Use a registry pattern (`Map<String, Supplier<GameObject>>`) where types are registered at startup.
- `Map.changePosition()` — the instanceof chain must be edited for every new blocking type. **Fix:** Add a `boolean isPassable()` method to `GameObject` (defaulting to `true`, overridden to `false` in Obstacle, Chest, Storage). The map then checks `occupant.isPassable()` instead of instanceof.

### Liskov Substitution Principle (LSP)

**Good compliance across the board.** All subclasses properly extend their parents without breaking contracts. Item, Obstacle, Chest, Storage, and SearchableLocation can all be used wherever a GameObject is expected. Hero and Enemy can be used wherever a Character is expected. No method overrides narrow preconditions or widen postconditions.

### Interface Segregation Principle (ISP)

**Good compliance:**
- `Action` is minimal — only two methods (`getActionName`, `execute`)

**Room for improvement:**
- There are no other Interfaces. in the codebase. As the system grows, introducing `Interactable` (for objects with actions), `Passable` (for movement checks), `Serializable` (for save/load), and `Damageable` (for combat) would prevent classes from depending on methods they do not use.

### Dependency Inversion Principle (DIP)

**Violations:**
- `PlayManager` and `LevelEditor` directly instantiate concrete classes (`new GameObjectFactory()`, `new PersistenceManager(...)`, `new CharacterFactory()`) in their constructors. No abstraction layer exists between controllers and their dependencies.
- **Fix for later:** Introduce constructor injection. Define Interfaces. like `IGameObjectFactory`, `IPersistenceManager`, and inject them. This also makes unit testing with mocks possible without relying on the file system.

### Overall SOLID Score

| Principle | Rating | Notes |
|-----------|--------|-------|
| SRP | ⚠️ Partial | PlayManager and Map carry too many responsibilities |
| OCP | ⚠️ Partial | Action system is good; factory switch and instanceof chains are not |
| LSP | ✅ Good | All inheritance hierarchies are clean |
| ISP | ⚠️ Partial | Only one interface exists; more are needed |
| DIP | ❌ Weak | No abstractions, no injection, all concrete |

---

## 6. Building Future Iterations

### 6.1 Phase 2 Priorities (Combat & Enemies)

The combat system will require the most structural additions. Here is the recommended approach.

**Enemy AI** should live in a new `EnemyController` or `AIManager` class, not inside PlayManager. Knight needs pathfinding toward the hero (within 5-tile Euclidean range) and random wandering otherwise. Sorcerer needs projectile launching and teleportation on timers. Both need to be driven by a game loop timer.

**Combat calculations** should be a standalone `CombatManager` class that takes attacker Stats, weapon ATK, and defender Stats/DEF and returns damage dealt. This keeps the formula testable and reusable for both hero-attacks-enemy and enemy-attacks-hero flows.

**Projectiles** (arrows, spells, sorcerer attacks) need a `Projectile` class that extends GameObject with velocity, direction, and collision detection. The game loop ticks projectile positions each frame and checks for collisions with Characters and blocking objects.

**Weapon equipping** should use the existing Action system. Create an `EquipAction` class. Hero needs an `equippedWeapon` field. Only one weapon can be equipped at a time; equipping a new one unequips the current one. Weapons stay in inventory while equipped.

### 6.2 Phase 3 Priorities (UI & Game Loop)

The UI layer (JavaFX/Swing/libGDX) should only communicate through PlayManager and LevelEditor — never directly access Map or GameObject. This keeps the rendering layer swappable.

The game loop should be a timer-driven loop (e.g., JavaFX `AnimationTimer` or libGDX `render()`) that ticks every frame and handles input polling (arrow keys → `moveHero`), enemy AI updates, projectile movement, spawn timers (every 9 seconds), and rendering the grid.

### 6.3 Recommended Refactoring Sequence

This is the order in which the current codebase should be refactored, ideally before adding Phase 2 features.

**Step 1: Add `isPassable()` to GameObject.** Default returns `true`. Override to `false` in Obstacle, Chest, Storage. Replace the instanceof chain in `Map.changePosition()` with a single `occupant.isPassable()` check. This is a 10-minute change that prevents a growing problem.

**Step 2: Replace the factory switch with a registry.**

```java
public class GameObjectFactory {
    private Map<String, Supplier<GameObject>> registry = new HashMap<>();

    public GameObjectFactory() {
        registry.put("wall", Obstacle::new);
        registry.put("chest", Chest::new);
        registry.put("potion", Item::new);
        // ... register all types
    }

    public GameObject createObject(String type) {
        Supplier<GameObject> supplier = registry.getOrDefault(type, GameObject::new);
        GameObject obj = supplier.get();
        obj.setName(type);
        obj.setType(type);
        return obj;
    }
}
```

New types can now be added with a single `registry.put()` call, no switch modification needed.

**Step 3: Extract InteractionManager from PlayManager.** Move `clickObject`, `takeItem`, `clickOpen`, `clickEat`, and `selectedObject` into a dedicated `InteractionManager`. PlayManager delegates to it. This reduces PlayManager's responsibilities from seven to four (load, start, move, delegate interactions).

**Step 4: Introduce constructor injection.** Change PlayManager and LevelEditor constructors to accept their dependencies as parameters instead of instantiating them internally. This enables mock-based unit testing and makes the dependency graph explicit.

---

## 7. Test Coverage

The project includes **55 unit tests** across 9 test classes, one per interaction diagram.

| Test Class | Diagram | Tests | What It Verifies |
|---|---|---|---|
| DesignMapTest | 1 | 7 | Map creation, tile initialization, object placement by type |
| SaveMapTest | 2 | 4 | File creation, JSON content correctness, dimension serialization |
| LoadMapTest | 3 | 4 | File loading, object reconstruction, empty tile preservation, missing file handling |
| RandomlyPlaceItemsTest | 4 | 4 | Correct count, valid types, no overlaps, coordinate consistency |
| StartGamePlayTest | 5 | 5 | Hero stats, map loading, valid placement, no obstacle collision, empty inventory |
| MoveHeroTest | 6 | 8 | Four directions, wall blocking, chest blocking, item walkover, boundary check |
| DisplayTest | 7 | 6 | Type retrieval, object retrieval, action list, empty actions, out-of-bounds |
| PickItemTest | 8 | 5 | Inventory add, full inventory rejection, non-item rejection, empty tile, sequential picks |
| OpenContainerTest | 9 | 5 | Item retrieval, type verification, map placement, non-chest rejection |
| EatItemTest | 10 | 7 | HP/Mana/Energy increase, inventory removal, null safety, multi-stat, zero-stat |

### Running Tests

```bash
mvn clean test                              # Run all 55 tests
mvn test -Dtest=MoveHeroTest                # Run one class
mvn test -Dtest=EatItemTest#testEatFood     # Run one method
```

---

## 8. File Structure

```
src/
├── main/java/
│   ├── Controller/
│   │   ├── LevelEditor.java
│   │   ├── MovementManager.java
│   │   └── PlayManager.java
│   ├── Domain/
│   │   ├── Action.java
│   │   ├── Character.java
│   │   ├── CharacterFactory.java
│   │   ├── Chest.java
│   │   ├── Enemy.java
│   │   ├── GameObject.java
│   │   ├── GameObjectFactory.java
│   │   ├── Hero.java
│   │   ├── Inventory.java
│   │   ├── Item.java
│   │   ├── Knight.java
│   │   ├── Map.java
│   │   ├── Obstacle.java
│   │   ├── SearchableLocation.java
│   │   ├── Sorcerer.java
│   │   ├── Stats.java
│   │   ├── Storage.java
│   │   └── Tile.java
│   └── Technical/
│       ├── GameConfig.java
│       └── PersistenceManager.java
├── test/java/
│   ├── DesignMapTest.java
│   ├── DisplayTest.java
│   ├── EatItemTest.java
│   ├── LoadMapTest.java
│   ├── MoveHeroTest.java
│   ├── OpenContainerTest.java
│   ├── PickItemTest.java
│   ├── RandomlyPlaceItemsTest.java
│   ├── SaveMapTest.java
│   └── StartGamePlayTest.java
docs/
└── class_diagram.puml
pom.xml
```

---

## 9. Build & Run

**Prerequisites:** JDK 17+, Maven 3.8+

```bash
mvn compile          # Compile main sources
mvn test-compile     # Compile test sources
mvn test             # Run all tests
mvn clean package    # Full clean build
```