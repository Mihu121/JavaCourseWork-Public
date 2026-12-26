package util;

import model.*;
import service.GameDataManager;
import java.util.*;

public class DataInitializer {
    
    public static void initData(GameDataManager manager) {
        // 1. Generate 20 pieces of equipment
        List<Equipment> equipments = generateEquipments();
        for (Equipment equipment : equipments) {
            manager.addEquipment(equipment);
        }
        
        // 2. Generate 15 heroes
        List<Hero> heroes = generateHeroes(equipments);
        for (Hero hero : heroes) {
            manager.addHero(hero);
        }
        
        // 3. Generate players
        List<Player> players = generatePlayers(heroes);
        for (Player player : players) {
            manager.addPlayer(player);
        }
        
        // 4. Generate 3 teams
        List<Team> teams = generateTeams(players);
        for (Team team : teams) {
            manager.addTeam(team);
        }
        
        // 5. Generate 10 match records
        List<MatchRecord> matchRecords = generateMatchRecords(teams);
        for (MatchRecord record : matchRecords) {
            manager.addMatchRecord(record);
        }
        
        System.out.println("System Initialized: Loaded " + equipments.size() + " equipments, " 
                           + heroes.size() + " heroes, " + players.size() + " players, " 
                           + teams.size() + " teams, and " + matchRecords.size() + " match records.");
    }
    
    private static List<Equipment> generateEquipments() {
        List<Equipment> equipments = new ArrayList<>();
        // Perfectly matches custom enum: ATTACK, DEFENSE, MAGIC, BOOTS, JUNGLE, SUPPORT
        equipments.add(new Equipment("E001", "Infinity Edge", EquipmentType.ATTACK, 70, 0, 2140));
        equipments.add(new Equipment("E002", "Breaker", EquipmentType.ATTACK, 180, 0, 2950));
        equipments.add(new Equipment("E003", "Boots of Resistance", EquipmentType.BOOTS, 0, 110, 710));
        equipments.add(new Equipment("E004", "Shadow Boots", EquipmentType.BOOTS, 0, 110, 710));
        equipments.add(new Equipment("E005", "Sage's Shelter", EquipmentType.DEFENSE, 0, 200, 2080));
        equipments.add(new Equipment("E006", "Ominous Omen", EquipmentType.DEFENSE, 0, 180, 2080));
        equipments.add(new Equipment("E007", "Scholar's Wrath", EquipmentType.MAGIC, 0, 0, 2300));
        equipments.add(new Equipment("E008", "Void Staff", EquipmentType.MAGIC, 0, 0, 2110));
        equipments.add(new Equipment("E009", "Sanction Blade", EquipmentType.ATTACK, 120, 0, 2050));
        equipments.add(new Equipment("E010", "Nightmare Fang", EquipmentType.MAGIC, 100, 0, 2050));
        equipments.add(new Equipment("E011", "Bloodthirst Blade", EquipmentType.ATTACK, 120, 0, 1740));
        equipments.add(new Equipment("E012", "Armageddon", EquipmentType.ATTACK, 60, 0, 2160));
        equipments.add(new Equipment("E013", "Giant's Grip", EquipmentType.JUNGLE, 0, 120, 2160));
        equipments.add(new Equipment("E014", "Thorned Armor", EquipmentType.DEFENSE, 30, 400, 1950));
        equipments.add(new Equipment("E015", "Witch's Cloak", EquipmentType.DEFENSE, 0, 240, 2080));
        equipments.add(new Equipment("E016", "Swift Shadow", EquipmentType.SUPPORT, 0, 0, 1910));
        equipments.add(new Equipment("E017", "Fatebringer", EquipmentType.ATTACK, 60, 0, 1900));
        equipments.add(new Equipment("E018", "Dawnbreaker", EquipmentType.ATTACK, 180, 0, 2950));
        equipments.add(new Equipment("E019", "Master's Might", EquipmentType.ATTACK, 40, 0, 2100));
        equipments.add(new Equipment("E020", "Frostgrip", EquipmentType.DEFENSE, 0, 240, 1980));
        
        return equipments;
    }
    
