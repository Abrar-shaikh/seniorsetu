package com.example.seniorsetu;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.android.material.snackbar.Snackbar;
import java.util.ArrayList;
import java.util.List;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.Locale;
import android.net.Uri;
import android.content.ActivityNotFoundException;
import android.view.LayoutInflater;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private ImageView profileButton;
    private LinearLayout searchSchemesButton;
    private LinearLayout socialWelfare;
    private LinearLayout employmentSkill;
    private LinearLayout educationScholarships;
    private LinearLayout healthNutrition;
    private LinearLayout housingInfrastructure;
    private LinearLayout agricultureRural;
    private LinearLayout navHome;
    private LinearLayout navSchemes;
    private LinearLayout navSaved;
    private CardView addSchemesButton;
    // Add these with your other member variables
    private EditText searchEditText;
    private CardView searchButtonCard;
    private CardView searchContainer;
    private RecyclerView searchResultsRecyclerView;
    private TextView noResultsTextView;
    private LinearLayout categoriesSection; // The section containing all category cards
    private FirebaseFirestore db;
    private SchemeAdapter schemeAdapter;
    private List<Scheme> allSchemes = new ArrayList<>();
    private List<Scheme> filteredSchemes = new ArrayList<>();
    private TextToSpeech tts;
    private FirebaseUser currentUser;
    private List<String> bookmarkedSchemeIds = new ArrayList<>();
    private boolean isSearchMode = false;

    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "MainActivity onCreate started");

        // Check if user is admin
        checkAdminStatus();

        // Initialize views
        initializeViews();

        // Set click listeners
        setClickListeners();

        // Setup admin UI
        setupAdminUI();

        // Remove any scheme loading or adapter initialization
        Log.d(TAG, "MainActivity onCreate completed");

        // Add these after checkAdminStatus();
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();

        // Initialize TTS
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.getDefault());
            }
        });

        // Add this to load bookmarked IDs
        if (currentUser != null) {
            loadBookmarkedSchemeIds(currentUser.getUid());
        }
    }

    private void checkAdminStatus() {
        Intent intent = getIntent();
        if (intent != null) {
            isAdmin = intent.getBooleanExtra("isAdmin", false);
            Log.d(TAG, "Admin status from intent: " + isAdmin);
        } else {
            Log.d(TAG, "No intent received, isAdmin remains false");
        }
    }

    private void initializeViews() {
        Log.d(TAG, "Initializing views...");
        try {
            profileButton = findViewById(R.id.profile_button);
            searchSchemesButton = findViewById(R.id.search_schemes_button);
            socialWelfare = findViewById(R.id.social_welfare);
            employmentSkill = findViewById(R.id.employment_skill);
            educationScholarships = findViewById(R.id.education_scholarships);
            healthNutrition = findViewById(R.id.health_nutrition);
            housingInfrastructure = findViewById(R.id.housing_infrastructure);
            agricultureRural = findViewById(R.id.agriculture_rural);
            navHome = findViewById(R.id.nav_home);
            navSchemes = findViewById(R.id.nav_schemes);
            navSaved = findViewById(R.id.nav_saved);
            addSchemesButton = findViewById(R.id.add_schemes_button);
            categoriesSection = findViewById(R.id.categories_section);

            // Correctly initialize search components from the fixed XML
            searchButtonCard = findViewById(R.id.search_button_card);
            searchContainer = findViewById(R.id.search_container);
            searchEditText = findViewById(R.id.search_edit_text);
            searchResultsRecyclerView = findViewById(R.id.search_results_recyclerview);
            noResultsTextView = findViewById(R.id.no_results_text);

            // THIS LINE WAS CAUSING THE CRASH, IT HAS BEEN REMOVED.
            // findViewById(R.id.nav_home_icon).setSelected(true);

            // Setup RecyclerView
            searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            schemeAdapter = new SchemeAdapter(this, filteredSchemes, this::showSchemeDetailsDialog);
            searchResultsRecyclerView.setAdapter(schemeAdapter);

            // Setup adapter listeners
            schemeAdapter.setOnSpeakerClickListener(scheme -> {
                if (tts == null) {
                    Toast.makeText(this, "Text-to-Speech not available.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String textToSpeak = scheme.getLongDescription();
                if (TextUtils.isEmpty(textToSpeak)) {
                    Toast.makeText(this, "No description to speak.", Toast.LENGTH_SHORT).show();
                    return;
                }
                tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null);
            });

            schemeAdapter.setOnBookmarkClickListener(this::handleBookmark);

        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
            Toast.makeText(this, "Error initializing the main screen.", Toast.LENGTH_LONG).show();
        }
    }

    private void setClickListeners() {
        Log.d(TAG, "Setting click listeners...");

        // Profile button click listener
        if (profileButton != null) {
            profileButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                    startActivity(intent);
                }
            });
        }

        // Replace the existing search button click listener with this:
        if (searchSchemesButton != null) {
            searchSchemesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleSearchMode();
                }
            });
        }

        // Add clear search button listener
        ImageView clearSearchButton = findViewById(R.id.clear_search_button);
        if (clearSearchButton != null) {
            clearSearchButton.setOnClickListener(v -> exitSearchMode());
        }

        // Add Schemes button click listener (Admin only)
        if (addSchemesButton != null) {
            Log.d(TAG, "Setting click listener for addSchemesButton");
            addSchemesButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Add Schemes button clicked! isAdmin = " + isAdmin);


                    if (isAdmin) {
                        try {
                            Log.d(TAG, "Attempting to start AddSchemesActivity");
                            Intent intent = new Intent(MainActivity.this, AddSchemesActivity.class);
                            startActivity(intent);
                            Log.d(TAG, "AddSchemesActivity started successfully");
                        } catch (Exception e) {
                            Log.e(TAG, "Error starting AddSchemesActivity: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Error opening AddSchemesActivity: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Log.d(TAG, "Access denied - user is not admin");
                        Toast.makeText(MainActivity.this, "Access denied. Admin privileges required.", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            Log.e(TAG, "addSchemesButton is null, cannot set click listener");
        }

        // Category click listeners
        if (socialWelfare != null) {
            socialWelfare.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Social Welfare & Financial Assistance");
                }
            });
        }

        if (employmentSkill != null) {
            employmentSkill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Employment & Skill Development");
                }
            });
        }

        if (educationScholarships != null) {
            educationScholarships.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Education & Scholarships");
                }
            });
        }

        if (healthNutrition != null) {
            healthNutrition.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Health & Nutrition");
                }
            });
        }

        if (housingInfrastructure != null) {
            housingInfrastructure.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Housing & Infrastructure");
                }
            });
        }

        if (agricultureRural != null) {
            agricultureRural.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToCategory("Agriculture & Rural Development");
                }
            });
        }

        // Bottom navigation click listeners
        if (navHome != null) {
            navHome.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Already on home, you can add refresh logic or do nothing
                    Toast.makeText(MainActivity.this, "Already on Home", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (navSchemes != null) {
            navSchemes.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SchemesActivity.class);
                    startActivity(intent);
                }
            });
        }
        if (navSaved != null) {
            navSaved.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(MainActivity.this, SavedSchemesActivity.class);
                    startActivity(intent);
                }
            });
        }
    }

    private void setupAdminUI() {
        Log.d(TAG, "Setting up admin UI. isAdmin = " + isAdmin);

        // Show or hide admin button based on admin status
        if (addSchemesButton != null) {
            if (isAdmin) {
                addSchemesButton.setVisibility(View.VISIBLE);
                Log.d(TAG, "Admin button set to VISIBLE");
                Toast.makeText(this, "Admin privileges enabled", Toast.LENGTH_SHORT).show();
            } else {
                addSchemesButton.setVisibility(View.GONE);
                Log.d(TAG, "Admin button set to GONE");
            }
        } else {
            Log.e(TAG, "addSchemesButton is null in setupAdminUI");
        }
    }

    private void navigateToCategory(String category) {
        try {
            Intent intent = new Intent(MainActivity.this, CategoryActivity.class);
            intent.putExtra("category", category);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error navigating to category: " + e.getMessage());
            Toast.makeText(this, "Error opening category: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleSearchMode() {
        if (!isSearchMode) {
            isSearchMode = true;
            searchButtonCard.setVisibility(View.GONE);
            searchContainer.setVisibility(View.VISIBLE);
            searchEditText.requestFocus();

            if (allSchemes.isEmpty()) {
                loadAllSchemes();
            }

            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    performSearch(s.toString());
                }
            });
        }
    }

    private void exitSearchMode() {
        isSearchMode = false;
        searchEditText.setText("");
        searchContainer.setVisibility(View.GONE);
        searchButtonCard.setVisibility(View.VISIBLE);
        findViewById(R.id.search_results_section).setVisibility(View.GONE);
        categoriesSection.setVisibility(View.VISIBLE);
    }

    private void loadAllSchemes() {
        db.collection("schemes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allSchemes.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Scheme scheme = doc.toObject(Scheme.class);
                        if (scheme != null) {
                            scheme.setId(doc.getId());
                            allSchemes.add(scheme);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load schemes: " + e.getMessage());
                });
    }

    private void performSearch(String query) {
        if (TextUtils.isEmpty(query)) {
            findViewById(R.id.search_results_section).setVisibility(View.GONE);
            findViewById(R.id.categories_section).setVisibility(View.VISIBLE);
            return;
        }

        findViewById(R.id.categories_section).setVisibility(View.GONE);
        findViewById(R.id.search_results_section).setVisibility(View.VISIBLE);

        filteredSchemes.clear();
        String lowercaseQuery = query.toLowerCase().trim();

        for (Scheme scheme : allSchemes) {
            if (matchesSearch(scheme, lowercaseQuery)) {
                filteredSchemes.add(scheme);
            }
        }

        schemeAdapter.notifyDataSetChanged();

        if (filteredSchemes.isEmpty()) {
            noResultsTextView.setVisibility(View.VISIBLE);
            searchResultsRecyclerView.setVisibility(View.GONE);
        } else {
            noResultsTextView.setVisibility(View.GONE);
            searchResultsRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private boolean matchesSearch(Scheme scheme, String query) {
        return (scheme.getSchemeName() != null && scheme.getSchemeName().toLowerCase().contains(query)) ||
                (scheme.getShortDescription() != null && scheme.getShortDescription().toLowerCase().contains(query)) ||
                (scheme.getSchemeCategory() != null && scheme.getSchemeCategory().toLowerCase().contains(query)) ||
                (scheme.getBenefits() != null && scheme.getBenefits().toLowerCase().contains(query)) ||
                (scheme.getState() != null && scheme.getState().toLowerCase().contains(query));
    }

    private void loadBookmarkedSchemeIds(String uid) {
        db.collection("users").document(uid).collection("bookmarks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookmarkedSchemeIds.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        bookmarkedSchemeIds.add(doc.getId());
                    }
                    schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load bookmarks: " + e.getMessage());
                });
    }
    // Add this method to MainActivity
    private void setupDetailItem(View itemView, String label, String value) {
        ((TextView) itemView.findViewById(R.id.tvItemLabel)).setText(label);
        ((TextView) itemView.findViewById(R.id.tvItemValue)).setText(value);
    }

    private void handleBookmark(Scheme scheme, boolean isBookmarked) {
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to save schemes.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();
        String schemeId = scheme.getId();

        if (isBookmarked) {
            db.collection("users").document(uid).collection("bookmarks").document(schemeId)
                    .set(scheme)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Scheme saved!", Toast.LENGTH_SHORT).show();
                        if (!bookmarkedSchemeIds.contains(schemeId)) {
                            bookmarkedSchemeIds.add(schemeId);
                            schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            db.collection("users").document(uid).collection("bookmarks").document(schemeId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Bookmark removed.", Toast.LENGTH_SHORT).show();
                        bookmarkedSchemeIds.remove(schemeId);
                        schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }
    private void showSchemeDetailsDialog(final Scheme scheme) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_SeniorSetu_Professional);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_scheme_details, null);
        builder.setView(dialogView);

        ((TextView) dialogView.findViewById(R.id.dialogSchemeName)).setText(scheme.getSchemeName());
        ((TextView) dialogView.findViewById(R.id.dialogSchemeCategory)).setText(scheme.getSchemeCategory());

        setupDetailItem(dialogView.findViewById(R.id.detailLongDesc), "Full Description", scheme.getLongDescription());
        setupDetailItem(dialogView.findViewById(R.id.detailEligibility), "Eligibility", scheme.getEligibility());
        setupDetailItem(dialogView.findViewById(R.id.detailBenefits), "Benefits", scheme.getBenefits());
        setupDetailItem(dialogView.findViewById(R.id.detailAgeGroup), "Age Group", scheme.getAgeFrom() + " - " + scheme.getAgeTo() + " years");
        setupDetailItem(dialogView.findViewById(R.id.detailState), "Applicable State", scheme.getState());
        setupDetailItem(dialogView.findViewById(R.id.detailGovtLevel), "Government Level", scheme.getGovernmentLevel());
        setupDetailItem(dialogView.findViewById(R.id.detailCommunity), "Target Community", scheme.getCommunity());
        setupDetailItem(dialogView.findViewById(R.id.detailFees), "Fees", scheme.getFeesRequired());
        setupDetailItem(dialogView.findViewById(R.id.detailContact), "Contact Info", scheme.getContactInfo());

        Button btnVisitPortal = dialogView.findViewById(R.id.btnVisitPortal);
        Button btnCloseDialog = dialogView.findViewById(R.id.btnCloseDialog);

        final AlertDialog dialog = builder.create();

        if (TextUtils.isEmpty(scheme.getPortalLink())) {
            btnVisitPortal.setVisibility(View.GONE);
        } else {
            btnVisitPortal.setVisibility(View.VISIBLE);
            btnVisitPortal.setOnClickListener(v -> {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(scheme.getPortalLink()));
                try {
                    startActivity(browserIntent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "No application can handle this request.", Toast.LENGTH_LONG).show();
                }
            });
        }
        btnCloseDialog.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }


}