package com.example.gloweeskin_a188816.models;

public class ModelPengguna {
    String nama;
    String emel;
    String katalaluan;

    public ModelPengguna(){

    }

    public ModelPengguna(String nama, String emel, String katalaluan){
        this.nama = nama;
        this.emel = emel;
        this.katalaluan = katalaluan;
    }

    public String getNama() {
        return nama;
    }

    public String getEmel() {
        return emel;
    }

    public String getKatalaluan() {
        return katalaluan;
    }
}
