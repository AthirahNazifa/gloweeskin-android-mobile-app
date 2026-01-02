package com.example.gloweeskin_a188816.models;

import java.io.Serializable;

public class ModelProduk implements Serializable {
    private String produk_id;
    private String nama_produk;
    private String jenis_kulit;
    private String bahan;
    private String jenama;
    private String deskripsi;
    private String gambar_url;
    private String harga_produk;
    private String key; // Add key field

    private String jenis_produk;
    public ModelProduk() {
    }

    public ModelProduk(String id, String nama_produk, String harga_produk, String jenis_kulit, String bahan, String jenama, String deskripsi, String gambar_url) {
        this.produk_id = id;
        this.nama_produk = nama_produk;
        this.harga_produk = harga_produk;
        this.jenis_kulit = jenis_kulit;
        this.bahan = bahan;
        this.jenama = jenama;
        this.deskripsi = deskripsi;
        this.gambar_url = gambar_url;
    }

    public String getHarga_produk() {
        return harga_produk;
    }

    public void setHarga_produk(String harga_produk) {
        this.harga_produk = harga_produk;
    }
// Getters and setters

    public String getProduk_id() {
        return produk_id;
    }

    public void setProduk_id(String produk_id) {
        this.produk_id = produk_id;
    }

    public String getNama_produk() {
        return nama_produk;
    }

    public void setNama_produk(String nama_produk) {
        this.nama_produk = nama_produk;
    }

    public String getJenis_kulit() {
        return jenis_kulit;
    }

    public void setJenis_kulit(String jenis_kulit) {
        this.jenis_kulit = jenis_kulit;
    }

    public String getBahan() {
        return bahan;
    }

    public void setBahan(String bahan) {
        this.bahan = bahan;
    }

    public String getJenama() {
        return jenama;
    }

    public void setJenama(String jenama) {
        this.jenama = jenama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getGambar_url() {
        return gambar_url;
    }

    public void setGambar_url(String gambar_url) {
        this.gambar_url = gambar_url;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getJenis_produk() {
        return jenis_produk;
    }

    public void setJenis_produk(String jenis_produk) {
        this.jenis_produk = jenis_produk;
    }
}
