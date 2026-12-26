package model;

/**
 * Player single-match performance data
 */
public class Performance {
    private int kills;    // Kills
    private int deaths;   // Deaths
    private int assists;  // Assists

    // No-arg constructor
    public Performance() {
    }

    // Full-arg constructor
    public Performance(int kills, int deaths, int assists) {
        this.kills = kills;
        this.deaths = deaths;
        this.assists = assists;
    }

    // Getters and Setters
    public int getKills() {
        return kills;
    }

    public void setKills(int kills) {
        this.kills = kills;
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }
}
