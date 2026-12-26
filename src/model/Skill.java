package model;

/**
 * Skill class
 */
public class Skill {
    private String skillId;
    private String name;
    private String description;

    // No-arg constructor
    public Skill() {
        // Initialize List properties (if any)
    }

    // Full-arg constructor
    public Skill(String skillId, String name, String description) {
        this.skillId = skillId;
        this.name = name;
        this.description = description;
    }

    // Getters and Setters
    public String getSkillId() {
        return skillId;
    }

    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
