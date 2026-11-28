package com.kelompok1;
import java.util.Map;
import java.util.LinkedHashMap;

public class Resep {
    private String namaResep;
    private Map<Bahan, Integer> daftarBahan;
    private String deskripsi;

    public Resep(String namaResep, Map<Bahan, Integer> daftarBahan, String deskripsi) {
        this.namaResep = namaResep;
        this.daftarBahan = new LinkedHashMap<>(daftarBahan);
        this.deskripsi = deskripsi;
    }

    public void hitungKebutuhanBahan() {
        System.out.println("Kebutuhan bahan untuk " + namaResep + ":");

        for (Map.Entry<Bahan, Integer> entry : daftarBahan.entrySet()) {
            System.out.println(entry.getKey().getNamaBahan() + ": " + entry.getValue() + " " + entry.getKey().getsatuan());
        }
    }

    public boolean cekKetersediaanBahan() {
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