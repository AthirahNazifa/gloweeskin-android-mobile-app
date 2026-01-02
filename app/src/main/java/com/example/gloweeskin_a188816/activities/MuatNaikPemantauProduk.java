package com.example.gloweeskin_a188816.activities;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelPemantau;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MuatNaikPemantauProduk extends AppCompatActivity {

    ImageView uploadImg;
    Button btnSimpan;
    ImageButton btn_back;
    EditText uploadNama, uploadJenama, uploadHarga, uploadTarikhLuput, uploadTarikhDibuka, uploadTempoh;
    String imageURL;
    FirebaseStorage storage;
    FirebaseAuth auth;
    FirebaseDatabase database;

    Uri uri;
    final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_muat_naik_produk);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();

        uploadImg = findViewById(R.id.uploadImage);
        uploadNama = findViewById(R.id.et_namaproduk);
        uploadJenama = findViewById(R.id.et_jenama);
        uploadHarga = findViewById(R.id.et_harga);
        uploadTarikhLuput = findViewById(R.id.et_tarikhluput);
        uploadTarikhDibuka = findViewById(R.id.et_tarikhbuka);
        uploadTempoh = findViewById(R.id.et_tempoh);
        btnSimpan = findViewById(R.id.btn_simpan);
        btn_back = findViewById(R.id.btn_back_tambahproduk);

        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            Intent data = result.getData();
                            uri = data.getData();
                            uploadImg.setImageURI(uri);
                        } else {
                            Toast.makeText(MuatNaikPemantauProduk.this, "Sila pilih gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        uploadImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        btnSimpan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveData();
            }
        });

        // Set up date pickers for the date fields
        uploadTarikhLuput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(uploadTarikhLuput);
            }
        });

        uploadTarikhDibuka.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(uploadTarikhDibuka);
            }
        });
    }

    private void showDatePickerDialog(final EditText editText) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                MuatNaikPemantauProduk.this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel(editText);
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateLabel(EditText editText) {
        String myFormat = "dd/MM/yyyy"; // Date format
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        editText.setText(sdf.format(calendar.getTime()));
    }

    public void saveData() {
        String harga = uploadHarga.getText().toString();
        String tempoh = uploadTempoh.getText().toString();

        if (!isNumeric(harga) || !isNumeric(tempoh)) {
            Toast.makeText(this, "Sila masukkan nombor bagi Harga dan Tempoh", Toast.LENGTH_SHORT).show();
            return;
        }

        if (uri != null) {
            StorageReference storageReference = storage.getReference().child("pemantauProduk")
                    .child(auth.getCurrentUser().getUid()).child(uri.getLastPathSegment());
            AlertDialog.Builder builder = new AlertDialog.Builder(MuatNaikPemantauProduk.this);
            builder.setCancelable(false);
            builder.setView(R.layout.progress_layout);
            AlertDialog dialog = builder.create();
            dialog.show();

            storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    Task<Uri> uriTask = taskSnapshot.getStorage().getDownloadUrl();
                    while (!uriTask.isComplete());
                    Uri urlImage = uriTask.getResult();
                    imageURL = urlImage.toString();
                    uploadData();
                    dialog.dismiss();
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    dialog.dismiss();
                    Toast.makeText(MuatNaikPemantauProduk.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            Toast.makeText(this, "Sila pilih gambar.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }


    private void uploadData() {
        String uid = auth.getCurrentUser().getUid();
        String namaProduk = uploadNama.getText().toString();
        String jenama = uploadJenama.getText().toString();
        String harga = uploadHarga.getText().toString();
        String tarikhLuput = uploadTarikhLuput.getText().toString();
        String tarikhDibuka = uploadTarikhDibuka.getText().toString();
        String tempoh = uploadTempoh.getText().toString();

        ModelPemantau dataClass = new ModelPemantau(imageURL, namaProduk, jenama, harga, tarikhLuput, tarikhDibuka, tempoh);

        DatabaseReference reference = database.getReference("Pengguna").child(uid).child("Pemantau Produk").push();
        reference.setValue(dataClass).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(MuatNaikPemantauProduk.this, "Produk berjaya disimpan", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(MuatNaikPemantauProduk.this, "Produk gagal disimpan", Toast.LENGTH_SHORT).show();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(MuatNaikPemantauProduk.this, e.getMessage(), Toast.LENGTH_SHORT).show();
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
}
