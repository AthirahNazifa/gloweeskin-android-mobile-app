package com.example.gloweeskin_a188816.models;

public class ModelPemantau {
    private String imgProduk;
    private String namaProduk;
    private String jenama;
    private String hargaProduk;
    private String tarikhLuput;
    private String tarikhdibuka;
    private String tempoh;
    private String key;


    public ModelPemantau() {
    }

    public ModelPemantau(String imgProduk, String namaProduk, String jenama, String hargaProduk, String tarikhLuput, String tarikhdibuka, String tempoh) {
        this.imgProduk = imgProduk;
        this.namaProduk = namaProduk;
        this.jenama = jenama;
        this.hargaProduk = hargaProduk;
        this.tarikhLuput = tarikhLuput;
        this.tarikhdibuka = tarikhdibuka;
        this.tempoh = tempoh;
    }

    public String getImgProduk() {
        return imgProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public String getJenama() {
        return jenama;
    }

    public String getHargaProduk() {
        return hargaProduk;
    }

    public String getTarikhLuput() {
        return tarikhLuput;
    }

    public String getTarikhdibuka() {
        return tarikhdibuka;
    }

    public String getTempoh() {
        return tempoh;
    }
    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }



}
