# How the team manager works

[Project home](../README.md) · [UML class diagram](uml.png) · [Manual tests](test-cases.md)

## One hero, two owners

A catalogue entry answers “What kind of hero is Arthur?” A player’s copy answers “What is this Arthur wearing?” These questions look similar in the menu, but they require different objects.

[DataInitializer](../src/util/DataInitializer.java) creates a catalogue, then calls [Hero.clone()](../src/model/Hero.java) when assigning heroes to players. The copy gets a new equipment list and a new `Equipment` object for every item. Changing a copied item’s bonus therefore won’t alter the original. The skill list has a different policy. The list itself is copied, but its `Skill` objects are shared.

There’s an important exception after a reload. [FileStorageService](../src/service/FileStorageService.java) resolves hero IDs back to catalogue objects. Two players with the same hero ID can then share the same object. The file format currently records ownership, without separate builds for each owner.

## From a menu choice to a result

| Step | Code | Responsibility |
| --- | --- | --- |
| Choose a role | [Main](../src/Main.java) and [AuthenticationService](../src/service/AuthenticationService.java) | Read console input and select the player or admin menu. |
| Find a player | [GameDataManager](../src/service/GameDataManager.java) | Resolve an exact ID with a map, or scan names and IDs for a case-insensitive substring. |
| Inspect a team | [Team](../src/model/Team.java) and [MatchRecord](../src/model/MatchRecord.java) | Link the captain and members to the two sides of each match. |
| Compare players | [LeaderboardUtil](../src/util/LeaderboardUtil.java) | Sort by battle power and then level, both descending. Display up to ten rows. |

`Person` holds identity fields common to `Player` and `Admin`. Using [Searchable<T>](../src/model/Searchable.java) with `Player` lets the caller work directly with a `List<Player>`. The console uses `search` for keyword lookup. The more general `filterByCriteria` method still returns an empty list.

[Lingbao](../src/model/Lingbao.java) implements the [Interactable](../src/model/Interactable.java) interface. For a fresh `P001` profile, interacting with Little Kun adds 500 growth and 50 affection. Feeding adds 2,000 growth. The blessing check requires at least 18,000 growth and a trigger count below two.

## How a recommendation earns its score

[RecommendationEngine](../src/util/RecommendationEngine.java) removes heroes already owned by the player. For each remaining hero, it combines two signals.

- **Role match** adds 60 points if the player already owns a hero of that type.
- **Roster coverage** adds up to 40 points. For each recorded match, the program checks whether any member of either side owns the hero. Multiple owners still count as one match.

For example, a familiar role appearing in 9 of 10 match rosters scores `60 + 0.4 × 90 = 96`. An unfamiliar role can score at most 40. A familiar role therefore always wins this comparison, even at zero coverage.

The console labels roster coverage “Pick Rate”. This estimate depends on current membership and ownership. It cannot identify the exact hero selected in a past game.

### Equipment

The recommendation menu filters the catalogue by role, then ranks compatible items by the number of equipped copies across players’ heroes. It returns up to five items. The separate score ranking uses `10 × usage count + attack bonus + defence bonus`.

| Hero type | Compatible item types |
| --- | --- |
| Warrior | Attack, defence |
| Mage | Magic |
| Tank | Defence |
| Assassin | Attack |
| Marksman | Attack, boots |
| Support | Support, magic |

## How a duel ends

The admin menu passes the first two teams returned by the manager to [CombatSimulator](../src/util/CombatSimulator.java). This list comes from a map, so the order does not imply a ranking. Each captain contributes the first hero on their roster. A missing captain or empty roster stops the simulation.

1. Add equipment bonuses to the attacker’s attack and defender’s defence.
2. A 15% dodge roll can end the turn with zero damage.
3. A hit deals at least 10 damage. Its base value is `max(10, attack − defence)`.
4. A successful 25% critical roll multiplies that value by 1.5 and truncates the fractional part.
5. Subtract damage from the defender’s local HP. Once HP reaches zero or below, announce the winner before the next attack.

The simulator keeps two local HP counters, so even two copies of the same hero can face each other. A duel prints a result without changing the stored health values or adding a match record.

## What survives a restart

The admin save command writes `system_backup.txt` in the working directory. It uses pipe-separated fields and comma-separated ID lists. The loader creates objects first, then resolves equipment, heroes, team members, captains and match participants.

| Saved section | What the loader reconstructs |
| --- | --- |
| `[EQUIPMENTS]` | Item IDs, names, categories, bonuses and prices |
| `[HEROES]` | Hero stats and equipment references |
| `[PLAYERS]` | Account details, progress fields and hero IDs |
| `[TEAMS]` | Team identity, membership and captain |
| `[MATCH_RECORDS]` | Competing teams and the winner |

The initial dataset produces 63 records across these five sections. Rebuilding those records does not recover the original match timestamps, per-player match performances or a pet’s growth history. Treat the file as local demo data and keep it private.
