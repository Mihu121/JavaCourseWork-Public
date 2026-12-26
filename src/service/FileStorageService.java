package service;

import java.io.*;
import java.util.*;
import model.*;

public class FileStorageService {

    private static final String FILE_NAME = "system_backup.txt";

    // ==================== Save (Structured Format) ====================

    /**
     * Saves all system data to system_backup.txt in structured format enabling full save-load cycle.
     */
    public static void saveSystemData(GameDataManager manager) {
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(FILE_NAME));

            writer.write("[EQUIPMENTS]");
            writer.newLine();
            for (Equipment eq : manager.getAllEquipments()) {
                writer.write(String.join("|",
                    eq.getEquipmentId(),
                    eq.getName(),
                    eq.getType().name(),
                    String.valueOf(eq.getAttackBonus()),
                    String.valueOf(eq.getDefenseBonus()),
                    String.valueOf(eq.getPrice())));
                writer.newLine();
            }

            writer.write("[HEROES]");
            writer.newLine();
            for (Hero h : manager.getAllHeroes()) {
                List<String> eqIds = new ArrayList<>();
                if (h.getEquippedEquipments() != null) {
                    for (Equipment eq : h.getEquippedEquipments()) {
                        eqIds.add(eq.getEquipmentId());
                    }
                }
                writer.write(String.join("|",
                    h.getHeroId(),
                    h.getName(),
                    h.getType().name(),
                    String.valueOf(h.getAttack()),
                    String.valueOf(h.getDefense()),
                    String.valueOf(h.getHealth()),
                    String.join(",", eqIds)));
                writer.newLine();
            }

            writer.write("[PLAYERS]");
            writer.newLine();
            for (Player p : manager.getAllPlayers()) {
                List<String> heroIds = new ArrayList<>();
                if (p.getHeroes() != null) {
                    for (Hero h : p.getHeroes()) {
                        heroIds.add(h.getHeroId());
                    }
                }
                writer.write(String.join("|",
                    p.getId(),
                    p.getName(),
                    p.getPassword(),
                    p.getEmail(),
                    String.valueOf(p.getLevel()),
                    String.valueOf(p.getExperience()),
                    String.valueOf(p.getGold()),
                    String.valueOf(p.getBattlePower()),
                    String.join(",", heroIds)));
                writer.newLine();
            }

            writer.write("[TEAMS]");
            writer.newLine();
            for (Team t : manager.getAllTeams()) {
                List<String> memberIds = new ArrayList<>();
                if (t.getMembers() != null) {
                    for (Player m : t.getMembers()) {
                        memberIds.add(m.getId());
                    }
                }
                String captainId = t.getCaptain() != null ? t.getCaptain().getId() : "";
                writer.write(String.join("|",
                    t.getTeamId(),
                    t.getName(),
                    String.join(",", memberIds),
                    captainId));
                writer.newLine();
            }

            writer.write("[MATCH_RECORDS]");
            writer.newLine();
            for (MatchRecord r : manager.getAllMatchRecords()) {
                writer.write(String.join("|",
                    r.getRecordId(),
                    String.valueOf(r.getMatchTime().getTime()),
                    r.getTeam1().getTeamId(),
                    r.getTeam2().getTeamId(),
                    r.getWinner().getTeamId()));
                writer.newLine();
            }

