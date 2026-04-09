package com.example.seniorsetu;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private static final String TAG = "SplashActivity";
    private static final int SPLASH_DELAY = 2000; // 2 seconds delay

    private FirebaseAuth mAuth;
    private Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash); // You'll need to create this layout

        // Initialize Firebase Auth
        initializeFirebase();

        // Start authentication check after splash delay
        handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(this::checkAuthenticationState, SPLASH_DELAY);
    }

    private void initializeFirebase() {
        try {
            mAuth = FirebaseAuth.getInstance();
            Log.d(TAG, "Firebase initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            Toast.makeText(this, "Error initializing app", Toast.LENGTH_SHORT).show();
            // If Firebase fails, go to login
            navigateToLogin();
        }
    }

    private void checkAuthenticationState() {
        try {
            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser != null && isUserProperlyAuthenticated(currentUser)) {
                // User is authenticated, go to MainActivity
                Log.d(TAG, "User is authenticated: " + currentUser.getEmail());
                navigateToMain();
            } else {
                // User is not authenticated, go to LoginActivity
                Log.d(TAG, "User is not authenticated");
                navigateToLogin();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error checking authentication state: " + e.getMessage());
            // If error occurs, default to login
            navigateToLogin();
        }
    }

    private boolean isUserProperlyAuthenticated(FirebaseUser user) {
        // Same validation as in LoginActivity
        return user != null &&
                user.getUid() != null &&
                !user.getUid().isEmpty() &&
                user.getEmail() != null &&
                (user.isEmailVerified() || true); // Set to true if you're skipping email verification
    }

    private void navigateToMain() {
        try {
            Log.d(TAG, "Navigating to MainActivity");
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to MainActivity: " + e.getMessage());
            navigateToLogin(); // Fallback to login
        }
    }

    private void navigateToLogin() {
        try {
            Log.d(TAG, "Navigating to LoginActivity");
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to LoginActivity: " + e.getMessage());
            Toast.makeText(this, "Error starting app", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up handler to prevent memory leaks
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        Log.d(TAG, "SplashActivity destroyed");
    }

    @SuppressLint("MissingSuperCall")
    @Override
    public void onBackPressed() {
        // Disable back button on splash screen
        // Do nothing - user cannot go back from splash
    }
}