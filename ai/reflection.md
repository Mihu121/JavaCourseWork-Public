# Reflection — AI-Assisted Java Coursework

## 1. Which AI tools or models did you use?
I primarily used Cline (an AI coding assistant plugin) with multiple underlying models throughout the project: GLM-4 for the initial design and implementation phases, DeepSeek-V4 for the later feature expansion and refactoring stages, and Gemini for the advanced Lingbao and CombatSimulator logic corrections.

## 2. Which prompt was the most useful? Why?
Prompt 12 (Gemini, refactoring Lingbao + CombatSimulator) was the most useful. The prompt was precise: I specified exact tier thresholds (3000, 9000, 18000, 30000, 150000), the daily cap (2 triggers max), and the critical equipment aggregation formula flaw. The AI produced a complete, compilable solution that correctly integrated `java.util.Random` with state tracking and defensive null-checks — saving hours of manual debugging.

## 3. Which AI-generated suggestion was wrong, incomplete, or misleading?
Several were problematic:
- The Architect Agent's initial design used `List<Object>` instead of `Searchable<T>` generics, which would have required unsafe casting throughout the codebase.
- In Prompt 04 (GameDataManager), the AI hallucinated getter names like `getId()` instead of domain-specific names like `getHeroId()`, `getTeamId()`.
- In Prompt 05 (DataInitializer), the AI fabricated invalid enum values (`EquipmentType.BOOTS` did not exist at that stage) and used incorrect constructor argument counts.

## 4. How did you check whether AI-generated code was correct?
I used a multi-layer verification process:
1. **Immediate compilation** — every AI output was compiled with `javac` immediately. Red squiggles in VS Code were addressed before committing.
2. **Runtime testing** — ran the actual program for each feature (login, lookup, combat, file I/O) and verified console output matched expectations.
3. **Manual code review** — cross-referenced getter/setter names against the actual model classes, verified constructor parameter counts, and checked for null safety.

## 5. What bugs did you fix yourself instead of asking AI to fix?
- **Deep copy flaw (Prompt 10)**: The AI's API crashed during this task, so I manually implemented `Cloneable` with a proper deep copy override in `Hero.java` and injected defensive null-checks into `CombatSimulator.java`.
- **Combat loop draw condition (Prompt 09)**: I redesigned the while-loop to enforce immediate breaks after each strike, eliminating the non-canonical MOBA "draw" scenario.
- **Enum/EquipmentType naming inconsistencies**: The model used `WEAPON/ARMOR/ACCESSORY` in UML drafts but I enforced `ATTACK/DEFENSE/MAGIC/BOOTS/JUNGLE/SUPPORT` in the actual implementation.
- **DataInitializer dataset scaling**: Manually ensured 15 players with ≥3 heroes each, 3 teams with exactly 5 members, meeting rubric minimums.

## 6. What Java concept did you understand better after using AI?
**Generics** — seeing the Architect Agent's initial `List<Object>` design evolve into `Searchable<T>` with type-safe parameterization made the value of generics concrete. I now understand why raw types should be avoided and how bounded type parameters enable compile-time type safety without casting.

## 7. What Java concept are you still unsure about?
**Concurrent collections and thread safety** — our system is single-threaded, but if we were to add concurrent access (e.g., multiple admin sessions modifying GameDataManager simultaneously), I would need to understand `ConcurrentHashMap` and synchronization patterns better. Also, the `clone()` deep copy approach works but a proper **Prototype pattern** or **Builder pattern** might be more maintainable at scale.

## 8. Did AI make the project easier, harder, or both? Explain.
**Both.** AI dramatically accelerated boilerplate generation (model classes, CRUD methods, menu structures) and helped brainstorm algorithm designs (CombatSimulator damage formulas, RecommendationEngine scoring). However, AI hallucinations cost significant debugging time — incorrect getter names, fabricated constructors, and context loss after long sessions required careful manual verification. The key lesson: **AI is a powerful accelerator but a dangerous autopilot** — every line must be verified.

## 9. Which parts of the final project were mainly written by you?
- **Main.java integration logic**: All UI routing, `showDataManagementMenu` CRUD flow, `showRecommendationMenu` orchestration, and system startup logic (file load vs. default init decision).
- **FileStorageService loadSystemData()**: The structured pipeline format parsing with deferred relationship resolution (creating all objects first, then linking heroes→equipment, players→heroes, teams→members via ID maps).
- **RecommendationEngine**: Algorithm design (pick rate × 0.4 + type match × 0.6), sorting logic, and composite score ranking.
- **DataInitializer scaling**: Ensuring rubric minimums — 15 players, 3 heroes each, 5 per team.
- **Deep copy and null-safety patches**: `Hero.clone()` implementation, defensive null-checks in `CombatSimulator.calculateDamage()`.

## 10. Which parts were mainly generated or heavily assisted by AI?
- **Model classes**: Person, Player, Admin, Hero, Equipment, Lingbao, MatchRecord, Performance, Skill — AI generated the initial class skeletons with fields, constructors, and getters/setters.
- **GameDataManager CRUD**: Basic HashMap wrappers for all 5 entity types.
- **CombatSimulator combat loop**: The turn-based while-loop structure was AI-generated; I refined the break conditions and equipment aggregation.
- **Lingbao tier constants and interaction logic**: AI implemented the 5-tier progression system and daily trigger cap based on my specifications.
- **LeaderboardUtil sorting**: AI implemented the `Comparator` with tie-breaker logic.
- **AuthenticationService**: Simple linear-scan login for players, hardcoded admin check.
