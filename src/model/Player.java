package model;

import java.util.Date;
import java.util.List;
import java.util.ArrayList;

/**
 * Player class, extends Person
 */
public class Player extends Person {
    private int level;
    private int experience;
    private int gold;
    private int battlePower;
    
    // Association objects per UML design
    private List<Hero> heroes;
    private List<Equipment> equipments;
    private List<MatchRecord> matchRecords;
    private Lingbao lingbao;

    // No-arg constructor
    public Player() {
        this.heroes = new ArrayList<>();
        this.equipments = new ArrayList<>();
        this.matchRecords = new ArrayList<>();
    }

    // Full-arg constructor
    public Player(String id, String name, String password, String email, Date registrationDate, 
                  int level, int experience, int gold, int battlePower) {
        super(id, name, password, email, registrationDate);
        this.level = level;
        this.experience = experience;
        this.gold = gold;
        this.battlePower = battlePower;
        this.heroes = new ArrayList<>();
        this.equipments = new ArrayList<>();
        this.matchRecords = new ArrayList<>();
    }

    // Getters and Setters
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public int getExperience() { return experience; }
    public void setExperience(int experience) { this.experience = experience; }

    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }

    public int getBattlePower() { return battlePower; }
    public void setBattlePower(int battlePower) { this.battlePower = battlePower; }

    public List<Hero> getHeroes() { return heroes; }
    public void setHeroes(List<Hero> heroes) { this.heroes = heroes; }

    public List<Equipment> getEquipments() { return equipments; }
    public void setEquipments(List<Equipment> equipments) { this.equipments = equipments; }

    public List<MatchRecord> getMatchRecords() { return matchRecords; }
    public void setMatchRecords(List<MatchRecord> matchRecords) { this.matchRecords = matchRecords; }

    public Lingbao getLingbao() { return lingbao; }
    public void setLingbao(Lingbao lingbao) { this.lingbao = lingbao; }
}
