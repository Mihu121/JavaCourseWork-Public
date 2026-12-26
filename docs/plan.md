# Project Plan - Honor of Kings AI-Assisted Information Management System

## 1. Project Goal
The goal of this project is to design and implement a Java OOP Information Management System for Honor of Kings. The system provides core functionalities (player, team, and hero lookups, leaderboards, data management) via a console interface. To demonstrate advanced logic, it also features a text-based Combat Simulator and a custom "Lingbao" (Pet) progression system.

## 2. Requirement Analysis
- **Core Queries**: Player Lookup, Team Overview, Hero Details, Equipment Statistics.
- **Match History & Leaderboard**: Track recent matches and rank players by win rate/level.
- **Data Management & Auth**: Role-based access control (Admin manages all data; Player views/edits own data).
- **[Extra Credit 10.1] Combat Simulation**: A turn-based text simulator that calculates damage, critical hits, dodges, and match results based on hero stats and equipment.
- **[Creative Feature] Lingbao (Pet) System**: A custom text-based progression system. Players interact with their Lingbao to gain Growth Value. Milestones unlock console text cosmetics (e.g., 3000: accessories), mini-games (e.g., text bubble-popping), and combat buffs (e.g., 18000: +50 Hero Proficiency post-match).

## 3. Java Concepts Used
- **Inheritance**: `Person` as an abstract superclass extended by `Player` and `Admin`.
- **Association & Aggregation**: `Team` contains `Player`s; `Player` owns `Hero`es and a `Lingbao`.
- **Polymorphism & Interfaces**: Custom interface `Interactable` (implemented by Lingbao) and generic interface `Searchable<T>`.
- **Collections**: `ArrayList` for managing match histories and hero rosters; `HashMap` for fast ID-based lookups.
- **Exception Handling**: Try-catch blocks for invalid console inputs and boundary checks for the combat simulator.
- **Random Number Generation**: Utilized in both Combat Simulation (crit/dodge chances) and Lingbao daily interactions.

## 4. Class Design
### Core Data Models
- **Person (Abstract)**: Base user properties (`private String id`, `private String name`, `private String password`, `private String email`, `private Date registrationDate`).
- **Player (extends Person)**: Special fields (`private int level`, `private int experience`, `private int gold`, `private int battlePower`, `private List<Hero> heroes`, `private Lingbao lingbao`, `private List<Equipment> equipments`, `private List<MatchRecord> matchRecords`).
- **Admin (extends Person)**: High-level management (`private String adminLevel`, `private List<String> permissions`).
- **Hero**: `private String heroId`, `private String name`, `private HeroType type`, `private int attack`, `private int defense`, `private int health`, `private List<Skill> skills`, `private List<Equipment> equippedEquipments`.
- **Equipment**: `private String equipmentId`, `private String name`, `private EquipmentType type`, `private int attackBonus`, `private int defenseBonus`, `private int price`.
- **Team**: `private String teamId`, `private String name`, `private List<Player> members`, `private Player captain`.
- **MatchRecord**: `private String recordId`, `private Date matchTime`, `private Team team1`, `private Team team2`, `private Team winner`, `private Map<Player, Performance> playerPerformances`.
- **Lingbao (implements Interactable)**: Custom pet logic with specific fields (`private String lingbaoId`, `private String name`, `private int level`, `private int affection`, `private int growthValue`, `private int dailyTriggerCount`).
- **CombatSimulator**: Processes turn-based match interactions using `Team` inputs.

### Core Enums
- `HeroType`: TANK, WARRIOR, ASSASSIN, MAGE, MARKSMAN, SUPPORT
- `MatchResult`: WIN, LOSE
- `EquipmentType`: ATTACK, DEFENSE, MAGIC, BOOTS, JUNGLE, SUPPORT

### Decoupled Service Tier
- **GameDataManager**: Handles global collection maps (`Map<String, Player> players`, etc.) and basic CRUD updates to prevent a monolithic Main class architecture.
- **AuthenticationService**: Directs login routing, authentication check, and session privileges for Player vs. Admin users.

