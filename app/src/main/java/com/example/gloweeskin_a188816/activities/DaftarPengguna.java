package com.example.gloweeskin_a188816.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelPengguna;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

public class DaftarPengguna extends AppCompatActivity {

    TextInputEditText editTextEmel, editTextKataLaluan, editTextNama;
    Button buttonDaftar;
    FirebaseAuth mAuth;
    FirebaseDatabase database;
    ProgressBar progressBar;
    TextView logmasuk;

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if(currentUser != null){
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_pengguna);
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        editTextNama = findViewById(R.id.nama);
        editTextEmel = findViewById(R.id.emel);
        editTextKataLaluan = findViewById(R.id.katalaluan);
        buttonDaftar = findViewById(R.id.btn_daftarpengguna);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.GONE);

        logmasuk = findViewById(R.id.tv_logmasuksekarang);
        logmasuk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), LogMasuk.class);
                startActivity(intent);
                finish();
            }
        });

        buttonDaftar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createUser();
                progressBar.setVisibility(View.VISIBLE);
            }
        });
    }

    private void createUser() {
        String emel, katalaluan, nama;
        nama = String.valueOf(editTextNama.getText());
        emel = String.valueOf(editTextEmel.getText());
        katalaluan = String.valueOf(editTextKataLaluan.getText());

        if (TextUtils.isEmpty(nama)) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(DaftarPengguna.this, "Masukkan Nama", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(emel)) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(DaftarPengguna.this, "Masukkan Emel", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isValidEmail(emel)) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(DaftarPengguna.this, "Format Emel Tidak Sah", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(katalaluan)) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(DaftarPengguna.this, "Masukkan Kata Laluan", Toast.LENGTH_SHORT).show();
            return;
        }
        String passwordError = getPasswordError(katalaluan);
        if (passwordError != null) {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(DaftarPengguna.this, passwordError, Toast.LENGTH_LONG).show();
            return;
        }

        //check & create user
        mAuth.createUserWithEmailAndPassword(emel, katalaluan)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = task.getResult().getUser();
                            if (user != null) {
                                String id = user.getUid();
                                ModelPengguna modelPengguna = new ModelPengguna(nama, emel, katalaluan);

                                // Save user data in Firebase Database
                                database.getReference().child("Pengguna").child(id).setValue(modelPengguna)
                                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {
                                                progressBar.setVisibility(View.GONE);
                                                if (task.isSuccessful()) {
                                                    Toast.makeText(DaftarPengguna.this, "Pendaftaran Berjaya.", Toast.LENGTH_SHORT).show();
                                                    Intent intent = new Intent(getApplicationContext(), LogMasuk.class);
                                                    startActivity(intent);
                                                    finish();
                                                    mAuth.signOut();
                                                } else {
                                                    Toast.makeText(DaftarPengguna.this, "Pendaftaran Gagal. Cuba lagi.", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        });
                            } else {
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(DaftarPengguna.this, "Pendaftaran Gagal. Cuba lagi.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(DaftarPengguna.this, "Pendaftaran Gagal.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
        return email.matches(emailPattern);
    }

    private String getPasswordError(String password) {
        if (password.length() < 6 ||
                !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") ||
                !password.matches(".*[0-9].*") ||
                !password.matches(".*[@#$%^&+=!.].*"))  {  // At least one of the special characters: @#$%^&+=!
            return "Panjang kata laluan mesti melebihi 6 karakter dan mengandungi sekurang-kurangnya satu huruf besar, satu huruf kecil, satu nombor, dan satu aksara khas.";
        }
        return null;
    }
}
