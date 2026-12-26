package model;

/**
 * Equipment class
 */
public class Equipment {
    private String equipmentId;
    private String name;
    private EquipmentType type;
    private int attackBonus;
    private int defenseBonus;
    private int price;

    // No-arg constructor
    public Equipment() {
        // Initialize List properties (if any)
    }

    // Full-arg constructor
    public Equipment(String equipmentId, String name, EquipmentType type, int attackBonus, int defenseBonus, int price) {
        this.equipmentId = equipmentId;
        this.name = name;
        this.type = type;
        this.attackBonus = attackBonus;
        this.defenseBonus = defenseBonus;
        this.price = price;
    }

    // Getters and Setters
    public String getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(String equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EquipmentType getType() {
        return type;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public void setAttackBonus(int attackBonus) {
        this.attackBonus = attackBonus;
    }

    public int getDefenseBonus() {
        return defenseBonus;
    }

    public void setDefenseBonus(int defenseBonus) {
        this.defenseBonus = defenseBonus;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
