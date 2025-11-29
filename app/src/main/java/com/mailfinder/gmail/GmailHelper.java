package com.mailfinder.gmail;

import android.content.Context;
import android.util.Base64;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePartHeader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import android.util.Log;


public class GmailHelper {
    private final Gmail gmailService;

    // THIS IS THE FIX: EmailData is now a public static class
    public static class EmailData {
        private final String from;
        private final String subject;
        private final String body;

        public EmailData(String from, String subject, String body) {
            this.from = from;
            this.subject = subject;
            this.body = body;
        }

        public String from() { return from; }
        public String subject() { return subject; }
        public String body() { return body; }
    }

    public GmailHelper(Context context, String accountName) {
        GoogleAccountCredential credential = GoogleAccountCredential.usingOAuth2(
                context, Collections.singleton("https://www.googleapis.com/auth/gmail.readonly"));
        credential.setSelectedAccountName(accountName);

        this.gmailService = new Gmail.Builder(
                new NetHttpTransport(),
                new GsonFactory(),
                credential)
                .setApplicationName("Gmail Monitor")
                .build();
    }

    public List<EmailData> fetchUnreadEmails() throws IOException {
        List<EmailData> emailList = new ArrayList<>();

        try {
            // Fetch only unread emails from the INBOX
            ListMessagesResponse response = gmailService.users().messages()
                    .list("me")
                    .setQ("is:unread in:inbox")
                    .execute();

            if (response.getMessages() == null || response.getMessages().isEmpty()) {
                Log.d("GmailHelper", "No unread messages found");
                return emailList; // No unread messages
            }

            // Fetch the full content for each message ID
            for (Message message : response.getMessages()) {
                try {
                    Message fullMessage = gmailService.users().messages()
                            .get("me", message.getId())
                            .execute();
                    emailList.add(parseEmail(fullMessage));
                } catch (Exception e) {
                    Log.e("GmailHelper", "Error fetching message " + message.getId() + ": " + e.getMessage());
                    // Continue to next message instead of crashing
                }
            }

            Log.d("GmailHelper", "Successfully fetched " + emailList.size() + " emails");
        } catch (Exception e) {
            Log.e("GmailHelper", "Error in fetchUnreadEmails: " + e.getMessage(), e);
            throw new IOException("Failed to fetch unread emails", e);
        }

        return emailList;
    }


    // Changed return type to match the corrected class
    public EmailData parseEmail(Message message) {
        String from = "";
        String subject = "";
        String body = "";

        for (MessagePartHeader header : message.getPayload().getHeaders()) {
            if (header.getName().equalsIgnoreCase("From")) {
                from = header.getValue();
            } else if (header.getName().equalsIgnoreCase("Subject")) {
                subject = header.getValue();
            }
        }

        if (message.getPayload().getBody().getData() != null) {
            byte[] bodyBytes = Base64.decode(message.getPayload().getBody().getData(), Base64.URL_SAFE);
            body = new String(bodyBytes);
        }

        return new EmailData(from, subject, body);
    }
}
