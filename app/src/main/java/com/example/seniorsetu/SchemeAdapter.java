// SchemeAdapter.java
package com.example.seniorsetu; // Make sure this is your package name

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

public class SchemeAdapter extends RecyclerView.Adapter<SchemeAdapter.SchemeViewHolder> {

    private Context context;
    private List<Scheme> schemeList;
    private OnSchemeClickListener listener;
    private OnSpeakerClickListener speakerClickListener;
    private OnBookmarkClickListener bookmarkClickListener;
    private List<String> bookmarkedIds;

    // Interface for click events
    public interface OnSchemeClickListener {
        void onSchemeClick(Scheme scheme);
    }
    public interface OnSpeakerClickListener {
        void onSpeakerClick(Scheme scheme);
    }
    public interface OnBookmarkClickListener {
        void onBookmarkClick(Scheme scheme, boolean isBookmarked);
    }

    // Array of drawable resources for card backgrounds
    private int[] cardBackgrounds = {
            R.drawable.card_background_1,
            R.drawable.card_background_2,
            R.drawable.card_background_3,
            R.drawable.card_background_4
    };

    public SchemeAdapter(Context context, List<Scheme> schemeList, OnSchemeClickListener listener) {
        this.context = context;
        this.schemeList = schemeList;
        this.listener = listener;
    }

    public void setOnSpeakerClickListener(OnSpeakerClickListener listener) {
        this.speakerClickListener = listener;
    }
    public void setOnBookmarkClickListener(OnBookmarkClickListener listener) {
        this.bookmarkClickListener = listener;
    }
    public void setBookmarkedIds(List<String> ids) {
        this.bookmarkedIds = ids;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SchemeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_scheme_card, parent, false);
        return new SchemeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SchemeViewHolder holder, int position) {
        Scheme scheme = schemeList.get(position);

        // Set data to the views
        holder.tvSchemeName.setText(scheme.getSchemeName());
        holder.tvShortDescription.setText(scheme.getShortDescription());

        // Set details in the included layouts
        holder.setDetailRow(holder.rowEligibility, "Eligibility", scheme.getEligibility());
        holder.setDetailRow(holder.rowState, "State", scheme.getState());
        holder.setDetailRow(holder.rowAge, "Age Group", scheme.getAgeFrom() + " - " + scheme.getAgeTo());
        holder.setDetailRow(holder.rowFees, "Fees", scheme.getFeesRequired());

        // Set rotating background color
        int backgroundResId = cardBackgrounds[position % cardBackgrounds.length];
        holder.cardBackground.setBackgroundResource(backgroundResId);

        // Set the click listener for the entire card
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSchemeClick(scheme);
            }
        });

        // Speaker button with animation
        holder.btnSpeaker.setOnClickListener(v -> {
            v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                if (speakerClickListener != null) {
                    if (scheme.getLongDescription() == null || scheme.getLongDescription().trim().isEmpty()) {
                        Toast.makeText(context, "No description to speak.", Toast.LENGTH_SHORT).show();
                    } else {
                        speakerClickListener.onSpeakerClick(scheme);
                    }
                }
            }).start();
        });
        // UPDATED BOOKMARK BUTTON LOGIC
        // Check if this scheme is bookmarked
        boolean isBookmarked = bookmarkedIds != null && bookmarkedIds.contains(scheme.getId());

        // Set the appropriate icon based on bookmark status
        if (isBookmarked) {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
        } else {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_outline);
        }

        // Bookmark button click listener
        holder.btnBookmark.setOnClickListener(v -> {
            // Animate the button
            v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();

                // Toggle bookmark state
                boolean currentlyBookmarked = bookmarkedIds != null && bookmarkedIds.contains(scheme.getId());

                // Update the icon immediately for better UX
                if (!currentlyBookmarked) {
                    ((ImageButton) v).setImageResource(R.drawable.ic_bookmark_filled);
                } else {
                    ((ImageButton) v).setImageResource(R.drawable.ic_bookmark_outline);
                }

                // Notify the listener
                if (bookmarkClickListener != null) {
                    bookmarkClickListener.onBookmarkClick(scheme, !currentlyBookmarked);
                }
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return schemeList.size();
    }

    // ViewHolder class
    public static class SchemeViewHolder extends RecyclerView.ViewHolder {
        TextView tvSchemeName, tvShortDescription;
        LinearLayout cardBackground;
        View rowEligibility, rowState, rowAge, rowFees;
        ImageButton btnSpeaker, btnBookmark;

        public SchemeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSchemeName = itemView.findViewById(R.id.tvSchemeName);
            tvShortDescription = itemView.findViewById(R.id.tvShortDescription);
            cardBackground = itemView.findViewById(R.id.card_background);

            // Find the included layouts
            rowEligibility = itemView.findViewById(R.id.rowEligibility);
            rowState = itemView.findViewById(R.id.rowState);
            rowAge = itemView.findViewById(R.id.rowAge);
            rowFees = itemView.findViewById(R.id.rowFees);
            btnSpeaker = itemView.findViewById(R.id.btn_speaker);
            btnBookmark = itemView.findViewById(R.id.btn_bookmark);
        }

        // Helper method to populate the detail rows
        public void setDetailRow(View rowView, String label, String value) {
            TextView tvLabel = rowView.findViewById(R.id.tvDetailLabel);
            TextView tvValue = rowView.findViewById(R.id.tvDetailValue);
            tvLabel.setText(label + ":");
            tvValue.setText(value);
        }
    }
}