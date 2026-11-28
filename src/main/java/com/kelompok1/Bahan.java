package com.kelompok1;


public class Bahan {
    // Atribut
    private String namaBahan;
    private String kategori;
    private int jumlahStok;
    private String satuan;
    private String tanggalKedaluwarsa;

    // Constructor
    public Bahan(String namaBahan, String kategori, int jumlahStok,
                 String satuan, String tanggalKedaluwarsa) {
        this.namaBahan = namaBahan;
        this.kategori = kategori;
        this.jumlahStok = jumlahStok;
        this.satuan = satuan;
        this.tanggalKedaluwarsa = tanggalKedaluwarsa;
    }

    // Getter namaBahan
    public String getNamaBahan() {
        return namaBahan;
    }

    // Setter namaBahan
    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    // Getter jumlahStok
    public int getJumlahStok() {
        return jumlahStok;
    }

    // Setter jumlahStok
    public void setJumlahStok(int jumlahStok) {
        if (jumlahStok >= 0) {
            this.jumlahStok = jumlahStok;
        } else {
            throw new IllegalArgumentException("Jumlah stok tidak boleh negatif!");
        }
    }

    // Mengurangi stok bahan
    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan harus lebih dari 0!");
        }

        if (jumlah > jumlahStok) {
            throw new IllegalArgumentException("Stok bahan tidak mencukupi!");
        }

        jumlahStok -= jumlah;
    }

    // Menambah stok bahan
    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan harus lebih dari 0!");
        }

        jumlahStok += jumlah;
    }
}