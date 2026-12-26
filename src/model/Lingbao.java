package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Lingbao class, implements Interactable
 * Manages Lingbao growth value, tier unlocks, and ranking blessing benefits
 */
public class Lingbao implements Interactable {
    private String lingbaoId;
    private String name;
    private int level;
    private int affection;
    private List<Skill> skills;
    private int growthValue;
    private int dailyTriggerCount;

    // Lingbao growth tier constants
    public static final int TIER_1_ORNAMENT = 3000;
    public static final int TIER_2_EFFECT = 9000;
    public static final int TIER_3_BLESSING = 18000;
    public static final int TIER_4_ACTION = 30000;
    public static final int TIER_5_COMPANION = 150000;

    // No-arg constructor
    public Lingbao() {
        this.skills = new ArrayList<>();
    }

    // Full-arg constructor
    public Lingbao(String lingbaoId, String name, int level, int affection, List<Skill> skills, int growthValue, int dailyTriggerCount) {
        this.lingbaoId = lingbaoId;
        this.name = name;
        this.level = level;
        this.affection = affection;
        this.skills = skills != null ? skills : new ArrayList<>();
        this.growthValue = growthValue;
        this.dailyTriggerCount = dailyTriggerCount;
    }

    // Implements Interactable: casual interaction
    @Override
    public void interact(Player player) {
        System.out.println("You interacted with Lingbao [" + this.name + "] by poking bubbles/hearts!");
        this.affection += 50;
        this.growthValue += 500;
        System.out.println("Affection +50, Growth +500! Current growth value: " + this.growthValue);
        checkUnlocks();
    }

    // Implements Interactable: feed items
    @Override
    public void upgrade() {
        System.out.println("You fed Lingbao [" + this.name + "] growth items!");
        this.growthValue += 2000;
        System.out.println("Growth value increased significantly +2000! Current growth value: " + this.growthValue);
        checkUnlocks();
    }

    // Implements Interactable: Lingbao Blessing (core benefit mechanism)
    @Override
    public void use() {
        if (this.growthValue < TIER_3_BLESSING) {
            System.out.println("Notice: Lingbao [" + this.name + "] growth value below 18000; Baby Dragon form and Lingbao Blessing not yet unlocked!");
            return;
        }
        
        if (this.dailyTriggerCount >= 2) {
            System.out.println("Notice: Lingbao [" + this.name + "] today's blessing limit reached (max 2 per day).");
            return;
        }

        this.dailyTriggerCount++;
        Random rand = new Random();
        int rewardType = rand.nextInt(4);
        
        System.out.println("Lingbao Blessing triggered! (Triggered today: " + this.dailyTriggerCount + "/2 times)");
        switch (rewardType) {
            case 0:
                System.out.println("Free reward: +20 Brave Points!");
                break;
            case 1:
                System.out.println("Free reward: +20 Rank Performance Power!");
                break;
            case 2:
                System.out.println("Free reward: +50 Hero Mastery!");
                break;
            case 3:
                System.out.println("Free reward: +30 Team Bond!");
                break;
        }
    }

    // Internal: check and announce unlocked privileges
    private void checkUnlocks() {
        System.out.print("[Current Lingbao Privileges]: ");
        if (this.growthValue >= TIER_5_COMPANION) {
            System.out.println("Ultimate privilege unlocked: permanent in-match companionship, enlarged body!");
        } else if (this.growthValue >= TIER_4_ACTION) {
            System.out.println("Unlocked: in-match actions, follow movement!");
        } else if (this.growthValue >= TIER_3_BLESSING) {
            System.out.println("Unlocked: Baby Dragon form, random free rewards after rank matches!");
        } else if (this.growthValue >= TIER_2_EFFECT) {
            System.out.println("Unlocked: exclusive entrance effects!");
        } else if (this.growthValue >= TIER_1_ORNAMENT) {
            System.out.println("Unlocked: accessory wearing, appearance customization!");
        } else {
            System.out.println("Infant stage, features not yet unlocked.");
        }
    }

    // Getters and Setters
    public String getLingbaoId() { return lingbaoId; }
    public void setLingbaoId(String lingbaoId) { this.lingbaoId = lingbaoId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getAffection() { return affection; }
    public void setAffection(int affection) { this.affection = affection; }
    public List<Skill> getSkills() { return skills; }
    public void setSkills(List<Skill> skills) { this.skills = skills; }
    public int getGrowthValue() { return growthValue; }
    public void setGrowthValue(int growthValue) { this.growthValue = growthValue; }
    public int getDailyTriggerCount() { return dailyTriggerCount; }
    public void setDailyTriggerCount(int dailyTriggerCount) { this.dailyTriggerCount = dailyTriggerCount; }
}
