package util;

import model.Player;
import service.GameDataManager;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class LeaderboardUtil {
    
    /**
     * Displays the server-wide battle power leaderboard.
     * @param manager the game data manager
     */
    public static void showBattlePowerRanking(GameDataManager manager) {
        // Get all players
        List<Player> players = manager.getAllPlayers();
        
        // Sort by battlePower descending; tie-break by level descending (Section 5.6)
        Collections.sort(players, new Comparator<Player>() {
            @Override
            public int compare(Player p1, Player p2) {
                int powerCompare = Integer.compare(p2.getBattlePower(), p1.getBattlePower());
                if (powerCompare != 0) {
                    return powerCompare;
                }
                // Same battle power: sort by level descending
                return Integer.compare(p2.getLevel(), p1.getLevel());
            }
        });
        
        // Print top 10 players
        System.out.println("\n=== Server-Wide Battle Power Leaderboard ===");
        System.out.println("[Note] Ranking rule: sorted by battlePower descending; if tied, by level descending.");
        int rank = 1;
        int count = Math.min(10, players.size());
        
        for (int i = 0; i < count; i++) {
            Player player = players.get(i);
            System.out.println("Rank " + rank + ": [" + player.getName() + "] - Battle Power: " + player.getBattlePower());
            rank++;
        }
        
        if (players.size() == 0) {
            System.out.println("No player data available.");
        } else if (players.size() < 10) {
            System.out.println("Total: " + players.size() + " player(s)");
        }
    }
}
