package com.example.gloweeskin_a188816.activities;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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

import com.bumptech.glide.Glide;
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

public class EditPemantauProduk extends AppCompatActivity {

    ImageView updateImg;
    Button updateBtn;
    EditText updateNamaProduk, updateJenama, updateHarga, updateTarikhLuput, updateTarikhBuka, updateTempoh;
    String oldImgUrl, imgUrl, key;
    Uri uri;
    DatabaseReference databaseReference;
    FirebaseStorage storage;
    FirebaseAuth auth;
    FirebaseDatabase database;
    ImageButton btn_back;
    final Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pemantau_produk);

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();

        updateImg = findViewById(R.id.updateImage);
        updateNamaProduk = findViewById(R.id.update_namaproduk);
        updateJenama = findViewById(R.id.update_jenama);
        updateHarga = findViewById(R.id.update_harga);
        updateTarikhLuput = findViewById(R.id.update_tarikhluput);
        updateTarikhBuka = findViewById(R.id.update_tarikhbuka);
        updateTempoh = findViewById(R.id.update_tempoh);
        updateBtn = findViewById(R.id.btn_update);
        btn_back = findViewById(R.id.btn_back);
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
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            uri = result.getData().getData();
                            updateImg.setImageURI(uri);
                        } else {
                            Toast.makeText(EditPemantauProduk.this, "Sila Pilih Gambar", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
        Bundle bundle = getIntent().getExtras();
        if (bundle != null){
            Glide.with(this).load(bundle.getString("Gambar")).into(updateImg);
            updateNamaProduk.setText(bundle.getString("Nama Produk"));
            updateJenama.setText(bundle.getString("Jenama Produk"));
            updateHarga.setText(bundle.getString("Harga Produk"));
            updateTarikhLuput.setText(bundle.getString("Tarikh Luput"));
            updateTarikhBuka.setText(bundle.getString("Tarikh Dibuka"));
            updateTempoh.setText(bundle.getString("Tempoh"));

            key = bundle.getString("Key");
            oldImgUrl = bundle.getString("Gambar");
        }
        String uid = auth.getCurrentUser().getUid();
        databaseReference = FirebaseDatabase.getInstance().getReference("Pengguna").child(uid).child("Pemantau Produk");
        updateImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent photoPicker = new Intent(Intent.ACTION_PICK);
                photoPicker.setType("image/*");
                activityResultLauncher.launch(photoPicker);
            }
        });

        updateTarikhLuput.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showDatePickerDialog(updateTarikhLuput);
            }
        });
        updateTarikhBuka.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog(updateTarikhBuka);
            }
        });
        updateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveData();
            }
        });
    }
    private void showDatePickerDialog(final EditText editText) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                EditPemantauProduk.this, new DatePickerDialog.OnDateSetListener() {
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
        if (uri != null) {
            StorageReference storageReference = storage.getReference().child("pemantauProduk")
                    .child(auth.getCurrentUser().getUid()).child(uri.getLastPathSegment());
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setCancelable(false);
            builder.setView(R.layout.progress_layout);
            AlertDialog dialog = builder.create();
            dialog.show();

            storageReference.putFile(uri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                @Override
                public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                    storageReference.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri urlImage) {
                            imgUrl = urlImage.toString();
                            updateData();
                            dialog.dismiss();
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            dialog.dismiss();
                            Toast.makeText(EditPemantauProduk.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    dialog.dismiss();
                    Toast.makeText(EditPemantauProduk.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Ensure the imgUrl is set to the oldImgUrl if no new image is selected
            imgUrl = oldImgUrl;
            updateData();
        }
    }


    public void updateData() {
        String namaProduk = updateNamaProduk.getText().toString();
        String jenama = updateJenama.getText().toString();
        String harga = updateHarga.getText().toString();
        String tarikhLuput = updateTarikhLuput.getText().toString();
        String tarikhDibuka = updateTarikhBuka.getText().toString();
        String tempoh = updateTempoh.getText().toString();

        // Use imgUrl which is either the new image URL or the old image URL
        ModelPemantau dataClass = new ModelPemantau(imgUrl, namaProduk, jenama, harga, tarikhLuput, tarikhDibuka, tempoh);

        DatabaseReference reference = database.getReference("Pengguna").child(auth.getCurrentUser().getUid()).child("Pemantau Produk").child(key);
        reference.setValue(dataClass).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(EditPemantauProduk.this, "Berjaya Disimpan", Toast.LENGTH_SHORT).show();

                    // Pass the updated data back to the calling activity
                    Intent intent = new Intent();
                    intent.putExtra("Nama Produk", namaProduk);
                    intent.putExtra("Jenama Produk", jenama);
                    intent.putExtra("Harga Produk", harga);
                    intent.putExtra("Tarikh Luput", tarikhLuput);
                    intent.putExtra("Tarikh Dibuka", tarikhDibuka);
                    intent.putExtra("Tempoh", tempoh);
                    intent.putExtra("Gambar", imgUrl);
                    setResult(RESULT_OK, intent);

                    finish();
                } else {
                    Toast.makeText(EditPemantauProduk.this, "Gagal Disimpan", Toast.LENGTH_SHORT).show();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(EditPemantauProduk.this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}
