# Design Document — Honor of Kings IMS

## 1. Package Structure

```text
src/
├── Main.java                          # Entry point, console menu routing
├── model/                             # Domain entity classes (15 files)
│   ├── Person.java                    # Abstract superclass
│   ├── Player.java                    # Player entity extends Person
│   ├── Admin.java                     # Admin entity extends Person
│   ├── Hero.java                      # Hero entity with Cloneable
│   ├── Equipment.java                 # Equipment entity
│   ├── Team.java                      # Team entity
│   ├── MatchRecord.java              # Match record entity
│   ├── Performance.java              # Player single-match stats
│   ├── Skill.java                     # Skill entity
│   ├── Lingbao.java                   # Pet system, implements Interactable
│   ├── HeroType.java                  # Enum: TANK/WARRIOR/ASSASSIN/MAGE/MARKSMAN/SUPPORT
│   ├── EquipmentType.java             # Enum: ATTACK/DEFENSE/MAGIC/BOOTS/JUNGLE/SUPPORT
│   ├── MatchResult.java               # Enum: WIN/LOSE
│   ├── Searchable.java                # Generic interface<T>
│   └── Interactable.java             # Interface for interactive objects
├── service/                           # Business logic layer (3 files)
│   ├── GameDataManager.java           # Central in-memory data store + queries
│   ├── AuthenticationService.java     # Login authentication
│   └── FileStorageService.java        # File I/O persistence
└── util/                              # Utility / algorithm layer (4 files)
    ├── DataInitializer.java           # Initial dataset generator
    ├── CombatSimulator.java           # Turn-based battle engine
    ├── LeaderboardUtil.java           # Battle power ranking
    └── RecommendationEngine.java      # Hero & equipment recommendation
```

**Design principle**: Three-layer architecture — `model` holds data and behavior, `service` manages business logic and data access, `util` provides standalone algorithms. `Main.java` only handles I/O and menu routing; no business logic leaks into the View layer.

---

## 2. Class Design Decisions

### 2.1 Inheritance: `Person` → `Player` / `Admin`

**Decision**: Extract shared identity fields (`id`, `name`, `password`, `email`, `registrationDate`) into an abstract `Person` class rather than duplicating them in `Player` and `Admin`.

**Rationale**:
- Eliminates code duplication for authentication and identity management.
- `AuthenticationService` operates on `Person` references, supporting polymorphism.
- Future roles (e.g., `Moderator`) can extend `Person` without touching existing code.

### 2.2 Association: `Player` owns `Hero`, `Lingbao`, `Equipment`, `MatchRecord`

**Decision**: `Player` holds `List<Hero>`, `List<Equipment>`, `List<MatchRecord>`, and a `Lingbao` reference via composition (fields declared in `Player`, not inherited).

**Rationale**:
- Models the 1:N relationship: one player can own many heroes, but each hero copy belongs to one player.
- `Lingbao` is a 1:1 association — each player has exactly one pet.
- Equipment list is distinct from hero equipment: `Player.equipments` stores an inventory, while `Hero.equippedEquipments` stores equipped items.

### 2.3 Deep Copy in `Hero.clone()`

**Decision**: `Hero` implements `Cloneable` with a custom `clone()` that performs deep copies of both `List<Skill>` and `List<Equipment>`.

**Rationale**:
- Without deep copy, multiple players sharing the same hero would share the same skill/equipment references, causing mutations in one player to affect others.
- `DataInitializer` calls `.clone()` when assigning heroes to players, ensuring data isolation.
- Equipment objects are individually reconstructed via `new Equipment(...)` in the clone loop.

### 2.4 Interfaces: `Searchable<T>` and `Interactable`

**Searchable<T>**: A generic contract with three methods — `search(keyword)`, `findById(id)`, `filterByCriteria(criteria)`. Implemented by `GameDataManager` for type-safe player queries.

**Decision**: Use generics rather than `Object` or `List<?>`.

**Rationale**:
- The initial Architect Agent proposed `List<Object>`, which would require unsafe casting.
- `Searchable<Player>` ensures compile-time type checking — the compiler rejects attempts to search for non-Player types.
- Follows the course rubric requirement to demonstrate generics understanding.

**Interactable**: Defines three interaction methods — `interact(Player)`, `upgrade()`, `use()`. Implemented by `Lingbao`.

**Rationale**:
- Decouples the pet system from the console UI. `Main.java` calls `interact()/upgrade()/use()` polymorphically without knowing Lingbao internals.
- Allows future interactive objects (e.g., `Shop`, `QuestNPC`) to implement the same interface.

### 2.5 Collections: `HashMap` in `GameDataManager`

**Decision**: Use five `HashMap<String, T>` maps for O(1) entity lookup by ID.

**Rationale**:
- ID-based queries dominate the system (find player by ID, find hero by ID, etc.).
- `ArrayList` would require O(n) scans; `HashMap` reduces this to O(1).
- `HashSet` is used in `getCompatibleEquipments` for deduplication when collecting equipment recommendations.

### 2.6 CombatSimulator Design

**Decision**: Turn-based while-loop where two teams' top heroes alternate attacks until one hero's HP reaches zero.

**Key design points**:
- **Dodge (15%)**: `random.nextInt(100) < 15` → attack misses, no damage dealt.
- **Critical hit (25%)**: `random.nextInt(100) < 25` → damage multiplied by 2.
- **Equipment aggregation**: Total attack = base attack + sum of all equipped items' `attackBonus`. Total defense = base defense + sum of all equipped items' `defenseBonus`.
- **No draws**: After each attack, the defender's HP is checked. If ≤ 0, the loop breaks immediately with a definitive winner. This eliminates the non-canonical MOBA "draw" scenario present in the initial AI implementation.