            System.out.println("[FileStorageService] System data successfully saved to " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("[FileStorageService] Save failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException ignored) {}
            }
        }
    }

    // ==================== Load ====================

    /**
     * Loads data from system_backup.txt and populates the GameDataManager.
     * If the file does not exist, returns false so the caller can fall back to DataInitializer defaults.
     *
     * @param manager the GameDataManager to populate (may be empty or contain existing data)
     * @return true if loaded successfully, false if file not found or parsing failed
     */
    public static boolean loadSystemData(GameDataManager manager) {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            System.out.println("[FileStorageService] Backup file " + FILE_NAME + " not found. Using default data.");
            return false;
        }

        // Temporary storage: ID -> Object
        Map<String, Equipment> eqMap = new LinkedHashMap<>();
        Map<String, Hero> heroMap = new LinkedHashMap<>();
        Map<String, Player> playerMap = new LinkedHashMap<>();
        Map<String, Team> teamMap = new LinkedHashMap<>();
        Map<String, MatchRecord> matchMap = new LinkedHashMap<>();

        // Deferred relationship data (resolve after all objects are created)
        Map<String, List<String>> heroEquipLinks = new LinkedHashMap<>();
        Map<String, List<String>> playerHeroLinks = new LinkedHashMap<>();
        Map<String, List<String>> teamMemberLinks = new LinkedHashMap<>();
        Map<String, String> teamCaptainLinks = new LinkedHashMap<>();
        // Match links: recordId -> [team1Id, team2Id, winnerId]
        Map<String, String[]> matchLinks = new LinkedHashMap<>();

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(FILE_NAME));
            String line;
            String section = "";

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("[") && line.endsWith("]")) {
                    section = line.substring(1, line.length() - 1);
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                switch (section) {
                    case "EQUIPMENTS":
                        if (parts.length >= 6) {
                            Equipment eq = new Equipment(
                                parts[0], parts[1],
                                EquipmentType.valueOf(parts[2]),
                                Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]),
                                Integer.parseInt(parts[5]));
                            eqMap.put(eq.getEquipmentId(), eq);
                        }
                        break;

                    case "HEROES":
                        if (parts.length >= 6) {
                            Hero hero = new Hero();
                            hero.setHeroId(parts[0]);
                            hero.setName(parts[1]);
                            hero.setType(HeroType.valueOf(parts[2]));
                            hero.setAttack(Integer.parseInt(parts[3]));
                            hero.setDefense(Integer.parseInt(parts[4]));
                            hero.setHealth(Integer.parseInt(parts[5]));
                            heroMap.put(hero.getHeroId(), hero);

                            if (parts.length >= 7 && !parts[6].isEmpty()) {
                                List<String> eqIds = new ArrayList<>();
                                for (String eqId : parts[6].split(",")) {
                                    if (!eqId.trim().isEmpty()) eqIds.add(eqId.trim());
                                }
                                if (!eqIds.isEmpty()) heroEquipLinks.put(hero.getHeroId(), eqIds);
                            }
                        }
                        break;

                    case "PLAYERS":
                        if (parts.length >= 8) {
                            Player p = new Player(
                                parts[0], parts[1], parts[2], parts[3],
                                new Date(),
                                Integer.parseInt(parts[4]),
                                Integer.parseInt(parts[5]),
                                Integer.parseInt(parts[6]),
                                Integer.parseInt(parts[7]));
                            playerMap.put(p.getId(), p);

                            if (parts.length >= 9 && !parts[8].isEmpty()) {
                                List<String> hIds = new ArrayList<>();
                                for (String hId : parts[8].split(",")) {
                                    if (!hId.trim().isEmpty()) hIds.add(hId.trim());
                                }
                                if (!hIds.isEmpty()) playerHeroLinks.put(p.getId(), hIds);
                            }
                        }
                        break;

                    case "TEAMS":
                        if (parts.length >= 3) {
                            Team t = new Team(parts[0], parts[1], new ArrayList<>(), null);
                            teamMap.put(t.getTeamId(), t);

                            if (!parts[2].isEmpty()) {
                                List<String> mIds = new ArrayList<>();
                                for (String mId : parts[2].split(",")) {
                                    if (!mId.trim().isEmpty()) mIds.add(mId.trim());
                                }
                                if (!mIds.isEmpty()) teamMemberLinks.put(t.getTeamId(), mIds);
                            }
                            if (parts.length >= 4 && !parts[3].isEmpty()) {
                                teamCaptainLinks.put(t.getTeamId(), parts[3]);
                            }
                        }
                        break;

                    case "MATCH_RECORDS":
                        if (parts.length >= 5) {
                            matchLinks.put(parts[0], new String[]{parts[2], parts[3], parts[4]});
                        }
                        break;
                }
            }

            // ---- Resolve relationships ----
            // 1. Hero equipment
            for (Map.Entry<String, List<String>> entry : heroEquipLinks.entrySet()) {
                Hero hero = heroMap.get(entry.getKey());
                if (hero != null) {
                    List<Equipment> list = hero.getEquippedEquipments() != null
                        ? new ArrayList<>(hero.getEquippedEquipments()) : new ArrayList<>();
                    for (String eqId : entry.getValue()) {
                        Equipment eq = eqMap.get(eqId);
                        if (eq != null) list.add(eq);
                    }
                    hero.setEquippedEquipments(list);
                }
            }

            // 2. Player heroes
            for (Map.Entry<String, List<String>> entry : playerHeroLinks.entrySet()) {
                Player player = playerMap.get(entry.getKey());
                if (player != null) {
                    List<Hero> list = player.getHeroes() != null
                        ? new ArrayList<>(player.getHeroes()) : new ArrayList<>();
                    for (String hId : entry.getValue()) {
                        Hero hero = heroMap.get(hId);
                        if (hero != null) list.add(hero);
                    }
                    player.setHeroes(list);
                }
            }

            // 3. Team members
            for (Map.Entry<String, List<String>> entry : teamMemberLinks.entrySet()) {
                Team team = teamMap.get(entry.getKey());
                if (team != null) {
                    for (String pId : entry.getValue()) {
                        Player player = playerMap.get(pId);
                        if (player != null) team.getMembers().add(player);
                    }
                }
            }
            // Captain
            for (Map.Entry<String, String> entry : teamCaptainLinks.entrySet()) {
                Team team = teamMap.get(entry.getKey());
                if (team != null) {
                    team.setCaptain(playerMap.get(entry.getValue()));
                }
            }

            // 4. Match records
            for (Map.Entry<String, String[]> entry : matchLinks.entrySet()) {
                Team t1 = teamMap.get(entry.getValue()[0]);
                Team t2 = teamMap.get(entry.getValue()[1]);
                Team winner = teamMap.get(entry.getValue()[2]);
                if (t1 != null && t2 != null && winner != null) {
                    MatchRecord r = new MatchRecord(entry.getKey(), new Date(), t1, t2, winner, new HashMap<>());
                    matchMap.put(r.getRecordId(), r);
                }
            }

        } catch (IOException | NumberFormatException e) {
            System.err.println("[FileStorageService] Failed to load data: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
        }

        // ---- Write to manager ----
        for (Equipment eq : eqMap.values()) manager.addEquipment(eq);
        for (Hero h : heroMap.values()) manager.addHero(h);
        for (Player p : playerMap.values()) manager.addPlayer(p);
        for (Team t : teamMap.values()) manager.addTeam(t);
        for (MatchRecord r : matchMap.values()) manager.addMatchRecord(r);

        int total = eqMap.size() + heroMap.size() + playerMap.size() + teamMap.size() + matchMap.size();
        System.out.println("[FileStorageService] Successfully loaded " + total + " records from " + FILE_NAME + ".");
        return true;
    }
}
