package com.mailfinder.data;

import java.util.UUID;

public class EmailFilter {
    private String id;
    private String tokenName;
    private String senderEmail;
    private long createdAt;
    private boolean searchInSubject;
    private boolean searchInBody;

    // Constructor for creating a new filter from the UI
    public EmailFilter(String tokenName, String senderEmail) {
        this.id = UUID.randomUUID().toString(); // Generate a unique ID
        this.tokenName = tokenName;
        this.senderEmail = senderEmail;
        this.createdAt = System.currentTimeMillis(); // Set creation timestamp
        this.searchInSubject = true; // Default search options
        this.searchInBody = true; // Default search options
    }

    // Getters
    public String getId() { return id; }
    public String getTokenName() { return tokenName; }
    public String getSenderEmail() { return senderEmail; }
    public long getCreatedAt() { return createdAt; }
    public boolean isSearchInSubject() { return searchInSubject; }
    public boolean isSearchInBody() { return searchInBody; }

    // Setters
    public void setTokenName(String tokenName) { this.tokenName = tokenName; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }
    public void setSearchInSubject(boolean searchInSubject) { this.searchInSubject = searchInSubject; }
    public void setSearchInBody(boolean searchInBody) { this.searchInBody = searchInBody; }
}
