package com.example.gloweeskin_a188816.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.activities.ButiranPemantauProduk;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelPemantau;

import java.util.List;

public class PemantauAdapter extends RecyclerView.Adapter<MyViewHolder> {

    private Context context;
    private List<ModelPemantau> pemantauList;

    public PemantauAdapter(Context context, List<ModelPemantau> pemantauList) {
        this.context = context;
        this.pemantauList = pemantauList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.pemantauproduk_row, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Glide.with(context).load(pemantauList.get(position).getImgProduk()).into(holder.rvImage);
        holder.rv_namaproduk.setText(pemantauList.get(position).getNamaProduk());
        holder.rv_jenama.setText(pemantauList.get(position).getJenama());

        holder.recCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ButiranPemantauProduk.class);
                intent.putExtra("Gambar", pemantauList.get(holder.getAdapterPosition()).getImgProduk());
                intent.putExtra("Nama Produk", pemantauList.get(holder.getAdapterPosition()).getNamaProduk());
                intent.putExtra("Jenama Produk", pemantauList.get(holder.getAdapterPosition()).getJenama());
                intent.putExtra("Harga Produk", pemantauList.get(holder.getAdapterPosition()).getHargaProduk());
                intent.putExtra("Tarikh Luput", pemantauList.get(holder.getAdapterPosition()).getTarikhLuput());
                intent.putExtra("Tarikh Dibuka", pemantauList.get(holder.getAdapterPosition()).getTarikhdibuka());
                intent.putExtra("Tempoh", pemantauList.get(holder.getAdapterPosition()).getTempoh());

                intent.putExtra("Key", pemantauList.get(holder.getAdapterPosition()).getKey());
                context.startActivity(intent);
            }
        });

    }

    @Override
    public int getItemCount() {
        return pemantauList.size();
    }
}

class MyViewHolder extends RecyclerView.ViewHolder{

    ImageView rvImage;
    TextView rv_namaproduk, rv_jenama;
    CardView recCard;

    public MyViewHolder(@NonNull View itemView) {
        super(itemView);

        rvImage= itemView.findViewById(R.id.rv_imgproduk);
        rv_namaproduk = itemView.findViewById(R.id.rv_namaproduk);
        rv_jenama = itemView.findViewById(R.id.rv_jenama);
        recCard = itemView.findViewById(R.id.recCard);

    }
}
