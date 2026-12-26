package util;

import model.*;
import java.util.List;
import java.util.Random;

public class CombatSimulator {
    
    public static void simulateMatch(Team team1, Team team2) {
        if (team1 == null || team2 == null || 
            team1.getCaptain() == null || team2.getCaptain() == null ||
            team1.getCaptain().getHeroes() == null || team2.getCaptain().getHeroes() == null ||
            team1.getCaptain().getHeroes().isEmpty() || team2.getCaptain().getHeroes().isEmpty()) {
            System.out.println("Insufficient team or hero data to simulate combat!");
            return;
        }

        Hero hero1 = team1.getCaptain().getHeroes().get(0);
        Hero hero2 = team2.getCaptain().getHeroes().get(0);

        System.out.println("\n=== Grand Finals: [" + team1.getName() + "] VS [" + team2.getName() + "] ===");
        System.out.println("Representative Heroes: " + hero1.getName() + " VS " + hero2.getName());
        
        // Display equipment status
        List<Equipment> eqs1 = hero1.getEquippedEquipments();
        List<Equipment> eqs2 = hero2.getEquippedEquipments();
        String eq1 = eqs1.isEmpty() ? "No Equipment" : eqs1.stream().map(Equipment::getName).collect(java.util.stream.Collectors.joining(", "));
        String eq2 = eqs2.isEmpty() ? "No Equipment" : eqs2.stream().map(Equipment::getName).collect(java.util.stream.Collectors.joining(", "));
        System.out.println(hero1.getName() + " [Equipment: " + eq1 + "] HP: " + hero1.getHealth());
        System.out.println(hero2.getName() + " [Equipment: " + eq2 + "] HP: " + hero2.getHealth());
        System.out.println("==================================================\n");

        int hero1HP = hero1.getHealth();
        int hero2HP = hero2.getHealth();
        Random random = new Random();

        // Strict turn-based combat
        while (hero1HP > 0 && hero2HP > 0) {
            // Turn A: Hero 1 attacks Hero 2
            int damage1 = calculateDamage(hero1, hero2, random);
            hero2HP -= damage1;
            System.out.println(hero1.getName() + " attacks " + hero2.getName() + " for " + damage1 + " damage!");
            System.out.println(hero2.getName() + " remaining HP: " + Math.max(0, hero2HP));

            if (hero2HP <= 0) {
                System.out.println("\nCombat over! [" + team1.getName() + "]'s " + hero1.getName() + " wins!");
                break;
            }

            try { Thread.sleep(600); } catch (InterruptedException e) { e.printStackTrace(); }

            // Turn B: Hero 2 attacks Hero 1
            int damage2 = calculateDamage(hero2, hero1, random);
            hero1HP -= damage2;
            System.out.println(hero2.getName() + " attacks " + hero1.getName() + " for " + damage2 + " damage!");
            System.out.println(hero1.getName() + " remaining HP: " + Math.max(0, hero1HP));

            if (hero1HP <= 0) {
                System.out.println("\nCombat over! [" + team2.getName() + "]'s " + hero2.getName() + " wins!");
                break;
            }

            try { Thread.sleep(600); } catch (InterruptedException e) { e.printStackTrace(); }
            System.out.println("--------------------------------------------------");
        }
    }

    private static int calculateDamage(Hero attacker, Hero defender, Random random) {
        // Calculate true attack (base + equipment bonuses)
        int totalAttack = attacker.getAttack();
        for (Equipment eq : attacker.getEquippedEquipments()) {
            if (eq != null) {
                totalAttack += eq.getAttackBonus();
            }
        }

        // Calculate true defense (base + equipment bonuses)
        int totalDefense = defender.getDefense();
        for (Equipment eq : defender.getEquippedEquipments()) {
            if (eq != null) {
                totalDefense += eq.getDefenseBonus();
            }
        }

        // 15% dodge check
        if (random.nextInt(100) < 15) {
            System.out.print(defender.getName() + " dodged the attack!");
            return 0;
        }

        // Base damage calculation
        int baseDamage = totalAttack - totalDefense;
        if (baseDamage < 10) baseDamage = 10; // minimum guaranteed damage

        // 25% critical hit check
        if (random.nextInt(100) < 25) {
            System.out.print(" Critical hit!");
            baseDamage = (int)(baseDamage * 1.5);
        }

        return baseDamage;
    }
}
