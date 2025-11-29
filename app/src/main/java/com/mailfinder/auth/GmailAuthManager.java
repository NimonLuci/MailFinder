package com.mailfinder.auth;

import android.content.Context;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;

public class GmailAuthManager {

    /**
     * Creates and returns a GoogleSignInClient configured for Gmail access.
     * @param context The application context.
     * @return A configured GoogleSignInClient.
     */
    public static GoogleSignInClient getGoogleSignInClient(Context context) {
        // Configure sign-in to request the user's ID, email address, and the
        // permission to read Gmail messages.
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope("https://www.googleapis.com/auth/gmail.readonly"))
                .build();

        return GoogleSignIn.getClient(context, gso);
    }

    /**
     * Signs the user out of the application.
     * @param context The application context.
     */
    public static void signOut(Context context) {
        getGoogleSignInClient(context).signOut();
    }
}
