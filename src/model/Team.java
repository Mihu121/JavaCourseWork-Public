package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Team class
 */
public class Team {
    private String teamId;
    private String name;
    private List<Player> members;
    private Player captain;

    // No-arg constructor
    public Team() {
        this.members = new ArrayList<>();
    }

    // Full-arg constructor
    public Team(String teamId, String name, List<Player> members, Player captain) {
        this.teamId = teamId;
        this.name = name;
        this.members = members != null ? members : new ArrayList<>();
        this.captain = captain;
    }

    // Getters and Setters
    public String getTeamId() {
        return teamId;
    }

    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Player> getMembers() {
        return members;
    }

    public void setMembers(List<Player> members) {
        this.members = members;
    }

    public Player getCaptain() {
        return captain;
    }

    public void setCaptain(Player captain) {
        this.captain = captain;
    }
}
