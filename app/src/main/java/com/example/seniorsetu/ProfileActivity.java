package com.example.seniorsetu;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    // UI Components
    private ImageView backButton;
    private ImageView profilePicture;
    private TextView userName;
    private TextView userSubtitle;
    private TextView userEmail;
    private TextView userPhone;
    private TextView userState;
    private TextView userLocationType;
    private TextView userAge;
    private TextView userGender;
    private TextView appVersion;
    private Button helpSupportButton;
    private Button privacyPolicyButton;
    private Button termsConditionsButton;
    private Button logoutSigninButton;

    // User data storage
    private boolean isGuestUser = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase
        initializeFirebase();

        // Initialize UI components
        initializeViews();

        // Set up click listeners
        setupClickListeners();

        // Load user data
        loadUserData();

        // Set app version
        setAppVersion();
    }

    private void initializeFirebase() {
        try {
            mAuth = FirebaseAuth.getInstance();
            db = FirebaseFirestore.getInstance();
            currentUser = mAuth.getCurrentUser();

            // Check if user is guest (no authenticated user)
            isGuestUser = (currentUser == null);

            Log.d(TAG, "Firebase initialized. Current user: " + (currentUser != null ? currentUser.getEmail() : "null"));
            Log.d(TAG, "Is guest user: " + isGuestUser);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            Toast.makeText(this, "Error initializing app", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeViews() {
        try {
            // Navigation
            backButton = findViewById(R.id.back_button);

            // Profile section
            profilePicture = findViewById(R.id.profile_picture);
            userName = findViewById(R.id.user_name);
            userSubtitle = findViewById(R.id.user_subtitle);

            // Personal information
            userEmail = findViewById(R.id.user_email);
            userPhone = findViewById(R.id.user_phone);
            userState = findViewById(R.id.user_state);
            userLocationType = findViewById(R.id.user_location_type);
            userAge = findViewById(R.id.user_age);
            userGender = findViewById(R.id.user_gender);

            // App information
            appVersion = findViewById(R.id.app_version);

            // Action buttons
            helpSupportButton = findViewById(R.id.help_support_button);
            privacyPolicyButton = findViewById(R.id.privacy_policy_button);
            termsConditionsButton = findViewById(R.id.terms_conditions_button);
            logoutSigninButton = findViewById(R.id.logout_signin_button);

            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error loading interface", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        // Back button
        if (backButton != null) {
            backButton.setOnClickListener(v -> navigateToMain());
        }

        // Help & Support button
        if (helpSupportButton != null) {
            helpSupportButton.setOnClickListener(v -> handleHelpSupport());
        }

        // Privacy Policy button
        if (privacyPolicyButton != null) {
            privacyPolicyButton.setOnClickListener(v -> handlePrivacyPolicy());
        }

        // Terms & Conditions button
        if (termsConditionsButton != null) {
            termsConditionsButton.setOnClickListener(v -> handleTermsConditions());
        }

        // Logout/Sign In button
        if (logoutSigninButton != null) {
            logoutSigninButton.setOnClickListener(v -> {
                if (isGuestUser) {
                    handleSignIn();
                } else {
                    handleLogout();
                }
            });
        }
    }

    private void loadUserData() {
        // Always re-check Firebase auth state
        currentUser = mAuth.getCurrentUser();
        isGuestUser = (currentUser == null);

        Log.d(TAG, "Loading user data. Is guest: " + isGuestUser);

        if (isGuestUser) {
            // Set guest user data
            setGuestUserData();
        } else {
            // Load authenticated user data
            loadAuthenticatedUserData();
        }
    }

    private void setGuestUserData() {
        try {
            Log.d(TAG, "Setting guest user data");

            // Set default values for guest user
            setTextViewSafely(userName, "Guest User");
            setTextViewSafely(userSubtitle, "Welcome to Senior Setu");
            setTextViewSafely(userEmail, "Not available");
            setTextViewSafely(userPhone, "Not available");
            setTextViewSafely(userState, "Not available");
            setTextViewSafely(userLocationType, "Not available");
            setTextViewSafely(userAge, "Not available");
            setTextViewSafely(userGender, "Not available");

            // Set button text for guest user
            if (logoutSigninButton != null) {
                logoutSigninButton.setText("Sign In");
                Log.d(TAG, "Button text set to: Sign In");
            }

            Log.d(TAG, "Guest user data set successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting guest user data: " + e.getMessage());
        }
    }

    private void loadAuthenticatedUserData() {
        if (currentUser == null) {
            Log.e(TAG, "Current user is null in loadAuthenticatedUserData");
            setGuestUserData();
            return;
        }

        try {
            Log.d(TAG, "Loading authenticated user data for: " + currentUser.getEmail());

            // Set basic user info from Firebase Auth
            String email = currentUser.getEmail();
            String displayName = currentUser.getDisplayName();

            setTextViewSafely(userEmail, email != null ? email : "Not available");
            setTextViewSafely(userName, displayName != null ? displayName : "User");
            setTextViewSafely(userSubtitle, "Senior Setu Member");

            // Set button text for authenticated user
            if (logoutSigninButton != null) {
                logoutSigninButton.setText("Logout");
                Log.d(TAG, "Button text set to: Logout");
            }

            // Load additional user data from Firestore
            loadFirestoreUserData();

        } catch (Exception e) {
            Log.e(TAG, "Error loading authenticated user data: " + e.getMessage());
            Toast.makeText(this, "Error loading user data", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadFirestoreUserData() {
        if (currentUser == null) {
            Log.e(TAG, "Current user is null in loadFirestoreUserData");
            return;
        }

        try {
            Log.d(TAG, "Loading Firestore data for user: " + currentUser.getUid());

            DocumentReference docRef = db.collection("users").document(currentUser.getUid());
            docRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        // Extract user data from Firestore - only original fields
                        String username = document.getString("username");
                        String phone = document.getString("phone");
                        String state = document.getString("state");
                        String locationType = document.getString("locationType");
                        String age = document.getString("age");
                        String gender = document.getString("gender");

                        Log.d(TAG, "Firestore data loaded - username: " + username + ", phone: " + phone);

                        // Update UI with Firestore data
                        updateUIWithFirestoreData(username, phone, state, locationType, age, gender);

                        Log.d(TAG, "Firestore user data loaded successfully");
                    } else {
                        Log.d(TAG, "No user document found in Firestore");
                        // Set default values for missing Firestore data
                        setDefaultFirestoreValues();
                    }
                } else {
                    Log.e(TAG, "Error getting user document: " + task.getException());
                    Toast.makeText(ProfileActivity.this, "Error loading profile data", Toast.LENGTH_SHORT).show();
                    setDefaultFirestoreValues();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error loading Firestore user data: " + e.getMessage());
            setDefaultFirestoreValues();
        }
    }

    private void setDefaultFirestoreValues() {
        setTextViewSafely(userPhone, "Not available");
        setTextViewSafely(userState, "Not available");
        setTextViewSafely(userLocationType, "Not available");
        setTextViewSafely(userAge, "Not available");
        setTextViewSafely(userGender, "Not available");
    }

    private void updateUIWithFirestoreData(String username, String phone, String state,
                                           String locationType, String age, String gender) {
        try {
            // Update username if available
            if (username != null && !username.trim().isEmpty()) {
                setTextViewSafely(userName, username);
            }

            // Update all other fields
            setTextViewSafely(userPhone, phone);
            setTextViewSafely(userState, state);
            setTextViewSafely(userLocationType, locationType);
            setTextViewSafely(userAge, age);
            setTextViewSafely(userGender, gender);

            Log.d(TAG, "UI updated with Firestore data");
        } catch (Exception e) {
            Log.e(TAG, "Error updating UI with Firestore data: " + e.getMessage());
        }
    }

    // Helper method to safely set text on TextViews
    private void setTextViewSafely(TextView textView, String text) {
        if (textView != null) {
            String displayText = (text != null && !text.trim().isEmpty()) ? text : "Not available";
            textView.setText(displayText);
        }
    }

    private void setAppVersion() {
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            String version = pInfo.versionName;

            setTextViewSafely(appVersion, version != null ? version : "1.0.0");
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Error getting app version: " + e.getMessage());
            setTextViewSafely(appVersion, "1.0.0");
        }
    }

    private void handleHelpSupport() {
        Toast.makeText(this, "Help & Support coming soon!", Toast.LENGTH_SHORT).show();
    }

    private void handlePrivacyPolicy() {
        String url = "https://www.privacypolicies.com/live/069e4bde-815c-4a16-91b2-3be4bcb535d8";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }

    private void handleTermsConditions() {
        String url = "https://www.privacypolicies.com/live/13a16698-a7fb-46bc-bbde-db37c2731687"; // replace with actual URL
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
    }


    private void handleSignIn() {
        try {
            Log.d(TAG, "Handling sign in for guest user");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to login: " + e.getMessage());
            Toast.makeText(this, "Error navigating to login", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleLogout() {
        Log.d(TAG, "Handling logout for authenticated user");

        // Show confirmation dialog
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    performLogout();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void performLogout() {
        try {
            Log.d(TAG, "Performing logout");

            // Sign out from Firebase
            mAuth.signOut();

            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

            // Navigate to login activity
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            Log.e(TAG, "Error during logout: " + e.getMessage());
            Toast.makeText(this, "Error during logout", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMain() {
        try {
            Log.d(TAG, "Navigating to MainActivity");
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to main: " + e.getMessage());
            Toast.makeText(this, "Error navigating back", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        navigateToMain();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called - refreshing user data");
        // Refresh user data when activity resumes
        loadUserData();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart called - checking auth state");
        // Check authentication state when activity starts
        currentUser = mAuth.getCurrentUser();
        isGuestUser = (currentUser == null);
        Log.d(TAG, "Auth state - Is guest: " + isGuestUser);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ProfileActivity destroyed");
    }
}