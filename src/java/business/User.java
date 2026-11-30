/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business;

import data.OrderDA;
import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import javax.naming.NamingException;

/**
 *
 * @author leo21
 */
public class User implements Serializable {

    private int userID;
    private String username, email, password;

    public User() {

    }

    public User(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public User(int userID, String username, String email, String password) {
        this.userID = userID;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Checkers
    public boolean isGameCreator(int gameCreatorID) {
        if (gameCreatorID == userID) {
            return true;
        }
        return false;
    }

    // Validation methods
    public static ArrayList<String> validateEmail(String email) {
        ArrayList<String> errors = new ArrayList<>();

        if (email == null || email.trim().isEmpty()) {
            errors.add("Email is required.");
            return errors;
        }

        if (email.length() < 5) {
            errors.add("Email must be more than 5 characters.");
        }

        if (!email.contains("@")) {
            errors.add("Email must contain @ symbol.");
        }

        if (email.lastIndexOf(".") <= email.indexOf("@")) {
            errors.add("Email must contain a period after the @ symbol.");
        }

        if (email.endsWith(".")) {
            errors.add("Email cannot end with a period.");
        }

        return errors;
    }

    public static ArrayList<String> validatePassword(String password) {
        ArrayList<String> errors = new ArrayList<>();

        if (password == null || password.trim().isEmpty()) {
            errors.add("Password is required.");
            return errors;
        }

        if (password.length() < 10) {
            errors.add("Password must be at least 10 characters.");
        }

        if (!password.matches(".*[A-Z].*")) {
            errors.add("Password must include an uppercase letter.");
        }

        if (!password.matches(".*[a-z].*")) {
            errors.add("Password must include a lowercase letter.");
        }

        if (!password.matches(".*[0-9].*")) {
            errors.add("Password must include a number.");
        }

        if (!password.matches(".*[!@#$%^&*?+=~_].*")) {
            errors.add("Password must include one of these special characters: !@#$%^&*?+=~_.");
        }

        return errors;
    }
}
