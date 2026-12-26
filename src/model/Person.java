package model;
import java.util.Date;
/**
 * Abstract user superclass
 */
public abstract class Person {
    private String id;
    private String name;
    private String password;
    private String email;
    private Date registrationDate;
    // No-arg constructor
    public Person() {
    }
    // Full-arg constructor
    public Person(String id, String name, String password, String email, Date registrationDate) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.email = email;
        this.registrationDate = registrationDate;
    }
    // Getters and Setters
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public Date getRegistrationDate() {
        return registrationDate;
    }
    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }
}
