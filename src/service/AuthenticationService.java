package service;

import model.Player;
import model.Admin;

public class AuthenticationService {
    private GameDataManager dataManager;

    public AuthenticationService(GameDataManager dataManager) {
        this.dataManager = dataManager;
    }

    public Player loginPlayer(String username, String password) {
        for (Player player : dataManager.getAllPlayers()) {
            if (player.getName().equals(username) && player.getPassword().equals(password)) {
                return player;
            }
        }
        return null;
    }

    public Admin loginAdmin(String username, String password) {
        if ("admin".equals(username) && "admin123".equals(password)) {
            return new Admin("A001", username, password, "admin@sys.com", new java.util.Date(), 1);
        }
        return null;
    }
}