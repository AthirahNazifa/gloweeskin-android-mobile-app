package com.example.gloweeskin_a188816.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.adapter.ProdukKegemaranAdapter;
import com.example.gloweeskin_a188816.models.ModelProduk;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ProdukKegemaran extends AppCompatActivity implements ProdukKegemaranAdapter.ProdukKegemaranAdapterListener {

    private RecyclerView recyclerView;
    private ProdukKegemaranAdapter adapter;
    private List<ModelProduk> produkKegemaranList;
    private ImageButton btn_back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_produk_kegemaran);
        btn_back = findViewById(R.id.btn_back_kegemaran);
        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        recyclerView = findViewById(R.id.recycler_view_favorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        produkKegemaranList = new ArrayList<>();
        adapter = new ProdukKegemaranAdapter(this, produkKegemaranList);
        adapter.setListener(this); // Set listener here
        recyclerView.setAdapter(adapter);

        loadFavorites(); // Load data initially
    }

    private void loadFavorites() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();
        DatabaseReference favoritesRef = FirebaseDatabase.getInstance().getReference("Pengguna").child(uid).child("Produk Kegemaran");

        favoritesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                produkKegemaranList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ModelProduk modelProdukKegemaran = dataSnapshot.getValue(ModelProduk.class);
                    if (modelProdukKegemaran != null) {
                        modelProdukKegemaran.setKey(dataSnapshot.getKey()); // Set the key here
                        produkKegemaranList.add(modelProdukKegemaran);
                    }
                }
                adapter.notifyDataSetChanged();
                updateUI(); // Update UI after data changes
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public void onBackPressed() {
        // Check if there are any fragments in the back stack
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            // Pop the back stack to return to the previous fragment
            getSupportFragmentManager().popBackStack();
        } else {
            // If no fragments in the back stack, proceed with the default back action
            super.onBackPressed();
        }
    }

    @Override
    public void updateUI() {
        // Check if the favorite list is empty and update UI accordingly
        TextView noFavoritesText = findViewById(R.id.no_favorites_text);
        RecyclerView recyclerView = findViewById(R.id.recycler_view_favorites);

        if (adapter.getItemCount() == 0) {
            recyclerView.setVisibility(View.INVISIBLE);
            noFavoritesText.setVisibility(View.VISIBLE); // Set to VISIBLE if no items
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            noFavoritesText.setVisibility(View.INVISIBLE);
        }
    }

}
