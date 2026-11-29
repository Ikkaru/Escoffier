package com.kelompok1.escoffier;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.kelompok1.escoffier.Bahan;

// Class to manage the inventory of ingredients.
public class PengelolaPersediaan {

    private final ArrayList<Bahan> daftarBahan;

    // Constructor
    public PengelolaPersediaan() {
        daftarBahan = new ArrayList<>();
    }

    // Load daftar Bahan
    public void muatDaftarBahan(List<Bahan> bahan) {
        if (bahan == null) {
            throw new IllegalArgumentException("Daftar bahan tidak boleh null.");
        }
        daftarBahan.clear();
        for (Bahan item : bahan) {
            tambahBahan(item);
        }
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

    public boolean perbaruiBahan(Bahan bahanLama, Bahan bahanBaru) {
        if (bahanLama == null || bahanBaru == null) {
            throw new IllegalArgumentException("Bahan lama dan bahan baru tidak boleh null.");
        }
        int index = daftarBahan.indexOf(bahanLama);
        if (index < 0) return false;
        Bahan duplikat = cariBahan(bahanBaru.getNamaBahan());
        if (duplikat != null && duplikat != bahanLama) return false;
        daftarBahan.set(index, bahanBaru);
        return true;
    }

    /** Consumes the recipe requirements and returns the previous stock for rollback. */
    public Map<Bahan, Integer> kurangiStokUntukResep(Resep resep) {
        if (resep == null) {
            throw new IllegalArgumentException("Resep tidak boleh null.");
        }
        Map<Bahan, Integer> kebutuhan = kebutuhanBahanResep(resep);
        validasiStokCukup(kebutuhan);

        Map<Bahan, Integer> stokSebelumnya = new LinkedHashMap<>();
        for (Map.Entry<Bahan, Integer> entry : kebutuhan.entrySet()) {
            Bahan bahan = entry.getKey();
            stokSebelumnya.put(bahan, bahan.getJumlahStok());
            bahan.kurangiStok(entry.getValue());
        }
        return Collections.unmodifiableMap(stokSebelumnya);
    }

    /** Checks recipe ingredients without consuming inventory. */
    public void validasiKetersediaanBahanUntukResep(Resep resep) {
        if (resep == null) {
            throw new IllegalArgumentException("Resep tidak boleh null.");
        }
        validasiStokCukup(kebutuhanBahanResep(resep));
    }

    private void validasiStokCukup(Map<Bahan, Integer> kebutuhan) {
        for (Map.Entry<Bahan, Integer> entry : kebutuhan.entrySet()) {
            if (entry.getKey().getJumlahStok() < entry.getValue()) {
                throw new IllegalStateException("Stok " + entry.getKey().getNamaBahan()
                        + " tidak cukup. Dibutuhkan " + entry.getValue()
                        + " " + entry.getKey().getSatuan() + ", tersedia "
                        + entry.getKey().getJumlahStok() + " " + entry.getKey().getSatuan() + ".");
            }
        }
    }

    public void pulihkanStok(Map<Bahan, Integer> stokSebelumnya) {
        if (stokSebelumnya == null) {
            throw new IllegalArgumentException("Stok sebelumnya tidak boleh null.");
        }
        stokSebelumnya.forEach(Bahan::setJumlahStok);
    }

    public boolean cukupBahanUntukResep(Resep resep) {
        try {
            return kebutuhanBahanResep(resep).entrySet().stream()
                    .allMatch(entry -> entry.getKey().getJumlahStok() >= entry.getValue());
        } catch (IllegalArgumentException | IllegalStateException e) {
            return false;
        }
    }

    private Map<Bahan, Integer> kebutuhanBahanResep(Resep resep) {
        Map<Bahan, Integer> kebutuhan = new LinkedHashMap<>();
        if (!resep.getKomposisi().isEmpty()) {
            for (KomposisiResep komposisi : resep.getKomposisi()) {
                int jumlah;
                try {
                    jumlah = Integer.parseInt(komposisi.jumlah().trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Jumlah bahan " + komposisi.namaBahan()
                            + " harus berupa bilangan bulat.", e);
                }
                tambahKebutuhan(kebutuhan, komposisi.namaBahan(), komposisi.satuan(), jumlah);
            }
        } else {
            for (Map.Entry<Bahan, Integer> entry : resep.getDaftarBahan().entrySet()) {
                tambahKebutuhan(kebutuhan, entry.getKey().getNamaBahan(), entry.getKey().getSatuan(),
                        entry.getValue());
            }
        }
        if (kebutuhan.isEmpty()) {
            throw new IllegalArgumentException("Resep belum memiliki daftar bahan.");
        }
        return kebutuhan;
    }

    private void tambahKebutuhan(Map<Bahan, Integer> kebutuhan, String nama, String satuan, int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah bahan " + nama + " harus lebih dari nol.");
        }
        Bahan tersedia = cariBahan(nama);
        if (tersedia == null) {
            throw new IllegalStateException("Bahan " + nama + " tidak tersedia di persediaan.");
        }
        if (satuan == null || !tersedia.getSatuan().equalsIgnoreCase(satuan.trim())) {
            throw new IllegalStateException("Satuan bahan " + nama + " tidak cocok dengan persediaan.");
        }
        kebutuhan.merge(tersedia, jumlah, Math::addExact);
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
