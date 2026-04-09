package com.example.seniorsetu;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;

public class ForgetPasswordActivity extends AppCompatActivity {

    private static final String TAG = "ForgetPasswordActivity";

    // UI Components
    private TextInputEditText editTextEmailReset;
    private Button buttonResetPassword;
    private ImageButton tvBackToLogin;

    // Firebase
    private FirebaseAuth mAuth;

    // Loading state
    private boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_forget_password);

        // Initialize Firebase
        initializeFirebase();

        // Initialize UI components
        initializeViews();

        // Setup pre-filled email if passed from LoginActivity
        setupPrefilledEmail();

        // Set click listeners
        setClickListeners();

        // Handle back button press
        setupBackButton();

        Log.d(TAG, "ForgetPasswordActivity created successfully");
    }

    private void initializeFirebase() {
        try {
            mAuth = FirebaseAuth.getInstance();
            Log.d(TAG, "Firebase initialized successfully");

            // Add debug info
            if (mAuth.getCurrentUser() != null) {
                Log.d(TAG, "Current user: " + mAuth.getCurrentUser().getEmail());
            } else {
                Log.d(TAG, "No current user");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            Toast.makeText(this, "Error initializing app. Please try again.", Toast.LENGTH_LONG).show();
        }
    }

    private void initializeViews() {
        try {
            editTextEmailReset = findViewById(R.id.editTextEmailReset);
            buttonResetPassword = findViewById(R.id.buttonResetPassword);
            tvBackToLogin = findViewById(R.id.tvBackToLogin);

            Log.d(TAG, "Views initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            Toast.makeText(this, "Error loading interface. Please restart the app.", Toast.LENGTH_LONG).show();
        }
    }

    private void setupPrefilledEmail() {
        try {
            String prefilledEmail = getIntent().getStringExtra("email");
            if (!TextUtils.isEmpty(prefilledEmail) && editTextEmailReset != null) {
                editTextEmailReset.setText(prefilledEmail);
                Log.d(TAG, "Pre-filled email: " + prefilledEmail);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting up pre-filled email: " + e.getMessage());
        }
    }

    private void setClickListeners() {
        // Back button click listener
        if (tvBackToLogin != null) {
            tvBackToLogin.setOnClickListener(v -> navigateBackToLogin());
        }

        // Reset password button click listener
        if (buttonResetPassword != null) {
            buttonResetPassword.setOnClickListener(v -> sendPasswordResetEmail());
        }
    }

    private void setupBackButton() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateBackToLogin();
            }
        });
    }

    private void sendPasswordResetEmail() {
        // Get email input
        String email = getTextFromEditText(editTextEmailReset);

        // Validate email
        if (!validateEmail(email)) {
            return;
        }

        // Prevent multiple requests
        if (isLoading) {
            Toast.makeText(this, "Please wait...", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        setLoadingState(true);

        // Add detailed logging
        Log.d(TAG, "Attempting to send password reset email to: " + email);

        // Send password reset email with improved error handling
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    setLoadingState(false);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Password reset email sent successfully");
                        handleResetEmailSent(email);
                    } else {
                        Log.e(TAG, "Password reset email failed");
                        if (task.getException() != null) {
                            Log.e(TAG, "Exception: " + task.getException().getMessage());
                            Log.e(TAG, "Exception type: " + task.getException().getClass().getSimpleName());
                        }
                        handleResetEmailError(task.getException());
                    }
                })
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "OnSuccess: Password reset email sent");
                })
                .addOnFailureListener(e -> {
                    setLoadingState(false);
                    Log.e(TAG, "OnFailure: Failed to send password reset email");
                    Log.e(TAG, "Failure exception: " + e.getMessage());
                    Log.e(TAG, "Failure exception type: " + e.getClass().getSimpleName());
                    handleResetEmailError(e);
                });
    }

    private String getTextFromEditText(TextInputEditText editText) {
        return editText != null && editText.getText() != null ?
                editText.getText().toString().trim() : "";
    }

    private boolean validateEmail(String email) {
        // Check if email is empty
        if (TextUtils.isEmpty(email)) {
            showFieldError(editTextEmailReset, "Email is required");
            return false;
        }

        // Validate email format
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(editTextEmailReset, "Please enter a valid email address");
            return false;
        }

        // Additional validation for common email issues
        if (email.contains("..") || email.startsWith(".") || email.endsWith(".")) {
            showFieldError(editTextEmailReset, "Please enter a valid email address");
            return false;
        }

        Log.d(TAG, "Email validation passed for: " + email);
        return true;
    }

    private void showFieldError(TextInputEditText field, String message) {
        if (field != null) {
            field.setError(message);
            field.requestFocus();
        }
    }

    private void handleResetEmailSent(String email) {
        Log.d(TAG, "Password reset email sent successfully to: " + email);

        // Show success message with additional guidance
        Toast.makeText(this,
                "Password reset link sent to " + email + "\nPlease check your email inbox and spam folder.",
                Toast.LENGTH_LONG).show();

        // Show success dialog
        showSuccessDialog(email);
    }

    private void handleResetEmailError(Exception exception) {
        String errorMessage = exception != null ? exception.getMessage() : "Unknown error occurred";
        Log.e(TAG, "Password reset email failed: " + errorMessage);

        // Provide user-friendly error messages
        String userMessage = getUserFriendlyErrorMessage(exception);
        Toast.makeText(this, userMessage, Toast.LENGTH_LONG).show();
    }

    private String getUserFriendlyErrorMessage(Exception exception) {
        if (exception == null) {
            return "Failed to send reset email. Please try again";
        }

        String errorMessage = exception.getMessage();
        if (errorMessage == null) {
            errorMessage = "";
        }

        // Handle FirebaseAuthException specifically
        if (exception instanceof FirebaseAuthException) {
            FirebaseAuthException firebaseException = (FirebaseAuthException) exception;
            String errorCode = firebaseException.getErrorCode();
            Log.d(TAG, "Firebase error code: " + errorCode);

            switch (errorCode) {
                case "ERROR_USER_NOT_FOUND":
                    return "No account found with this email address. Please check your email or sign up.";
                case "ERROR_INVALID_EMAIL":
                    return "Invalid email address format";
                case "ERROR_TOO_MANY_REQUESTS":
                    return "Too many reset attempts. Please try again later";
                case "ERROR_NETWORK_REQUEST_FAILED":
                    return "Network error. Please check your internet connection";
                case "ERROR_USER_DISABLED":
                    return "This account has been disabled";
                default:
                    return "Failed to send reset email. Error: " + errorCode;
            }
        }

        // Handle other common error messages
        if (errorMessage.toLowerCase().contains("user-not-found") ||
                errorMessage.toLowerCase().contains("user not found")) {
            return "No account found with this email address. Please check your email or sign up.";
        } else if (errorMessage.toLowerCase().contains("invalid-email")) {
            return "Invalid email address";
        } else if (errorMessage.toLowerCase().contains("too-many-requests")) {
            return "Too many reset attempts. Please try again later";
        } else if (errorMessage.toLowerCase().contains("network")) {
            return "Network error. Please check your connection";
        } else if (errorMessage.toLowerCase().contains("user-disabled")) {
            return "This account has been disabled";
        } else {
            return "Failed to send reset email. Please try again";
        }
    }

    private void showSuccessDialog(String email) {
        // Create a detailed success dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Email Sent!")
                .setMessage("A password reset link has been sent to " + email +
                        "\n\nPlease check your email and follow the instructions to reset your password." +
                        "\n\nNote: Check your spam/junk folder if you don't see the email in your inbox.")
                .setPositiveButton("Back to Login", (dialog, which) -> {
                    dialog.dismiss();
                    navigateBackToLogin();
                })
                .setNegativeButton("Stay Here", (dialog, which) -> dialog.dismiss())
                .setCancelable(false)
                .show();
    }

    private void setLoadingState(boolean loading) {
        isLoading = loading;

        if (buttonResetPassword != null) {
            buttonResetPassword.setEnabled(!loading);
            buttonResetPassword.setText(loading ? "Sending..." : "Send Reset Link");
        }

        // Disable other interactive elements during loading
        if (editTextEmailReset != null) editTextEmailReset.setEnabled(!loading);
        if (tvBackToLogin != null) tvBackToLogin.setEnabled(!loading);
    }

    private void navigateBackToLogin() {
        try {
            Intent intent = new Intent(ForgetPasswordActivity.this, LoginActivity.class);
            // Clear the activity stack and start fresh
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            Log.d(TAG, "Navigating back to LoginActivity");
        } catch (Exception e) {
            Log.e(TAG, "Error navigating back to login: " + e.getMessage());
            Toast.makeText(this, "Error navigating. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ForgetPasswordActivity destroyed");
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Reset loading state when activity is paused
        setLoadingState(false);
    }
}