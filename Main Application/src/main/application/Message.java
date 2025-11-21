package main.application;

/**
 *
 * @author ST10451070
 */
public final class Message {
    private final String messageID;
    private final int count;
    private final String recipient;
    private final String messageBody;
    private final String status; // Sent, Stored, Disregarded
    private final String messageHash;

    // Constructor
    public Message(int count, String recipient, String messageBody, String status) {
        this.count = count;
        this.recipient = recipient;
        this.messageBody = messageBody;
        this.status = status;
        this.messageID = generateMessageID();
        this.messageHash = createMessageHash();
    }

    // 6.i Unique Message ID (10 digits)
    private String generateMessageID() {
        long number = (long) (Math.random() * 9_000_000_000L) + 1_000_000_000L;
        return String.valueOf(number);
    }

    // 8.i Check Message ID length
    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    // 8.ii Check Recipient Cell
    // Note: Logic adapted to match common sense (10-12 chars for Int codes) 
    // but checks strictly for length as per prompt request if needed.
    public boolean checkRecipientCell() {
        return recipient.length() <= 12 && (recipient.startsWith("0") || recipient.startsWith("+"));
    }

    // 6.v & 8.iii Create Message Hash
    // Logic: First 2 numbers of ID : Count : FirstWordLastWord (All Caps)
    public String createMessageHash() {
        String firstTwoId = messageID.substring(0, 2);
        
        // Split message to get words
        String[] words = messageBody.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0] : "";
        String lastWord = words.length > 0 ? words[words.length - 1] : "";
        
        // If only one word, first and last are the same
        String cleanHash = (firstTwoId + ":" + count + ":" + firstWord + lastWord).toUpperCase();
        return cleanHash;
    }

    // Getters for reporting
    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getRecipient() { return recipient; }
    public String getMessageBody() { return messageBody; }
    public String getStatus() { return status; }
    public int getCount() { return count; }
    
    public String getFullDetails() {
        return "ID: " + messageID + "\n" +
               "Hash: " + messageHash + "\n" +
               "Recipient: " + recipient + "\n" +
               "Message: " + messageBody + "\n" +
               "Status: " + status;
    }
}
