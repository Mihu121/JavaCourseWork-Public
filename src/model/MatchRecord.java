package model;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Match record class
 */
public class MatchRecord {
    private String recordId;
    private Date matchTime;
    private Team team1;
    private Team team2;
    private Team winner;
    private Map<Player, Performance> playerPerformances;

    // No-arg constructor
    public MatchRecord() {
        this.playerPerformances = new HashMap<>();
    }

    // Full-arg constructor
    public MatchRecord(String recordId, Date matchTime, Team team1, Team team2, Team winner, Map<Player, Performance> playerPerformances) {
        this.recordId = recordId;
        this.matchTime = matchTime;
        this.team1 = team1;
        this.team2 = team2;
        this.winner = winner;
        this.playerPerformances = playerPerformances != null ? playerPerformances : new HashMap<>();
    }

    // Getters and Setters
    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public Date getMatchTime() {
        return matchTime;
    }

    public void setMatchTime(Date matchTime) {
        this.matchTime = matchTime;
    }

    public Team getTeam1() {
        return team1;
    }

    public void setTeam1(Team team1) {
        this.team1 = team1;
    }

    public Team getTeam2() {
        return team2;
    }

    public void setTeam2(Team team2) {
        this.team2 = team2;
    }

    public Team getWinner() {
        return winner;
    }

    public void setWinner(Team winner) {
        this.winner = winner;
    }

    public Map<Player, Performance> getPlayerPerformances() {
        return playerPerformances;
    }

    public void setPlayerPerformances(Map<Player, Performance> playerPerformances) {
        this.playerPerformances = playerPerformances;
    }
}
