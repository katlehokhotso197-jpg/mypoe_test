/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.part123;

/**
 *
 * @author Katleho
 */
import java.util.*;
import java.io.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

// User class
class User {
    String firstName;
    String lastName;
    String username;
    String password;
    String cellPhoneNumber;

    User(String firstName, String lastName, String username, String password, String cellPhoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.cellPhoneNumber = cellPhoneNumber;
    }
}

// login class
class Login {
    private User user;

    Login(User user) {
        this.user = user;
    }

    public boolean authenticate(String username, String password) {
        if (user.username.equals(username) && user.password.equals(password)) {
            System.out.println("Login successful! Welcome, " + user.firstName + " " + user.lastName);
            return true;
        }
        System.out.println("LOGIN UNSUCCESSFUL. Invalid username or password!");
        return false;
    }
}

// Message class
class Message {
    private static int totalMessages = 0;
    private int messageNumber;
    private String messageID;
    private String recipient;
    private String text;
    private String messageHash;

    public Message(String recipient, String text) {
        this.messageNumber = ++totalMessages;
        this.messageID = generateMessageID();
        this.recipient = recipient;
        this.text = text;
        this.messageHash = createMessageHash();
    }

    private String generateMessageID() {
        Random rand = new Random();
        long id = (long)(1000000000L + rand.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    private String createMessageHash() {
        String[] words = text.split(" ");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 1 ? words[words.length - 1] : firstWord;
        return (messageID.substring(0,2) + ":" + messageNumber + ":" + firstWord + ":" + lastWord).toUpperCase();
    }

    public String getMessageID() { return messageID; }
    public int getMessageNumber() { return messageNumber; }
    public String getRecipient() { return recipient; }
    public String getText() { return text; }
    public String getMessageHash() { return messageHash; }

    public String sendMessage(Scanner scanner) {
        System.out.println("\nChoose option:");
        System.out.println("1. Send now");
        System.out.println("2. Disregard");
        System.out.println("3. Store ");
        int option = scanner.nextInt();
        scanner.nextLine();

        switch(option) {
            case 1: return "Message successfully sent";
            case 2: return "Press 0 to delete the message";
            case 3: return storeMessage();
            default: return "Invalid choice";
        }
    }

    private String storeMessage() {
        try {
            Gson gson = new Gson();
            List<Message> messages = new ArrayList<>();
            File file = new File("messages.json");

            if (file.exists()) {
                messages = gson.fromJson(new FileReader(file), new TypeToken<List<Message>>(){}.getType());
                if (messages == null) messages = new ArrayList<>();
            }

            messages.add(this);

            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(messages, writer);
            }
            return "Message successfully stored";
        } catch (IOException e) {
            return "Error storing message: " + e.getMessage();
        }
    }
}

// Main class
public class Part123 {
    private static User registeredUser;
    private static Scanner input = new Scanner(System.in);
    private static login loginSystem;

    public static void main(String[] args) {
        while (true) {
            System.out.println("--- Menu ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            int choice = input.nextInt();
            input.nextLine();

            if (choice == 1){
                registerUser();
            }
            else if (choice == 2){
                login();
            }
            else if (choice == 3){
                System.out.println("Goodbye");
                break;
            }
            else{
                System.out.println("INVALID CHOICE, PLEASE CHOOSE FROM THE ABOVE OPTION (1, 2, 3)");
            }
        }
    }

    private static void registerUser() {
        System.out.println("--- REGISTERING SYSTEM ---");

        System.out.print("Enter first name here: ");
        String firstName = input.nextLine();

        System.out.print("Enter last name here: ");
        String lastName = input.nextLine();

        String username;
        while (true) {
            System.out.println("Username must contain an underscore and max 5 characters.");
            System.out.print("Enter username: ");
            username = input.nextLine();
            if (username.contains("_") && username.length() <= 5) {
                break;
            } else {
                System.out.println("Invalid username. Try again.");
            }
        }

        String password;
        while (true) {
            System.out.println("Password must have at least 8 characters, a number, and a special character.");
            System.out.print("Enter password here: ");
            password = input.nextLine();
            if (isValidPassword(password)) {
                break;
            } else {
                System.out.println("Invalid password. Try again.");
            }
        }

        String cellPhoneNumber;
        while (true) {
            System.out.println("Cell phone number must start with +27 followed by 9 digits.");
            System.out.print("Enter cell phone here: ");
            cellPhoneNumber = input.nextLine();

            // ✅ Fixed validation
            if (cellPhoneNumber != null && cellPhoneNumber.matches("\\+27\\d{9}")) {
                break;
            } else {
                System.out.println("Invalid cell phone number. Format must be +27 followed by 9 digits (e.g., +27824339222).");
            }
        }

        registeredUser = new User(firstName, lastName, username, password, cellPhoneNumber);
        loginSystem = new login(registeredUser);
        System.out.println("USER SUCCESSFULLY REGISTERED!!!");
    }

    public static void login() {
        System.out.println("--- LOGIN SYSTEM ---");

        System.out.print("Enter username: ");
        String username = input.nextLine();

        System.out.print("Enter password: ");
        String password = input.nextLine();

        if (loginSystem.authenticate(username, password)) {
            quickChatMenu();
        }
    }

    private static void quickChatMenu() {
        boolean chatting = true;
        while (chatting) {
            System.out.println("Welcome to QuickChat");
            System.out.println("Options:");
            System.out.println("1. Send messages");
            System.out.println("2. Show recently sent messages");
            System.out.println("3. Quit");
            System.out.print("Choose option: ");

            int choice = input.nextInt();
            input.nextLine();

            if (choice == 1){
                sendMessage();
            }
            else if (choice == 2){
                System.out.println("Coming Soon");
            }
            else if (choice == 3){
                System.out.println("Exiting.");
                chatting = false;
            }
            else {
                System.out.println("INVALID CHOICE, PLEASE CHOOSE FROM THE ABOVE OPTION (1, 2, 3)");
            }
        }
    }

    private static void sendMessage() {
        System.out.print("Enter recipient (+27): ");
        String recipient = input.nextLine();
        if (!(recipient != null && recipient.matches("\\+27\\d{9}"))) {
            System.out.println("Invalid recipient number. Format must be +27 followed by 9 digits.");
            return;
        }

        System.out.print("Enter message (max 250 chars): ");
        String text = input.nextLine();
        if (text.length() > 250) {
            System.out.println("Please enter a message of less than 250 characters");
            return;
        }

        Message msg = new Message(recipient, text);
        System.out.println("Message sent");
        System.out.println("Message ID: " + msg.getMessageID());
        System.out.println("Message Number: " + msg.getMessageNumber());
        System.out.println("Message Hash: " + msg.getMessageHash());

        System.out.println(msg.sendMessage(input));
    }

    public static boolean isValidPassword(String password) {
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
        return password.length() >= 8 && hasNumber && hasSpecial;
    }
}

