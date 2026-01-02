package com.example.gloweeskin_a188816.activities;

import static java.util.Objects.nonNull;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.adapter.UlasanAdapter;
import com.example.gloweeskin_a188816.models.ModelProduk;
import com.example.gloweeskin_a188816.models.ModelUlasan;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.Nullable;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class ButiranProduk extends AppCompatActivity {
    private PopupWindow popupWindow;

    ImageView butiranImg;
    TextView jeniskulit, bahan, jenama, deskripsi, namaproduk, kiraanKegemaran, hargaProduk;
    EditText ulasanText;
    ImageButton kegemaran;
    Button tambah_ulasan, tambah_edit;
    ImageButton btn_back;
    RecyclerView ulasanRecyclerView;
    UlasanAdapter ulasanAdapter;
    List<ModelUlasan> ulasanList = new ArrayList<>();

    ModelProduk modelProduk = null;
    boolean isFavorite = false;

    FirebaseFirestore db = FirebaseFirestore.getInstance();
    CollectionReference produkRef = db.collection("Semua Produk");

    FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
    DatabaseReference favoritesRef;
    DatabaseReference ulasanRef;
    DatabaseReference userRef;
    String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_butiran_produk);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            // Handle the case where the user is not logged in
            finish(); // Close the activity
            return;
        }

        kiraanKegemaran = findViewById(R.id.count_kegemaran);
        btn_back = findViewById(R.id.btn_back_produk);
        ulasanRecyclerView = findViewById(R.id.review_list);
        ulasanRecyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        ulasanText = findViewById(R.id.et_ulasan);
        tambah_ulasan = findViewById(R.id.btn_tambah_ulasan);
        tambah_edit = findViewById(R.id.btn_tambah_edit);


        ulasanRecyclerView.setAdapter(ulasanAdapter);
        final Object object = getIntent().getSerializableExtra("butiran");
        if (object instanceof ModelProduk) {
            modelProduk = (ModelProduk) object;
        }

        butiranImg = findViewById(R.id.img_butiran);
        namaproduk = findViewById(R.id.nama_produk);
        jeniskulit = findViewById(R.id.tv_jenis_kulit);
        bahan = findViewById(R.id.tv_bahan);
        jenama = findViewById(R.id.tv_jenama);
        deskripsi = findViewById(R.id.tv_deskripsi);
        kegemaran = findViewById(R.id.btn_kegemaran);
        hargaProduk = findViewById(R.id.tv_hargaproduk);

        if (modelProduk != null) {
            Glide.with(getApplicationContext()).load(modelProduk.getGambar_url()).into(butiranImg);
            namaproduk.setText(nonNull(modelProduk.getNama_produk()));
            hargaProduk.setText("RM" + nonNull(modelProduk.getHarga_produk()));
            jeniskulit.setText(nonNull(modelProduk.getJenis_kulit()));
            bahan.setText(nonNull(modelProduk.getBahan()));
            jenama.setText(nonNull(modelProduk.getJenama()));
            deskripsi.setText(nonNull(modelProduk.getDeskripsi()));

            // Initialize the references for the Realtime Database
            favoritesRef = firebaseDatabase.getReference("Pengguna").child(uid).child("Produk Kegemaran").child(modelProduk.getProduk_id());
            ulasanRef = firebaseDatabase.getReference("Ulasan").child(modelProduk.getProduk_id());
            userRef = firebaseDatabase.getReference("Pengguna").child(uid);

            checkFavoriteStatus();
            loadFavoriteCount();
            loadUlasan();
            ulasanAdapter = new UlasanAdapter(ulasanList, this::editUlasan, uid, ulasanRef, this);
            ulasanRecyclerView.setAdapter(ulasanAdapter);

        }
        tambah_edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LinearLayout layoutTambahUlasan = findViewById(R.id.layout_tambah_ulasan);
                if (layoutTambahUlasan.getVisibility() == View.GONE) {
                    layoutTambahUlasan.setVisibility(View.VISIBLE);
                    tambah_edit.setVisibility(View.GONE);
                }
            }
        });
        tambah_ulasan.setOnClickListener(new View.OnClickListener() {
            LinearLayout layoutTambahUlasan = findViewById(R.id.layout_tambah_ulasan);

            @Override
            public void onClick(View view) {
                tambahUlasan();
                tambah_edit.setVisibility(View.VISIBLE);
                layoutTambahUlasan.setVisibility(View.GONE);

            }
        });

        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        kegemaran.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFavorite) {
                    removeFromFavorites();
                } else {
                    addToFavorites();
                }
            }
        });

        LinearLayout layoutBahan = findViewById(R.id.layout_bahan);
        TextView tvBahan = findViewById(R.id.tv_bahan);
        ImageButton expandBahan = findViewById(R.id.expand_bahan);

        expandBahan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvBahan.getVisibility() == View.VISIBLE) {
                    tvBahan.setVisibility(View.GONE);
                    expandBahan.setImageResource(R.drawable.ic_expand_more); // Change icon to expand
                } else {
                    tvBahan.setVisibility(View.VISIBLE);
                    expandBahan.setImageResource(R.drawable.ic_expand_less); // Change icon to collapse
                }
            }
        });

        // Deskripsi Section
        LinearLayout layoutDeskripsi = findViewById(R.id.layout_deskripsi);
        TextView tvDeskripsi = findViewById(R.id.tv_deskripsi);
        ImageButton expandDeskripsi = findViewById(R.id.expand_deskripsi);

        expandDeskripsi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvDeskripsi.getVisibility() == View.VISIBLE) {
                    tvDeskripsi.setVisibility(View.GONE);
                    expandDeskripsi.setImageResource(R.drawable.ic_expand_more); // Change icon to expand
                } else {
                    tvDeskripsi.setVisibility(View.VISIBLE);
                    expandDeskripsi.setImageResource(R.drawable.ic_expand_less); // Change icon to collapse
                }
            }
        });

        ImageView infoIcon = findViewById(R.id.ic_info);
        infoIcon.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showInfoPopup(v);
            }
        });
    }

    private void showInfoPopup(View anchorView) {
        // Inflate the popup layout
        View popupView = LayoutInflater.from(this).inflate(R.layout.popup_info_message, null);

        // Initialize a PopupWindow with the inflated layout
        popupWindow = new PopupWindow(popupView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);

        // Find TextView inside popup layout
        TextView tvInfoMessage = popupView.findViewById(R.id.tv_info_message);
        // Show the popup window
        popupWindow.showAsDropDown(anchorView);

        // Dismiss the popup window when clicked outside
        popupView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popupWindow.dismiss();
            }
        });


    }

    private void loadFavoriteCount() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) {
            return;
        }
        DatabaseReference countRef = firebaseDatabase.getReference("KiraanKegemaran").child(modelProduk.getProduk_id());
        countRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    int count = snapshot.getValue(Integer.class);
                    kiraanKegemaran.setText(count + " Menyukai");
                } else {
                    kiraanKegemaran.setText("0 Menyukai");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void tambahUlasan() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) {
            return;
        }
        userRef.child("nama").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String userName = snapshot.getValue(String.class);
                    String reviewText = ulasanText != null ? ulasanText.getText().toString() : "";

                    String reviewId = ulasanRef.push().getKey();
                    ModelUlasan ulasan = new ModelUlasan(reviewId, uid, userName, reviewText);
                    if (uid == null) {
                    }
                    ulasanRef.child(reviewId).setValue(ulasan).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(ButiranProduk.this, "Ulasan ditambah", Toast.LENGTH_SHORT).show();
                            ulasanText.setText("");
                            loadUlasan();
                        } else {
                            Toast.makeText(ButiranProduk.this, "Ulasan gagal ditambah", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    Toast.makeText(ButiranProduk.this, "Gagal mendapatkan nama pengguna", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ButiranProduk.this, "Gagal mendapatkan nama pengguna", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUlasan() {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (uid == null) {
        }
        ulasanRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                ulasanList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ModelUlasan ulasan = dataSnapshot.getValue(ModelUlasan.class);
                    ulasanList.add(ulasan);
                }
                ulasanAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void editUlasan(ModelUlasan ulasan) {
        LinearLayout layoutTambahUlasan = findViewById(R.id.layout_tambah_ulasan);
        layoutTambahUlasan.setVisibility(View.VISIBLE);
        tambah_edit.setVisibility(View.GONE);
        ulasanText.setText(ulasan.getReviewText());
        tambah_ulasan.setText("Simpan Ulasan");
        if (uid == null) {
        }
        tambah_ulasan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String updatedText = ulasanText.getText().toString();
                ulasan.setReviewText(updatedText);

                ulasanRef.child(ulasan.getId()).setValue(ulasan).addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ButiranProduk.this, "Ulasan dikemaskini", Toast.LENGTH_SHORT).show();
                        ulasanText.setText("");
                        tambah_ulasan.setText("Tambah Ulasan");
                        tambah_ulasan.setOnClickListener(v -> tambahUlasan());
                        layoutTambahUlasan.setVisibility(View.GONE);
                        tambah_edit.setVisibility(View.VISIBLE);

                        loadUlasan();
                    } else {
                        Toast.makeText(ButiranProduk.this, "Gagal mengemaskini ulasan", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void checkFavoriteStatus() {
        favoritesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    isFavorite = true;
                    kegemaran.setImageResource(R.drawable.ic_favourite_red);
                } else {
                    isFavorite = false;
                    kegemaran.setImageResource(R.drawable.ic_favourite_purple_shadow);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    private void addToFavorites() {
        favoritesRef.setValue(modelProduk).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                incrementFavoriteCount();
                Toast.makeText(ButiranProduk.this, "Ditambah ke kegemaran", Toast.LENGTH_SHORT).show();
                isFavorite = true;
                kegemaran.setImageResource(R.drawable.ic_favourite_red);
            } else {
                Toast.makeText(ButiranProduk.this, "Gagal menambah ke kegemaran", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void removeFromFavorites() {
        favoritesRef.removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                decrementFavoriteCount();
                Toast.makeText(ButiranProduk.this, "Dihapus dari kegemaran", Toast.LENGTH_SHORT).show();
                isFavorite = false;
                kegemaran.setImageResource(R.drawable.ic_favourite_purple_shadow);
            } else {
                Toast.makeText(ButiranProduk.this, "Gagal menghapus dari kegemaran", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void incrementFavoriteCount() {
        DatabaseReference countRef = firebaseDatabase.getReference("KiraanKegemaran").child(modelProduk.getProduk_id());
        countRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                Integer count = mutableData.getValue(Integer.class);
                if (count == null) {
                    mutableData.setValue(1);
                } else {
                    mutableData.setValue(count + 1);
                }
                return Transaction.success(mutableData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                if (uid == null) {
                }
                if (error != null) {
                }
            }
        });
    }

    private void decrementFavoriteCount() {
        DatabaseReference countRef = firebaseDatabase.getReference("KiraanKegemaran").child(modelProduk.getProduk_id());
        countRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData mutableData) {
                Integer count = mutableData.getValue(Integer.class);
                if (count == null || count == 0) {
                    mutableData.setValue(0);
                } else {
                    mutableData.setValue(count - 1);
                }
                return Transaction.success(mutableData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                if (uid == null) {
                }
                if (error != null) {
                }
            }
        });
    }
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
    private String nonNull(String input) {
        return input != null ? input : "";
    }

}
