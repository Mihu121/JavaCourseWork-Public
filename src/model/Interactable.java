package model;

/**
 * Interactable interface
 */
public interface Interactable {
    /**
     * Interact with player
     * @param player Player object
     */
    void interact(Player player);
    
    /**
     * Upgrade
     */
    void upgrade();
    
    /**
     * Use
     */
    void use();
}
