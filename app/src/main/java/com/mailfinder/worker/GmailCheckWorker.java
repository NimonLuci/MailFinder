package com.mailfinder.worker;

import android.content.Context;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.mailfinder.data.EmailFilter;
import com.mailfinder.data.FilterManager;
import com.mailfinder.gmail.EmailMatcher;
import com.mailfinder.gmail.GmailHelper;
import com.mailfinder.notification.NotificationHelper;
import java.util.List;


public class GmailCheckWorker extends Worker {
    private static final String TAG = "GmailCheckWorker";

    public GmailCheckWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.d(TAG, "GmailCheckWorker started");

        Context context = getApplicationContext();

        try {
            // Step 1: Check if user is signed in
            GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(context);
            if (account == null) {
                Log.e(TAG, "No signed-in account found. Skipping check.");
                return Result.retry(); // Retry because user might sign in later
            }

            // Step 2: Load user's filters
            FilterManager filterManager = new FilterManager(context);
            List<EmailFilter> filters = filterManager.loadFilters();

            if (filters.isEmpty()) {
                Log.d(TAG, "No filters configured. Skipping check.");
                return Result.success();
            }

            // Step 3: Fetch unread emails from Gmail
            GmailHelper gmailHelper = new GmailHelper(context, account.getEmail());
            List<GmailHelper.EmailData> emails = gmailHelper.fetchUnreadEmails();

            Log.d(TAG, "Fetched " + emails.size() + " unread emails");

            // Step 4: Check each email against filters
            NotificationHelper notificationHelper = new NotificationHelper(context);
            int matchCount = 0;

            for (GmailHelper.EmailData email : emails) {
                try {
                    EmailFilter matchedFilter = EmailMatcher.findMatchingFilter(email, filters);

                    if (matchedFilter != null) {
                        String title = "Email Match: " + matchedFilter.getTokenName();
                        String content = "From: " + email.from() + "\nSubject: " + email.subject();

                        notificationHelper.showNotification(title, content);
                        matchCount++;

                        Log.d(TAG, "Match found for filter: " + matchedFilter.getTokenName());
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing email: " + e.getMessage(), e);
                    // Continue to next email instead of crashing
                }
            }

            Log.d(TAG, "Check complete. Matches found: " + matchCount);
            return Result.success();

        } catch (Exception e) {
            Log.e(TAG, "Error during Gmail check: " + e.getMessage(), e);

            // Retry the task on failure (WorkManager will retry automatically)
            return Result.retry();
        }
    }
}
