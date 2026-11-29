package com.kelompok1.escoffier;
import java.util.ArrayList;

public class DaftarBelanja implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Bahan> daftarBelanja;

    public DaftarBelanja() {
        daftarBelanja = new ArrayList<>();
    }

    public ArrayList<Bahan> getDaftarBelanja() {
        return new ArrayList<>(daftarBelanja);
    }

    public void tambahBahan(Bahan bahan) {
        if (bahan == null) {
            throw new IllegalArgumentException("Bahan tidak boleh kosong!");
        }

        if (cariBahan(bahan.getNamaBahan()) != null) {
            throw new IllegalArgumentException("Bahan sudah ada di daftar belanja!");
        }

        daftarBelanja.add(bahan);
    }

    public void hapusBahan(Bahan bahan) {
        daftarBelanja.remove(bahan);
    }

    public Bahan cariBahan(String nama) {
        for (Bahan bahan : daftarBelanja) {
            if (bahan.getNamaBahan().equalsIgnoreCase(nama)) {
                return bahan;
            }
        }

        return null;
    }

    public void tandaiDibeli(Bahan bahan, int jumlahDibeli) {
        if (!daftarBelanja.contains(bahan)) {
            throw new IllegalArgumentException("Bahan tidak ditemukan dalam daftar belanja!");
        }

        bahan.tambahStok(jumlahDibeli);
        daftarBelanja.remove(bahan);
    }
}
