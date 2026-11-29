package com.kelompok1.escoffier;
import java.util.ArrayList;

public class DaftarBelanja implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Bahan> daftarBelanja;
    private java.util.HashMap<String, Integer> jumlahBelanja = new java.util.HashMap<>();

    public DaftarBelanja() {
        daftarBelanja = new ArrayList<>();
    }

    public ArrayList<Bahan> getDaftarBelanja() {
        return new ArrayList<>(daftarBelanja);
    }

    public void tambahBahan(Bahan bahan) {
        tambahBahan(bahan, 1);
    }

    public void tambahBahan(Bahan bahan, int jumlah) {
        if (bahan == null) {
            throw new IllegalArgumentException("Bahan tidak boleh kosong!");
        }
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol!");

        if (cariBahan(bahan.getNamaBahan()) != null) {
            throw new IllegalArgumentException("Bahan sudah ada di daftar belanja!");
        }

        daftarBelanja.add(bahan);
        jumlahBelanja.put(bahan.getNamaBahan().toLowerCase(java.util.Locale.ROOT), jumlah);
    }

    public int getJumlahBelanja(Bahan bahan) {
        return jumlahBelanja == null ? 1 : jumlahBelanja.getOrDefault(kunci(bahan), 1);
    }

    private String kunci(Bahan bahan) { return bahan.getNamaBahan().toLowerCase(java.util.Locale.ROOT); }

    public void hapusBahan(Bahan bahan) {
        daftarBelanja.remove(bahan);
        if (jumlahBelanja != null) jumlahBelanja.remove(kunci(bahan));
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

        if (jumlahDibeli <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari nol!");
        bahan.tambahStok(jumlahDibeli);
        daftarBelanja.remove(bahan);
        if (jumlahBelanja != null) jumlahBelanja.remove(kunci(bahan));
    }
}
