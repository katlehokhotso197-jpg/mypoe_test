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


public class Part123 {
    private static User registeredUser;
    private static Scanner input = new Scanner(System.in);
    private static Login loginSystem;

    // Arrays for tracking
    private static List<Message1> sentMessages = new ArrayList<>();
    private static List<Message1> disregardedMessages = new ArrayList<>();
    private static List<Message1> storedMessages = new ArrayList<>();
    private static List<String> messageHashes = new ArrayList<>();
    private static List<String> messageIDs = new ArrayList<>();

    public static void main(String[] args) {
        while (true) {
            System.out.println("--- Menu ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            int choice = input.nextInt();
            input.nextLine();

            if (choice == 1) {
                registerUser();
            } else if (choice == 2) {
                login();
            } else if (choice == 3) {
                System.out.println("Goodbye");
                break;
            } else {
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
            if (username.contains("_") && username.length() <= 5) break;
            else System.out.println("Invalid username. Try again.");
        }

        String password;
        while (true) {
            System.out.println("Password must have at least 8 characters, a number, and a special character.");
            System.out.print("Enter password here: ");
            password = input.nextLine();
            if (isValidPassword(password)) break;
            else System.out.println("Invalid password. Try again.");
        }

        String cellPhoneNumber;
        while (true) {
            System.out.println("Cell phone number must start with +27 followed by 9 digits.");
            System.out.print("Enter cell phone here: ");
            cellPhoneNumber = input.nextLine();
            if ((cellPhoneNumber.startsWith("+27") && cellPhoneNumber.length() == 12 && cellPhoneNumber.substring(3).matches("\\d{9}"))) break;
            else System.out.println("Invalid cell phone number. Format must be +27 followed by 9 digits.");
        }

        registeredUser = new User(firstName, lastName, username, password, cellPhoneNumber);
        loginSystem = new Login(registeredUser);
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
            System.out.println("4. Stored Messages");
            System.out.print("Choose option: ");

            int choice = input.nextInt();
            input.nextLine();

            if (choice == 1) {
                sendMessage();
            } else if (choice == 2) {
                System.out.println(Message1.printMessage());
            } else if (choice == 3) {
                System.out.println("Exiting.");
                chatting = false;
            } else if (choice == 4) {
                storedMessagesMenu();
            } else {
                System.out.println("INVALID CHOICE, PLEASE CHOOSE FROM THE ABOVE OPTION (1, 2, 3, 4)");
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

        Message1 msg = new Message1(recipient, text);
        messageHashes.add(msg.getMessageHash());
        messageIDs.add(msg.getMessageID());

        String result = msg.sendMessage();
        if (result.contains("sent")) sentMessages.add(msg);
        else if (result.contains("disregard")) disregardedMessages.add(msg);
        else if (result.contains("stored")) storedMessages.add(msg);

        System.out.println(result);
    }

    private static void storedMessagesMenu() {
        System.out.println("--- STORED MESSAGES MENU ---");
        System.out.println("1. Display sender & recipient");
        System.out.println("2. Display longest stored message");
        System.out.println("3. Search by message ID");
        System.out.println("4. Search by recipient");
        System.out.println("5. Delete by hash");
        System.out.println("6. Full report");
        int choice = input.nextInt(); input.nextLine();

        switch(choice) {
            case 1:
                for (Message1 m : storedMessages)
                    System.out.println("Sender: " + registeredUser.username + " | Recipient: " + m.getRecipient());
                break;
            case 2:
                Message1 longest = storedMessages.stream()
                        .max(Comparator.comparingInt(m -> m.getText().length()))
                        .orElse(null);
                if (longest != null) System.out.println("Longest: " + longest.getText());
                break;
            case 3:
                System.out.print("Enter ID: "); String id = input.nextLine();
                storedMessages.stream()
                        .filter(m -> m.getMessageID().equals(id))
                        .forEach(m -> System.out.println("Recipient: " + m.getRecipient() + " | Message: " + m.getText()));
                break;
            case 4:
                System.out.print("Enter recipient: "); String rec = input.nextLine();
                storedMessages.stream()
                        .filter(m -> m.getRecipient().equals(rec))
                        .forEach(m -> System.out.println("Message: " + m.getText()));
                break;
            case 5:
                System.out.print("Enter hash: "); String hash = input.nextLine();
                storedMessages.removeIf(m -> m.getMessageHash().equals(hash));
                System.out.println("Message deleted.");
                break;
            case 6:
                for (Message1 m : storedMessages)
                    System.out.println("ID: " + m.getMessageID() + " | Recipient: " + m.getRecipient() + " | Text: " + m.getText() + " | Hash: " + m.getMessageHash());
                break;
            default:
                System.out.println("Invalid choice");
        }
    }

    public static boolean isValidPassword(String password) {
        boolean hasNumber = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*(),.?\":{}|<>].*");
        return password.length() >= 8 && hasNumber && hasSpecial;
    }
}