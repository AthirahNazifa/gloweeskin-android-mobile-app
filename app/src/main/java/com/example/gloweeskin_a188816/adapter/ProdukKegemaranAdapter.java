package com.example.gloweeskin_a188816.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.activities.ButiranProduk;
import com.example.gloweeskin_a188816.models.ModelProduk;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ProdukKegemaranAdapter extends RecyclerView.Adapter<ProdukKegemaranAdapter.ViewHolder> {

    private Context context;
    private List<ModelProduk> produkKegemaranList = new ArrayList<>();
    private ProdukKegemaranAdapterListener listener;

    public interface ProdukKegemaranAdapterListener {
        void updateUI();
    }

    public ProdukKegemaranAdapter(Context context, List<ModelProduk> produkKegemaranList) {
        this.context = context;
        this.produkKegemaranList = produkKegemaranList;
    }

    public void setListener(ProdukKegemaranAdapterListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.produk_kegemaran_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ModelProduk modelProduk = produkKegemaranList.get(position);
        Glide.with(context).load(modelProduk.getGambar_url()).into(holder.productImage);
        holder.productName.setText(modelProduk.getNama_produk());

        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, ButiranProduk.class);
            intent.putExtra("butiran", modelProduk);
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return produkKegemaranList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.img_favorite);
            productName = itemView.findViewById(R.id.tv_favorite_name);
        }
    }


}
