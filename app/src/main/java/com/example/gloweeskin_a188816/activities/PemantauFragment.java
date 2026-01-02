package com.example.gloweeskin_a188816.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.adapter.PemantauAdapter;
import com.example.gloweeskin_a188816.models.ModelPemantau;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class PemantauFragment extends Fragment {

    FloatingActionButton fab_tambahproduk;
    RecyclerView recyclerView;
    List<ModelPemantau> pemantauList;
    DatabaseReference databaseReference;
    ValueEventListener eventListener;
    FirebaseAuth auth;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View root = inflater.inflate(R.layout.fragment_pemantau, container, false);

        fab_tambahproduk = root.findViewById(R.id.fab_upload);
        recyclerView = root.findViewById(R.id.recyclerView);

        GridLayoutManager gridLayoutManager = new GridLayoutManager(getActivity(),1);
        recyclerView.setLayoutManager(gridLayoutManager);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();

        pemantauList = new ArrayList<>();

        PemantauAdapter adapter = new PemantauAdapter(getActivity(), pemantauList);
        recyclerView.setAdapter(adapter);

        auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();

        databaseReference = FirebaseDatabase.getInstance().getReference("Pengguna").child(uid).child("Pemantau Produk");
        dialog.show();
        eventListener = databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                pemantauList.clear();
                for (DataSnapshot itemSnapshot : snapshot.getChildren()) {
                    ModelPemantau model = itemSnapshot.getValue(ModelPemantau.class);
                    model.setKey(itemSnapshot.getKey());
                    pemantauList.add(model);
                }
                // Update RecyclerView adapter here
                adapter.notifyDataSetChanged();
                dialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
                dialog.dismiss();
            }
        });

        fab_tambahproduk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity(), MuatNaikPemantauProduk.class);
                startActivity(intent);
            }
        });

        return root;
    }
}
