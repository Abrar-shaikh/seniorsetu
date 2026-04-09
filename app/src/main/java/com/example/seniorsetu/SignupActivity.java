package com.example.seniorsetu;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    // Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // UI Elements
    private TextView tvStepTitle;
    private Button buttonNext, buttonPrevious;
    private View progressStep1, progressStep2, progressStep3;
    private LinearLayout layoutStep1, layoutStep2, layoutStep3;

    // Form Fields - Step 1
    private TextInputEditText editTextUsername, editTextEmail, editTextPassword, editTextPhone;
    private AutoCompleteTextView spinnerState, spinnerLocationType;

    // Form Fields - Step 2
    private AutoCompleteTextView spinnerGender;
    private TextInputEditText editTextAge;
    private AutoCompleteTextView spinnerCommunity;

    private TextInputEditText editTextAnnualIncome;


    // Form Fields - Step 3
    private AutoCompleteTextView spinnerDisability, spinnerMinority, spinnerStudent;

    // Step tracking
    private int currentStep = 1;
    private static final int MAX_STEPS = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI elements
        initializeViews();
        setupClickListeners();
        setupSpinners();
        updateStepUI();
    }

    private void initializeViews() {
        // Navigation
        tvStepTitle = findViewById(R.id.tvStepTitle);
        buttonNext = findViewById(R.id.buttonNext);
        buttonPrevious = findViewById(R.id.buttonPrevious);

        // Progress indicators
        progressStep1 = findViewById(R.id.progressStep1);
        progressStep2 = findViewById(R.id.progressStep2);
        progressStep3 = findViewById(R.id.progressStep3);

        // Step layouts
        layoutStep1 = findViewById(R.id.layoutStep1);
        layoutStep2 = findViewById(R.id.layoutStep2);
        layoutStep3 = findViewById(R.id.layoutStep3);

        // Step 1 fields
        editTextUsername = findViewById(R.id.editTextUsername);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        editTextPhone = findViewById(R.id.editTextPhone);
        editTextAnnualIncome = findViewById(R.id.editTextAnnualIncome);

        spinnerState = findViewById(R.id.spinnerState);
        spinnerLocationType = findViewById(R.id.spinnerLocationType);

        // Step 2 fields
        spinnerGender = findViewById(R.id.spinnerGender);
        editTextAge = findViewById(R.id.editTextAge);
        spinnerCommunity = findViewById(R.id.spinnerCommunity);

        // Step 3 fields
        spinnerDisability = findViewById(R.id.spinnerDisability);
        spinnerMinority = findViewById(R.id.spinnerMinority);

    }

    private void setupClickListeners() {

        buttonNext.setOnClickListener(v -> {
            if (currentStep < MAX_STEPS) {
                if (validateCurrentStep()) {
                    currentStep++;
                    updateStepUI();
                }
            } else {
                // Final step - submit form
                submitForm();
            }
        });

        buttonPrevious.setOnClickListener(v -> {
            if (currentStep > 1) {
                currentStep--;
                updateStepUI();
            }
        });

        // Login link
        TextView tvLoginLink = findViewById(R.id.tvLoginLink);
        tvLoginLink.setOnClickListener(v -> finish());
    }

    private void setupSpinners() {
        // States
        ArrayAdapter<CharSequence> statesAdapter = ArrayAdapter.createFromResource(
                this, R.array.states_array, android.R.layout.simple_dropdown_item_1line);
        spinnerState.setAdapter(statesAdapter);

        // Location type
        ArrayAdapter<CharSequence> locationAdapter = ArrayAdapter.createFromResource(
                this, R.array.location_type_array, android.R.layout.simple_dropdown_item_1line);
        spinnerLocationType.setAdapter(locationAdapter);

        // Gender
        ArrayAdapter<CharSequence> genderAdapter = ArrayAdapter.createFromResource(
                this, R.array.gender_array, android.R.layout.simple_dropdown_item_1line);
        spinnerGender.setAdapter(genderAdapter);

        // Community
        ArrayAdapter<CharSequence> communityAdapter = ArrayAdapter.createFromResource(
                this, R.array.community_array, android.R.layout.simple_dropdown_item_1line);
        spinnerCommunity.setAdapter(communityAdapter);

        // Yes/No dropdowns
        ArrayAdapter<CharSequence> yesNoAdapter = ArrayAdapter.createFromResource(
                this, R.array.yes_no_array, android.R.layout.simple_dropdown_item_1line);
        spinnerDisability.setAdapter(yesNoAdapter);
        spinnerMinority.setAdapter(yesNoAdapter);

    }

    private void updateStepUI() {
        // Hide all steps
        layoutStep1.setVisibility(View.GONE);
        layoutStep2.setVisibility(View.GONE);
        layoutStep3.setVisibility(View.GONE);

        // Reset progress indicators
        progressStep1.setBackgroundColor(getResources().getColor(R.color.progress_inactive));
        progressStep2.setBackgroundColor(getResources().getColor(R.color.progress_inactive));
        progressStep3.setBackgroundColor(getResources().getColor(R.color.progress_inactive));

        // Show current step and update progress
        switch (currentStep) {
            case 1:
                layoutStep1.setVisibility(View.VISIBLE);
                tvStepTitle.setText(R.string.step_basic_info);
                buttonNext.setText(R.string.button_next);
                buttonPrevious.setVisibility(View.GONE);
                progressStep1.setBackgroundColor(getResources().getColor(R.color.progress_active));
                break;
            case 2:
                layoutStep2.setVisibility(View.VISIBLE);
                tvStepTitle.setText(R.string.step_personal_info);
                buttonNext.setText(R.string.button_next);
                buttonPrevious.setVisibility(View.VISIBLE);
                progressStep1.setBackgroundColor(getResources().getColor(R.color.progress_active));
                progressStep2.setBackgroundColor(getResources().getColor(R.color.progress_active));
                break;
            case 3:
                layoutStep3.setVisibility(View.VISIBLE);
                tvStepTitle.setText(R.string.step_additional_info);
                buttonNext.setText(R.string.button_submit);
                buttonPrevious.setVisibility(View.VISIBLE);
                progressStep1.setBackgroundColor(getResources().getColor(R.color.progress_active));
                progressStep2.setBackgroundColor(getResources().getColor(R.color.progress_active));
                progressStep3.setBackgroundColor(getResources().getColor(R.color.progress_active));
                break;
        }
    }

    private boolean validateCurrentStep() {
        switch (currentStep) {
            case 1:
                return validateStep1();
            case 2:
                return validateStep2();
            case 3:
                return validateStep3();
            default:
                return true;
        }
    }

    private boolean validateStep1() {
        String username = editTextUsername.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();
        String phone = editTextPhone.getText().toString().trim();
        String state = spinnerState.getText().toString().trim();
        String locationType = spinnerLocationType.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            editTextUsername.setError(getString(R.string.error_empty_username));
            editTextUsername.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            editTextEmail.setError(getString(R.string.error_empty_email));
            editTextEmail.requestFocus();
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextEmail.setError(getString(R.string.error_invalid_email));
            editTextEmail.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            editTextPassword.setError(getString(R.string.error_empty_password));
            editTextPassword.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            editTextPassword.setError(getString(R.string.error_weak_password));
            editTextPassword.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(phone)) {
            editTextPhone.setError(getString(R.string.error_empty_phone));
            editTextPhone.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(state)) {
            spinnerState.setError(getString(R.string.error_empty_state));
            spinnerState.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(locationType)) {
            spinnerLocationType.setError(getString(R.string.error_empty_location));
            spinnerLocationType.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateStep2() {
        String gender = spinnerGender.getText().toString().trim();
        String age = editTextAge.getText().toString().trim();
        String community = spinnerCommunity.getText().toString().trim();

        if (TextUtils.isEmpty(gender)) {
            spinnerGender.setError(getString(R.string.error_empty_gender));
            spinnerGender.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(age)) {
            editTextAge.setError(getString(R.string.error_empty_age));
            editTextAge.requestFocus();
            return false;
        }

        try {
            int ageValue = Integer.parseInt(age);
            if (ageValue < 1 || ageValue > 120) {
                editTextAge.setError(getString(R.string.error_invalid_age));
                editTextAge.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            editTextAge.setError(getString(R.string.error_invalid_age));
            editTextAge.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(community)) {
            spinnerCommunity.setError(getString(R.string.error_empty_community));
            spinnerCommunity.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateStep3() {
        // Step 3 fields are optional, so we can return true
        // You can add validation here if needed
        return true;
    }

    private void submitForm() {
        // Show loading state
        buttonNext.setText(R.string.button_creating_account);
        buttonNext.setEnabled(false);

        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        // Create user with Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Sign up success, save user data to Firestore
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserDataToFirestore(user.getUid());
                        }
                    } else {
                        // Sign up failed
                        buttonNext.setText(R.string.button_submit);
                        buttonNext.setEnabled(true);
                        String errorMessage = task.getException() != null ?
                                task.getException().getMessage() : getString(R.string.error_account_creation);
                        Toast.makeText(SignupActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserDataToFirestore(String userId) {
        // Collect all form data
        Map<String, Object> userData = new HashMap<>();
        userData.put("username", editTextUsername.getText().toString().trim());
        userData.put("email", editTextEmail.getText().toString().trim());
        userData.put("phone", editTextPhone.getText().toString().trim());
        userData.put("state", spinnerState.getText().toString().trim());
        userData.put("locationType", spinnerLocationType.getText().toString().trim());
        userData.put("gender", spinnerGender.getText().toString().trim());
        userData.put("age", editTextAge.getText().toString().trim());
        userData.put("community", spinnerCommunity.getText().toString().trim());
        userData.put("disability", spinnerDisability.getText().toString().trim());
        userData.put("minority", spinnerMinority.getText().toString().trim());
        userData.put("annualIncome", editTextAnnualIncome.getText().toString().trim());
        userData.put("createdAt", System.currentTimeMillis());

        // Save to Firestore
        db.collection("users").document(userId)
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    // Success - navigate to LoginActivity
                    Toast.makeText(SignupActivity.this, R.string.success_account_created, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // Error saving data
                    buttonNext.setText(R.string.button_submit);
                    buttonNext.setEnabled(true);
                    Toast.makeText(SignupActivity.this, R.string.error_saving_data, Toast.LENGTH_SHORT).show();
                });
    }
}