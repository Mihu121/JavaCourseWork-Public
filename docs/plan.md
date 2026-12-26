# Project scope and next steps

[Project home](../README.md) · [Design notes](design.md) · [Manual tests](test-cases.md)

## What the demo covers

The console has two paths through the same data. A player can look up heroes, compare builds and review the team’s match history. An administrator can maintain the roster, add or delete match records, inspect equipment usage and save a session.

The sample dataset keeps the project small enough to inspect by hand. Three teams each start with five players. Each player receives three heroes, and each catalogue hero starts with two items. Attributes, equipment and match outcomes vary across fresh runs.

## Three changes I would make next

### 1. Keep each player’s build after a reload

The initial roster uses separate hero copies. Reloading resolves the same hero ID to a shared catalogue entry. A separate loadout record keyed by player ID and hero ID would preserve the equipment choices of individual players.

**Check:** Give two owners different items for the same hero, save, restart and change just one loadout. Each owner should retain their own selection.

### 2. Store the actual picks for each match

A player can own three heroes and use only one in a given game. Recording each participant’s choice would keep later roster edits from changing historical pick rates. The loader could also restore the timestamp already written to the save file.

**Check:** Change a player’s heroes after a match. The historic lineup and its contribution to pick rates should stay the same.

### 3. Make fights repeatable in tests

A duel currently creates its own random number generator and pauses between turns. Passing in the random generator and making the delay configurable would allow a fast, repeatable test for each combat rule.

**Check:** Replay a dodge, a critical hit and a finishing attack with fixed inputs. The defeated hero should never receive a counterattack.

These are proposed changes. The [current implementation](../src) still uses the original data format and combat loop.
