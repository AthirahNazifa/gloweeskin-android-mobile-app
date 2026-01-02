package com.example.gloweeskin_a188816.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.activities.ButiranProduk;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelProduk;

import java.util.List;

public class AllProductsAdapter extends RecyclerView.Adapter<AllProductsAdapter.ViewHolder> {
     private Context context;
    private List<ModelProduk> modelProdukList;

    public AllProductsAdapter(Context context, List<ModelProduk> modelProdukList) {
        this.context = context;
        this.modelProdukList = modelProdukList;
    }
    @NonNull
    @Override
    public AllProductsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new AllProductsAdapter.ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.allproducts_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(context).load(modelProdukList.get(position).getGambar_url()).into(holder.img_produk);
        holder.nama_produk.setText(modelProdukList.get(position).getNama_produk());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(context, ButiranProduk.class);
                intent.putExtra("butiran", modelProdukList.get(position));
                context.startActivity(intent);
            }
        });
    }


    @Override
    public int getItemCount() {
        return modelProdukList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        ImageView img_produk;
        TextView nama_produk;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img_produk = itemView.findViewById(R.id.gambar_prod);
            nama_produk = itemView.findViewById(R.id.tv_nama_produk);
        }
    }

}