## 5. UML Draft
```text
+----------------+        +-------------------+       +------------------+
|   Person       |<>------|   Player          |<>-----|   Lingbao        |
| -id: String    |        | -level: int       |       | -growthValue: int|
| -name: String  |        | -experience: int  |       | -dailyTrigger...|
| -password: Str |        | -gold: int        |       | -implements      |
| -email: String |        | -battlePower: int |       |   Interactable   |
| -registrationD|        | -heroes: List<Hero>|       +------------------+
|   ate: Date    |        | -lingbao: Lingbao |<>-----+
+----------------+        | -equipments: List<|       | -skills: List<Skill>|
        ^                 |   Equipment>     |       +------------------+
        |                 | -matchRecords: List|       
        |                 |   MatchRecord>   |       
        |                 +-------------------+       
        |                          ^                  
        |                          |                  
+----------------+        +-------------------+       
|   Admin        |<>------|   Team            |       
| -adminLevel: String|    | -teamId: String   |       
| -permissions: List<String>| -name: String   |       
+----------------+        | -members: List<Player>|    
                          | -captain: Player |       
                          +-------------------+       
                                 ^                  
                                 |                  
+----------------+        +-------------------+       
|   Hero         |        |   Equipment       |       
| -heroId: String|        | -equipmentId: String|     
| -name: String  |        | -name: String     |       
| -type: HeroType|        | -type: EquipmentType|    
| -attack: int   |        | -attackBonus: int |       
| -defense: int  |        | -defenseBonus: int|       
| -health: int   |        | -price: int       |       
| -skills: List<Skill>|   +-------------------+       
| -equippedEquipments: List<Equipment>|                      
+----------------+                                    
                                                    
+----------------+        +-------------------+       
|   MatchRecord  |<>------|   Skill           |       
| -recordId: String|     | -skillId: String  |       
| -matchTime: Date|      | -name: String     |       
| -team1: Team   |       | -description: String|     
| -team2: Team   |       +-------------------+       
| -winner: Team  |                                    
| -playerPerformances: Map<Player, Performance>|       
+----------------+                                    
                                                    
+----------------+        +-------------------+       
|   CombatSimulator |     |   Performance     |       
| -team1: Team   |        | -kills: int      |       
| -team2: Team   |        | -deaths: int     |       
| -heroStatuses: Map<Hero, CombatStatus>|  | -assists: int |       
+----------------+        +-------------------+       

+----------------+        +-------------------+
|   Searchable<T>|        |   Interactable    |
| +search(keyword)|       | +interact(Player) |
| +findById(id)  |       | +upgrade()        |
| +filterByCriteria(criteria)| +use()        |
+----------------+        +-------------------+

+----------------+        +-------------------+
|   GameDataManager |     |   AuthenticationService |
| -players: Map<String, Player>| -dataManager: GameDataManager |
| -heroes: Map<String, Hero>| +loginPlayer() |
| -equipments: Map<String, Equipment>| +loginAdmin() |
| -teams: Map<String, Team>| |
| -matchRecords: Map<String, MatchRecord>| |
+----------------+        +-------------------+
```

## 6. Data Design
Initial mocked dataset will strictly meet requirements: 3 Teams, 15 Players, 15 Heroes, 20 Equipment items, and 10 Match Records. Data will be initialized via a `DataInitializer` utility class to ensure the system is testable immediately.

## 7. AI Usage Plan
- **Architect Agent**: Will be used to refine the UML draft and ensure standard OOP principles are strictly followed.
- **Implementation Agent**: Will assist specifically with the complex math logic in `CombatSimulator` and the sorting algorithms for the Leaderboard.
- **Testing/Reviewer Agent**: Will be used to review code for potential NullPointerExceptions and validate Combat Simulator boundary conditions.

## 8. Prompt Strategy
Prompts will follow Appendix B guidelines (e.g., providing existing class context rather than asking "write my project"). AI outputs will be scrutinized for logic flaws, and any accepted code will be manually integrated and tested before Git commits.

## 9. Development Timeline
- **Stage 1**: Repository setup, Git configuration, and detailed Planning.
- **Stage 2**: Implement core models (`Person`, `Hero`, `Lingbao`) and hardcode initial dataset.
- **Stage 3**: Build console menus, lookup functions, and Auth system.
- **Stage 4**: Implement advanced logic (`CombatSimulator`, Lingbao progression, Leaderboard).
- **Stage 5**: AI code review, manual bug fixing, and final documentation (Reflection, Test Cases).

## 10. Testing Plan
A minimum of 10 manual test cases will be documented in `docs/test-cases.md`. Key testing areas:
1. Valid/Invalid Login routing.
2. Player lookup displaying correct Lingbao status.
3. Combat simulator math validation (e.g., ensuring HP doesn't drop below 0).
4. Lingbao milestone triggers (e.g., verifying buff activates strictly at 18000 growth).

## 11. Risk Analysis
- **Risk**: The Combat Simulator and Lingbao logic becoming too complex, causing the console menu to crash.
- **Mitigation**: Develop the core CRUD (Create, Read, Update, Delete) and search features first. Only integrate Combat and Lingbao features once the base system is 100% stable.

## 12. Final Reflection
The final reflection has been completed and is available in `ai/reflection.md`. It covers all 10 required questions including AI tools used, most useful prompt, AI mistakes, verification methods, self-fixed bugs, Java concepts learned, and the division between human-written and AI-assisted code.