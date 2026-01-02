package com.example.gloweeskin_a188816.activities;

import static java.util.Objects.nonNull;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.R;
import com.github.clans.fab.FloatingActionButton;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ButiranPemantauProduk extends AppCompatActivity {
    ImageButton btn_back;
    ImageView butiranImage;
    TextView namaProduk, jenama, harga, tarikhLuput, tarikhDibuka, tempoh;
    FloatingActionButton deleteBtn, editBtn;
    String imgUrl = "";
    String key = "";
    private static final int REQUEST_CODE_EDIT = 1;
    FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_butiran_pemantau);
        auth = FirebaseAuth.getInstance();
        butiranImage = findViewById(R.id.butiranImg);
        namaProduk = findViewById(R.id.tv_namaproduk);
        jenama = findViewById(R.id.tv_jenamaproduk);
        harga = findViewById(R.id.tv_harga);
        tarikhLuput = findViewById(R.id.tv_tarikhluput);
        tarikhDibuka = findViewById(R.id.tv_tarikhbuka);
        tempoh = findViewById(R.id.tv_tempoh);
        deleteBtn = findViewById(R.id.deleteButton);
        editBtn = findViewById(R.id.editButton);
        btn_back = findViewById(R.id.btn_back_butiran);
        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        Bundle bundle = getIntent().getExtras();
        if(bundle != null){
            namaProduk.setText(nonNull(bundle.getString("Nama Produk")));
            jenama.setText(bundle.getString("Jenama Produk"));
            harga.setText(bundle.getString("Harga Produk"));
            tarikhLuput.setText(bundle.getString("Tarikh Luput"));
            tarikhDibuka.setText(bundle.getString("Tarikh Dibuka"));
            tempoh.setText(bundle.getString("Tempoh"));

            key = bundle.getString("Key");
            imgUrl = bundle.getString("Gambar");
            Glide.with(this).load(bundle.getString("Gambar")).into(butiranImage);

        }

        deleteBtn.setOnClickListener(new View.OnClickListener() {
            String uid = auth.getCurrentUser().getUid();
            @Override
            public void onClick(View view) {
                final DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Pengguna").child(uid).child("Pemantau Produk");
                FirebaseStorage storage = FirebaseStorage.getInstance();

                StorageReference storageReference = storage.getReferenceFromUrl(imgUrl);
                storageReference.delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        reference.child(key).removeValue();
                        Toast.makeText(ButiranPemantauProduk.this, "Berjaya Dipadam", Toast.LENGTH_SHORT).show();

                        finish();
                    }
                });
            }
        });
        editBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ButiranPemantauProduk.this, EditPemantauProduk.class)
                        .putExtra("Nama Produk", namaProduk.getText().toString())
                        .putExtra("Jenama Produk", jenama.getText().toString())
                        .putExtra("Harga Produk", harga.getText().toString())
                        .putExtra("Tarikh Luput", tarikhLuput.getText().toString())
                        .putExtra("Tarikh Dibuka", tarikhDibuka.getText().toString())
                        .putExtra("Tempoh", tempoh.getText().toString())
                        .putExtra("Gambar", imgUrl)
                        .putExtra("Key", key);
                startActivityForResult(intent, REQUEST_CODE_EDIT); // Start activity for result
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_EDIT && resultCode == RESULT_OK) {
            // Retrieve updated data from the intent
            String updatedNamaProduk = data.getStringExtra("Nama Produk");
            String updatedJenama = data.getStringExtra("Jenama Produk");
            String updatedHarga = data.getStringExtra("Harga Produk");
            String updatedTarikhLuput = data.getStringExtra("Tarikh Luput");
            String updatedTarikhDibuka = data.getStringExtra("Tarikh Dibuka");
            String updatedTempoh = data.getStringExtra("Tempoh");
            String updatedImgUrl = data.getStringExtra("Gambar");

            // Update the UI with the new data
            namaProduk.setText(updatedNamaProduk);
            jenama.setText(updatedJenama);
            harga.setText(updatedHarga);
            tarikhLuput.setText(updatedTarikhLuput);
            tarikhDibuka.setText(updatedTarikhDibuka);
            tempoh.setText(updatedTempoh);
            Glide.with(this).load(updatedImgUrl).into(butiranImage);

            // Update the local variables with the new data
            imgUrl = updatedImgUrl;
        }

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