### 2.7 RecommendationEngine Algorithm

**Hero Recommendation**: `score = pickRate × 0.4 + typeMatchBonus × 0.6`
- `pickRate` = percentage of matches where the hero appears (0–100).
- `typeMatchBonus` = 100 if the recommended hero's type matches one of the player's existing hero types, else 0.

**Equipment Recommendation**: Equipment sorted by global usage frequency, filtered to only show items compatible with the hero's type.

**Equipment Score Ranking**: `score = usageCount × 10 + attackBonus + defenseBonus`

### 2.8 FileStorageService Format

**Decision**: Use a structured pipe-delimited text format with section headers.

```
[EQUIPMENTS]
E001|Infinity Edge|ATTACK|70|0|2140
...
[HEROES]
H001|Arthur|WARRIOR|220|120|3200
...
```

**Rationale**:
- Human-readable for debugging.
- No external library dependency (pure `BufferedReader`/`BufferedWriter`).
- Deferred relationship resolution: all entities are created first, then cross-references (hero↔equipment, player↔hero, team↔member) are resolved via ID maps in a second pass.

---

## 3. Enums Design

| Enum | Values | Why these values |
|------|--------|-----------------|
| `HeroType` | TANK, WARRIOR, ASSASSIN, MAGE, MARKSMAN, SUPPORT | Maps to in-game Honor of Kings roles; determines equipment compatibility |
| `EquipmentType` | ATTACK, DEFENSE, MAGIC, BOOTS, JUNGLE, SUPPORT | Maps to game item categories; determines hero-type compatibility |
| `MatchResult` | WIN, LOSE | Binary outcome — draws are eliminated by CombatSimulator design |

**Equipment compatibility matrix**:

| HeroType | Compatible EquipmentType |
|----------|-------------------------|
| TANK | DEFENSE |
| WARRIOR | ATTACK, DEFENSE |
| ASSASSIN | ATTACK |
| MAGE | MAGIC |
| MARKSMAN | ATTACK, BOOTS |
| SUPPORT | SUPPORT, MAGIC |

---

## 4. Data Flow

### 4.1 Startup Flow
```text
Main.main()
  → FileStorageService.loadSystemData()     [if backup exists]
    → Parse sections → create objects → resolve relationships
  → DataInitializer.initData()              [fallback if no backup]
    → generateEquipments() → generateHeroes() → generatePlayers()
    → generateTeams() → generateMatchRecords()
  → Main.showMainMenu()
```

### 4.2 Player Lookup Flow
```text
Admin selects "1. Player Lookup"
  → Main reads keyword from Scanner
  → GameDataManager.search(keyword)         [Searchable<Player>]
    → Filter players HashMap by name/ID match
    → Return List<Player>
  → For each player:
    → GameDataManager.getPlayerTeam(player) [iterate teams to find membership]
    → GameDataManager.calculatePlayerWinRate(player) [stream matchRecords]
    → Display player info in console
```

### 4.3 Combat Simulation Flow
```text
Admin selects "3. Combat Simulation"
  → Main retrieves top 2 teams from GameDataManager
  → CombatSimulator.simulateMatch(team1, team2)
    → Select top battle-power hero from each team
    → Display equipment stats
    → while (h1.HP > 0 && h2.HP > 0):
      → Hero 1 attacks Hero 2 [dodge/crit checks]
      → if Hero 2 HP ≤ 0: break, Team 1 wins
      → Hero 2 attacks Hero 1 [dodge/crit checks]
      → if Hero 1 HP ≤ 0: break, Team 2 wins
    → Print combat report
```

### 4.4 Save/Load Flow
```text
Save:
  Admin selects "6. Save System Data to File"
  → FileStorageService.saveSystemData(manager)
    → Write [EQUIPMENTS] section
    → Write [HEROES] section with equipment IDs comma-separated
    → Write [PLAYERS] section with hero IDs comma-separated
    → Write [TEAMS] section with member IDs comma-separated
    → Write [MATCH_RECORDS] section

Load:
  Program starts → FileStorageService.loadSystemData(manager)
    → Read and parse each section
    → Phase 1: Create all entities without relationships
    → Phase 2: Resolve hero↔equipment links
    → Phase 3: Resolve player↔hero links
    → Phase 4: Resolve team↔member links
    → Phase 5: Resolve match↔team links
```

---

## 5. Key Design Trade-offs

| Trade-off | Decision | Why |
|-----------|----------|-----|
| In-memory vs. database | In-memory `HashMap` | Simplicity; no external dependency; sufficient for coursework scale |
| `clone()` vs. copy constructor | `clone()` with `Cloneable` | Demonstrates understanding of Java's built-in cloning mechanism |
| Plain-text passwords vs. hashing | Plain text | Coursework scope; noted as limitation in README |
| Console vs. GUI | Console | Core requirement; GUI is extra credit not attempted |
| `filterByCriteria` stub | Returns empty list | Method declared for interface completeness; actual filtering delegated to `search()` |
| `Player.equipments` / `matchRecords` not populated | Empty lists | Fields exist for UML completeness; actual data flows through `Hero.equippedEquipments` and `Team`-based match queries |

---

## 6. UML Class Diagram

The full UML class diagram is available at `docs/uml.png` (288 KB, PlantUML-generated). It shows:
- 16 domain classes + 3 enums + 2 interfaces
- Inheritance: `Person` ← `Player`, `Admin`
- Interface implementation: `Interactable` ← `Lingbao`; `Searchable<Player>` ← `GameDataManager`
- Associations: Player–Hero (1:N), Player–Lingbao (1:1), Team–Player (1:N), MatchRecord–Team (2:1), Hero–Equipment (1:N)
- Dependencies: Service/Util classes depend on GameDataManager
