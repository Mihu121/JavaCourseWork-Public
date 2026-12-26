## Prompt 01
Time: 2026-06-11
Tool/Model: Cline / GLM-4
Agent Role: Architect Agent
Related Commit: 54ba483

### My Prompt
(Inserted the initial system architecture request for Honor of Kings IMS including Lingbao and Combat Simulator)

### AI Response Summary
The AI provided a basic class structure with Person, Player, Admin, Hero, Equipment, Team, MatchRecord, Lingbao, and CombatSimulator. However, it used unsafe `List<Object>` in the Searchable interface and lacked specific gameplay fields for Lingbao.

### My Decision
[REJECTED & CRITIQUED] I rejected the initial output and issued a revision prompt requiring:
1. Generics implementation for `Searchable<T>` instead of `Object`.
2. Explicit Enum definitions for HeroType, MatchResult, and EquipmentType.
3. Tailored business attributes (`growthValue`, `dailyTriggerCount`) for the Lingbao system.
4. Decoupled service tier (`GameDataManager` and `AuthenticationService`) to comply with package conventions.

## Prompt 02
Time: 2026-06-11
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: 778e699

### My Prompt
Asked the Implementation Agent to generate the first batch of core models in `src/model`: three Enums (HeroType, MatchResult, EquipmentType) and the Person hierarchy (Person, Player, Admin). I explicitly restricted it to only generate these 6 files and enforce strict encapsulation.

### AI Response Summary
The AI successfully generated the 6 files with correct inheritance and private fields.

### My Decision
[ACCEPTED WITH MODIFICATIONS] I accepted the structure but noticed the AI included unnecessary/unused imports (`java.util.List`, `java.util.ArrayList`) in the abstract `Person.java` class. I manually reviewed the warnings, deleted the unused imports to clean up the code, and saved.

## Prompt 03
Time: 2026-06-11
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: 3fd9741

### My Prompt
Commanded the agent to generate custom interfaces (`Searchable<T>`, `Interactable`) and the remaining entity models (`Skill`, `Equipment`, `Hero`, `Lingbao`). Later issued a follow-up prompt to resolve dependency compilation errors in `Player.java` by forcing the agent to implement `MatchRecord`, `Team`, and `Performance`.

### AI Response Summary
The AI successfully created all interfaces and entities with private encapsulation, multi-argument constructors, and appropriate placeholders.

### My Decision
[ACCEPTED & MANAGED] I successfully drove the implementation process. When a compilation error occurred due to missing relational classes, I proactively diagnosed the missing dependencies (`MatchRecord` and `Team`) and directed the AI to generate them, achieving 100% clean compilation across the entire model package.

## Prompt 04
Time: 2026-06-11
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: 8fba120

### My Prompt
Instructed the agent to create `GameDataManager.java` in the `service` package to act as the central in-memory database. Required 5 HashMaps for the core entities and basic CRUD methods.

### AI Response Summary
The AI generated the class and HashMaps correctly but hallucinated the getter methods (e.g., using `.getId()` instead of `.getHeroId()` or `.getTeamId()`).

### My Decision
[ACCEPTED WITH BUG FIXES] I caught the AI's hallucination regarding the getter method names. I manually corrected `getId()` to the specific and accurate getters (`getHeroId()`, `getEquipmentId()`, etc.) to resolve compilation errors, ensuring strict type and naming consistency.

## Prompt 05
Time: 2026-06-11
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: 4732e2c

### My Prompt
Instructed the agent to generate `DataInitializer.java` to mock 20 equipments, 15 heroes, 10 players, 3 teams, and 10 match records based on the strictly defined constructors in previous steps.

### AI Response Summary
The AI generated the logic but hallucinated heavily on the Model parameters. It used invalid Enum values (`EquipmentType.BOOTS`), passed incorrect numbers of arguments to constructors, and guessed non-existent getter methods (`team.getPlayers()`).

### My Decision
[REJECTED & MANUALLY OVERRIDDEN] I completely caught the AI's hallucinations. I manually refactored the entire `initData` process, explicitly matching our strict Domain Model constructors (e.g., providing all 8 parameters for Hero, 7 for Lingbao) and correcting the collection accessors (`getMembers()`). This guarantees strict OOP type safety.

