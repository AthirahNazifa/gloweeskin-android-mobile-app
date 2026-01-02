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
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LogMasuk extends AppCompatActivity {

    TextInputEditText editTextEmel, editTextKataLaluan;
    Button buttonLogMasuk;
    FirebaseAuth mAuth;
    ProgressBar progressBar;
    TextView daftarPengguna;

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
        setContentView(R.layout.activity_log_masuk);

        mAuth = FirebaseAuth.getInstance();
        editTextEmel = findViewById(R.id.emel);
        editTextKataLaluan = findViewById(R.id.katalaluan);
        buttonLogMasuk = findViewById(R.id.btn_logmasuk);
        progressBar = findViewById(R.id.progressBar);
        progressBar.setVisibility(View.GONE);

        daftarPengguna = findViewById(R.id.daftar_pengguna);
        daftarPengguna.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), DaftarPengguna.class);
                startActivity(intent);
                finish();
            }
        });

        buttonLogMasuk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                loginUser();
                progressBar.setVisibility(View.VISIBLE);
                String emel, katalaluan;
                emel = String.valueOf(editTextEmel.getText());
                katalaluan =String.valueOf(editTextKataLaluan.getText());

                if (TextUtils.isEmpty(emel)){
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LogMasuk.this, "Masukkan Emel", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(katalaluan)){
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(LogMasuk.this, "Masukkan Kata Laluan", Toast.LENGTH_SHORT).show();
                    return;
                }

                //check and log in
                mAuth.signInWithEmailAndPassword(emel, katalaluan)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(LogMasuk.this, "Log Masuk Berjaya.",
                                            Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    progressBar.setVisibility(View.GONE);
                                    Toast.makeText(LogMasuk.this, "Log Masuk Gagal",
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });
    }

    private void loginUser() {
        String emel, katalaluan;
        emel = String.valueOf(editTextEmel.getText());
        katalaluan =String.valueOf(editTextKataLaluan.getText());

        if (TextUtils.isEmpty(emel)){
            Toast.makeText(LogMasuk.this, "Masukkan Emel", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(katalaluan)){
            Toast.makeText(LogMasuk.this, "Masukkan Kata Laluan", Toast.LENGTH_SHORT).show();
            return;
        }
        if (katalaluan.length()<6){
            Toast.makeText(LogMasuk.this, "Panjang kata Laluan mesti melebihi 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }
    }
}