import java.util.*;
import service.GameDataManager;
import service.AuthenticationService;
import service.FileStorageService;
import util.DataInitializer;
import util.LeaderboardUtil;
import util.CombatSimulator;
import util.RecommendationEngine;
import model.*;

public class Main {
    public static void main(String[] args) {
        GameDataManager manager = new GameDataManager();
        // Load data from file first; if file does not exist, use default initialization data
        if (!FileStorageService.loadSystemData(manager)) {
            DataInitializer.initData(manager);
        }
        AuthenticationService authService = new AuthenticationService(manager);
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n==================================");
            System.out.println("   Welcome to Honor of Kings IMS  ");
            System.out.println("==================================");
            System.out.println("1. Player Login");
            System.out.println("2. Admin Login");
            System.out.println("3. Exit");
            System.out.print("Please select an option: ");
            
            String choice = scanner.nextLine();
            if (choice.equals("1")) {
                System.out.print("Enter player username (e.g., player1): ");
                String pUser = scanner.nextLine();
                System.out.print("Enter player password (default: player123): ");
                String pPass = scanner.nextLine();
                Player player = authService.loginPlayer(pUser, pPass);
                if (player != null) showPlayerMenu(player, scanner, manager);
                else System.out.println("Invalid username or password!");
            } else if (choice.equals("2")) {
                System.out.print("Enter admin username (admin): ");
                String aUser = scanner.nextLine();
                System.out.print("Enter admin password (admin123): ");
                String aPass = scanner.nextLine();
                Admin admin = authService.loginAdmin(aUser, aPass);
                if (admin != null) showAdminMenu(admin, scanner, manager);
                else System.out.println("Invalid username or password!");
            } else if (choice.equals("3")) {
                System.out.println("Thank you, goodbye!");
                break;
            } else {
                System.out.println("Invalid option!");
            }
        }
        scanner.close();
    }
    
    private static void showPlayerMenu(Player player, Scanner scanner, GameDataManager manager) {
        while (true) {
            System.out.println("\n--- Player Lobby (" + player.getName() + ") ---");
            System.out.println("1. View Profile & Lingbao Interaction");
            System.out.println("2. View Hero Details");
            System.out.println("3. View Team Overview");
            System.out.println("4. View Leaderboard");
            System.out.println("5. View Match History");
            System.out.println("6. Recommendation");
            System.out.println("7. Edit Profile (Password/Email)");
            System.out.println("8. Logout");
            System.out.print("Please select an option: ");
            
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    displayPlayerProfile(player, manager, scanner);
                    break;
                case "2":
                    System.out.print("Enter hero name to view details: ");
                    String hName = scanner.nextLine();
                    displayHeroDetails(hName, manager);
                    break;
                case "3":
                    for (Team t : manager.getAllTeams()) displayTeamOverview(t, manager);
                    break;
                case "4":
                    LeaderboardUtil.showBattlePowerRanking(manager);
                    break;
                case "5":
                    displayMatchHistory(player, manager);
                    break;
                case "6":
                    showRecommendationMenu(scanner, manager, player);
                    break;
                case "7":
                    editPlayerProfile(player, scanner);
                    break;
                case "8":
                    System.out.println("Logged out successfully.");
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }
    
    private static void showAdminMenu(Admin admin, Scanner scanner, GameDataManager manager) {
        while (true) {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. Player Lookup");
            System.out.println("2. Equipment Statistics");
            System.out.println("3. Combat Simulation");
            System.out.println("4. Data Management");
            System.out.println("5. Recommendation Engine");
            System.out.println("6. Save System Data to File");
            System.out.println("7. Logout");
            System.out.print("Please select an option: ");
            
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    System.out.print("Enter search keyword (ID or name): ");
                    String kw = scanner.nextLine();
                    List<Player> results = manager.search(kw);
                    if (results.isEmpty()) System.out.println("No players found.");
                    for (Player p : results) {
                        System.out.println("\n[Search Results]");
                        System.out.println("ID: " + p.getId() + " | Name: " + p.getName());
                        Team t = manager.getPlayerTeam(p);
                        System.out.println("Team: " + (t != null ? t.getName() : "None"));
                        System.out.println("Win Rate: " + manager.calculatePlayerWinRate(p));
                    }
                    break;
                case "2":
                    System.out.println("\n[Equipment Usage Ranking]");
                    manager.getEquipmentUsageStats().entrySet().stream()
                        .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                        .forEach(e -> System.out.println(e.getKey() + " - Usage count: " + e.getValue()));
                    break;
                case "3":
                    List<Team> teams = manager.getAllTeams();
                    if(teams.size() >= 2) CombatSimulator.simulateMatch(teams.get(0), teams.get(1));
                    else System.out.println("Insufficient team data.");
                    break;
                case "4":
                    showDataManagementMenu(scanner, manager);
                    break;
                case "5":
                    // Recommendation Engine
                    showRecommendationMenu(scanner, manager, null);
                    break;
                case "6":
                    FileStorageService.saveSystemData(manager);
                    break;
                case "7":
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    // Helper display methods
    private static void displayPlayerProfile(Player player, GameDataManager manager, Scanner scanner) {
        System.out.println("\n[Profile] ID: " + player.getId() + " | Level: " + player.getLevel() + " | Gold: " + player.getGold() + " | Battle Power: " + player.getBattlePower());
        System.out.println("Win Rate: " + manager.calculatePlayerWinRate(player));
        System.out.println("Owned Heroes: ");
        for (Hero h : player.getHeroes()) {
            List<Equipment> eqs = h.getEquippedEquipments();
            String eqStr = eqs.isEmpty() ? "None" : eqs.stream().map(Equipment::getName).collect(java.util.stream.Collectors.joining(", "));
            System.out.println(" - " + h.getName() + " (Equipment: " + eqStr + ")");
        }
        
        if (player.getLingbao() != null) {
            Lingbao lb = player.getLingbao();
            System.out.println("\n[Lingbao System] Name: " + lb.getName() + " | Growth Value: " + lb.getGrowthValue());
            System.out.println("1. Interact | 2. Feed | 3. Ranking Blessing | 4. Back");
            String c = scanner.nextLine();
            if(c.equals("1")) lb.interact(player);
            if(c.equals("2")) lb.upgrade();
            if(c.equals("3")) lb.use();
        }
    }

    private static void displayHeroDetails(String name, GameDataManager manager) {
        boolean found = false;
        for (Hero h : manager.getAllHeroes()) {
            if (h.getName().equals(name)) {
                System.out.println("\n[Hero Details] " + h.getName());
                System.out.println("Role: " + h.getType() + " | Base Attack: " + h.getAttack() + " | Base Defense: " + h.getDefense());
                System.out.println("Players owning this hero: " + String.join(", ", manager.getPlayersOwningHero(name)));
                // Compatible equipment display
                List<String> compatEquips = manager.getCompatibleEquipments(h);
                if (compatEquips.isEmpty()) {
                    System.out.println("Compatible Equipment: None");
                } else {
                    System.out.println("Compatible Equipment: " + String.join(", ", compatEquips));
                }
                found = true;
                break;
            }
        }
        if (!found) System.out.println("Hero data not found.");
    }

    private static void displayTeamOverview(Team t, GameDataManager manager) {
        System.out.println("\n[Team Overview] " + t.getName());
        System.out.println("Captain: " + (t.getCaptain() != null ? t.getCaptain().getName() : "None"));
        System.out.print("Members: ");
        t.getMembers().forEach(m -> System.out.print(m.getName() + " "));
        System.out.println();
        // Team statistics
        System.out.println("Average Level: " + String.format("%.1f", manager.calculateTeamAverageLevel(t)));
        System.out.println("Total Matches: " + manager.getTeamTotalMatches(t));
        System.out.println("Team Win Rate: " + manager.calculateTeamWinRate(t));
        Player topPlayer = manager.getTopPlayerInTeam(t);
        System.out.println("Top Player: " + (topPlayer != null ? topPlayer.getName() + " (Battle Power: " + topPlayer.getBattlePower() + ")" : "None"));
    }

    private static void editPlayerProfile(Player player, Scanner scanner) {
        System.out.println("\n[Edit Profile] Current Password: " + player.getPassword() + " | Current Email: " + player.getEmail());
        System.out.print("Enter new password (press Enter to keep current): ");
        String newPass = scanner.nextLine();
        if (!newPass.isEmpty()) {
            player.setPassword(newPass);
            System.out.println("Password updated.");
        }
        System.out.print("Enter new email (press Enter to keep current): ");
        String newEmail = scanner.nextLine();
        if (!newEmail.isEmpty()) {
            player.setEmail(newEmail);
            System.out.println("Email updated.");
        }
        if (newPass.isEmpty() && newEmail.isEmpty()) {
            System.out.println("No changes made.");
        }
    }

    private static void showDataManagementMenu(Scanner scanner, GameDataManager manager) {
        while (true) {
            System.out.println("\n--- Data Management ---");
            System.out.println("[Player]   1.Add   2.Edit   3.Delete");
            System.out.println("[Hero]     4.Add   5.Edit   6.Delete");
            System.out.println("[Equipment] 7.Add  8.Edit   9.Delete");
            System.out.println("[Team]    10.Add  11.Edit  12.Delete");
            System.out.println("[Match]   13.Add  14.Delete");
            System.out.println("15. Return");
            System.out.print("Please select an option: ");

            String choice = scanner.nextLine();
            switch (choice) {
                // ===== Player =====
                case "1":
                    System.out.print("Enter player ID: ");
                    String pId = scanner.nextLine();
                    System.out.print("Enter player name: ");
                    String pName = scanner.nextLine();
                    System.out.print("Enter player password: ");
                    String pPass = scanner.nextLine();
                    System.out.print("Enter player email: ");
                    String pEmail = scanner.nextLine();
                    Player newPlayer = new Player(pId, pName, pPass, pEmail, new Date(), 1, 0, 1000, 500);
                    manager.addPlayer(newPlayer);
                    System.out.println("Player [" + pName + "] added.");
                    break;
                case "2":
                    System.out.print("Enter player ID to edit: ");
                    String editId = scanner.nextLine();
                    Player editPlayer = manager.getPlayer(editId);
                    if (editPlayer == null) {
                        System.out.println("Player not found.");
                    } else {
                        editPlayerProfile(editPlayer, scanner);
                    }
                    break;
                case "3":
                    System.out.print("Enter player ID to delete: ");
                    String delPId = scanner.nextLine();
                    if (manager.getPlayer(delPId) != null) {
                        manager.removePlayer(delPId);
                        System.out.println("Player [" + delPId + "] deleted.");
                    } else {
                        System.out.println("Player not found.");
                    }
                    break;

                // ===== Hero =====
                case "4":
                    System.out.print("Enter hero ID: ");
                    String hId = scanner.nextLine();
                    System.out.print("Enter hero name: ");
                    String hNameInput = scanner.nextLine();
                    Hero newHero = new Hero();
                    newHero.setHeroId(hId);
                    newHero.setName(hNameInput);
                    newHero.setType(HeroType.WARRIOR);
                    newHero.setAttack(100);
                    newHero.setDefense(80);
                    newHero.setHealth(3000);
                    manager.addHero(newHero);
                    System.out.println("Hero [" + hNameInput + "] added.");
                    break;
                case "5":
                    System.out.print("Enter hero ID to edit: ");
                    String editHId = scanner.nextLine();
                    Hero editHero = manager.getHero(editHId);
                    if (editHero == null) {
                        System.out.println("Hero not found.");
                    } else {
                        System.out.println("Current hero name: " + editHero.getName() + " | Attack: " + editHero.getAttack() + " | Defense: " + editHero.getDefense());
                        System.out.print("Enter new name (press Enter to keep current): ");
                        String newHName = scanner.nextLine();
                        if (!newHName.isEmpty()) editHero.setName(newHName);
                        System.out.print("Enter new attack (press Enter to keep current): ");
                        String atkStr = scanner.nextLine();
                        if (!atkStr.isEmpty()) editHero.setAttack(Integer.parseInt(atkStr));
                        System.out.print("Enter new defense (press Enter to keep current): ");
                        String defStr = scanner.nextLine();
                        if (!defStr.isEmpty()) editHero.setDefense(Integer.parseInt(defStr));
                        System.out.println("Hero updated.");
                    }
                    break;
                case "6":
                    System.out.print("Enter hero ID to delete: ");
                    String delHId = scanner.nextLine();
                    if (manager.getHero(delHId) != null) {
                        manager.removeHero(delHId);
                        System.out.println("Hero [" + delHId + "] deleted.");
                    } else {
                        System.out.println("Hero not found.");
                    }
                    break;

                // ===== Equipment =====
                case "7":
                    System.out.print("Enter equipment ID: ");
                    String eId = scanner.nextLine();
                    System.out.print("Enter equipment name: ");
                    String eName = scanner.nextLine();
                    System.out.println("Available equipment types: ATTACK DEFENSE MAGIC BOOTS JUNGLE SUPPORT");
                    System.out.print("Enter equipment type: ");
                    String eTypeStr = scanner.nextLine().toUpperCase();
                    EquipmentType eType;
                    try {
                        eType = EquipmentType.valueOf(eTypeStr);
                    } catch (IllegalArgumentException ex) {
                        System.out.println("Invalid equipment type, defaulting to ATTACK.");
                        eType = EquipmentType.ATTACK;
                    }
                    System.out.print("Enter attack bonus: ");
                    int eAtk = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter defense bonus: ");
                    int eDef = Integer.parseInt(scanner.nextLine());
                    System.out.print("Enter price: ");
                    int ePrice = Integer.parseInt(scanner.nextLine());
                    Equipment newEq = new Equipment(eId, eName, eType, eAtk, eDef, ePrice);
                    manager.addEquipment(newEq);
                    System.out.println("Equipment [" + eName + "] added.");
                    break;
                case "8":
                    System.out.print("Enter equipment ID to edit: ");
                    String editEId = scanner.nextLine();
                    Equipment editEq = manager.getEquipment(editEId);
                    if (editEq == null) {
                        System.out.println("Equipment not found.");
                    } else {
                        System.out.println("Current equipment: " + editEq.getName() + " | Type: " + editEq.getType() + " | Attack:+" + editEq.getAttackBonus() + " | Defense:+" + editEq.getDefenseBonus() + " | Price:" + editEq.getPrice());
                        System.out.print("Enter new name (press Enter to keep current): ");
                        String newEName = scanner.nextLine();
                        if (!newEName.isEmpty()) editEq.setName(newEName);
                        System.out.print("Enter new attack bonus (press Enter to keep current): ");
                        String eAtkStr = scanner.nextLine();
                        if (!eAtkStr.isEmpty()) editEq.setAttackBonus(Integer.parseInt(eAtkStr));
                        System.out.print("Enter new defense bonus (press Enter to keep current): ");
                        String eDefStr = scanner.nextLine();
                        if (!eDefStr.isEmpty()) editEq.setDefenseBonus(Integer.parseInt(eDefStr));
                        System.out.print("Enter new price (press Enter to keep current): ");
                        String ePriceStr = scanner.nextLine();
                        if (!ePriceStr.isEmpty()) editEq.setPrice(Integer.parseInt(ePriceStr));
                        System.out.println("Equipment updated.");
                    }
                    break;
                case "9":
                    System.out.print("Enter equipment ID to delete: ");
                    String delEId = scanner.nextLine();
                    if (manager.getEquipment(delEId) != null) {
                        manager.removeEquipment(delEId);
                        System.out.println("Equipment [" + delEId + "] deleted.");
                    } else {
                        System.out.println("Equipment not found.");
                    }
                    break;

                // ===== Team =====
                case "10":
                    System.out.print("Enter team ID: ");
                    String tId = scanner.nextLine();
                    System.out.print("Enter team name: ");
                    String tName = scanner.nextLine();
                    Team newTeam = new Team(tId, tName, new ArrayList<>(), null);
                    // Optional: add existing players as members
                    System.out.print("Enter member IDs (comma separated for multiple, press Enter to skip): ");
                    String memberIdsStr = scanner.nextLine();
                    if (!memberIdsStr.isEmpty()) {
                        for (String mid : memberIdsStr.split(",")) {
                            Player member = manager.getPlayer(mid.trim());
                            if (member != null) newTeam.getMembers().add(member);
                        }
                    }
                    if (!newTeam.getMembers().isEmpty()) newTeam.setCaptain(newTeam.getMembers().get(0));
                    manager.addTeam(newTeam);
                    System.out.println("Team [" + tName + "] added (members: " + newTeam.getMembers().size() + ").");
                    break;
                case "11":
                    System.out.print("Enter team ID to edit: ");
                    String editTId = scanner.nextLine();
                    Team editTeam = manager.getTeam(editTId);
                    if (editTeam == null) {
                        System.out.println("Team not found.");
                    } else {
                        System.out.println("Current team: " + editTeam.getName() + " | Captain: " + (editTeam.getCaptain() != null ? editTeam.getCaptain().getName() : "None"));
                        System.out.print("Members: ");
                        for (Player m : editTeam.getMembers()) System.out.print(m.getName() + " ");
                        System.out.println();
                        System.out.print("Enter new name (press Enter to keep current): ");
                        String newTName = scanner.nextLine();
                        if (!newTName.isEmpty()) editTeam.setName(newTName);
                        System.out.print("Enter member ID to add (press Enter to skip): ");
                        String addMId = scanner.nextLine();
                        if (!addMId.isEmpty()) {
                            Player addMember = manager.getPlayer(addMId.trim());
                            if (addMember != null && !editTeam.getMembers().contains(addMember)) {
                                editTeam.getMembers().add(addMember);
                                System.out.println("Member [" + addMember.getName() + "] added.");
                            } else {
                                System.out.println("Player not found or already a team member.");
                            }
                        }
                        System.out.print("Enter member ID to remove (press Enter to skip): ");
                        String rmMId = scanner.nextLine();
                        if (!rmMId.isEmpty()) {
                            Player rmMember = manager.getPlayer(rmMId.trim());
                            if (rmMember != null) {
                                editTeam.getMembers().remove(rmMember);
                                if (editTeam.getCaptain() == rmMember) {
                                    editTeam.setCaptain(editTeam.getMembers().isEmpty() ? null : editTeam.getMembers().get(0));
                                }
                                System.out.println("Member [" + rmMember.getName() + "] removed.");
                            }
                        }
                        System.out.print("Enter new captain ID (press Enter to keep current): ");
                        String newCaptId = scanner.nextLine();
                        if (!newCaptId.isEmpty()) {
                            Player newCapt = manager.getPlayer(newCaptId.trim());
                            if (newCapt != null && editTeam.getMembers().contains(newCapt)) {
                                editTeam.setCaptain(newCapt);
                                System.out.println("Captain updated to [" + newCapt.getName() + "].");
                            } else {
                                System.out.println("Player is not a team member.");
                            }
                        }
                        System.out.println("Team updated.");
                    }
                    break;
                case "12":
                    System.out.print("Enter team ID to delete: ");
                    String delTId = scanner.nextLine();
                    if (manager.getTeam(delTId) != null) {
                        manager.removeTeam(delTId);
                        System.out.println("Team [" + delTId + "] deleted.");
                    } else {
                        System.out.println("Team not found.");
                    }
                    break;

                // ===== Match Record =====
                case "13":
                    System.out.print("Enter match record ID: ");
                    String mId = scanner.nextLine();
                    System.out.print("Enter Team 1 ID: ");
                    String t1Id = scanner.nextLine();
                    Team t1 = manager.getTeam(t1Id);
                    if (t1 == null) { System.out.println("Team 1 not found."); break; }
                    System.out.print("Enter Team 2 ID: ");
                    String t2Id = scanner.nextLine();
                    Team t2 = manager.getTeam(t2Id);
                    if (t2 == null) { System.out.println("Team 2 not found."); break; }
                    if (t1 == t2) { System.out.println("Teams cannot be the same."); break; }
                    System.out.print("Enter winner team ID (" + t1Id + " or " + t2Id + "): ");
                    String winnerId = scanner.nextLine();
                    Team winner = winnerId.equals(t1Id) ? t1 : (winnerId.equals(t2Id) ? t2 : null);
                    if (winner == null) { System.out.println("Invalid winner ID."); break; }
                    MatchRecord newMatch = new MatchRecord(mId, new Date(), t1, t2, winner, new HashMap<>());
                    manager.addMatchRecord(newMatch);
                    System.out.println("Match record [" + mId + "] added.");
                    break;
                case "14":
                    System.out.print("Enter match record ID to delete: ");
                    String delMId = scanner.nextLine();
                    if (manager.getMatchRecord(delMId) != null) {
                        manager.removeMatchRecord(delMId);
                        System.out.println("Match record [" + delMId + "] deleted.");
                    } else {
                        System.out.println("Match record not found.");
                    }
                    break;

                case "15":
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void showRecommendationMenu(Scanner scanner, GameDataManager manager, Player currentPlayer) {
        while (true) {
            System.out.println("\n--- Recommendation Engine ---");
            System.out.println("1. Recommend Heroes for Player");
            System.out.println("2. Recommend Equipment for Hero");
            System.out.println("3. Equipment Score Ranking");
            System.out.println("4. Return");
            System.out.print("Please select an option: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    // If entered from player menu, recommend for self; otherwise ask for player ID
                    Player targetPlayer = currentPlayer;
                    if (targetPlayer == null) {
                        System.out.print("Enter player ID: ");
                        String pid = scanner.nextLine();
                        targetPlayer = manager.getPlayer(pid);
                    }
                    if (targetPlayer != null) {
                        List<String> recs = RecommendationEngine.recommendHeroes(targetPlayer, manager);
                        System.out.println("\n[Recommended Heroes] For player [" + targetPlayer.getName() + "], recommended as follows (based on hero pick rate & type matching): ");
                        if (recs.isEmpty()) {
                            System.out.println("No recommendations available.");
                        } else {
                            for (int i = 0; i < recs.size(); i++) {
                                System.out.println((i + 1) + ". " + recs.get(i));
                            }
                        }
                    } else {
                        System.out.println("Player not found.");
                    }
                    break;
                case "2":
                    System.out.print("Enter hero name: ");
                    String heroName = scanner.nextLine();
                    Hero targetHero = null;
                    for (Hero h : manager.getAllHeroes()) {
                        if (h.getName().equals(heroName)) { targetHero = h; break; }
                    }
                    if (targetHero != null) {
                        List<String> eqRecs = RecommendationEngine.recommendEquipments(targetHero, manager);
                        System.out.println("\n[Recommended Equipment] For hero [" + heroName + "], recommended equipment (based on usage frequency & type compatibility): ");
                        if (eqRecs.isEmpty()) {
                            System.out.println("No recommendations available.");
                        } else {
                            for (int i = 0; i < eqRecs.size(); i++) {
                                System.out.println((i + 1) + ". " + eqRecs.get(i));
                            }
                        }
                    } else {
                        System.out.println("Hero not found.");
                    }
                    break;
                case "3":
                    System.out.println("\n[Equipment Score Ranking] (Formula: usage count x 10 + attack bonus + defense bonus)");
                    List<Map.Entry<String, Integer>> ranking = RecommendationEngine.rankEquipmentsByScore(manager);
                    if (ranking.isEmpty()) {
                        System.out.println("No equipment data available.");
                    } else {
                        for (int i = 0; i < ranking.size(); i++) {
                            Map.Entry<String, Integer> entry = ranking.get(i);
                            System.out.println((i + 1) + ". " + entry.getKey() + " - Score: " + entry.getValue());
                        }
                    }
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option!");
            }
        }
    }

    private static void displayMatchHistory(Player p, GameDataManager manager) {
        System.out.println("\n[Match History]");
        for (MatchRecord r : manager.getAllMatchRecords()) {
            if (r.getTeam1().getMembers().contains(p) || r.getTeam2().getMembers().contains(p)) {
                String result = r.getWinner().getMembers().contains(p) ? "Victory" : "Defeat";
                // Collect all hero names owned by players on both sides
                Set<String> heroesPicked = new HashSet<>();
                for (Player member : r.getTeam1().getMembers()) {
                    for (Hero h : member.getHeroes()) {
                        heroesPicked.add(h.getName());
                    }
                }
                for (Player member : r.getTeam2().getMembers()) {
                    for (Hero h : member.getHeroes()) {
                        heroesPicked.add(h.getName());
                    }
                }
                System.out.println(r.getMatchTime() + " | VS " + 
                    (r.getTeam1().getMembers().contains(p) ? r.getTeam2().getName() : r.getTeam1().getName()) + 
                    " | Result: " + result);
                System.out.println("  Participating Heroes: " + String.join(", ", heroesPicked));
                // Display global pick rate for each hero
                System.out.print("  Hero Pick Rate: ");
                List<String> rateList = new ArrayList<>();
                for (String heroName : heroesPicked) {
                    double rate = manager.getHeroPickRate(heroName);
                    rateList.add(heroName + " " + String.format("%.1f%%", rate));
                }
                System.out.println(String.join(" | ", rateList));
                System.out.println();
            }
        }
    }
}
