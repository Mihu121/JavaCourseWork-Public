package service;

import java.util.*;
import java.util.stream.Collectors;
import model.*;

public class GameDataManager implements Searchable<Player> {
    private Map<String, Player> players;
    private Map<String, Hero> heroes;
    private Map<String, Equipment> equipments;
    private Map<String, Team> teams;
    private Map<String, MatchRecord> matchRecords;

    public GameDataManager() {
        this.players = new HashMap<>();
        this.heroes = new HashMap<>();
        this.equipments = new HashMap<>();
        this.teams = new HashMap<>();
        this.matchRecords = new HashMap<>();
    }

    // Basic CRUD methods unchanged
    public void addPlayer(Player player) { players.put(player.getId(), player); }
    public Player getPlayer(String id) { return players.get(id); }
    public List<Player> getAllPlayers() { return new ArrayList<>(players.values()); }
    public void removePlayer(String id) { players.remove(id); }

    public void addHero(Hero hero) { heroes.put(hero.getHeroId(), hero); }
    public Hero getHero(String id) { return heroes.get(id); }
    public List<Hero> getAllHeroes() { return new ArrayList<>(heroes.values()); }
    public void removeHero(String id) { heroes.remove(id); }

    public void addEquipment(Equipment equipment) { equipments.put(equipment.getEquipmentId(), equipment); }
    public Equipment getEquipment(String id) { return equipments.get(id); }
    public List<Equipment> getAllEquipments() { return new ArrayList<>(equipments.values()); }
    public void removeEquipment(String id) { equipments.remove(id); }

    public void addTeam(Team team) { teams.put(team.getTeamId(), team); }
    public Team getTeam(String id) { return teams.get(id); }
    public List<Team> getAllTeams() { return new ArrayList<>(teams.values()); }
    public void removeTeam(String id) { teams.remove(id); }

    public void addMatchRecord(MatchRecord matchRecord) { matchRecords.put(matchRecord.getRecordId(), matchRecord); }
    public MatchRecord getMatchRecord(String id) { return matchRecords.get(id); }
    public List<MatchRecord> getAllMatchRecords() { return new ArrayList<>(matchRecords.values()); }
    public void removeMatchRecord(String id) { matchRecords.remove(id); }

    // --- Advanced business query methods (Requirements 5.1 - 5.7) ---

    // Get the team a player belongs to
    public Team getPlayerTeam(Player player) {
        for (Team team : teams.values()) {
            if (team.getMembers().contains(player)) {
                return team;
            }
        }
        return null;
    }

    // Calculate player win rate (returns percentage string)
    public String calculatePlayerWinRate(Player player) {
        long totalMatches = matchRecords.values().stream()
            .filter(m -> m.getTeam1().getMembers().contains(player) || m.getTeam2().getMembers().contains(player))
            .count();
        if (totalMatches == 0) return "0.0%";
        long wins = matchRecords.values().stream()
            .filter(m -> m.getWinner().getMembers().contains(player))
            .count();
        return String.format("%.1f%%", (double) wins / totalMatches * 100);
    }

    // Equipment usage statistics (Requirement 5.4)
    public Map<String, Integer> getEquipmentUsageStats() {
        Map<String, Integer> usage = new HashMap<>();
        for (Player player : players.values()) {
            for (Hero hero : player.getHeroes()) {
                for (Equipment eq : hero.getEquippedEquipments()) {
                    if (eq != null) {
                        String eqName = eq.getName();
                        usage.put(eqName, usage.getOrDefault(eqName, 0) + 1);
                    }
                }
            }
        }
        return usage;
    }

    // Get all players owning a specific hero (Requirement 5.3)
    public List<String> getPlayersOwningHero(String heroName) {
        List<String> owners = new ArrayList<>();
        for (Player player : players.values()) {
            for (Hero hero : player.getHeroes()) {
                if (hero.getName().equals(heroName)) {
                    owners.add(player.getName());
                    break;
                }
            }
        }
        return owners;
    }

    // --- Team statistics methods (Requirement 5.2) ---

