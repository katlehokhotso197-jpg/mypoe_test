/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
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

public class Message1 {
    private static int totalMessages = 0;
    private static ArrayList<Message1> sentMessages = new ArrayList<>();

    private int messageNumber;
    private String messageID;
    private String recipient;
    private String text;
    private String messageHash;

    // Constructor
    public Message1(String recipient, String text) {
        this.messageNumber = ++totalMessages;
        this.messageID = generateMessageID();
        this.recipient = recipient;
        this.text = text;
        this.messageHash = createMessageHash();
        sentMessages.add(this);
    }

    // Generate random 10-digit ID
    private String generateMessageID() {
        Random rand = new Random();
        long id = (long)(1000000000L + rand.nextDouble() * 9000000000L);
        return String.valueOf(id);
    }

    // ✅ Boolean checkMessageID()
    public Boolean checkMessageID() {
        return messageID != null && messageID.length() == 10;
    }

    // ✅ String checkRecipientCell()
    public String checkRecipientCell() {
        if (recipient.startsWith("+27") && recipient.length() == 12 && recipient.substring(3).matches("\\d{9}")) {
            return "Valid recipient number";
        } else {
            return "Invalid recipient number";
        }
    }

    // ✅ String createMessageHash()
    public String createMessageHash() {
        String[] words = text.split(" ");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 1 ? words[words.length - 1] : firstWord;
        return (messageID.substring(0,2) + ":" + messageNumber + ":" + firstWord + ":" + lastWord).toUpperCase();
    }

    // ✅ String sendMessage()
    public String sendMessage() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("\nChoose option:");
        System.out.println("1. Send now");
        System.out.println("2. Disregard");
        System.out.println("3. Store for later");
        int option = scanner.nextInt();
        scanner.nextLine();

        switch(option) {
            case 1:
                return "Message successfully sent";
            case 2:
                sentMessages.remove(this);
                return "Message disregarded and deleted";
            case 3:
                return storeMessage();
            default:
                return "Invalid choice";
        }
    }

    // ✅ String printMessage()
    public static String printMessage() {
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, sentMessages.size() - 5); // show last 5
        for (int i = start; i < sentMessages.size(); i++) {
            Message1 m = sentMessages.get(i);
            sb.append("Message #").append(m.messageNumber)
              .append(" | ID: ").append(m.messageID)
              .append(" | Recipient: ").append(m.recipient)
              .append(" | Text: ").append(m.text)
              .append(" | Hash: ").append(m.messageHash)
              .append("\n");
        }
        return sb.toString();
    }

    // ✅ int returnTotalMessages()
    public static int returnTotalMessages() {
        return totalMessages;
    }

    // String storeMessage()
    public String storeMessage() {
        try {
            Gson gson = new Gson();
            List<Message1> messages = new ArrayList<>();
            File file = new File("messages.json");

            if (file.exists()) {
                messages = gson.fromJson(new FileReader(file), new TypeToken<List<Message1>>(){}.getType());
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

    // Getter methods
    public String getMessageID() { return messageID; }
    public int getMessageNumber() { return messageNumber; }
    public String getRecipient() { return recipient; }
    public String getText() { return text; }
    public String getMessageHash() { return messageHash; }
}