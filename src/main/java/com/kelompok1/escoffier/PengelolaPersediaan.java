package com.kelompok1.escoffier;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.kelompok1.escoffier.Bahan;

public class PengelolaPersediaan {

    private final ArrayList<Bahan> daftarBahan;

    public PengelolaPersediaan() {
        daftarBahan = new ArrayList<>();
    }

    // Menambahkan bahan baru jika belum terdaftar.
    public boolean tambahBahan(Bahan bahan) {
        if (bahan == null) {
            throw new IllegalArgumentException("Bahan tidak boleh null.");
        }

        if (cariBahan(bahan.getNamaBahan()) != null) {
            return false;
        }

        daftarBahan.add(bahan);
        return true;
    }

    // Menghapus bahan berdasarkan nama.
    public boolean hapusBahan(String nama) {
        Bahan bahan = cariBahan(nama);

        if (bahan == null) {
            return false;
        }

        return daftarBahan.remove(bahan);
    }

    // Mencari satu bahan berdasarkan nama.
    public Bahan cariBahan(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return null;
        }

        for (Bahan bahan : daftarBahan) {
            if (bahan.getNamaBahan().equalsIgnoreCase(nama.trim())) {
                return bahan;
            }
        }

        return null;
    }

    // Mengembalikan seluruh bahan tanpa membuka akses ke ArrayList asli.
    public List<Bahan> tampilkanSemuaBahan() {
        return Collections.unmodifiableList(
            new ArrayList<>(daftarBahan)
        );
    }

    // Menampilkan bahan dengan stok di bawah batas minimum.
    // Filter dilakukan berdasarkan satuan yang sama.
    public List<Bahan> filterStokMenipis(String satuan, double batasMinimum) {
        if (satuan == null || satuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Satuan tidak boleh kosong.");
        }

        if (batasMinimum < 0) {
            throw new IllegalArgumentException("Batas minimum tidak valid.");
        }

        ArrayList<Bahan> hasil = new ArrayList<>();

        for (Bahan bahan : daftarBahan) {
            if (bahan.getSatuan().equalsIgnoreCase(satuan.trim())
                    && bahan.getJumlahStok() <= batasMinimum) {
                hasil.add(bahan);
            }
        }

        return Collections.unmodifiableList(hasil);
    }

    // Menampilkan bahan yang kedaluwarsa atau mendekati kedaluwarsa.
    public List<Bahan> filterKedaluwarsa(LocalDate batasTanggal) {
        if (batasTanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh null.");
        }

        ArrayList<Bahan> hasil = new ArrayList<>();

        for (Bahan bahan : daftarBahan) {
            String tanggalTeks = bahan.getTanggalKedaluwarsa();
            if (tanggalTeks == null || tanggalTeks.trim().isEmpty()) {
                continue;
            }

            LocalDate tanggal;
            try {
                tanggal = LocalDate.parse(tanggalTeks.trim());
            } catch (DateTimeParseException e) {
                continue;
            }

            if (!tanggal.isAfter(batasTanggal)) {
                hasil.add(bahan);
            }
        }

        return Collections.unmodifiableList(hasil);
    }

    // Mengembalikan jumlah jenis bahan yang tersimpan.
    public int getJumlahBahan() {
        return daftarBahan.size();
    }

    // Memeriksa apakah persediaan kosong.
    public boolean isKosong() {
        return daftarBahan.isEmpty();
    }
}
