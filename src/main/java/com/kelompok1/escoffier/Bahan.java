package com.kelompok1.escoffier;

import java.util.List;

public class Bahan implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    // List Category of Ingredient
    public static final List<String> KATEGORI = List.of(
            "Sayuran", "Buah", "Daging", "Seafood", "Bumbu", "Dairy", "Lainnya");
    // Konstanta Satuan
    public static final List<String> SATUAN = List.of(
            "g", "ml", "sium", "pcs", "kg", "l", "sdt", "sdm");

    // Attributes
    private String namaBahan;
    private String kategori;
    private int jumlahStok;
    private String satuan;
    private String tanggalKedaluwarsa;

    // Constuctor
    public Bahan(String namaBahan, String kategori, int jumlahStok, String satuan, String tanggalKedaluwarsa) {
        this.namaBahan = namaBahan;
        this.kategori = kategori;
        this.jumlahStok = jumlahStok;
        this.satuan = satuan;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    // Getters and Setters
    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public int getJumlahStok() {
        return jumlahStok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    public void setTanggalKedaluwarsa(String tanggalKedaluwarsa) {
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public void setJumlahStok(int jumlahStok) {
        if (jumlahStok >= 0) {
            this.jumlahStok = jumlahStok;
        } else {
            throw new IllegalArgumentException("Jumlah stok tidak boleh negatif!");
        }
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan harus lebih dari 0!");
        }

        if (jumlah > jumlahStok) {
            throw new IllegalArgumentException("Stok bahan tidak mencukupi!");
        }

        jumlahStok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan harus lebih dari 0!");
        }

        jumlahStok += jumlah;
    }

    public String getSatuan() {
        return satuan;
    }
}
