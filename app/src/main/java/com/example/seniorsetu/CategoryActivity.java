// CategoryActivity.java
package com.example.seniorsetu;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private Toolbar toolbar;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerViewSchemes;
    private TextView tvNoSchemes;

    private FirebaseFirestore db;
    private SchemeAdapter schemeAdapter;
    private List<Scheme> schemeList;
    private String categoryName;
    private TextToSpeech tts;
    private List<String> bookmarkedSchemeIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category);

        // Get the category name from the intent
        categoryName = getIntent().getStringExtra("category");
        if (categoryName == null) {
            Toast.makeText(this, "Category not specified.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews();

        // Initialize TextToSpeech
        tts = new TextToSpeech(this, this);

        setupToolbar();
        setupRecyclerView();
        setupSwipeRefresh();
        fetchSchemes();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerViewSchemes = findViewById(R.id.recyclerViewSchemes);
        tvNoSchemes = findViewById(R.id.tvNoSchemes);
        db = FirebaseFirestore.getInstance();
        schemeList = new ArrayList<>();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.US);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "The Language is not supported!");
                Toast.makeText(this, "TTS Language not supported.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Log.e("TTS", "TTS Initialization Failed!");
            Toast.makeText(this, "Text-to-Speech feature failed to start.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(categoryName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupRecyclerView() {
        recyclerViewSchemes.setLayoutManager(new LinearLayoutManager(this));
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        schemeAdapter = new SchemeAdapter(this, schemeList, scheme -> showSchemeDetailsDialog(scheme));
        // Load bookmarked scheme IDs first
        if (currentUser != null) {
            loadBookmarkedSchemeIds(currentUser.getUid());
        }
        // Set the speaker click listener - THIS WAS MISSING
        schemeAdapter.setOnSpeakerClickListener(scheme -> {
            if (tts == null) {
                Toast.makeText(this, "Text-to-Speech not available.", Toast.LENGTH_SHORT).show();
                return;
            }

            String textToSpeak = scheme.getLongDescription();
            if (textToSpeak == null || textToSpeak.trim().isEmpty()) {
                Toast.makeText(this, "No description to speak.", Toast.LENGTH_SHORT).show();
                return;
            }

            tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null);
        });

        // Set up the bookmark listener
        schemeAdapter.setOnBookmarkClickListener((scheme, isBookmarked) -> handleBookmark(scheme, isBookmarked, currentUser));

        recyclerViewSchemes.setAdapter(schemeAdapter);
    }

    private void loadBookmarkedSchemeIds(String uid) {
        db.collection("users").document(uid).collection("bookmarks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookmarkedSchemeIds.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        bookmarkedSchemeIds.add(doc.getId());
                    }
                    // Update the adapter with bookmarked IDs
                    schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                })
                .addOnFailureListener(e -> {
                    Log.e("CategoryActivity", "Failed to load bookmarks: " + e.getMessage());
                });
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeResources(R.color.primary_blue, R.color.accent_orange, R.color.success_green);
        swipeRefreshLayout.setOnRefreshListener(this::fetchSchemes);
    }

    private void fetchSchemes() {
        swipeRefreshLayout.setRefreshing(true);
        tvNoSchemes.setVisibility(View.GONE);
        recyclerViewSchemes.setVisibility(View.GONE);

        db.collection("schemes")
                .whereEqualTo("schemeCategory", categoryName)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    swipeRefreshLayout.setRefreshing(false);
                    if (task.isSuccessful()) {
                        schemeList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Scheme scheme = document.toObject(Scheme.class);
                            scheme.setId(document.getId());
                            schemeList.add(scheme);
                        }

                        if (schemeList.isEmpty()) {
                            tvNoSchemes.setVisibility(View.VISIBLE);
                            recyclerViewSchemes.setVisibility(View.GONE);
                        } else {
                            tvNoSchemes.setVisibility(View.GONE);
                            recyclerViewSchemes.setVisibility(View.VISIBLE);
                        }
                        schemeAdapter.notifyDataSetChanged();
                    } else {
                        tvNoSchemes.setText("Error loading schemes. Swipe to try again.");
                        tvNoSchemes.setVisibility(View.VISIBLE);
                        Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showSchemeDetailsDialog(final Scheme scheme) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_SeniorSetu_Professional);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_scheme_details, null);
        builder.setView(dialogView);

        // Setup views inside the dialog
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

        // Handle portal link button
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

    private void setupDetailItem(View itemView, String label, String value) {
        ((TextView) itemView.findViewById(R.id.tvItemLabel)).setText(label);
        ((TextView) itemView.findViewById(R.id.tvItemValue)).setText(value);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleBookmark(Scheme scheme, boolean isBookmarked, FirebaseUser currentUser) {
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to save schemes.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (scheme.getId() == null || scheme.getId().isEmpty()) {
            Toast.makeText(this, "Cannot save scheme, ID is missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = currentUser.getUid();
        String schemeId = scheme.getId();

        if (isBookmarked) {
            // User wants to SAVE the bookmark
            db.collection("users").document(uid).collection("bookmarks").document(schemeId)
                    .set(scheme)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Scheme saved!", Toast.LENGTH_SHORT).show();
                        // Update local list
                        if (!bookmarkedSchemeIds.contains(schemeId)) {
                            bookmarkedSchemeIds.add(schemeId);
                            schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            // User wants to REMOVE the bookmark
            db.collection("users").document(uid).collection("bookmarks").document(schemeId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Bookmark removed.", Toast.LENGTH_SHORT).show();
                        // Update local list
                        bookmarkedSchemeIds.remove(schemeId);
                        schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to remove: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }
}