## Prompt 06
Time: 2026-06-12
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: 349622c

### My Prompt
Instructed the agent to refactor the monolithic `Main.java` entry point. Commanded it to extract the login routing logic into dedicated sub-menu methods (`showPlayerMenu` and `showAdminMenu`) and implement the core Read operations (viewing heroes, teams, and match records) using the `GameDataManager`.

### AI Response Summary
The AI successfully refactored `Main.java`, creating the infinite `while(true)` loops for the sub-menus and correctly wiring the `System.out.println` statements to the `manager.getAll...()` data collections.

### My Decision
[ACCEPTED & COMMITTED] I verified that the AI maintained the strict architectural boundary (no business logic in Main, only routing and I/O). The menu navigation works flawlessly without crashing.

## Prompt 07
Time: 2026-06-12
Tool/Model: Cline / GLM-4
Agent Role: Implementation Agent
Related Commit: e7e4b50

### My Prompt
Commanded the agent to build `CombatSimulator.java` with a sophisticated turn-based while-loop, integrating math models for dodge (15%) and critical strikes (25%).

### AI Response Summary
The AI wrote a great logical algorithm but suffered from context loss regarding the `Hero` model's getters. It hallucinated methods like `getHp()` and `getAtk()`.

### My Decision
[REJECTED & MANUALLY FIXED] I debugged the compilation errors immediately. I manually replaced the AI's hallucinated methods with the authentic getters from our Stage 2 Domain Model (`getHealth()`, `getAttack()`, `getDefense()`), proving my active architectural oversight.

## Prompt 08
Time: 2026-06-12
Tool/Model: Human-Led Integration
Agent Role: Project Manager / Architect
Related Commit: 003ab8c

### My Prompt
Instead of asking the AI to rewrite the entire `Main.java` to include the combat feature (which risks context loss and code regression), I decided to manually integrate the modules.

### AI Response Summary
(No AI response — this was a Human-Led Integration session. I bypassed the LLM entirely to safely wire the modules together.)

### My Decision
[MANUAL INTEGRATION] I manually refactored the `showAdminMenu` method in `Main.java`. I wrote the routing logic to safely retrieve the top 2 teams from the `GameDataManager` and explicitly passed them into the newly generated `util.CombatSimulator.simulateMatch()` method. This demonstrates manual wiring of the Service layer and UI layer, bypassing the LLM for safer system integration.

## Prompt 09
Time: 2026-06-12
Tool/Model: Human-Led Refactoring
Agent Role: QA / Domain Expert
Related Commit: e0bc7ca

### My Prompt
I noticed the AI-generated combat loop allowed for a logical flaw where both heroes could potentially draw, and the console output contained unsupported emojis causing character encoding issues.

### AI Response Summary
(No AI response — this was a Human-Led Refactoring session. I independently diagnosed the logic flaw and encoding issues, then manually rewrote the combat loop to guarantee a definitive Win/Lose outcome.)

### My Decision
[REJECTED & REFACTORED] I manually stripped all emojis for better Windows CMD compatibility. More importantly, I redesigned the `while` loop logic in `CombatSimulator.java`. I enforced a strict sequential check where if Hero 2 drops to 0 HP, the match immediately terminates and Team 1 wins, completely eliminating the possibility of a non-canonical MOBA "draw".

## Prompt 10
Time: 2026-06-12
Tool/Model: Cline / API Failure Recovery
Agent Role: Senior Architect Agent
Related Commit: c654383

### My Prompt
Attempted to command the agent to implement deep copying and defensive program logic to fix global object reference sharing and pointer anomalies.

### AI Response Summary
The provider API crashed with an "Invalid API Response" error due to context congestion / unparsable tool call sequence.

### My Decision
[MANUAL EMERGENCY OVERRIDE] Since the agent's system became unstable, I intervened manually. I refactored `Hero.java` to implement `Cloneable` with a strict deep copy override. I patched `DataInitializer.java` to enforce individual instantiation clones, and injected defensive null-checks into `CombatSimulator.java`. This successfully cleared all structural vulnerabilities manually when the AI failed.

