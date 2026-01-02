package com.example.gloweeskin_a188816.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.adapter.MaklumatAdapter;
import com.example.gloweeskin_a188816.models.ModelMaklumat;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;


public class MaklumatFragment extends Fragment {

    RecyclerView maklumatRec;
    List<ModelMaklumat> modelMaklumatList;
    MaklumatAdapter maklumatAdapter;
    FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View root = inflater.inflate(R.layout.fragment_maklumat, container, false);
        db = FirebaseFirestore.getInstance();
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setCancelable(false);
        builder.setView(R.layout.progress_layout);
        AlertDialog dialog = builder.create();
        dialog.show();
        maklumatRec = root.findViewById(R.id.maklumat_rec);
        maklumatRec.setLayoutManager(new LinearLayoutManager(getActivity(),RecyclerView.VERTICAL, false));
        modelMaklumatList = new ArrayList<>();
        maklumatAdapter = new MaklumatAdapter(getActivity(), modelMaklumatList);
        maklumatRec.setAdapter(maklumatAdapter);

        db.collection("MaklumatPendidikanKulit")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()){
                            for (QueryDocumentSnapshot document : task.getResult()){
                                ModelMaklumat modelMaklumat = document.toObject(ModelMaklumat.class);
                                modelMaklumatList.add(modelMaklumat);
                                maklumatAdapter.notifyDataSetChanged();
                            }

                        }else{
                            Toast.makeText( getActivity(),"Ralat"+ task.getException(), Toast.LENGTH_SHORT);
                        }
                        dialog.dismiss();
                    }
                });
        Button btnSemakProduk = root.findViewById(R.id.btn_semak_produk);
        btnSemakProduk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = "https://www.npra.gov.my/index.php/my/consumers-2/maklumat/carian-produk-berdaftar-bernotifikasi.html";
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            }
        });
        return root;
    }
}