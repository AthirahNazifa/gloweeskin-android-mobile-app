package com.example.gloweeskin_a188816.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.gloweeskin_a188816.R;
import com.example.gloweeskin_a188816.models.ModelMaklumat;

import java.util.List;

public class MaklumatAdapter extends RecyclerView.Adapter<MaklumatAdapter.ViewHolder> {
    private Context context;
    private List<ModelMaklumat> modelMaklumatList;

    public MaklumatAdapter(Context context, List<ModelMaklumat> modelMaklumatList) {
        this.context = context;
        this.modelMaklumatList = modelMaklumatList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.maklumat_row, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Glide.with(context).load(modelMaklumatList.get(position).getGambar_url()).into(holder.img_maklumat);
        holder.deskripsi.setText(modelMaklumatList.get(position).getDeskripsi());
    }

    @Override
    public int getItemCount() {
        return modelMaklumatList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        ImageView img_maklumat;
        TextView deskripsi;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img_maklumat = itemView.findViewById(R.id.gambar_maklumat);
            deskripsi = itemView.findViewById(R.id.tv_maklumat);
        }
    }

}
