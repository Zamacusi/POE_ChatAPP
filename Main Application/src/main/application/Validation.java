package main.application;

import javax.swing.JOptionPane;

/**
 *
 * @author ST10451070
 */
public class Validation {

    public boolean checkName(String name) {
        return name != null && name.matches("[A-Za-z]+");
    }

    // 1. Registration Feature: Username contains '_' and is no more than 5 chars
    public boolean checkUserName(String username) {
        if (username != null && username.contains("_") && username.length() <= 5) {
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Error: Username must contain '_' and be no more than 5 characters.");
            return false;
        }
    }

    // 1. Registration Feature: Password complexity
    public boolean checkPassword(String password) {
        String passwordRegex = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*_+=-])(?=\\S+$).{8,}$";
        if (password != null && password.matches(passwordRegex)) {
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Error: Password weak (Need 8+ chars, Upper, Lower, Number, Symbol).");
            return false;
        }
    }

    // 1. Registration Feature: Cellphone Regex
    public boolean checkCellPhoneNumber(String cellphone) {
        if (cellphone != null && cellphone.matches("^(\\+27|0)[6-8][0-9]{8}$")) {
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Error: Invalid cellphone number.");
            return false;
        }
    }

    public boolean registerUser(String firstname, String lastname, String username, String password, String cellphone) {
        return checkName(firstname) && checkName(lastname) && checkUserName(username) && checkPassword(password) && checkCellPhoneNumber(cellphone);
    }
}