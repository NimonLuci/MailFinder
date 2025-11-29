package com.mailfinder;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.Scope;
import com.mailfinder.data.EmailFilter;
import com.mailfinder.data.FilterManager;
import com.mailfinder.worker.GmailCheckWorker;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity implements FilterAdapter.OnFilterInteractionListener {

    // XML View References
    private EditText etTokenName;
    private EditText etSenderEmail;
    private Button btnAddFilter;
    private RecyclerView rvFilters;
    private TextView tvFilterCount;
    private TextView tvEmptyFilters;
    private Button btnSignIn;
    private TextView tvSignedInAccount;
    private Button btnStartMonitoring;
    private Button btnStopMonitoring;
    private TextView tvStatus;

    // Business Logic
    private FilterManager filterManager;
    private FilterAdapter filterAdapter;
    private GoogleSignInClient googleSignInClient;
    private static final int SIGN_IN_CODE = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize FilterManager
        filterManager = new FilterManager(this);

        // Initialize UI components
        initializeUIComponents();

        // Initialize Google Sign-In
        initializeGoogleSignIn();

        // Set up RecyclerView and load filters
        loadFilters();

        // Check if user is already signed in
        checkSignInStatus();
    }

    private void initializeUIComponents() {
        // Initialize all views from XML
        etTokenName = findViewById(R.id.etTokenName);
        etSenderEmail = findViewById(R.id.etSenderEmail);
        btnAddFilter = findViewById(R.id.btnAddFilter);
        rvFilters = findViewById(R.id.rvFilters);
        tvFilterCount = findViewById(R.id.tvFilterCount);
        tvEmptyFilters = findViewById(R.id.tvEmptyFilters);
        btnSignIn = findViewById(R.id.btnSignIn);
        tvSignedInAccount = findViewById(R.id.tvSignedInAccount);
        btnStartMonitoring = findViewById(R.id.btnStartMonitoring);
        btnStopMonitoring = findViewById(R.id.btnStopMonitoring);
        tvStatus = findViewById(R.id.tvStatus);

        // Set up RecyclerView
        rvFilters.setLayoutManager(new LinearLayoutManager(this));

        // Set up button click listeners
        btnAddFilter.setOnClickListener(v -> addFilterFromUI());
        btnSignIn.setOnClickListener(v -> handleSignInClick());
        btnStartMonitoring.setOnClickListener(v -> startMonitoring());
        btnStopMonitoring.setOnClickListener(v -> stopMonitoring());
    }

    private void initializeGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope("https://www.googleapis.com/auth/gmail.readonly"))
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void checkSignInStatus() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        updateUIBasedOnSignIn(account != null);
    }

    private void handleSignInClick() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            // Already signed in, sign out
            googleSignInClient.signOut().addOnCompleteListener(task ->
                    updateUIBasedOnSignIn(false)
            );
        } else {
            // Not signed in, initiate sign in
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, SIGN_IN_CODE);
        }
    }

    private void addFilterFromUI() {
        String tokenName = etTokenName.getText().toString().trim();
        String senderEmail = etSenderEmail.getText().toString().trim();

        // Validation
        if (tokenName.isEmpty()) {
            Toast.makeText(this, "Please enter a token name", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create filter using the correct 2-parameter constructor
        // The constructor automatically generates ID, timestamp, and sets search options to true
        EmailFilter filter = new EmailFilter(tokenName, senderEmail);

        filterManager.addFilter(filter);
        Toast.makeText(this, "Filter added successfully", Toast.LENGTH_SHORT).show();

        // Clear input fields
        etTokenName.setText("");
        etSenderEmail.setText("");

        // Reload filters
        loadFilters();
    }

    private void loadFilters() {
        List<EmailFilter> filters = filterManager.loadFilters();

        // Update filter count
        tvFilterCount.setText(filters.size() + " filters configured");

        // Show/hide empty state
        if (filters.isEmpty()) {
            tvEmptyFilters.setVisibility(View.VISIBLE);
            rvFilters.setVisibility(View.GONE);
        } else {
            tvEmptyFilters.setVisibility(View.GONE);
            rvFilters.setVisibility(View.VISIBLE);
        }

        // Create or update adapter
        if (filterAdapter == null) {
            filterAdapter = new FilterAdapter(filters, this);
            rvFilters.setAdapter(filterAdapter);
        } else {
            filterAdapter.updateFilters(filters);
        }
    }

    private void startMonitoring() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account == null) {
            Toast.makeText(this, "Please sign in first", Toast.LENGTH_SHORT).show();
            return;
        }

        List<EmailFilter> filters = filterManager.loadFilters();
        if (filters.isEmpty()) {
            Toast.makeText(this, "Please add at least one filter", Toast.LENGTH_SHORT).show();
            return;
        }

        // Schedule WorkManager task
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                GmailCheckWorker.class,
                15, TimeUnit.MINUTES
        ).build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "gmail_check_work",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
        );

        // Update UI
        tvStatus.setText("🟢 Monitoring Active");
        btnStartMonitoring.setEnabled(false);
        btnStopMonitoring.setEnabled(true);

        Toast.makeText(this, "Monitoring started", Toast.LENGTH_SHORT).show();
    }

    private void stopMonitoring() {
        WorkManager.getInstance(this).cancelUniqueWork("gmail_check_work");

        // Update UI
        tvStatus.setText("🔴 Monitoring Inactive");
        btnStartMonitoring.setEnabled(true);
        btnStopMonitoring.setEnabled(false);

        Toast.makeText(this, "Monitoring stopped", Toast.LENGTH_SHORT).show();
    }

    private void updateUIBasedOnSignIn(boolean isSignedIn) {
        if (isSignedIn) {
            GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
            if (account != null) {
                tvSignedInAccount.setText("Signed in as: " + account.getEmail());
            }
            btnSignIn.setText("Sign Out");
            btnAddFilter.setEnabled(true);
            btnStartMonitoring.setEnabled(true);
        } else {
            tvSignedInAccount.setText("Not signed in");
            btnSignIn.setText("Sign In with Google");
            btnAddFilter.setEnabled(false);
            btnStartMonitoring.setEnabled(false);
            btnStopMonitoring.setEnabled(false);
            stopMonitoring();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SIGN_IN_CODE && resultCode == RESULT_OK) {
            checkSignInStatus();
        }
    }

    // Implement FilterAdapter.OnFilterInteractionListener
    @Override
    public void onEditFilter(EmailFilter filter) {
        Toast.makeText(this, "Edit filter: " + filter.getTokenName(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDeleteFilter(EmailFilter filter) {
        filterManager.deleteFilter(filter.getId());
        loadFilters();
        Toast.makeText(this, "Filter deleted", Toast.LENGTH_SHORT).show();
    }
}
