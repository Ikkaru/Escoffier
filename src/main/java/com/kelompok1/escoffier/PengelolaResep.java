package com.kelompok1.escoffier;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



public class PengelolaResep {

    private final ArrayList<Resep> daftarResep;

    public PengelolaResep() {
        daftarResep = new ArrayList<>();
    }

    // Menambahkan resep jika belum terdaftar.
    public boolean tambahResep(Resep resep) {
        if (resep == null) {
            throw new IllegalArgumentException("Resep tidak boleh null.");
        }

        if (cariResep(resep.getNamaResep()) != null) {
            return false;
        }

        daftarResep.add(resep);
        return true;
    }

    // Menghapus resep.
    public boolean hapusResep(Resep resep) {
        if (resep == null) {
            return false;
        }

        return daftarResep.remove(resep);
    }

    // Mencari resep berdasarkan nama.
    public Resep cariResep(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return null;
        }

        for (Resep resep : daftarResep) {
            if (resep.getNamaResep().equalsIgnoreCase(nama.trim())) {
                return resep;
            }
        }

        return null;
    }

    // Mengembalikan seluruh resep.
    public List<Resep> tampilkanSemuaResep() {
        return Collections.unmodifiableList(
            new ArrayList<>(daftarResep)
        );
    }

    // Mengembalikan jumlah resep.
    public int getJumlahResep() {
        return daftarResep.size();
    }

    // Memeriksa apakah daftar resep kosong.
    public boolean isKosong() {
        return daftarResep.isEmpty();
    }
}