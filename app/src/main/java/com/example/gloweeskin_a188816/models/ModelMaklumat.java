package com.example.gloweeskin_a188816.models;

public class ModelMaklumat {
    String gambar_url;

    String deskripsi;

    public ModelMaklumat(){

    }

    public ModelMaklumat(String deksripsi, String gambar){
        this.deskripsi = deskripsi;
        this.gambar_url = gambar;

    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public String getGambar_url() {
        return gambar_url;
    }
}