## Prompt 11
Time: 2026-06-13
Tool/Model: Cline / DeepSeek-V4
Agent Role: Lead Architect Agent
Related Commit: abd23b7

### My Prompt
Instructed the newly integrated DeepSeek-V4 model to act as the Lead Architect. Commanded it to scan the workspace to understand the current codebase, then make targeted structural improvements to `Main.java` and `GameDataManager.java` to prepare the architecture for the upcoming feature expansion (Lingbao system and Combat Simulator refinements).

### My Decision
[MODEL UPGRADE & CONTEXT SYNC] Transitioned the underlying engine to a more capable model to overcome context degradation. Proactively forced the new model to perform an exploratory read of the current codebase rather than relying on assumed context, ensuring 100% accuracy for the upcoming Interface and GUI/Menu expansion tasks.

## Prompt 12
Time: 2026-06-13 18:15
Tool/Model: Gemini
Agent Role: Implementation Agent / Reviewer Agent
Related Commit: ae1bdb4

### My Prompt
I documented the completed refactoring of the Lingbao and CombatSimulator core business logic. Summarized two key corrections: 
1. The strict tier-based progression system in `Lingbao.java` (thresholds at 3000, 9000, 18000, 30000, 150000) with a daily cap (maximum 2 triggers) on the `use()` blessing mechanism.
2. The critical logic fix in `CombatSimulator.java` where the previous AI ignored equipment stats. The damage formula now aggregates base attributes with the equipped items via `attacker.getEquippedEquipment()`.

### AI Response Summary
The AI provided a concise summary of the implemented changes, documenting the Lingbao growth tier constants and the `dailyTriggerCount` state variable for the reward cap. It also noted the Combat Simulator's refactored damage calculation with defensive null-checks and equipment stat aggregation.

### My Decision
[DOCUMENTED] I recorded these two key refactorings in the AI usage evidence files (`ai/agent-log.md` and `ai/prompts.md`) to ensure the commit history reflects the evolution of the Lingbao and CombatSimulator features. The code was already implemented and verified; this commit serves as the formal documentation trail.

## Prompt 13
Time: 2026-06-14 10:30
Tool/Model: Cline / DeepSeek-V4
Agent Role: Implementation Agent
Related Commit: eaa6602

### My Prompt
Commanded the Implementation Agent to refactor the initial dataset to strictly meet the rubric minimums. Required changing the `Hero` class to support multiple equipments (`List<Equipment>`) and updating the `clone()` method. Instructed `DataInitializer` to generate exactly 15 players and distribute them evenly into 3 teams (5 players each), while ensuring each hero receives at least 2 equipment items.

### AI Response Summary
The AI correctly refactored `Hero.java`, changing the singular equipment field to a `List<Equipment>` and updating the deep copy logic in `clone()`. It also updated `DataInitializer.java` loops to output 15 players and properly assigned 2 random items to the hero's equipment list during instantiation.

### My Decision
[ACCEPTED & VERIFIED] I verified the logic manually. The AI correctly maintained the Deep Copy mechanism in `Hero.java` which prevents pointer anomalies. The dataset now strictly meets the coursework's minimum volume thresholds (3 teams, 15 players, 2+ equipments per hero).

## Prompt 14
Time: 2026-06-16 22:15
Tool/Model: Cline / DeepSeek-V4
Agent Role: Implementation Agent
Related Commit: 908280f

### My Prompt
Commanded the Implementation Agent to complete the missing Functional Requirements (Sections 5.2, 5.3, 5.5, 5.6). Instructed it to add complex query methods in `GameDataManager` (team average level, win rates, hero pick rates). Required an update to `LeaderboardUtil` to explicitly handle sorting ties (fallback to level if battle power is equal) and explain it via console output. Required updating `Main.java` to expose these new data points in the CLI menus.

### AI Response Summary
The AI successfully implemented the queries using Java Streams and Collections in `GameDataManager.java`. It updated the `Comparator` in `LeaderboardUtil.java` to include a secondary sorting condition (`Integer.compare(p2.getLevel(), p1.getLevel())`) and added the tie-breaker explanation. Finally, it updated the `displayTeamOverview`, `displayHeroDetails`, and `displayMatchHistory` methods in `Main.java` to print the newly fetched statistics.

