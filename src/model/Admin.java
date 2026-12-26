package model;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
/**
 * Admin class, extends Person
 */
public class Admin extends Person {
    private int adminLevel;
    private List<String> permissions;
    // No-arg constructor
    public Admin() {
        this.permissions = new ArrayList<>();
    }
    // Full-arg constructor
    public Admin(String id, String name, String password, String email, Date registrationDate,
                int adminLevel) {
        super(id, name, password, email, registrationDate);
        this.adminLevel = adminLevel;
        this.permissions = new ArrayList<>();
    }
    // Getters and Setters
    public int getAdminLevel() {
        return adminLevel;
    }
    public void setAdminLevel(int adminLevel) {
        this.adminLevel = adminLevel;
    }
    public List<String> getPermissions() {
        return permissions;
    }
    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
    // Add permission method
    public void addPermission(String permission) {
        if (!this.permissions.contains(permission)) {
            this.permissions.add(permission);
        }
    }
    // Remove permission method
    public void removePermission(String permission) {
        this.permissions.remove(permission);
    }
}