    private static List<Hero> generateHeroes(List<Equipment> equipments) {
        List<Hero> heroes = new ArrayList<>();
        String[] heroNames = {"Arthur", "Diaochan", "Li Bai", "Han Xin", "Hou Yi", "Daji", "Luban No.7", "Angela", "Wukong", "Wang Zhaojun", "Zhuge Liang", "Dian Wei", "Zhang Fei", "Guan Yu", "Zhao Yun"};
        HeroType[] heroTypes = {HeroType.WARRIOR, HeroType.MAGE, HeroType.ASSASSIN, HeroType.ASSASSIN, HeroType.MARKSMAN, HeroType.MAGE, HeroType.MARKSMAN, HeroType.MAGE, HeroType.ASSASSIN, HeroType.MAGE, HeroType.MAGE, HeroType.WARRIOR, HeroType.TANK, HeroType.WARRIOR, HeroType.TANK};
        
        Random random = new Random();
        for (int i = 0; i < heroNames.length; i++) {
            // Each hero equipped with exactly 2 different pieces of equipment
            List<Equipment> heroEquipments = new ArrayList<>();
            List<Equipment> shuffled = new ArrayList<>(equipments);
            Collections.shuffle(shuffled, random);
            heroEquipments.add(shuffled.get(0));
            heroEquipments.add(shuffled.get(1));
            
            Hero hero = new Hero("H" + String.format("%03d", i + 1), heroNames[i], heroTypes[i], 
                                 200 + random.nextInt(100), 100 + random.nextInt(50), 3000 + random.nextInt(1000), 
                                 new ArrayList<>(), heroEquipments);
            heroes.add(hero);
        }
        return heroes;
    }
    
    private static List<Player> generatePlayers(List<Hero> heroes) {
        List<Player> players = new ArrayList<>();
        Random random = new Random();
        
        // Default test player
        Player defaultPlayer = new Player("P001", "player", "player123", "player@test.com", new Date(), 15, 0, 5000, 12000);
        defaultPlayer.setLingbao(new Lingbao("L001", "Little Kun", 5, 100, new ArrayList<>(), 3500, 0));
        
        for (int i = 0; i < 3; i++) {
            defaultPlayer.getHeroes().add(heroes.get(i).clone());
        }
        players.add(defaultPlayer);
        
        // Generate 14 additional players, total 15 players (P002 ~ P015), each player has at least 3 heroes
        for (int i = 2; i <= 15; i++) {
            String pid = "P" + String.format("%03d", i);
            Player p = new Player(pid, "player" + i, "player123", "p" + i + "@test.com", new Date(), 
                                  random.nextInt(30) + 1, 0, random.nextInt(10000), random.nextInt(20000));
            p.setLingbao(new Lingbao("L" + String.format("%03d", i), "Lingbao" + i, 1, 50, new ArrayList<>(), random.nextInt(5000), 0));
            // Each player has at least 3 heroes (ensuring no duplicates)
            List<Hero> shuffledHeroes = new ArrayList<>(heroes);
            Collections.shuffle(shuffledHeroes, random);
            for (int j = 0; j < 3; j++) {
                p.getHeroes().add(shuffledHeroes.get(j).clone());
            }
            players.add(p);
        }
        return players;
    }
    
    private static List<Team> generateTeams(List<Player> players) {
        List<Team> teams = new ArrayList<>();
        String[] teamNames = {"Chengdu AG Super Play", "Beijing WB", "Chongqing Wolves"};
        for (int i = 0; i < teamNames.length; i++) {
            Team team = new Team("T00" + (i + 1), teamNames[i], new ArrayList<>(), null);
            teams.add(team);
        }
        
        // 15 players evenly distributed to 3 teams, exactly 5 per team
        for (int i = 0; i < players.size(); i++) {
            Team targetTeam = teams.get(i % teams.size());
            targetTeam.getMembers().add(players.get(i));
        }
        
        for (Team team : teams) {
            if (!team.getMembers().isEmpty()) {
                team.setCaptain(team.getMembers().get(0));
            }
        }
        return teams;
    }
    
    private static List<MatchRecord> generateMatchRecords(List<Team> teams) {
        List<MatchRecord> matchRecords = new ArrayList<>();
        Random random = new Random();
        
        for (int i = 1; i <= 10; i++) {
            Team team1 = teams.get(random.nextInt(teams.size()));
            Team team2 = teams.get(random.nextInt(teams.size()));
            if (team1 == team2) team2 = teams.get((teams.indexOf(team1) + 1) % teams.size());
            
            boolean t1Wins = random.nextBoolean();
            MatchRecord record = new MatchRecord("M" + String.format("%03d", i), new Date(), 
                                                 team1, team2, t1Wins ? team1 : team2, new HashMap<>());
            matchRecords.add(record);
        }
        return matchRecords;
    }
}
