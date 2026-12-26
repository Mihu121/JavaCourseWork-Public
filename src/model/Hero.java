package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Hero class
 */
public class Hero implements Cloneable {
    private String heroId;
    private String name;
    private HeroType type;
    private int attack;
    private int defense;
    private int health;
    private List<Skill> skills;
    private List<Equipment> equippedEquipments;

    // No-arg constructor
    public Hero() {
        this.skills = new ArrayList<>();
        this.equippedEquipments = new ArrayList<>();
    }

    // Full-arg constructor
    public Hero(String heroId, String name, HeroType type, int attack, int defense, int health, List<Skill> skills, List<Equipment> equippedEquipments) {
        this.heroId = heroId;
        this.name = name;
        this.type = type;
        this.attack = attack;
        this.defense = defense;
        this.health = health;
        this.skills = skills != null ? skills : new ArrayList<>();
        this.equippedEquipments = equippedEquipments != null ? equippedEquipments : new ArrayList<>();
    }

    // Getters and Setters
    public String getHeroId() {
        return heroId;
    }

    public void setHeroId(String heroId) {
        this.heroId = heroId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HeroType getType() {
        return type;
    }

    public void setType(HeroType type) {
        this.type = type;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public List<Skill> getSkills() {
        return skills;
    }

    public void setSkills(List<Skill> skills) {
        this.skills = skills;
    }

    public List<Equipment> getEquippedEquipments() {
        return equippedEquipments;
    }

    public void setEquippedEquipments(List<Equipment> equippedEquipments) {
        this.equippedEquipments = equippedEquipments;
    }

    @Override
    public Hero clone() {
        try {
            Hero cloned = (Hero) super.clone();
            // Deep copy skill list to prevent shared references
            cloned.skills = new java.util.ArrayList<>(this.skills);
            // Deep copy each equipment in the list to prevent shared references
            cloned.equippedEquipments = new java.util.ArrayList<>();
            if (this.equippedEquipments != null) {
                for (Equipment eq : this.equippedEquipments) {
                    if (eq != null) {
                        cloned.equippedEquipments.add(new Equipment(
                            eq.getEquipmentId(),
                            eq.getName(),
                            eq.getType(),
                            eq.getAttackBonus(),
                            eq.getDefenseBonus(),
                            eq.getPrice()
                        ));
                    }
                }
            }
            return cloned;
        } catch (CloneNotSupportedException e) {
            return null;
        }
    }
}