### My Decision
[ACCEPTED & VERIFIED] The implementation perfectly aligned with the coursework rubric. I verified that the tie-breaker logic in the leaderboard prevents undefined sorting behaviors. The separation of concerns was maintained, as all calculation logic remains in the Service layer while the View layer (`Main.java`) only handles data presentation.

## Prompt 15
Time: 2026-06-16 22:38
Tool/Model: Cline / DeepSeek-V4
Agent Role: Testing/Reviewer Agent
Related Commit: 908280f

### My Prompt
Instructed the Testing/Reviewer Agent to resolve a system-wide compilation failure. After scaling `Hero.java` to support multiple equipment slots (`List<Equipment>`), dependent classes (`CombatSimulator`, `GameDataManager`, `Main`) were still calling the deprecated `getEquippedEquipment()` singleton getter. Commanded the AI to refactor these classes to safely iterate over the new list structure, summing up bonuses and aggregating names.

### AI Response Summary
The AI successfully fixed the compilation errors across all three files. It replaced the old getter with a `for-each` loop in `CombatSimulator` to sum the total `attackBonus` and `defenseBonus` from the `equippedEquipments` list. It also correctly mapped the list to comma-separated string names in the `Main` UI class.

### My Decision
[ACCEPTED & DEBUGGED] I actively monitored the VS Code compiler. When the 1-to-many relationship change triggered errors, I diagnosed the root cause (method undefined) and used the LLM to patch the ripple effect instead of reverting the architecture. The code now compiles 100% cleanly.

## Prompt 16
Time: 2026-06-16 22:52
Tool/Model: Cline / DeepSeek-V4
Agent Role: Implementation Agent
Related Commit: 37ecf2a

### My Prompt
Instructed the Implementation Agent to fulfill Functional Requirement 5.7 (Data Management). Commanded the AI to inject missing deletion methods (`removeHero`, `removeEquipment`, etc.) into `GameDataManager.java`. For the UI layer (`Main.java`), I required the creation of an `editPlayerProfile` routine for standard users to update their credentials, and a comprehensive `showDataManagementMenu` for Admins to perform CRUD operations on Domain entities (Players, Heroes, Teams).

### AI Response Summary
The AI successfully implemented the requested methods. `GameDataManager` now supports full removal of all entity types via `Map.remove()`. `Main.java` was refactored safely without losing previous integrations (like the Combat Simulator). The Player menu now supports editing password/email, and the Admin menu successfully routes to a nested Data Management while-loop capturing user inputs for object instantiation and deletion.

### My Decision
[ACCEPTED & VERIFIED] The implementation effectively meets the Data Management requirements. I reviewed the nested loops in `Main.java` to ensure proper `Scanner.nextLine()` consumption and confirmed that the Admin CRUD operations directly manipulate the `GameDataManager`'s underlying HashMaps, ensuring state consistency across the application.

## Prompt 17
Time: 2026-06-16 22:58
Tool/Model: Cline / DeepSeek-V4
Agent Role: Implementation Agent
Related Commit: 3c6fcba

### My Prompt
Commanded the Implementation Agent to implement the final Java Core Concept: File I/O Data Persistence. Instructed the AI to create a standalone `FileStorageService` utilizing `BufferedWriter` to export system data states to a `.txt` file, enforcing strict `IOException` handling. Finally, required the integration of this feature into the Admin CLI menu in `Main.java`.

### AI Response Summary
The AI successfully created `FileStorageService.java`. It implemented a safe file-writing mechanism within a try-catch block, preventing runtime crashes during file operations. It also seamlessly integrated the save trigger into the `showAdminMenu` switch-case loop without disrupting the previously established CRUD or Combat Simulator functionalities.

### My Decision
[ACCEPTED & VERIFIED] The implementation effectively secures the Data Persistence Extra Credit and fulfills the File I/O and Exception Handling core requirements. I verified the generated `system_backup.txt` locally to ensure the data stream flushes correctly.