package util;

import java.util.*;
import model.*;
import service.GameDataManager;

/**
 * Intelligent Recommendation Engine (Extra Credit: 10.2 Recommendation Engine)
 *
 * <p>Recommendation algorithm description:
 * <ul>
 *   <li><b>Hero recommendation:</b> score = hero global pick rate &times; 0.4 + type match bonus &times; 0.6
 *       (Type match bonus: 100 if recommended hero type matches player's existing hero types, else 0)</li>
 *   <li><b>Equipment recommendation:</b> based on global usage frequency, sorted descending; only compatible equipment types</li>
 *   <li><b>Equipment score ranking:</b> score = usage count &times; 10 + attack bonus + defense bonus</li>
 * </ul>
 */
public class RecommendationEngine {

    /**
     * Recommend heroes not yet owned by the player.
     * Scoring formula: score = pickRate * 0.4 + typeMatchBonus * 0.6
     * Returns top 5 hero name list by score.
     *
     * @param player  target player
     * @param manager data center
     * @return recommended hero name list (with score info)
     */
    public static List<String> recommendHeroes(Player player, GameDataManager manager) {
        // Collect IDs of heroes already owned
        Set<String> ownedHeroIds = new HashSet<>();
        for (Hero h : player.getHeroes()) {
            ownedHeroIds.add(h.getHeroId());
        }

        // Collect preferred hero types (set of owned hero types)
        Set<HeroType> preferredTypes = new HashSet<>();
        for (Hero h : player.getHeroes()) {
            preferredTypes.add(h.getType());
        }

        // Calculate recommendation score for each unowned hero
        List<HeroScore> candidates = new ArrayList<>();
        for (Hero hero : manager.getAllHeroes()) {
            if (ownedHeroIds.contains(hero.getHeroId())) continue;

            double pickRate = manager.getHeroPickRate(hero.getName());
            double typeMatchBonus = preferredTypes.contains(hero.getType()) ? 100.0 : 0.0;
            double score = pickRate * 0.4 + typeMatchBonus * 0.6;

            candidates.add(new HeroScore(hero.getName(), score, pickRate,
                preferredTypes.contains(hero.getType())));
        }

        // Sort by score descending, take top 5
        candidates.sort((a, b) -> Double.compare(b.score, a.score));
        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(5, candidates.size()); i++) {
            HeroScore hs = candidates.get(i);
            result.add(hs.name + " (Score: " + String.format("%.1f", hs.score)
                + " | Pick Rate: " + String.format("%.1f%%", hs.pickRate)
                + " | " + (hs.typeMatched ? "Type Matched" : "Type Not Matched") + ")");
        }
        return result;
    }

    /**
     * Recommend compatible equipment for the specified hero.
     * Based on global equipment usage frequency; only compatible equipment types.
     * Returns top 5 recommended equipment names.
     *
     * @param hero    target hero
     * @param manager data center
     * @return recommended equipment name list
     */
    public static List<String> recommendEquipments(Hero hero, GameDataManager manager) {
        // Get equipment usage stats
        Map<String, Integer> usageStats = manager.getEquipmentUsageStats();

        // Get compatible equipment list
        List<String> compatibleNames = manager.getCompatibleEquipments(hero);

        // Sort each compatible equipment by usage count
        List<Map.Entry<String, Integer>> ranked = new ArrayList<>();
        for (String eqName : compatibleNames) {
            int usage = usageStats.getOrDefault(eqName, 0);
            ranked.add(new AbstractMap.SimpleEntry<>(eqName, usage));
        }

        ranked.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));

        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(5, ranked.size()); i++) {
            Map.Entry<String, Integer> entry = ranked.get(i);
            // Find equipment details
            int atk = 0, def = 0;
            for (Equipment eq : manager.getAllEquipments()) {
                if (eq.getName().equals(entry.getKey())) {
                    atk = eq.getAttackBonus();
                    def = eq.getDefenseBonus();
                    break;
                }
            }
            result.add(entry.getKey() + " (Usage count: " + entry.getValue()
                + " | Atk:+" + atk + " | Def:+" + def + ")");
        }
        return result;
    }

    /**
     * Equipment composite score ranking.
     * Scoring formula: usageCount &times; 10 + attackBonus + defenseBonus
     * Returns all equipment sorted by score descending.
     *
     * @param manager data center
     * @return equipment name &rarr; composite score sorted list
     */
    public static List<Map.Entry<String, Integer>> rankEquipmentsByScore(GameDataManager manager) {
        Map<String, Integer> usageStats = manager.getEquipmentUsageStats();
        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        for (Equipment eq : manager.getAllEquipments()) {
            int usage = usageStats.getOrDefault(eq.getName(), 0);
            int score = usage * 10 + eq.getAttackBonus() + eq.getDefenseBonus();
            result.add(new AbstractMap.SimpleEntry<>(eq.getName(), score));
        }

        result.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        return result;
    }

    // Internal helper class
    private static class HeroScore {
        String name;
        double score;
        double pickRate;
        boolean typeMatched;

        HeroScore(String name, double score, double pickRate, boolean typeMatched) {
            this.name = name;
            this.score = score;
            this.pickRate = pickRate;
            this.typeMatched = typeMatched;
        }
    }
}
