package com.example.seniorsetu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import android.content.ActivityNotFoundException;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

public class SavedSchemesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private SchemeAdapter schemeAdapter;
    private List<Scheme> schemeList = new ArrayList<>();
    private FirebaseFirestore db;
    private TextToSpeech tts;
    private FirebaseUser currentUser;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_schemes);
        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar_saved);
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
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerViewSchemes);
        schemeAdapter = new SchemeAdapter(this, schemeList, scheme -> showSchemeDetails(scheme));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(schemeAdapter);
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
        schemeAdapter.setOnBookmarkClickListener((scheme, isBookmarked) -> handleBookmark(scheme, isBookmarked));
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to view bookmarks.", Toast.LENGTH_LONG).show();
            return;
        }
        swipeRefreshLayout.setOnRefreshListener(this::loadBookmarkedSchemes);
        loadBookmarkedSchemes();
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
                startActivity(new Intent(this, SchemesActivity.class));
                finish();
            }).start();
        });
        findViewById(R.id.nav_saved).setOnClickListener(v -> {
            v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(100).setInterpolator(new AccelerateDecelerateInterpolator()).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                // Already on saved page, do nothing
            }).start();
        });
        findViewById(R.id.nav_saved_icon).setSelected(true);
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

    private void handleBookmark(Scheme scheme, boolean isBookmarked) {
        if (currentUser == null) return;
        String uid = currentUser.getUid();
        if (!isBookmarked) {
            db.collection("users").document(uid).collection("bookmarks").document(scheme.getId()).delete();
            Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show();
            schemeList.remove(scheme);
            schemeAdapter.notifyDataSetChanged();
        }
    }

    private void loadBookmarkedSchemes() {
        if (currentUser == null) return;
        String uid = currentUser.getUid();
        swipeRefreshLayout.setRefreshing(true);
        db.collection("users").document(uid).collection("bookmarks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    schemeList.clear();
                    List<String> bookmarkedIds = new ArrayList<>();

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Scheme scheme = doc.toObject(Scheme.class);
                        if (scheme != null) {
                            scheme.setId(doc.getId());
                            schemeList.add(scheme);
                            bookmarkedIds.add(doc.getId()); // Add to bookmarked IDs list
                        }
                    }

                    // Set all schemes in this view as bookmarked
                    schemeAdapter.setBookmarkedIds(bookmarkedIds);
                    schemeAdapter.notifyDataSetChanged();

                    if (schemeList.isEmpty()) {
                        Toast.makeText(this, "No bookmarks found.", Toast.LENGTH_SHORT).show();
                    }
                    swipeRefreshLayout.setRefreshing(false);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load bookmarks: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    swipeRefreshLayout.setRefreshing(false);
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_reload, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_reload) {
            loadBookmarkedSchemes();
            Toast.makeText(this, "Reloaded bookmarks", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookmarkedSchemes();
    }
} 