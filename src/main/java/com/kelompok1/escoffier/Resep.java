package com.kelompok1.escoffier;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;

public class Resep implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    
    private String namaResep;
    private String kategori;
    private String imagePath;
    private Map<Bahan, Integer> daftarBahan;
    private String deskripsi;
    private List<KomposisiResep> komposisi;
    private List<LangkahResep> langkah;

    // Constructor
    public Resep(String namaResep, Map<Bahan, Integer> daftarBahan, String deskripsi) {
        this.namaResep = namaResep;
        this.daftarBahan = new LinkedHashMap<>(daftarBahan);
        this.deskripsi = deskripsi;
        this.komposisi = new ArrayList<>();
        this.langkah = new ArrayList<>();
    }

    public Resep(String namaResep, String kategori, String imagePath, String deskripsi,
                 List<KomposisiResep> komposisi, List<LangkahResep> langkah) {
        this.namaResep = namaResep;
        this.kategori = kategori;
        this.imagePath = imagePath;
        this.deskripsi = deskripsi;
        this.daftarBahan = new LinkedHashMap<>();
        this.komposisi = new ArrayList<>(komposisi == null ? List.of() : komposisi);
        this.langkah = new ArrayList<>(langkah == null ? List.of() : langkah);
    }

    public String getNamaResep() {
        return namaResep;
    }

    public void setNamaResep(String namaResep) {
        this.namaResep = namaResep;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Map<Bahan, Integer> getDaftarBahan() {
        return daftarBahan;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public List<KomposisiResep> getKomposisi() {
        return komposisi == null ? List.of() : List.copyOf(komposisi);
    }

    public List<LangkahResep> getLangkah() {
        return langkah == null ? List.of() : List.copyOf(langkah);
    }

    public void hitungKebutuhanBahan() {
        for (Map.Entry<Bahan, Integer> entry : daftarBahan.entrySet()) {
            System.out.println(entry.getKey().getNamaBahan() + ": " + entry.getValue() + " " + entry.getKey().getSatuan());
        }
    }

    private boolean cekKetersediaanBahan() {
        for (Map.Entry<Bahan, Integer> entry : daftarBahan.entrySet()) {
            Bahan bahan = entry.getKey();
            int jumlahDibutuhkan = entry.getValue();

            if (bahan.getJumlahStok() < jumlahDibutuhkan) {
                return false;
            }
        }

        return true;
    }

    
    public void masakResep() {
        if (!cekKetersediaanBahan()) {
            throw new IllegalStateException("Stok bahan tidak mencukupi untuk membuat resep!");
        }

        for (Map.Entry<Bahan, Integer> entry : daftarBahan.entrySet()) {
            entry.getKey().kurangiStok(entry.getValue());
        }

        System.out.println(namaResep + " berhasil dibuat!");
    }
}
