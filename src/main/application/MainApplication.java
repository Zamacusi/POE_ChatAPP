package main.application;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.JOptionPane; 

/**
 *
 * @author ST10451070
 */
public class MainApplication {

    public static Validation validator = new Validation();
    
    // Database simulation
    private static String savedUsername;
    private static String savedPassword;
    
    // 9. Arrays (Using ArrayList to fulfill dynamic requirements of Search/Delete)
    private static final ArrayList<Message> messagesList = new ArrayList<>();
    private static int totalMessageCount = 0;

    public static void main(String[] args) {
        // 2. Welcome Message
        Object[] options = {"Register", "Login"};
        int initialChoice = JOptionPane.showOptionDialog(null,
                "Welcome to QuickChat",
                "Welcome",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        if (initialChoice == 0) {
            registerUser();
            loginUser(); // Proceed to login after register
        } else if (initialChoice == 1) {
            // If trying to login without registering in this session, 
            // in a real app you'd load DB. Here we assume clean session needs register first usually,
            // but we proceed to login check.
            loginUser();
        }
    }

    public static void registerUser() {
        boolean isValid = false;
        while (!isValid) {
            String first = JOptionPane.showInputDialog("Enter First Name");
            String last = JOptionPane.showInputDialog("Enter Last Name");
            String user = JOptionPane.showInputDialog("Enter Username (Contains '_', max 5 chars)");
            String pass = JOptionPane.showInputDialog("Enter Password (8+ chars, Uppercase, Lowercase, Number, Special)");
            String cell = JOptionPane.showInputDialog("Enter Cellphone (+27...)");

            if (validator.registerUser(first, last, user, pass, cell)) {
                savedUsername = user;
                savedPassword = pass;
                JOptionPane.showMessageDialog(null, "Registration Successful!");
                isValid = true;
            }
        }
    }

    public static void loginUser() {
        // 1. Users only send messages if logged in successfully
        boolean isLoggedIn = false;
        while (!isLoggedIn) {
            String user = JOptionPane.showInputDialog("Login Username");
            String pass = JOptionPane.showInputDialog("Login Password");

            if (user != null && user.equals(savedUsername) && pass != null && pass.equals(savedPassword)) {
                isLoggedIn = true;
                mainMenu(); // 3. Access the menu
            } else {
                JOptionPane.showMessageDialog(null, "Invalid Credentials");
                // Break loop if cancel is pressed
                if(user == null || pass == null) System.exit(0);
            }
        }
    }

    // 3. Numeric Menu
    public static void mainMenu() {
        boolean exit = false;
        while (!exit) {
            String menu = """
                          Select an option:
                          1. Send Messages
                          2. Show Sent Messages
                          3. Message Management (Search/Delete/Longest)
                          4. Quit
                          """;
            String input = JOptionPane.showInputDialog(menu);
            
            if (input == null) System.exit(0);

            switch (input) {
                case "1" -> sendMessagesRoutine();
                case "2" -> displayReport();
                case "3" -> messageManagementMenu();
                case "4" -> exit = true;
                default -> JOptionPane.showMessageDialog(null, "Invalid Selection");
            }
        }
        System.exit(0);
    }

    // 5. Define how many messages to enter
    public static void sendMessagesRoutine() {
        String numStr = JOptionPane.showInputDialog("How many messages do you want to send?");
        try {
            int count = Integer.parseInt(numStr);
            for (int i = 0; i < count; i++) {
                createSingleMessage();
            }
            // 8. Total accumulated messages
            JOptionPane.showMessageDialog(null, "Batch complete. Total system messages: " + totalMessageCount);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number entered.");
        }
    }

    public static void createSingleMessage() {
        // Get Recipient
        String recipient = "";
        boolean validRec = false;
        while (!validRec) {
            recipient = JOptionPane.showInputDialog("Enter Recipient Number:");
            // 6.iii Ensure valid cell format
            if (validator.checkCellPhoneNumber(recipient)) validRec = true;
        }

        // Get Message Body
        String body = "";
        boolean validBody = false;
        while (!validBody) {
            body = JOptionPane.showInputDialog("Enter Message:");
            // 6.iv Message Length Check
            if (body.length() > 250) {
                JOptionPane.showMessageDialog(null, "Please enter a message of less than 50 characters."); // Prompt specific error
            } else {
                validBody = true;
            }
        }

        totalMessageCount++;
        
        // 6.vi Choose Status
        String[] statusOpts = {"Send Message", "Disregard Message", "Store Message"};
        int choice = JOptionPane.showOptionDialog(null, "Action?", "Message Action", 0, 3, null, statusOpts, statusOpts[0]);
        
        String status = switch(choice) {
            case 0 -> "Sent";
            case 1 -> "Disregarded";
            case 2 -> "Stored";
            default -> "Disregarded";
        };

        // Create Object
        Message newMsg = new Message(totalMessageCount, recipient, body, status);
        
        // Add to Array/List
        messagesList.add(newMsg);

        // 7. Display Full Details
        JOptionPane.showMessageDialog(null, 
            """
            Message Processed:
            ID: """ + newMsg.getMessageID() + "\n" +
            "Hash: " + newMsg.getMessageHash() + "\n" +
            "Recipient: " + newMsg.getRecipient() + "\n" +
            "Message: " + newMsg.getMessageBody());

        // 6.vii Store in JSON if status is Stored
        if (status.equals("Stored")) {
            saveToJSON(newMsg);
        }
    }

    public static void messageManagementMenu() {
        String subMenu = """
                         1. Display Longest Message
                         2. Search by Message ID
                         3. Search by Recipient
                         4. Delete Message by Hash
                         5. Back
                         """;
        String input = JOptionPane.showInputDialog(subMenu);
        if(input == null) return;

        switch (input) {
            case "1" -> findLongestMessage();
            case "2" -> searchByID();
            case "3" -> searchByRecipient();
            case "4" -> deleteByHash();
            case "5" -> { /* Do nothing, returns to main */ }
        }
    }

    // 10.b Display Longest Message
    public static void findLongestMessage() {
        Message longest = null;
        for (Message m : messagesList) {
            if (longest == null || m.getMessageBody().length() > longest.getMessageBody().length()) {
                longest = m;
            }
        }
        if (longest != null) {
            JOptionPane.showMessageDialog(null, "Longest Message:\n" + longest.getRecipient() + "\n" + longest.getMessageBody());
        } else {
            JOptionPane.showMessageDialog(null, "No messages found.");
        }
    }

    // 10.c Search by ID
    public static void searchByID() {
        String searchID = JOptionPane.showInputDialog("Enter Message ID:");
        boolean found = false;
        for (Message m : messagesList) {
            if (m.getMessageID().equals(searchID)) {
                JOptionPane.showMessageDialog(null, "Found:\nRecipient: " + m.getRecipient() + "\nMessage: " + m.getMessageBody());
                found = true;
            }
        }
        if (!found) JOptionPane.showMessageDialog(null, "ID not found.");
    }

    // 10.d Search by Recipient
    public static void searchByRecipient() {
        String searchRec = JOptionPane.showInputDialog("Enter Recipient Number:");
        StringBuilder results = new StringBuilder("Messages for " + searchRec + ":\n");
        for (Message m : messagesList) {
            if (m.getRecipient().equals(searchRec)) {
                results.append("- ").append(m.getMessageBody()).append("\n");
            }
        }
        JOptionPane.showMessageDialog(null, results.toString());
    }

    // 10.e Delete by Hash
    public static void deleteByHash() {
        String hash = JOptionPane.showInputDialog("Enter Message Hash to delete:");
        Message toRemove = null;
        for (Message m : messagesList) {
            if (m.getMessageHash().equals(hash)) {
                toRemove = m;
                break;
            }
        }
        if (toRemove != null) {
            messagesList.remove(toRemove);
            JOptionPane.showMessageDialog(null, "Message " + toRemove.getMessageBody() + " successfully deleted.");
        } else {
            JOptionPane.showMessageDialog(null, "Hash not found.");
        }
    }

    // 10.f Display Report
    public static void displayReport() {
        StringBuilder sb = new StringBuilder("--- Message Report ---\n");
        for (Message m : messagesList) {
            if (m.getStatus().equals("Sent")) {
                sb.append(m.getFullDetails()).append("\n----------------\n");
            }
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // 9.iii & 6.vii JSON Handling
    // Attribution: Logic derived from ChatGPT for simple Java file IO handling
    public static void saveToJSON(Message m) {
        // Simple append to text file mimicking JSON structure line by line
        try (FileWriter writer = new FileWriter("messages.json", true)) {
            String jsonEntry = String.format("{\"id\":\"%s\", \"recipient\":\"%s\", \"msg\":\"%s\"}\n", 
                m.getMessageID(), m.getRecipient(), m.getMessageBody());
            writer.write(jsonEntry);
        } catch (IOException e) {
            System.out.println("Error saving to JSON");
        }
    }
    
    public static void readJSON() {
        // Attribution: Logic derived from ChatGPT for simple Java file IO handling
        try (Scanner scanner = new Scanner(new FileReader("messages.json"))) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                System.out.println("Read from JSON: " + line);
                // Logic to parse this string back into an object would go here
            }
        } catch (IOException e) {
            System.out.println("No previous records found.");
        }
    }
}