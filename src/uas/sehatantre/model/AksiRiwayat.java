package uas.sehatantre.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Merepresentasikan catatan aksi pengguna yang disimpan dalam RiwayatStack
 * untuk mendukung fitur pembatalan (undo).
 */
public class AksiRiwayat {
    public static final String TAMBAH_OBAT = "TAMBAH_OBAT";
    public static final String HAPUS_OBAT = "HAPUS_OBAT";
    public static final String TAMBAH_ANTREAN = "TAMBAH_ANTREAN";
    public static final String PANGGIL_PASIEN = "PANGGIL_PASIEN";

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String jenisAksi;
    private final String deskripsi;
    private final Obat obatTerkait;
    private final Pasien pasienTerkait;
    private final String waktu;

    public AksiRiwayat(String jenisAksi, String deskripsi, Obat obatTerkait, Pasien pasienTerkait) {
        this.jenisAksi = jenisAksi;
        this.deskripsi = deskripsi;
        this.obatTerkait = obatTerkait;
        this.pasienTerkait = pasienTerkait;
        this.waktu = LocalTime.now().format(FORMAT_WAKTU);
    }

    public String getJenisAksi() {
        return jenisAksi;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public Obat getObatTerkait() {
        return obatTerkait;
    }

    public Pasien getPasienTerkait() {
        return pasienTerkait;
    }

    public String getWaktu() {
        return waktu;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-15s : %s", waktu, jenisAksi, deskripsi);
    }
}
