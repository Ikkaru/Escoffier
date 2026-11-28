package com.kelompok1;
public class Bahan {
    private String namaBahan;
    private String kategori;
    private int jumlahStok;
    private String satuan;
    private String tanggalKedaluwarsa;

    public Bahan(String namaBahan, String kategori, int jumlahStok, String satuan, String tanggalKedaluwarsa) {
        this.namaBahan = namaBahan;
        this.kategori = kategori;
        this.jumlahStok = jumlahStok;
        this.satuan = satuan;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public int getJumlahStok() {
        return jumlahStok;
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