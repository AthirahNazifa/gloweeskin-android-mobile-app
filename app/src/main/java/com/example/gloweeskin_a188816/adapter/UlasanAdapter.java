package com.example.gloweeskin_a188816.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelUlasan;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class UlasanAdapter extends RecyclerView.Adapter<UlasanAdapter.ReviewViewHolder> {

    private List<ModelUlasan> ulasanList;
    private OnReviewEditListener onReviewEditListener;
    private String currentUserId;
    private Context context;
    private DatabaseReference ulasanRef;
    private FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();

    public UlasanAdapter(List<ModelUlasan> ulasanList, OnReviewEditListener onReviewEditListener, String currentUserId, DatabaseReference ulasanRef, Context context) {
        this.ulasanList = ulasanList;
        this.onReviewEditListener = onReviewEditListener;
        this.currentUserId = currentUserId;
        this.context = context;
        this.ulasanRef = ulasanRef;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.ulasan_row, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        ModelUlasan review = ulasanList.get(position);
        holder.userName.setText(review.getUserName());
        holder.reviewText.setText(review.getReviewText());

        // Show edit button only if the current user is the owner of the review
        if (review.getUserId().equals(currentUserId)) {
            holder.editButton.setVisibility(View.VISIBLE);
        } else {
            holder.editButton.setVisibility(View.GONE);
        }

        holder.editButton.setOnClickListener(v -> onReviewEditListener.onEdit(review));

        holder.itemView.setOnLongClickListener(v -> {
            if (review.getUserId().equals(currentUserId)) {
                showDeleteConfirmationDialog(review.getId());
            } else {
                Toast.makeText(context, "Ulasan tidak boleh padam.", Toast.LENGTH_SHORT).show();
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return ulasanList.size();
    }

    private void showDeleteConfirmationDialog(String reviewId) {
        new AlertDialog.Builder(context)
                .setTitle("Padam Ulasan")
                .setMessage("Adakah anda pasti mahu memadam ulasan ini?")
                .setPositiveButton("Ya", (dialog, which) -> deleteReview(reviewId))
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void deleteReview(String reviewId) {
        // Log the review ID
        Log.d("UlasanAdapter", "Deleting review with ID: " + reviewId);

        ulasanRef.child(reviewId).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(context, "Ulasan dipadam", Toast.LENGTH_SHORT).show();
                // Remove the review from the list and notify the adapter
                ulasanList.removeIf(review -> review.getId().equals(reviewId));
                notifyDataSetChanged();
            } else {
                Toast.makeText(context, "Gagal memadam ulasan", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView userName, reviewText;
        ImageButton editButton;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.user_name);
            reviewText = itemView.findViewById(R.id.review_text);
            editButton = itemView.findViewById(R.id.btn_edit_ulasan);
        }
    }

    public interface OnReviewEditListener {
        void onEdit(ModelUlasan review);
    }
}
