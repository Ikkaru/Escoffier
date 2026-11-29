package com.kelompok1.escoffier;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class FileManager {

    private final Path lokasiFile;

    public FileManager() {
        this(Paths.get(".", "data", "data_aplikasi.dat"));
    }

    public FileManager(Path lokasiFile) {
        if (lokasiFile == null) {
            throw new IllegalArgumentException("Lokasi file tidak boleh null.");
        }

        this.lokasiFile = lokasiFile;
    }

    // Menyimpan seluruh data aplikasi.
    public synchronized void simpanData(
            PengelolaPersediaan pengelolaPersediaan,
            PengelolaResep pengelolaResep,
            DaftarBelanja daftarBelanja) throws IOException {

        if (pengelolaPersediaan == null
                || pengelolaResep == null
                || daftarBelanja == null) {
            throw new IllegalArgumentException("Data aplikasi tidak boleh null.");
        }

        DataAplikasi data = new DataAplikasi(
                pengelolaPersediaan.tampilkanSemuaBahan(),
                pengelolaResep.tampilkanSemuaResep(),
                daftarBelanja
        );

        Path direktori = lokasiFile.getParent();

        if (direktori != null) {
            Files.createDirectories(direktori);
        }

        Path fileSementara = lokasiFile.resolveSibling(
                lokasiFile.getFileName().toString() + ".tmp"
        );

        boolean berhasil = false;

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    new BufferedOutputStream(
                            new FileOutputStream(fileSementara.toFile())))) {

                output.writeObject(data);
                output.flush();
            }

            try {
                Files.move(
                        fileSementara,
                        lokasiFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        fileSementara,
                        lokasiFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            berhasil = true;

        } finally {
            if (!berhasil) {
                Files.deleteIfExists(fileSementara);
            }
        }
    }

    // Membaca data aplikasi dari file.
    public synchronized DataAplikasi bacaData()
            throws IOException, ClassNotFoundException {

        if (!Files.exists(lokasiFile)) {
            return new DataAplikasi(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new DaftarBelanja()
            );
        }

        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(
                        new FileInputStream(lokasiFile.toFile())))) {

            Object objek = input.readObject();

            if (!(objek instanceof DataAplikasi)) {
                throw new IOException("Format file tidak valid.");
            }

            return (DataAplikasi) objek;
        }
    }

    // Memeriksa keberadaan file penyimpanan.
    public boolean dataTersedia() {
        return Files.exists(lokasiFile);
    }

    /** Copies a selected recipe image into the application's data/images folder. */
    public synchronized String salinGambarResep(String pathGambar) throws IOException {
        if (pathGambar == null || pathGambar.isBlank() || !pathGambar.startsWith("file:")) {
            return pathGambar;
        }

        Path sumber = Path.of(URI.create(pathGambar)).toAbsolutePath().normalize();
        if (!Files.isRegularFile(sumber)) {
            throw new IOException("File gambar resep tidak ditemukan: " + sumber);
        }

        Path direktoriGambar = lokasiFile.toAbsolutePath().normalize().getParent()
                .resolve("images").normalize();
        Files.createDirectories(direktoriGambar);
        if (sumber.startsWith(direktoriGambar)) {
            return sumber.toUri().toString();
        }

        String namaFile = sumber.getFileName().toString();
        int titikEkstensi = namaFile.lastIndexOf('.');
        String ekstensi = titikEkstensi >= 0 ? namaFile.substring(titikEkstensi) : "";
        Path salinan = direktoriGambar.resolve(UUID.randomUUID() + ekstensi);
        Files.copy(sumber, salinan);
        return salinan.toUri().toString();
    }

    public synchronized void hapusSalinanGambarResep(String pathGambar) throws IOException {
        if (pathGambar == null || !pathGambar.startsWith("file:")) return;
        Path file = Path.of(URI.create(pathGambar)).toAbsolutePath().normalize();
        Path direktoriGambar = lokasiFile.toAbsolutePath().normalize().getParent()
                .resolve("images").normalize();
        if (file.startsWith(direktoriGambar)) Files.deleteIfExists(file);
    }

    // Menghapus file penyimpanan.
    public synchronized void hapusData() throws IOException {
        Files.deleteIfExists(lokasiFile);
    }

    public Path getLokasiFile() {
        return lokasiFile;
    }

    // Menampung seluruh data aplikasi untuk proses penyimpanan.
    public static class DataAplikasi implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        private final ArrayList<Bahan> daftarBahan;
        private final ArrayList<Resep> daftarResep;
        private final DaftarBelanja daftarBelanja;

        public DataAplikasi(
                List<Bahan> daftarBahan,
                List<Resep> daftarResep,
                DaftarBelanja daftarBelanja) {

            if (daftarBahan == null
                    || daftarResep == null
                    || daftarBelanja == null) {
                throw new IllegalArgumentException("Data tidak boleh null.");
            }

            this.daftarBahan = new ArrayList<>(daftarBahan);
            this.daftarResep = new ArrayList<>(daftarResep);
            this.daftarBelanja = daftarBelanja;
        }

        public List<Bahan> getDaftarBahan() {
            return Collections.unmodifiableList(
                    new ArrayList<>(daftarBahan)
            );
        }

        public List<Resep> getDaftarResep() {
            return Collections.unmodifiableList(
                    new ArrayList<>(daftarResep)
            );
        }

        public DaftarBelanja getDaftarBelanja() {
            return daftarBelanja;
        }
    }
}