    /**
     * Calculate team average level
     */
    public double calculateTeamAverageLevel(Team team) {
        if (team == null || team.getMembers().isEmpty()) return 0.0;
        int totalLevel = 0;
        for (Player member : team.getMembers()) {
            totalLevel += member.getLevel();
        }
        return (double) totalLevel / team.getMembers().size();
    }

    /**
     * Get total match count for team
     */
    public int getTeamTotalMatches(Team team) {
        if (team == null) return 0;
        int total = 0;
        for (MatchRecord record : matchRecords.values()) {
            if (record.getTeam1() == team || record.getTeam2() == team) {
                total++;
            }
        }
        return total;
    }

    /**
     * Calculate team win rate (returns percentage string)
     */
    public String calculateTeamWinRate(Team team) {
        if (team == null) return "0.0%";
        int total = getTeamTotalMatches(team);
        if (total == 0) return "0.0%";
        int wins = 0;
        for (MatchRecord record : matchRecords.values()) {
            if (record.getWinner() == team) {
                wins++;
            }
        }
        return String.format("%.1f%%", (double) wins / total * 100);
    }

    /**
     * Get top player in team
     */
    public Player getTopPlayerInTeam(Team team) {
        if (team == null || team.getMembers().isEmpty()) return null;
        Player top = team.getMembers().get(0);
        for (Player member : team.getMembers()) {
            if (member.getBattlePower() > top.getBattlePower()) {
                top = member;
            }
        }
        return top;
    }

    // --- Hero pick rate (Requirement 5.5) ---

    /**
     * Calculate hero pick rate (matches containing hero / total matches)
     */
    public double getHeroPickRate(String heroName) {
        long totalMatches = matchRecords.size();
        if (totalMatches == 0) return 0.0;
        long matchesWithHero = 0;
        for (MatchRecord record : matchRecords.values()) {
            Set<Player> allPlayers = new HashSet<>();
            allPlayers.addAll(record.getTeam1().getMembers());
            allPlayers.addAll(record.getTeam2().getMembers());
            boolean heroPicked = false;
            for (Player p : allPlayers) {
                for (Hero h : p.getHeroes()) {
                    if (h.getName().equals(heroName)) {
                        heroPicked = true;
                        break;
                    }
                }
                if (heroPicked) break;
            }
            if (heroPicked) matchesWithHero++;
        }
        return (double) matchesWithHero / totalMatches * 100;
    }

    // --- Compatible equipment recommendation (Requirement 5.5) ---

    /**
     * Get compatible equipment names for hero (matched by hero type)
     */
    public List<String> getCompatibleEquipments(Hero hero) {
        List<String> compatible = new ArrayList<>();
        if (hero == null) return compatible;
        HeroType heroType = hero.getType();
        for (Equipment eq : equipments.values()) {
            if (isEquipmentCompatible(heroType, eq.getType())) {
                compatible.add(eq.getName());
            }
        }
        return compatible;
    }

    /**
     * Determine if equipment type is compatible with hero type
     */
    private boolean isEquipmentCompatible(HeroType heroType, EquipmentType equipmentType) {
        switch (heroType) {
            case TANK:
                return equipmentType == EquipmentType.DEFENSE;
            case WARRIOR:
                return equipmentType == EquipmentType.ATTACK || equipmentType == EquipmentType.DEFENSE;
            case ASSASSIN:
                return equipmentType == EquipmentType.ATTACK;
            case MAGE:
                return equipmentType == EquipmentType.MAGIC;
            case MARKSMAN:
                return equipmentType == EquipmentType.ATTACK || equipmentType == EquipmentType.BOOTS;
            case SUPPORT:
                return equipmentType == EquipmentType.SUPPORT || equipmentType == EquipmentType.MAGIC;
            default:
                return true;
        }
    }

    // --- Searchable interface implementation ---
    @Override
    public Player findById(String id) {
        return players.get(id);
    }

    @Override
    public List<Player> search(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return new ArrayList<>(players.values());
        }
        String lowerKeyword = keyword.toLowerCase();
        return players.values().stream()
                .filter(player -> player.getName().toLowerCase().contains(lowerKeyword) || 
                                  player.getId().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    @Override
    public List<Player> filterByCriteria(Map<String, Object> criteria) {
        // Reserved interface implementation
        return Collections.emptyList();
    }
}