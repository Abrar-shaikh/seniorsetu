package com.example.seniorsetu;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.view.animation.AccelerateDecelerateInterpolator;
import androidx.appcompat.widget.Toolbar;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.text.TextUtils;
import android.net.Uri;
import android.content.ActivityNotFoundException;
import android.widget.TextView;
import android.util.Log;

public class SchemesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private Button btnLoadMore;
    private SchemeAdapter schemeAdapter;
    private List<Scheme> schemeList = new ArrayList<>();
    private FirebaseFirestore db;
    private DocumentSnapshot lastVisible = null;
    private boolean isLoading = false;
    private static final int PAGE_SIZE = 6; // Changed from 8 to 6
    private TextToSpeech tts;
    private FirebaseUser currentUser;
    private List<String> bookmarkedSchemeIds = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schemes);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar_schemes);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        // Bottom nav setup
        setupBottomNavBar();
        // Set background to white
        View root = findViewById(android.R.id.content);
        if (root != null) root.setBackgroundColor(0xFFFFFFFF);
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        recyclerView = findViewById(R.id.recyclerViewSchemes);
        btnLoadMore = findViewById(R.id.btnLoadMoreSchemes);
        schemeAdapter = new SchemeAdapter(this, schemeList, scheme -> showSchemeDetails(scheme));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(schemeAdapter);
        btnLoadMore.setOnClickListener(v -> loadMoreSchemes());
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.getDefault());
            }
        });
        schemeAdapter.setOnSpeakerClickListener((scheme) -> {
            if (tts == null) {
                Toast.makeText(this, "Text-to-Speech not available.", Toast.LENGTH_SHORT).show();
                return;
            }
            String desc = scheme.getLongDescription();
            if (desc == null || desc.trim().isEmpty()) {
                Toast.makeText(this, "No description to speak.", Toast.LENGTH_SHORT).show();
                return;
            }
            tts.speak(desc, TextToSpeech.QUEUE_FLUSH, null, null);
        });
        // In SchemesActivity.java -> onCreate()
        schemeAdapter.setOnBookmarkClickListener((scheme, isBookmarked) -> handleBookmark(scheme, isBookmarked, currentUser));
        loadInitialSchemes();

        // Load bookmarked IDs when activity starts
        if (currentUser != null) {
            loadBookmarkedSchemeIds(currentUser.getUid());
        }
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
                    Log.e("SchemesActivity", "Failed to load bookmarks: " + e.getMessage());
                });
    }

    private void setupBottomNavBar() {
        findViewById(R.id.nav_home).setOnClickListener(v -> {
            v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                finish(); // Go back to main page
            }).start();
        });
        findViewById(R.id.nav_schemes).setOnClickListener(v -> {
            v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                // Already on schemes page, do nothing
            }).start();
        });
        findViewById(R.id.nav_saved).setOnClickListener(v -> {
            v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                startActivity(new Intent(this, SavedSchemesActivity.class));
                finish();
            }).start();
        });
        findViewById(R.id.nav_schemes_icon).setSelected(true);
    }

    private void showSchemeDetails(Scheme scheme) {
        showSchemeDetailsDialog(scheme);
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

    private void setupDetailItem(View itemView, String label, String value) {
        ((TextView) itemView.findViewById(R.id.tvItemLabel)).setText(label);
        ((TextView) itemView.findViewById(R.id.tvItemValue)).setText(value);
    }

    private void speakScheme(String text) {
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void handleBookmark(Scheme scheme, boolean isBookmarked, FirebaseUser currentUser) {
        if (this.currentUser == null) return;
        String uid = this.currentUser.getUid();
        if (scheme.getId() == null || scheme.getId().isEmpty()) {
            Toast.makeText(this, "Scheme ID missing. Please reload and try again.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (isBookmarked) {
            db.collection("users").document(uid).collection("bookmarks").document(scheme.getId())
                    .set(scheme)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Bookmarked", Toast.LENGTH_SHORT).show();
                        // Update local list
                        if (!bookmarkedSchemeIds.contains(scheme.getId())) {
                            bookmarkedSchemeIds.add(scheme.getId());
                            schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to bookmark: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            db.collection("users").document(uid).collection("bookmarks").document(scheme.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show();
                        // Update local list
                        bookmarkedSchemeIds.remove(scheme.getId());
                        schemeAdapter.setBookmarkedIds(bookmarkedSchemeIds);
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Failed to remove bookmark: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void loadInitialSchemes() {
        isLoading = true;
        db.collection("schemes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(PAGE_SIZE)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    schemeList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Scheme scheme = doc.toObject(Scheme.class);
                        if (scheme != null) {
                            scheme.setId(doc.getId());
                            schemeList.add(scheme);
                        }
                    }
                    schemeAdapter.notifyDataSetChanged();
                    if (queryDocumentSnapshots.size() == PAGE_SIZE) {
                        btnLoadMore.setVisibility(View.VISIBLE);
                        lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                    } else {
                        btnLoadMore.setVisibility(View.GONE);
                        lastVisible = null;
                    }
                    isLoading = false;
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load schemes: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    isLoading = false;
                });
    }

    private void loadMoreSchemes() {
        if (isLoading || lastVisible == null) return;
        isLoading = true;
        db.collection("schemes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .startAfter(lastVisible)
                .limit(PAGE_SIZE)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Scheme scheme = doc.toObject(Scheme.class);
                        if (scheme != null) {
                            scheme.setId(doc.getId());
                            schemeList.add(scheme);
                        }
                    }
                    schemeAdapter.notifyDataSetChanged();
                    if (queryDocumentSnapshots.size() == PAGE_SIZE) {
                        btnLoadMore.setVisibility(View.VISIBLE);
                        lastVisible = queryDocumentSnapshots.getDocuments().get(queryDocumentSnapshots.size() - 1);
                    } else {
                        btnLoadMore.setVisibility(View.GONE);
                        lastVisible = null;
                    }
                    isLoading = false;
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load more schemes: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    isLoading = false;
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
}