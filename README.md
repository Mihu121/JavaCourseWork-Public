# AI-Assisted Honor of Kings Information Management System

## 1. Project Overview
This is a Java OOP coursework project designed to manage players, heroes, teams, and match records for Honor of Kings. It operates as a menu-driven console application with role-based authentication (Player and Admin), featuring a turn-based Combat Simulator, intelligent Recommendation Engine, Lingbao pet system, file I/O persistence, and full CRUD data management.

## 2. How to Run
To compile and run the application:
```bash
javac -encoding UTF-8 -d bin -sourcepath src src/Main.java
java -cp bin Main
```
## 3. Default Login Accounts
- **Admin**: `admin` / `admin123`
- **Player**: `player` / `player123` (ID: P001, with Lingbao "Little Kun")
- Additional players: `player2` through `player15`, all with password `player123`

## 4. Implemented Features

### Core Functional Requirements
| Section | Feature | Status |
|---------|---------|--------|
| 5.1 | Player Lookup — search by ID or name, display team/level/win rate/heroes/equipment | ✅ |
| 5.2 | Team Overview — team name, members, average level, total matches, win rate, top player | ✅ |
| 5.3 | Hero Details — hero type, base stats, compatible equipment, owners list | ✅ |
| 5.4 | Equipment Statistics — ranked by usage count descending | ✅ |
| 5.5 | Match History — opponent, date, result, heroes picked, pick rates | ✅ |
| 5.6 | Leaderboard — battle power ranking with level tie-breaker | ✅ |
| 5.7 | Data Management — Admin full CRUD on Players/Heroes/Equipment/Teams/Matches; Player self-edit | ✅ |
| 5.8 | Authentication — dual-role login (Admin/Player) with permission boundaries | ✅ |

### Extra Credit
| Section | Feature | Status |
|---------|---------|--------|
| 10.1 | Combat Simulation — turn-based battle with dodge (15%), critical hit (25%), equipment-aware damage | ✅ |
| 10.2 | Recommendation Engine — hero recommendation (pick rate + type match), equipment recommendation (usage frequency + compatibility), composite score ranking | ✅ |
| 10.4 | Data Persistence — structured file save/load via `system_backup.txt` | ✅ |

## 5. Java Concepts Used
| Concept | Application |
|---------|-------------|
| **Inheritance** | `Player` and `Admin` extend abstract `Person` |
| **Association** | `Player` owns multiple `Hero` objects; `Hero` can equip multiple `Equipment` objects (1-to-N) |
| **Aggregation** | `Team` contains multiple `Player` members |
| **Interface** | `Searchable<T>` (generic search contract), `Interactable` (Lingbao interaction) |
| **Encapsulation** | All model fields are `private` with getters/setters |
| **Polymorphism** | `Interactable` reference for Lingbao; `Searchable<Player>` via GameDataManager |
| **Collections** | `HashMap` for O(1) lookups; `ArrayList` for ordered lists; `HashSet` for deduplication |
| **Exception Handling** | `try-catch-finally` in FileStorageService for IOException; NumberFormatException guards in file parsing |
| **File I/O** | `BufferedWriter`/`BufferedReader` with structured pipe-delimited format; full save-load cycle |
| **Enums** | `HeroType` (TANK/WARRIOR/ASSASSIN/MAGE/MARKSMAN/SUPPORT), `EquipmentType` (ATTACK/DEFENSE/MAGIC/BOOTS/JUNGLE/SUPPORT), `MatchResult` (WIN/LOSE) |
| **Generics** | `Searchable<T>` interface with type-safe search, findById, filterByCriteria |
| **Cloning** | `Hero.clone()` with deep copy of skills and equipment lists |

## 6. AI Usage Summary
- **Tools**: Cline with GLM-4, DeepSeek-V4, and Gemini models
- **Agent Roles**: Architect Agent (class design), Implementation Agent (model/service/utility classes), Testing/Reviewer Agent (compilation fixes, refactoring)
- **AI Commits**: 8 AI-assisted commits (4 Architect, 4 Implementation)
- **Human Commits**: 11 human-authored commits (design, debugging, refactoring, integration, documentation)
- **Total Prompts**: 17 recorded in `ai/prompts.md`
- **Key Decisions**: Rejected initial `Object`-based design in favor of generics; manually fixed deep copy flaws and combat loop logic; strategically separated AI code generation from manual system integration

## 7. Testing Summary
20 manual test cases documented in `docs/test-cases.md`, covering:
- Authentication (valid login, invalid password, admin login)
- All 8 functional requirements (5.1–5.8)
- File I/O save/load cycle
- Combat Simulation
- Edge cases (nonexistent players/heroes, empty results)

All 20 tests passed. No bugs found.

## 8. Known Limitations
- **No GUI**: Console-based interface only (Swing/JavaFX extra credit not attempted)
- **Single instance**: Multiple concurrent admin sessions not supported
- **Plain text passwords**: Authentication uses plain text comparison (no hashing)
- **Hardcoded admin credentials**: `admin`/`admin123` in source code
- **In-memory storage**: All data resides in HashMap; file persistence requires manual save
- **No input sanitization**: Scanner input is parsed directly without validation helpers
- **filterByCriteria**: Stub implementation returning empty list
- **Player equipments/matchRecords fields**: Declared but not populated by DataInitializer
