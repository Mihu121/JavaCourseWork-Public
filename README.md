# Honor of Kings · Team Manager

**A Java console project by [Hui Meng](https://github.com/Mihu121)** · [中文介绍](README.zh-CN.md) · [Class diagram](docs/uml.png) · [Design notes](docs/design.md)

I used *Honor of Kings* as the setting for my Java coursework. One design question runs through the project. **If two players own the same hero, what should they share?** A hero’s name can come from a common catalogue, but changing one player’s equipment shouldn’t change another player’s build.

The project grew around that distinction. You can look up a player, follow their team’s match history, compare equipment and run a duel between two team captains’ heroes. Everything runs locally with sample data.

## Run it

These commands were tested with **JDK 17**. Open a terminal at the repository root and make sure both `javac` and `java` are on your path.

```sh
javac -encoding UTF-8 -d build/classes -sourcepath src src/Main.java
java -cp build/classes Main
```

No build tool, database or external libraries are required. On a fresh start, the program creates **15 players, 3 teams, 15 heroes, 20 items and 10 match records**. Equipment, stats and results can vary between runs.

## Try it in a minute

| Sign in | Demo account | What to try |
| --- | --- | --- |
| `1` Player | `player` / `player123` | Choose `2` and enter `Arthur`. Then choose `6` → `2` and enter `Arthur` again to compare compatible items with the ranked suggestions. |
| `2` Admin | `admin` / `admin123` | Choose `1` and enter `P001` to find the same player. Choose `3` for a turn-by-turn duel. |

Use `4` to leave the recommendation menu and `8` to log out of the player lobby. The first player’s name is `player`, even though the login screen suggests `player1`.

<details>
<summary>See a sample hero recommendation from a local run</summary>

```text
1. Dian Wei (Score: 100.0 | Pick Rate: 100.0% | Type Matched)
```

The ranking skips heroes the player already owns. A familiar role adds 60 points and the percentage shown as “Pick Rate” contributes up to 40. In this example, `60 + 0.4 × 100 = 100`. The percentage measures how often someone on either team **owned** that hero. The sample records don’t say who actually played them.

</details>

## Inside the project

| Question | Where to look |
| --- | --- |
| How does a player get a separate equipment list? | [Hero.clone](src/model/Hero.java) and [sample data](src/util/DataInitializer.java) |
| What happens when two players tie on battle power? | [LeaderboardUtil](src/util/LeaderboardUtil.java) breaks the tie by level. |
| How do items change the result of a duel? | [CombatSimulator](src/util/CombatSimulator.java) sums attack and defence bonuses before rolling for a critical hit. |
| How are saved teams linked back to players? | [FileStorageService](src/service/FileStorageService.java) rebuilds references from IDs. |

[Browse the source](src) · [Walk through the design](docs/design.md) · [Read the 20 manual test cases](docs/test-cases.md)

## Saving a session

Choose `6` in the admin panel to write `system_backup.txt` in the working directory. Start the program from the same directory to reload it. For fresh sample data, move the backup aside before restarting.

This is a local demo. It stores passwords in plain text, so use the sample accounts and keep the backup private. Reloading restores the main records but leaves out details such as Lingbao growth and original match timestamps. [Project scope and possible improvements](docs/plan.md)
