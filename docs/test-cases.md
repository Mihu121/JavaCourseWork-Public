# Test Cases — Honor of Kings IMS

## Test 01: Player Login — Valid Credentials
| Field | Detail |
|---|---|
| **Test ID** | TC-01 |
| **Function Tested** | 5.8 Authentication — Player Login |
| **Input** | Username: `player`, Password: `player123` |
| **Expected Output** | Redirect to Player Lobby menu showing 8 options |
| **Actual Output** | Player authenticated successfully; menu displays "--- Player Lobby (player) ---" with options 1–8 |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 02: Player Login — Invalid Password
| Field | Detail |
|---|---|
| **Test ID** | TC-02 |
| **Function Tested** | 5.8 Authentication — Invalid Login |
| **Input** | Username: `player`, Password: `wrongpass` |
| **Expected Output** | "Invalid username or password!" and return to main menu |
| **Actual Output** | Error message displayed; returned to main menu |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 03: Admin Login
| Field | Detail |
|---|---|
| **Test ID** | TC-03 |
| **Function Tested** | 5.8 Authentication — Admin Login |
| **Input** | Username: `admin`, Password: `admin123` |
| **Expected Output** | Redirect to Admin Panel menu showing 7 options |
| **Actual Output** | Admin authenticated; menu displays "--- Admin Panel ---" with options 1–7 |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 04: Player Lookup by Name (5.1)
| Field | Detail |
|---|---|
| **Test ID** | TC-04 |
| **Function Tested** | 5.1 Player Lookup — Search by name |
| **Input** | From Admin Panel → option 1 → enter `player` |
| **Expected Output** | Display player ID, name, team, and win rate |
| **Actual Output** | Shows "[Search Results]" with ID, name, team name, and win rate percentage |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 05: Player Lookup — Nonexistent Player
| Field | Detail |
|---|---|
| **Test ID** | TC-05 |
| **Function Tested** | 5.1 Player Lookup — search for nonexistent player |
| **Input** | Search keyword: `zzz_notexist` |
| **Expected Output** | "No players found." |
| **Actual Output** | "No players found." displayed |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 06: Hero Details (5.3)
| Field | Detail |
|---|---|
| **Test ID** | TC-06 |
| **Function Tested** | 5.3 Hero Details — lookup by name |
| **Input** | From Player Lobby → option 2 → enter `Arthur` |
| **Expected Output** | Display hero type, base attack, base defense, owners list, compatible equipment |
| **Actual Output** | "[Hero Details] Arthur" with WARRIOR type, attack, defense, owner names, compatible equipment list |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 07: Hero Details — Nonexistent Hero
| Field | Detail |
|---|---|
| **Test ID** | TC-07 |
| **Function Tested** | 5.3 Hero Details — nonexistent hero |
| **Input** | Hero name: `FakeHero` |
| **Expected Output** | "Hero not found." |
| **Actual Output** | "Hero not found." displayed |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 08: Team Overview (5.2)
| Field | Detail |
|---|---|
| **Test ID** | TC-08 |
| **Function Tested** | 5.2 Team Overview |
| **Input** | From Player Lobby → option 3 |
| **Expected Output** | All 3 teams displayed with captain, members, average level, total matches, win rate, top player |
| **Actual Output** | "Chengdu AG Super Play", "Beijing WB", "Chongqing Wolves" each show captain name, 5 members, average level, match count, win rate, and top player |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 09: Leaderboard (5.6)
| Field | Detail |
|---|---|
| **Test ID** | TC-09 |
| **Function Tested** | 5.6 Leaderboard — battle power ranking |
| **Input** | From Player Lobby → option 4 |
| **Expected Output** | Top 10 players ranked by battlePower descending; tie-break by level |
| **Actual Output** | "=== Server-Wide Battle Power Leaderboard ===" with rank, name, battle power. Tie-breaker explanation shown |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 10: Match History (5.5)
| Field | Detail |
|---|---|
| **Test ID** | TC-10 |
| **Function Tested** | 5.5 Match History for a player |
| **Input** | From Player Lobby → option 5 |
| **Expected Output** | List of matches involving the player's team, with opponent, date, result, heroes, pick rates |
| **Actual Output** | "[Match History]" shows records with date, opponent name, "Victory"/"Defeat", participating heroes, and pick rates |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 11: Equipment Statistics (5.4)
| Field | Detail |
|---|---|
| **Test ID** | TC-11 |
| **Function Tested** | 5.4 Equipment Statistics — usage ranking |
| **Input** | From Admin Panel → option 2 |
| **Expected Output** | Equipment names sorted by usage count descending |
| **Actual Output** | "[Equipment Usage Ranking]" with equipment names and usage counts in descending order |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 12: Combat Simulation (10.1 Extra Credit)
| Field | Detail |
|---|---|
| **Test ID** | TC-12 |
| **Function Tested** | 10.1 Combat Simulation |
| **Input** | From Admin Panel → option 3 |
| **Expected Output** | Turn-based battle with HP changes, equipment stats, dodge/crit messages, final winner |
| **Actual Output** | "=== Grand Finals ===" with team info, hero equipment, HP track, attack/dodge/crit messages, final winner announcement |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 13: Edit Player Profile (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-13 |
| **Function Tested** | 5.7 Data Management — Player self-edit |
| **Input** | Player Lobby → option 7 → new password `newpwd` → new email `new@test.com` |
| **Expected Output** | Confirmation of password and email update |
| **Actual Output** | "Password updated.", "Email updated." |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 14: Admin Add Player (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-14 |
| **Function Tested** | 5.7 Data Management — Admin add player |
| **Input** | Admin Panel → 4 → 1 → ID: `P100`, Name: `TestPlayer`, Password: `test`, Email: `t@t.com` |
| **Expected Output** | "Player [TestPlayer] added." |
| **Actual Output** | Player added and searchable via keyword `TestPlayer` |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 15: Admin Delete Player (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-15 |
| **Function Tested** | 5.7 Data Management — Admin delete player |
| **Input** | Admin Panel → 4 → 3 → ID: `P100` |
| **Expected Output** | "Player [P100] deleted." |
| **Actual Output** | Player removed; search for `TestPlayer` returns no results |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 16: Admin Add Equipment (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-16 |
| **Function Tested** | 5.7 Data Management — Admin add equipment |
| **Input** | Admin Panel → 4 → 7 → ID: `E999`, Name: `TestBlade`, Type: `ATTACK`, Atk: `50`, Def: `0`, Price: `1000` |
| **Expected Output** | "Equipment [TestBlade] added." |
| **Actual Output** | Equipment added; appears in usage statistics and compatible equipment lists |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 17: Admin Add Team (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-17 |
| **Function Tested** | 5.7 Data Management — Admin add team |
| **Input** | Admin Panel → 4 → 10 → ID: `T999`, Name: `TestTeam`, Members: `P001,P002,P003` |
| **Expected Output** | "Team [TestTeam] added (Members: 3)." |
| **Actual Output** | Team created with 3 assigned members and captain set |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 18: Admin Add Match Record (5.7)
| Field | Detail |
|---|---|
| **Test ID** | TC-18 |
| **Function Tested** | 5.7 Data Management — Admin add match record |
| **Input** | Admin Panel → 4 → 13 → ID: `M999`, Team1: `T001`, Team2: `T002`, Winner: `T001` |
| **Expected Output** | "Match record [M999] added." |
| **Actual Output** | Match record created; appears in match history queries and affects win rate calculation |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 19: File I/O — Save (5.7 Data Persistence)
| Field | Detail |
|---|---|
| **Test ID** | TC-19 |
| **Function Tested** | File I/O — Save system data |
| **Input** | Admin Panel → option 6 |
| **Expected Output** | `system_backup.txt` created with structured data |
| **Actual Output** | "[FileStorageService] System data successfully saved to system_backup.txt". File exists and contains EQUIPMENTS/HEROES/PLAYERS/TEAMS/MATCH_RECORDS sections |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Test 20: File I/O — Load (Data Persistence)
| Field | Detail |
|---|---|
| **Test ID** | TC-20 |
| **Function Tested** | File I/O — Load system data on startup |
| **Input** | Restart program after save (system_backup.txt exists) |
| **Expected Output** | Program loads from file instead of DataInitializer defaults |
| **Actual Output** | "[FileStorageService] Successfully loaded N records from system_backup.txt." Program starts with saved data intact |
| **Result** | ✅ Pass |
| **Bug Found** | None |

## Summary

| Metric | Count |
|---|---|
| Total Test Cases | 20 |
| Passed | 20 |
| Failed | 0 |
| Bugs Found | 0 |

**Test Coverage by Section:**
- 5.1 Player Lookup: TC-04, TC-05
- 5.2 Team Overview: TC-08
- 5.3 Hero Details: TC-06, TC-07
- 5.4 Equipment Statistics: TC-11
- 5.5 Match History: TC-10
- 5.6 Leaderboard: TC-09
- 5.7 Data Management: TC-13, TC-14, TC-15, TC-16, TC-17, TC-18
- 5.8 Authentication: TC-01, TC-02, TC-03
- File I/O Persistence: TC-19, TC-20
- 10.1 Combat Simulation: TC-12
