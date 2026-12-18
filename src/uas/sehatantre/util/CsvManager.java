package uas.sehatantre.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import uas.sehatantre.ds.ObatLinkedList;
import uas.sehatantre.ds.RekamMedisBST;
import uas.sehatantre.model.Obat;
import uas.sehatantre.model.Pasien;

/**
 * Utilitas ekspor data obat dan rekam medis pasien (inorder BST) ke format CSV yang rapi
 * (mendukung format Excel Indonesia dengan UTF-8 BOM + titik koma maupun CSV standar koma).
 */
public class CsvManager {

    public static final int BATAS_STOK_MENIPIS = 20;

    private CsvManager() {
    }

    /**
     * Menyimpan data obat ke CSV dengan format default rapi untuk Excel Indonesia (pemisah ';' + UTF-8 BOM).
     */
    public static boolean simpanDataObat(ObatLinkedList daftarObat, String namaFile) {
        return simpanDataObat(daftarObat, namaFile, ';', true);
    }

    /**
     * Menyimpan seluruh data obat ke file CSV dengan pilihan delimiter dan UTF-8 BOM.
     */
    public static boolean simpanDataObat(ObatLinkedList daftarObat, String namaFile,
                                         char delimiter, boolean pakaiBom) {
        if (daftarObat == null || namaFile == null || namaFile.isBlank()) {
            return false;
        }
        Obat[] items = daftarObat.toArray();
        try (BufferedWriter writer = buatWriter(namaFile, pakaiBom)) {
            writer.write(gabungBaris(delimiter,
                    "No", "Kode Obat", "Nama Obat", "Kategori", "Stok", "Satuan", "Status Stok"));
            writer.newLine();

            for (int i = 0; i < items.length; i++) {
                Obat o = items[i];
                String statusStok = (o.getStok() <= BATAS_STOK_MENIPIS) ? "Menipis" : "Aman";
                writer.write(gabungBaris(delimiter,
                        String.valueOf(i + 1),
                        bersihkanTeks(o.getKodeObat()),
                        bersihkanTeks(o.getNamaObat()),
                        bersihkanTeks(o.getKategori()),
                        String.valueOf(o.getStok()),
                        bersihkanTeks(o.getSatuan()),
                        statusStok));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("  [Error] Gagal menyimpan data obat ke " + namaFile + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Menyimpan data pasien (inorder BST) ke CSV dengan format default rapi untuk Excel Indonesia (pemisah ';' + UTF-8 BOM).
     */
    public static boolean simpanDataPasien(RekamMedisBST rekamMedis, String namaFile) {
        return simpanDataPasien(rekamMedis, namaFile, ';', true);
    }

    /**
     * Menyimpan seluruh data pasien hasil traversal inorder BST ke file CSV dengan pilihan delimiter dan UTF-8 BOM.
     */
    public static boolean simpanDataPasien(RekamMedisBST rekamMedis, String namaFile,
                                           char delimiter, boolean pakaiBom) {
        if (rekamMedis == null || namaFile == null || namaFile.isBlank()) {
            return false;
        }
        Pasien[] pasienTerurut = rekamMedis.toInorderArray();
        try (BufferedWriter writer = buatWriter(namaFile, pakaiBom)) {
            writer.write(gabungBaris(delimiter,
                    "No", "No. RM", "Nama Pasien", "Umur (Tahun)", "Keluhan", "Alamat"));
            writer.newLine();

            for (int i = 0; i < pasienTerurut.length; i++) {
                Pasien p = pasienTerurut[i];
                writer.write(gabungBaris(delimiter,
                        String.valueOf(i + 1),
                        bersihkanTeks(p.getNoRm()),
                        bersihkanTeks(p.getNama()),
                        String.valueOf(p.getUmur()),
                        bersihkanTeks(p.getKeluhan()),
                        bersihkanTeks(p.getAlamat())));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("  [Error] Gagal menyimpan data pasien ke " + namaFile + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Menampilkan pratinjau tabel rapi dari data obat yang diekspor ke konsol.
     */
    public static void tampilPreviewObat(ObatLinkedList daftarObat) {
        Obat[] items = daftarObat.toArray();
        System.out.println("  Preview Tabel Data Obat (" + items.length + " baris):");
        System.out.println("  +----+-----------+------------------------+------------------+-------+----------+-----------+");
        System.out.printf("  | %-2s | %-9s | %-22s | %-16s | %-5s | %-8s | %-9s |%n",
                "No", "Kode Obat", "Nama Obat", "Kategori", "Stok", "Satuan", "Status");
        System.out.println("  +----+-----------+------------------------+------------------+-------+----------+-----------+");
        for (int i = 0; i < items.length; i++) {
            Obat o = items[i];
            String status = (o.getStok() <= BATAS_STOK_MENIPIS) ? "Menipis" : "Aman";
            System.out.printf("  | %2d | %-9s | %-22s | %-16s | %5d | %-8s | %-9s |%n",
                    (i + 1), o.getKodeObat(), o.getNamaObat(), o.getKategori(),
                    o.getStok(), o.getSatuan(), status);
        }
        System.out.println("  +----+-----------+------------------------+------------------+-------+----------+-----------+");
    }

    /**
     * Menampilkan pratinjau tabel rapi dari data pasien (inorder BST) yang diekspor ke konsol.
     */
    public static void tampilPreviewPasien(RekamMedisBST rekamMedis) {
        Pasien[] pasienTerurut = rekamMedis.toInorderArray();
        System.out.println("  Preview Tabel Data Pasien Inorder BST (" + pasienTerurut.length + " baris):");
        System.out.println("  +----+--------+----------------------+------+--------------------------+--------------------------+");
        System.out.printf("  | %-2s | %-6s | %-20s | %-4s | %-24s | %-24s |%n",
                "No", "No. RM", "Nama Pasien", "Umur", "Keluhan", "Alamat");
        System.out.println("  +----+--------+----------------------+------+--------------------------+--------------------------+");
        for (int i = 0; i < pasienTerurut.length; i++) {
            Pasien p = pasienTerurut[i];
            System.out.printf("  | %2d | %-6s | %-20s | %4d | %-24s | %-24s |%n",
                    (i + 1),
                    p.getNoRm(),
                    potongTeks(p.getNama(), 20),
                    p.getUmur(),
                    potongTeks(p.getKeluhan(), 24),
                    potongTeks(p.getAlamat(), 24));
        }
        System.out.println("  +----+--------+----------------------+------+--------------------------+--------------------------+");
    }

    public static String getLokasiAbsolut(String namaFile) {
        return new File(namaFile).getAbsolutePath();
    }

    private static BufferedWriter buatWriter(String namaFile, boolean pakaiBom) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(namaFile), StandardCharsets.UTF_8));
        if (pakaiBom) {
            writer.write('\uFEFF');
        }
        return writer;
    }

    private static String gabungBaris(char delimiter, String... kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            sb.append(escapeCsv(kolom[i], delimiter));
        }
        return sb.toString();
    }

    private static String escapeCsv(String nilai, char delimiter) {
        if (nilai == null) {
            return "";
        }
        boolean perluQuote = nilai.indexOf(delimiter) >= 0 || nilai.contains("\"")
                || nilai.contains("\n") || nilai.contains("\r");
        if (!perluQuote) {
            return nilai;
        }
        return "\"" + nilai.replace("\"", "\"\"") + "\"";
    }

    private static String bersihkanTeks(String nilai) {
        return (nilai == null) ? "" : nilai.trim().replaceAll("\\s+", " ");
    }

    private static String potongTeks(String nilai, int maxPanjang) {
        String bersih = bersihkanTeks(nilai);
        if (bersih.length() <= maxPanjang) {
            return bersih;
        }
        return bersih.substring(0, maxPanjang - 3) + "...";
    }
}
