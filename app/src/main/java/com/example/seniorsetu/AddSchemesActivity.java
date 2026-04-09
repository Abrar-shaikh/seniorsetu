package com.example.seniorsetu;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddSchemesActivity extends AppCompatActivity {

    private static final String TAG = "AddSchemesActivity";

    // UI Components
    private ImageView btnBack;
    private TextInputEditText etSchemeName, etShortDescription, etLongDescription;
    private TextInputEditText etEligibility, etAgeFrom, etAgeTo, etBenefits;
    private TextInputEditText etState, etFeesRequired, etContactInfo, etPortalLink;
    private AutoCompleteTextView spinnerSchemeCategory, spinnerGovernmentLevel, spinnerCommunity;
    private TextInputLayout tilSchemeName, tilShortDescription, tilAgeFrom, tilAgeTo;
    private Button btnAddScheme, btnCancel;

    // Firebase
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;

    // Data Arrays
    private String[] schemeCategories = {
            "Social Welfare & Financial Assistance",
            "Employment & Skill Development",
            "Education & Scholarships",
            "Health & Nutrition",
            "Housing & Infrastructure",
            "Agriculture & Rural Development"
    };

    private String[] governmentLevels = {
            "Central",
            "State",
            "Local"
    };

    private String[] communities = {
            "All",
            "General",
            "SC (Scheduled Caste)",
            "ST (Scheduled Tribe)",
            "OBC (Other Backward Classes)",
            "EWS (Economically Weaker Section)",
            "Minorities"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "AddSchemesActivity onCreate started");

        try {
            setContentView(R.layout.activity_add_schemes);
            Log.d(TAG, "Layout set successfully");

            initializeViews();
            setupFirebase();
            setupSpinners();
            setupClickListeners();

            Log.d(TAG, "AddSchemesActivity onCreate completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error initializing Add Schemes activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeViews() {
        Log.d(TAG, "Initializing views...");

        try {
            // Initialize all views
            btnBack = findViewById(R.id.btnBack);
            etSchemeName = findViewById(R.id.etSchemeName);
            etShortDescription = findViewById(R.id.etShortDescription);
            etLongDescription = findViewById(R.id.etLongDescription);
            etEligibility = findViewById(R.id.etEligibility);
            etAgeFrom = findViewById(R.id.etAgeFrom);
            etAgeTo = findViewById(R.id.etAgeTo);
            etBenefits = findViewById(R.id.etBenefits);
            etState = findViewById(R.id.etState);
            etFeesRequired = findViewById(R.id.etFeesRequired);
            etContactInfo = findViewById(R.id.etContactInfo);
            etPortalLink = findViewById(R.id.etPortalLink);

            spinnerSchemeCategory = findViewById(R.id.spinnerSchemeCategory);
            spinnerGovernmentLevel = findViewById(R.id.spinnerGovernmentLevel);
            spinnerCommunity = findViewById(R.id.spinnerCommunity);

            tilSchemeName = findViewById(R.id.tilSchemeName);
            tilShortDescription = findViewById(R.id.tilShortDescription);
            tilAgeFrom = findViewById(R.id.tilAgeFrom);
            tilAgeTo = findViewById(R.id.tilAgeTo);

            btnAddScheme = findViewById(R.id.btnAddScheme);
            btnCancel = findViewById(R.id.btnCancel);

            // Initialize progress dialog
            progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Adding scheme...");
            progressDialog.setCancelable(false);

            Log.d(TAG, "All views initialized successfully");

            // Check for null views
            if (btnBack == null) Log.e(TAG, "btnBack is null");
            if (etSchemeName == null) Log.e(TAG, "etSchemeName is null");
            if (btnAddScheme == null) Log.e(TAG, "btnAddScheme is null");
            if (btnCancel == null) Log.e(TAG, "btnCancel is null");

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void setupFirebase() {
        try {
            db = FirebaseFirestore.getInstance();
            Log.d(TAG, "Firebase initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing Firebase: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void setupSpinners() {
        Log.d(TAG, "Setting up spinners...");

        try {
            // Setup Scheme Category Spinner
            ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_dropdown_item_1line, schemeCategories);
            spinnerSchemeCategory.setAdapter(categoryAdapter);

            // Setup Government Level Spinner
            ArrayAdapter<String> governmentAdapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_dropdown_item_1line, governmentLevels);
            spinnerGovernmentLevel.setAdapter(governmentAdapter);

            // Setup Community Spinner
            ArrayAdapter<String> communityAdapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_dropdown_item_1line, communities);
            spinnerCommunity.setAdapter(communityAdapter);

            Log.d(TAG, "Spinners set up successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up spinners: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void setupClickListeners() {
        Log.d(TAG, "Setting up click listeners...");

        try {
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> {
                    Log.d(TAG, "Back button clicked");
                    finish();
                });
            }

            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> {
                    Log.d(TAG, "Cancel button clicked");
                    finish();
                });
            }

            if (btnAddScheme != null) {
                btnAddScheme.setOnClickListener(v -> {
                    Log.d(TAG, "Add Scheme button clicked");
                    if (validateForm()) {
                        addSchemeToDatabase();
                    }
                });
            }

            Log.d(TAG, "Click listeners set up successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private boolean validateForm() {
        Log.d(TAG, "Validating form...");
        boolean isValid = true;

        // Clear previous errors
        clearErrors();

        // Validate scheme name
        if (TextUtils.isEmpty(etSchemeName.getText().toString().trim())) {
            tilSchemeName.setError("Scheme name is required");
            isValid = false;
        }

        // Validate short description
        if (TextUtils.isEmpty(etShortDescription.getText().toString().trim())) {
            tilShortDescription.setError("Short description is required");
            isValid = false;
        }

        // Validate age from
        String ageFromStr = etAgeFrom.getText().toString().trim();
        if (TextUtils.isEmpty(ageFromStr)) {
            tilAgeFrom.setError("Age from is required");
            isValid = false;
        } else {
            try {
                int ageFrom = Integer.parseInt(ageFromStr);
                if (ageFrom < 0 || ageFrom > 120) {
                    tilAgeFrom.setError("Please enter a valid age (0-120)");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                tilAgeFrom.setError("Please enter a valid number");
                isValid = false;
            }
        }

        // Validate age to
        String ageToStr = etAgeTo.getText().toString().trim();
        if (TextUtils.isEmpty(ageToStr)) {
            tilAgeTo.setError("Age to is required");
            isValid = false;
        } else {
            try {
                int ageTo = Integer.parseInt(ageToStr);
                if (ageTo < 0 || ageTo > 120) {
                    tilAgeTo.setError("Please enter a valid age (0-120)");
                    isValid = false;
                } else if (!TextUtils.isEmpty(ageFromStr)) {
                    try {
                        int ageFrom = Integer.parseInt(ageFromStr);
                        if (ageTo < ageFrom) {
                            tilAgeTo.setError("Age to must be greater than age from");
                            isValid = false;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            } catch (NumberFormatException e) {
                tilAgeTo.setError("Please enter a valid number");
                isValid = false;
            }
        }

        // Validate category selection
        if (TextUtils.isEmpty(spinnerSchemeCategory.getText().toString().trim())) {
            spinnerSchemeCategory.setError("Please select a category");
            isValid = false;
        }

        // Validate government level selection
        if (TextUtils.isEmpty(spinnerGovernmentLevel.getText().toString().trim())) {
            spinnerGovernmentLevel.setError("Please select government level");
            isValid = false;
        }

        // Validate community selection
        if (TextUtils.isEmpty(spinnerCommunity.getText().toString().trim())) {
            spinnerCommunity.setError("Please select community");
            isValid = false;
        }

        // Validate required fields
        if (TextUtils.isEmpty(etLongDescription.getText().toString().trim())) {
            showToast("Long description is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(etEligibility.getText().toString().trim())) {
            showToast("Eligibility criteria is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(etBenefits.getText().toString().trim())) {
            showToast("Benefits information is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(etState.getText().toString().trim())) {
            showToast("State information is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(etFeesRequired.getText().toString().trim())) {
            showToast("Fees information is required");
            isValid = false;
        }

        if (TextUtils.isEmpty(etContactInfo.getText().toString().trim())) {
            showToast("Contact information is required");
            isValid = false;
        }

        // Validate portal link if provided
        String portalLink = etPortalLink.getText().toString().trim();
        if (!TextUtils.isEmpty(portalLink) && !Patterns.WEB_URL.matcher(portalLink).matches()) {
            showToast("Please enter a valid URL for portal link");
            isValid = false;
        }

        Log.d(TAG, "Form validation result: " + isValid);
        return isValid;
    }

    private void clearErrors() {
        tilSchemeName.setError(null);
        tilShortDescription.setError(null);
        tilAgeFrom.setError(null);
        tilAgeTo.setError(null);
        spinnerSchemeCategory.setError(null);
        spinnerGovernmentLevel.setError(null);
        spinnerCommunity.setError(null);
    }

    private void addSchemeToDatabase() {
        Log.d(TAG, "Adding scheme to database...");
        progressDialog.show();

        try {
            // Get all form data
            String schemeName = etSchemeName.getText().toString().trim();
            String shortDescription = etShortDescription.getText().toString().trim();
            String longDescription = etLongDescription.getText().toString().trim();
            String eligibility = etEligibility.getText().toString().trim();
            int ageFrom = Integer.parseInt(etAgeFrom.getText().toString().trim());
            int ageTo = Integer.parseInt(etAgeTo.getText().toString().trim());
            String schemeCategory = spinnerSchemeCategory.getText().toString().trim();
            String benefits = etBenefits.getText().toString().trim();
            String state = etState.getText().toString().trim();
            String governmentLevel = spinnerGovernmentLevel.getText().toString().trim();
            String community = spinnerCommunity.getText().toString().trim();
            String feesRequired = etFeesRequired.getText().toString().trim();
            String contactInfo = etContactInfo.getText().toString().trim();
            String portalLink = etPortalLink.getText().toString().trim();

            // Create scheme object
            Scheme scheme = new Scheme(schemeName, shortDescription, longDescription, eligibility,
                    ageFrom, ageTo, schemeCategory, benefits, state, governmentLevel,
                    community, feesRequired, contactInfo, portalLink);

            // Add to Firestore
            // In AddSchemesActivity.java -> addSchemeToDatabase()

// ...
            db.collection("schemes")
                    .add(scheme)
                    .addOnSuccessListener(documentReference -> {
                        // The .update() line is now gone.
                        Log.d(TAG, "Scheme added successfully with ID: " + documentReference.getId());
                        progressDialog.dismiss();
                        showToast("Scheme added successfully!");
                        finish(); // Return to previous activity
                    })
// ...
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to add scheme: " + e.getMessage());
                        progressDialog.dismiss();
                        showToast("Failed to add scheme: " + e.getMessage());
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in addSchemeToDatabase: " + e.getMessage());
            progressDialog.dismiss();
            showToast("Error adding scheme: " + e.getMessage());
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }
}