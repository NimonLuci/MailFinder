package com.mailfinder.gmail;

import com.mailfinder.data.EmailFilter;
// This import is crucial
import com.mailfinder.gmail.GmailHelper;
import java.util.List;

public class EmailMatcher {

    /**
     * Checks if an email matches any of the provided filters.
     * @param email The email data to check.
     * @param filters The list of user-defined filters.
     * @return The first filter that matches the email, or null if no match is found.
     */
    // THE FIX: Explicitly use GmailHelper.EmailData as the type for the email parameter
    public static EmailFilter findMatchingFilter(GmailHelper.EmailData email, List<EmailFilter> filters) {
        for (EmailFilter filter : filters) {
            boolean senderMatches = true;
            boolean tokenMatches = true;

            // Check 1: Sender Email Match
            if (filter.getSenderEmail() != null && !filter.getSenderEmail().isEmpty()) {
                senderMatches = email.from().toLowerCase().contains(filter.getSenderEmail().toLowerCase());
            }

            // Check 2: Token Match
            if (filter.getTokenName() != null && !filter.getTokenName().isEmpty()) {
                String token = filter.getTokenName().toLowerCase();
                boolean subjectContainsToken = filter.isSearchInSubject() && email.subject().toLowerCase().contains(token);
                boolean bodyContainsToken = filter.isSearchInBody() && email.body().toLowerCase().contains(token);
                tokenMatches = subjectContainsToken || bodyContainsToken;
            }

            if (senderMatches && tokenMatches) {
                return filter; // Match found
            }
        }
        return null; // No match found
    }
}
