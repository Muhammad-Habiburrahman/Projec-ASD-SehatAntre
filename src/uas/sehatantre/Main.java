package uas.sehatantre;

import java.util.Scanner;
import uas.sehatantre.ds.AntreanQueue;
import uas.sehatantre.ds.DokterCircularList;
import uas.sehatantre.ds.FaskesGraf;
import uas.sehatantre.ds.ObatLinkedList;
import uas.sehatantre.ds.RekamMedisBST;
import uas.sehatantre.ds.RiwayatStack;
import uas.sehatantre.model.AksiRiwayat;
import uas.sehatantre.model.Dokter;
import uas.sehatantre.model.Obat;
import uas.sehatantre.model.Pasien;
import uas.sehatantre.util.CsvManager;

/**
 * Aplikasi konsol utama "SehatAntre"
 * (Sistem Manajemen Antrean, Rekam Medis, dan Rujukan Puskesmas)
 * Mendukung SDGs 3: Kehidupan Sehat dan Sejahtera.
 */
public class Main {

    private static final int KAPASITAS_ANTREAN = 10;
    private static final int KAPASITAS_RIWAYAT = 30;
    private static final String FILE_OBAT_CSV = "data_obat.csv";
    private static final String FILE_PASIEN_CSV = "data_pasien.csv";

    private final Scanner scanner;
    private final ObatLinkedList daftarObat;
    private final DokterCircularList daftarDokter;
    private final RiwayatStack riwayatAksi;
    private final AntreanQueue antreanPasien;
    private final RekamMedisBST rekamMedisBst;
    private final FaskesGraf grafFaskes;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.daftarObat = new ObatLinkedList();
        this.daftarDokter = new DokterCircularList();
        this.riwayatAksi = new RiwayatStack(KAPASITAS_RIWAYAT);
        this.antreanPasien = new AntreanQueue(KAPASITAS_ANTREAN);
        this.rekamMedisBst = new RekamMedisBST();
        this.grafFaskes = new FaskesGraf();
        muatDataAwal();
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.jalankan();
    }

    /**
     * Memuat data awal otomatis:
     * - 20 pasien (RM001-RM020) dimasukkan secara tidak berurutan agar BST seimbang
     * - 5 data obat
     * - 3 data dokter jaga
     * - 8 simpul faskes dengan 12 sisi berbobot waktu tempuh (menit)
     * - 5 pasien awal dalam antrean beserta 5 catatan riwayat awal siap uji
     */
    private void muatDataAwal() {
        // 20 Data Pasien RM001-RM020 disisipkan dengan urutan balanced-insertion
        Pasien[] pasienAwal = {
            new Pasien("RM010", "Siti Aminah", 34, "Demam tinggi 3 hari", "Jl. Melati No. 12"),
            new Pasien("RM005", "Budi Santoso", 48, "Hipertensi kontrol rutin", "Jl. Kenanga No. 5"),
            new Pasien("RM015", "Dewi Lestari", 27, "Batuk dan pilek", "Jl. Mawar No. 8"),
            new Pasien("RM003", "Ahmad Fauzi", 11, "Radang tenggorokan", "Jl. Anggrek No. 3"),
            new Pasien("RM007", "Rina Kartika", 62, "Nyeri sendi lutut", "Jl. Dahlia No. 19"),
            new Pasien("RM013", "Hendra Wijaya", 40, "Sakit maag akut", "Jl. Flamboyan No. 2"),
            new Pasien("RM018", "Nurul Hidayah", 29, "Pemeriksaan kehamilan", "Jl. Teratai No. 14"),
            new Pasien("RM001", "Agus Salim", 55, "Diabetes kontrol gula", "Jl. Kamboja No. 1"),
            new Pasien("RM002", "Putri Maharani", 7, "Imunisasi anak", "Jl. Cempaka No. 9"),
            new Pasien("RM004", "Dedi Kurniawan", 31, "Alergi kulit gatal", "Jl. Nusa Indah No. 4"),
            new Pasien("RM006", "Lilis Suryani", 45, "Pusing vertigo", "Jl. Seroja No. 6"),
            new Pasien("RM008", "Eko Prasetyo", 23, "Luka lecet ringan", "Jl. Bougenville No. 11"),
            new Pasien("RM009", "Fitri Handayani", 19, "Anemia ringan", "Jl. Tulip No. 7"),
            new Pasien("RM011", "Joko Susilo", 67, "Sesak napas asma", "Jl. Sakura No. 20"),
            new Pasien("RM012", "Maya Puspita", 36, "Sakit gigi geraham", "Jl. Kaktus No. 15"),
            new Pasien("RM014", "Rizky Ramadhan", 16, "Demam berdarah suspek", "Jl. Palem No. 18"),
            new Pasien("RM016", "Sri Wahyuni", 52, "Kolesterol tinggi", "Jl. Akasia No. 22"),
            new Pasien("RM017", "Taufik Hidayat", 38, "Nyeri punggung bawah", "Jl. Beringin No. 10"),
            new Pasien("RM019", "Yuniarti", 60, "Pemeriksaan mata buram", "Jl. Cemara No. 25"),
            new Pasien("RM020", "Zainal Abidin", 42, "Infeksi saluran kemih", "Jl. Mahoni No. 30")
        };
        for (Pasien p : pasienAwal) {
            rekamMedisBst.insert(p);
        }

        // 5 Data Obat awal
        daftarObat.insertBelakang(new Obat("OBT01", "Paracetamol 500mg", "Analgesik", 120, "Tablet"));
        daftarObat.insertBelakang(new Obat("OBT02", "Amoxicillin 500mg", "Antibiotik", 18, "Kapsul"));
        daftarObat.insertBelakang(new Obat("OBT03", "Amlodipine 5mg", "Antihipertensi", 12, "Tablet"));
        daftarObat.insertBelakang(new Obat("OBT04", "Oralit Sachet", "Elektrolit", 45, "Sachet"));
        daftarObat.insertBelakang(new Obat("OBT05", "Salbutamol Inhaler", "Bronkodilator", 8, "Botol"));

        // 3 Data Dokter jaga awal
        daftarDokter.insert(new Dokter("DR01", "dr. Andi Pratama", "Dokter Umum", "Poli Umum"));
        daftarDokter.insert(new Dokter("DR02", "dr. Ratna Dewi", "Kesehatan Ibu & Anak", "Poli KIA"));
        daftarDokter.insert(new Dokter("DR03", "drg. Bagus Setiawan", "Dokter Gigi", "Poli Gigi"));

        // Graf Rujukan Faskes: 8 simpul, 12 sisi berbobot waktu tempuh (menit)
        String[] faskes = {
            "Puskesmas SehatAntre",
            "Pustu Harapan Jaya",
            "Pustu Mekar Sari",
            "Klinik Pratama Medika",
            "RSUD Kota Sejahtera",
            "RS Ibu & Anak Kasih",
            "RS Paru Nusantara",
            "RSUP Rujukan Provinsi"
        };
        for (String f : faskes) {
            grafFaskes.tambahFaskes(f);
        }

        // 12 sisi dua arah
        grafFaskes.tambahJalur("Puskesmas SehatAntre", "Pustu Harapan Jaya", 7);
        grafFaskes.tambahJalur("Puskesmas SehatAntre", "Pustu Mekar Sari", 9);
        grafFaskes.tambahJalur("Puskesmas SehatAntre", "Klinik Pratama Medika", 12);
        grafFaskes.tambahJalur("Pustu Harapan Jaya", "Klinik Pratama Medika", 6);
        grafFaskes.tambahJalur("Pustu Harapan Jaya", "RS Ibu & Anak Kasih", 14);
        grafFaskes.tambahJalur("Pustu Mekar Sari", "RSUD Kota Sejahtera", 15);
        grafFaskes.tambahJalur("Pustu Mekar Sari", "RS Paru Nusantara", 18);
        grafFaskes.tambahJalur("Klinik Pratama Medika", "RSUD Kota Sejahtera", 10);
        grafFaskes.tambahJalur("Klinik Pratama Medika", "RS Ibu & Anak Kasih", 9);
        grafFaskes.tambahJalur("RSUD Kota Sejahtera", "RS Paru Nusantara", 11);
        grafFaskes.tambahJalur("RSUD Kota Sejahtera", "RSUP Rujukan Provinsi", 20);
        grafFaskes.tambahJalur("RS Ibu & Anak Kasih", "RSUP Rujukan Provinsi", 24);

        // 5 Data Antrean awal (+ tercatat ke RiwayatStack agar langsung siap diuji)
        String[] rmAntreanAwal = {"RM010", "RM005", "RM003", "RM011", "RM018"};
        for (String rm : rmAntreanAwal) {
            Pasien p = rekamMedisBst.search(rm);
            if (p != null && antreanPasien.enqueue(p)) {
                riwayatAksi.push(new AksiRiwayat(
                        AksiRiwayat.TAMBAH_ANTREAN,
                        "Mendaftarkan " + p.getNoRm() + " - " + p.getNama() + " ke antrean",
                        null,
                        p));
            }
        }
    }

    private void jalankan() {
        tampilBanner();
        boolean berjalan = true;
        while (berjalan) {
            tampilMenuUtama();
            int pilihan = bacaInt("Pilih menu utama (0-7): ");
            System.out.println();
            switch (pilihan) {
                case 1 -> menuAntreanPasien();
                case 2 -> menuDokterJaga();
                case 3 -> menuRekamMedisBst();
                case 4 -> menuInventarisObat();
                case 5 -> menuRujukanGraf();
                case 6 -> menuRiwayatUndo();
                case 7 -> menuEksporCsv();
                case 0 -> {
                    System.out.println("Terima kasih telah menggunakan SehatAntre (SDGs 3). Tetap sehat!");
                    berjalan = false;
                }
                default -> System.out.println("  [Peringatan] Pilihan menu tidak tersedia. Silakan pilih 0-7.");
            }
        }
        scanner.close();
    }

    private void tampilBanner() {
        System.out.println("================================================================================");
        System.out.println("   SEHATANTRE - Sistem Manajemen Antrean, Rekam Medis, dan Rujukan Puskesmas");
        System.out.println("   Tugas UAS PjBL Struktur Data | Tema SDGs 3: Kehidupan Sehat & Sejahtera");
        System.out.println("================================================================================");
        System.out.printf("  Data awal dimuat: %d Pasien (BST) | %d Obat | %d Dokter | %d Faskes | %d Antrean%n",
                rekamMedisBst.getSize(), daftarObat.getSize(),
                daftarDokter.getSize(), grafFaskes.getJumlahFaskes(), antreanPasien.getSize());
    }

    private void tampilMenuUtama() {
        Dokter dokterAktif = daftarDokter.getDokterAktif();
        String infoDokter = (dokterAktif != null)
                ? dokterAktif.getNama() + " (" + dokterAktif.getPoli() + ")"
                : "Belum ada dokter";
        System.out.println("\n=========================== MENU UTAMA SEHATANTRE =============================");
        System.out.printf("  Status: Antrean [%d/%d] | Dokter Aktif: %s%n",
                antreanPasien.getSize(), antreanPasien.getCapacity(), infoDokter);
        System.out.println("--------------------------------------------------------------------------------");
        System.out.println("  1. Antrean Loket & Panggil Pasien (Queue + Rotasi Dokter)");
        System.out.println("  2. Jadwal Dokter Jaga (Circular Linked List)");
        System.out.println("  3. Rekam Medis & Kelompok Umur (BST + Rekursi)");
        System.out.println("  4. Stok Obat & Cek Menipis (Linked List + Rekursi)");
        System.out.println("  5. Rujukan Faskes (Graf Berbobot: BFS & Dijkstra)");
        System.out.println("  6. Riwayat Aksi & Undo (Stack)");
        System.out.println("  7. Ekspor Data ke CSV (data_obat.csv & data_pasien.csv)");
        System.out.println("  0. Keluar");
        System.out.println("================================================================================");
    }

    // ==================== 1. ANTREAN PASIEN ====================

    private void menuAntreanPasien() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 1: ANTREAN LOKET & PANGGIL PASIEN ---");
            System.out.println("  1. Daftar Antrean Pasien (No. RM)");
            System.out.println("  2. Panggil Pasien Berikutnya (+ Putar Dokter)");
            System.out.println("  3. Tampilkan Antrean");
            System.out.println("  4. Kosongkan Antrean");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-4): ");
            switch (pilih) {
                case 1 -> tambahPasienKeAntrean();
                case 2 -> panggilPasienDariAntrean();
                case 3 -> antreanPasien.print();
                case 4 -> {
                    if (antreanPasien.isEmpty()) {
                        System.out.println("  [Info] Antrean sudah kosong.");
                    } else {
                        antreanPasien.clear();
                        System.out.println("  [Sukses] Seluruh antrean berhasil dikosongkan.");
                    }
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    private void tambahPasienKeAntrean() {
        if (antreanPasien.isFull()) {
            System.out.println("  [Peringatan] Antrean penuh (" + antreanPasien.getCapacity() + " pasien). Panggil pasien terlebih dahulu.");
            return;
        }
        String noRm = bacaTeks("Masukkan No. RM pasien (contoh RM010): ");
        Pasien pasien = rekamMedisBst.search(noRm);
        if (pasien == null) {
            System.out.println("  [Info] Pasien dengan No. RM \"" + noRm + "\" belum terdaftar di Rekam Medis.");
            if (bacaYaTidak("Daftarkan pasien baru ke Rekam Medis sekarang?")) {
                pasien = inputPasienBaru(noRm);
                if (pasien == null || !rekamMedisBst.insert(pasien)) {
                    System.out.println("  [Error] Gagal mendaftarkan pasien ke Rekam Medis.");
                    return;
                }
                System.out.println("  [Sukses] Pasien baru ditambahkan ke BST Rekam Medis.");
            } else {
                return;
            }
        }

        if (antreanPasien.contains(pasien.getNoRm())) {
            System.out.println("  [Peringatan] Pasien " + pasien.getNama() + " (" + pasien.getNoRm() + ") sudah berada dalam antrean.");
            return;
        }

        if (antreanPasien.enqueue(pasien)) {
            System.out.println("  [Sukses] Pasien masuk antrean: " + pasien.getNama() + " [" + pasien.getNoRm() + "]");
            catatRiwayat(new AksiRiwayat(
                    AksiRiwayat.TAMBAH_ANTREAN,
                    "Mendaftarkan " + pasien.getNoRm() + " - " + pasien.getNama() + " ke antrean",
                    null,
                    pasien));
        } else {
            System.out.println("  [Error] Gagal menambahkan pasien ke antrean (antrean penuh).");
        }
    }

    private void panggilPasienDariAntrean() {
        if (antreanPasien.isEmpty()) {
            System.out.println("  [Peringatan] Antrean kosong. Tidak ada pasien yang dapat dipanggil.");
            return;
        }
        Pasien dipanggil = antreanPasien.dequeue();
        Dokter dokterBertugas = daftarDokter.getDokterAktif();
        System.out.println("  ==============================================================================");
        System.out.println("  PANGGILAN PASIEN : " + dipanggil.getNoRm() + " - " + dipanggil.getNama());
        System.out.println("  Keluhan          : " + dipanggil.getKeluhan());
        if (dokterBertugas != null) {
            System.out.println("  Ditangani oleh   : " + dokterBertugas.getNama() + " (" + dokterBertugas.getPoli() + ")");
            Dokter dokterBerikutnya = daftarDokter.putarBerikutnya();
            System.out.println("  Giliran Dokter Berikutnya -> " + dokterBerikutnya.getNama() + " (" + dokterBerikutnya.getPoli() + ")");
        } else {
            System.out.println("  [Catatan] Belum ada dokter jaga yang terdaftar.");
        }
        System.out.println("  ==============================================================================");

        catatRiwayat(new AksiRiwayat(
                AksiRiwayat.PANGGIL_PASIEN,
                "Memanggil " + dipanggil.getNoRm() + " - " + dipanggil.getNama(),
                null,
                dipanggil));

        // Integrasi alur layanan Puskesmas: Resep Obat (Linked List + Rekursi) & Rujukan (Graf Dijkstra)
        if (bacaYaTidak("Apakah pasien memerlukan resep obat dari farmasi?")) {
            daftarObat.tampil();
            String kodeObat = bacaTeks("Masukkan Kode Obat yang diberikan: ");
            Obat obat = daftarObat.cari(kodeObat);
            if (obat == null) {
                System.out.println("  [Info] Kode obat \"" + kodeObat + "\" tidak ditemukan.");
            } else if (obat.getStok() <= 0) {
                System.out.println("  [Peringatan] Stok obat " + obat.getNamaObat() + " habis (0 " + obat.getSatuan() + ").");
            } else {
                int jumlah = bacaIntRentang("Jumlah diberikan (1-" + obat.getStok() + "): ", 1, obat.getStok());
                obat.setStok(obat.getStok() - jumlah);
                System.out.printf("  [Sukses] Diberikan %d %s %s. Sisa stok: %d %s%n",
                        jumlah, obat.getSatuan(), obat.getNamaObat(), obat.getStok(), obat.getSatuan());
                if (obat.getStok() <= CsvManager.BATAS_STOK_MENIPIS) {
                    int totalMenipis = daftarObat.hitungStokMenipisRekursif(CsvManager.BATAS_STOK_MENIPIS);
                    System.out.printf("  [Peringatan Stok] Stok %s menipis! Total obat stok <= %d saat ini: %d jenis.%n",
                            obat.getNamaObat(), CsvManager.BATAS_STOK_MENIPIS, totalMenipis);
                }
            }
        }

        if (bacaYaTidak("Apakah pasien perlu dirujuk ke faskes lanjutan?")) {
            grafFaskes.tampilDaftarFaskes();
            String tujuan = pilihFaskes("Pilih Faskes Tujuan Rujukan (nomor atau nama): ");
            if (tujuan == null) {
                System.out.println("  [Error] Faskes tujuan tidak ditemukan.");
            } else {
                grafFaskes.dijkstra("Puskesmas SehatAntre", tujuan);
            }
        }
    }

    // ==================== 2. JADWAL DOKTER JAGA ====================

    private void menuDokterJaga() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 2: JADWAL DOKTER JAGA (CIRCULAR LIST) ---");
            System.out.println("  1. Tampilkan & Putar Giliran Dokter");
            System.out.println("  2. Tambah Dokter Jaga");
            System.out.println("  3. Hapus Dokter Jaga");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-3): ");
            switch (pilih) {
                case 1 -> {
                    daftarDokter.tampil();
                    if (!daftarDokter.isEmpty() && bacaYaTidak("Putar giliran ke dokter berikutnya?")) {
                        Dokter berikutnya = daftarDokter.putarBerikutnya();
                        System.out.println("  [Sukses] Giliran dokter sekarang: " + berikutnya);
                    }
                }
                case 2 -> tambahDokterJaga();
                case 3 -> hapusDokterJaga();
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    private void tambahDokterJaga() {
        String id = bacaTeks("Masukkan ID Dokter (contoh DR04): ").toUpperCase();
        if (daftarDokter.cari(id) != null) {
            System.out.println("  [Peringatan] ID Dokter \"" + id + "\" sudah terdaftar.");
            return;
        }
        String nama = bacaTeks("Nama Dokter: ");
        String spesialis = bacaTeks("Spesialisasi: ");
        String poli = bacaTeks("Poli: ");
        Dokter baru = new Dokter(id, nama, spesialis, poli);
        if (daftarDokter.insert(baru)) {
            System.out.println("  [Sukses] Dokter berhasil ditambahkan: " + baru);
        } else {
            System.out.println("  [Error] Gagal menambahkan dokter.");
        }
    }

    private void hapusDokterJaga() {
        if (daftarDokter.isEmpty()) {
            System.out.println("  [Info] Daftar dokter kosong.");
            return;
        }
        String id = bacaTeks("Masukkan ID Dokter yang akan dihapus: ");
        if (daftarDokter.hapus(id)) {
            System.out.println("  [Sukses] Dokter dengan ID \"" + id + "\" berhasil dihapus.");
        } else {
            System.out.println("  [Error] Dokter dengan ID \"" + id + "\" tidak ditemukan.");
        }
    }

    // ==================== 3. REKAM MEDIS BST & KELOMPOK UMUR ====================

    private void menuRekamMedisBst() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 3: REKAM MEDIS PASIEN (BST & REKURSI) ---");
            System.out.println("  1. Tambah Pasien Baru");
            System.out.println("  2. Cari Pasien (No. RM)");
            System.out.println("  3. Laporan Traversal (Inorder/Preorder/Postorder + Min/Max)");
            System.out.println("  4. Hitung Pasien per Kelompok Umur (Rekursi)");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-4): ");
            switch (pilih) {
                case 1 -> {
                    String noRm = bacaTeks("Masukkan No. RM baru (contoh RM021): ").toUpperCase();
                    if (rekamMedisBst.search(noRm) != null) {
                        System.out.println("  [Peringatan] No. RM \"" + noRm + "\" sudah terdaftar.");
                    } else {
                        Pasien baru = inputPasienBaru(noRm);
                        if (baru != null && rekamMedisBst.insert(baru)) {
                            System.out.println("  [Sukses] Data pasien disimpan ke BST: " + baru);
                        } else {
                            System.out.println("  [Error] Gagal menyimpan data pasien.");
                        }
                    }
                }
                case 2 -> {
                    String noRm = bacaTeks("Masukkan No. RM yang dicari: ");
                    Pasien hasil = rekamMedisBst.search(noRm);
                    if (hasil != null) {
                        System.out.println("  [Ditemukan] " + hasil);
                    } else {
                        System.out.println("  [Info] Data pasien dengan No. RM \"" + noRm + "\" tidak ditemukan.");
                    }
                }
                case 3 -> {
                    int mode = bacaIntRentang("Pilih traversal (1=Inorder, 2=Preorder, 3=Postorder): ", 1, 3);
                    if (mode == 1) {
                        rekamMedisBst.inorder();
                    } else if (mode == 2) {
                        rekamMedisBst.preorder();
                    } else {
                        rekamMedisBst.postorder();
                    }
                    Pasien min = rekamMedisBst.getMin();
                    Pasien max = rekamMedisBst.getMax();
                    if (min != null && max != null) {
                        System.out.println("  No. RM Terkecil (Min): " + min.getNoRm() + " - " + min.getNama());
                        System.out.println("  No. RM Terbesar (Max): " + max.getNoRm() + " - " + max.getNama());
                    }
                }
                case 4 -> {
                    int minUmur = bacaIntRentang("Umur minimum (0-120): ", 0, 120);
                    int maxUmur = bacaIntRentang("Umur maksimum (" + minUmur + "-120): ", minUmur, 120);
                    int jumlah = rekamMedisBst.hitungPasienKelompokUmur(minUmur, maxUmur);
                    System.out.printf("  [Hasil Rekursif] Pasien umur %d-%d tahun: %d dari %d pasien.%n",
                            minUmur, maxUmur, jumlah, rekamMedisBst.getSize());
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    private Pasien inputPasienBaru(String noRm) {
        String rmBersih = noRm.trim().toUpperCase();
        String nama = bacaTeks("Nama Pasien: ");
        int umur = bacaIntRentang("Umur (0-120 tahun): ", 0, 120);
        String keluhan = bacaTeks("Keluhan: ");
        String alamat = bacaTeks("Alamat: ");
        return new Pasien(rmBersih, nama, umur, keluhan, alamat);
    }

    // ==================== 4. INVENTARIS OBAT (LINKED LIST & REKURSI) ====================

    private void menuInventarisObat() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 4: STOK OBAT FARMASI (LINKED LIST & REKURSI) ---");
            System.out.println("  1. Tampilkan Daftar Obat & Cek Stok Menipis (Rekursi)");
            System.out.println("  2. Tambah Obat (Depan / Belakang)");
            System.out.println("  3. Cari / Hapus Obat");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-3): ");
            switch (pilih) {
                case 1 -> {
                    daftarObat.tampil();
                    if (!daftarObat.isEmpty()) {
                        int batas = bacaIntRentang("Cek jumlah obat dengan stok <= batas (contoh 20): ", 0, 100000);
                        int jumlahMenipis = daftarObat.hitungStokMenipisRekursif(batas);
                        System.out.printf("  [Hasil Rekursif] Obat dengan stok <= %d: %d dari %d jenis obat.%n",
                                batas, jumlahMenipis, daftarObat.getSize());
                    }
                }
                case 2 -> {
                    int posisi = bacaIntRentang("Posisi tambah (1=Depan, 2=Belakang): ", 1, 2);
                    tambahObat(posisi == 1);
                }
                case 3 -> cariAtauHapusObat();
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    private void tambahObat(boolean diDepan) {
        String kode = bacaTeks("Kode Obat (contoh OBT06): ").toUpperCase();
        if (daftarObat.cari(kode) != null) {
            System.out.println("  [Peringatan] Kode obat \"" + kode + "\" sudah terdaftar.");
            return;
        }
        String nama = bacaTeks("Nama Obat: ");
        String kategori = bacaTeks("Kategori: ");
        int stok = bacaIntRentang("Jumlah Stok (>= 0): ", 0, 100000);
        String satuan = bacaTeks("Satuan (Tablet/Kapsul/Botol/Sachet): ");

        Obat baru = new Obat(kode, nama, kategori, stok, satuan);
        boolean berhasil = diDepan ? daftarObat.insertDepan(baru) : daftarObat.insertBelakang(baru);
        if (berhasil) {
            System.out.println("  [Sukses] Obat ditambahkan (" + (diDepan ? "Depan" : "Belakang") + "): " + baru);
            catatRiwayat(new AksiRiwayat(
                    AksiRiwayat.TAMBAH_OBAT,
                    "Menambah obat " + baru.getKodeObat() + " (" + baru.getNamaObat() + ")",
                    baru,
                    null));
        } else {
            System.out.println("  [Error] Gagal menambahkan obat.");
        }
    }

    private void cariAtauHapusObat() {
        if (daftarObat.isEmpty()) {
            System.out.println("  [Info] Daftar obat masih kosong.");
            return;
        }
        String kode = bacaTeks("Masukkan Kode Obat: ");
        Obat target = daftarObat.cari(kode);
        if (target == null) {
            System.out.println("  [Info] Obat dengan kode \"" + kode + "\" tidak ditemukan.");
            return;
        }
        System.out.println("  [Ditemukan] " + target);
        if (bacaYaTidak("Hapus obat ini dari daftar?")) {
            if (daftarObat.hapus(kode)) {
                System.out.println("  [Sukses] Obat dihapus: " + target);
                catatRiwayat(new AksiRiwayat(
                        AksiRiwayat.HAPUS_OBAT,
                        "Menghapus obat " + target.getKodeObat() + " (" + target.getNamaObat() + ")",
                        target,
                        null));
            } else {
                System.out.println("  [Error] Gagal menghapus obat.");
            }
        }
    }

    // ==================== 5. GRAF RUJUKAN FASKES ====================

    private void menuRujukanGraf() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 5: JARINGAN RUJUKAN FASKES (GRAF BERBOBOT) ---");
            System.out.println("  1. Tampilkan Jaringan Faskes & Penelusuran BFS");
            System.out.println("  2. Cari Rute Rujukan Tercepat (Dijkstra)");
            System.out.println("  3. Tambah Faskes / Jalur Rujukan");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-3): ");
            switch (pilih) {
                case 1 -> {
                    grafFaskes.tampilDaftarFaskes();
                    if (grafFaskes.getJumlahFaskes() > 0 && bacaYaTidak("Jalankan penelusuran BFS dari salah satu faskes?")) {
                        String asal = pilihFaskes("Pilih Faskes Asal BFS (nomor atau nama): ");
                        if (asal == null) {
                            System.out.println("  [Error] Faskes asal tidak ditemukan.");
                        } else {
                            grafFaskes.bfs(asal);
                        }
                    }
                }
                case 2 -> {
                    grafFaskes.tampilDaftarFaskes();
                    String asal = pilihFaskes("Pilih Faskes Asal Rujukan (nomor atau nama): ");
                    if (asal == null) {
                        System.out.println("  [Error] Faskes asal tidak ditemukan.");
                        break;
                    }
                    String tujuan = pilihFaskes("Pilih Faskes Tujuan Rujukan (nomor atau nama): ");
                    if (tujuan == null) {
                        System.out.println("  [Error] Faskes tujuan tidak ditemukan.");
                        break;
                    }
                    grafFaskes.dijkstra(asal, tujuan);
                }
                case 3 -> {
                    int jenis = bacaIntRentang("Tambah (1=Faskes Baru, 2=Jalur Dua Arah): ", 1, 2);
                    if (jenis == 1) {
                        String nama = bacaTeks("Nama Faskes baru: ");
                        if (grafFaskes.tambahFaskes(nama)) {
                            System.out.println("  [Sukses] Faskes \"" + nama + "\" ditambahkan ke graf.");
                        } else {
                            System.out.println("  [Peringatan] Faskes tidak valid atau sudah terdaftar.");
                        }
                    } else {
                        grafFaskes.tampilDaftarFaskes();
                        String asal = pilihFaskes("Pilih Faskes Asal (nomor atau nama): ");
                        if (asal == null) {
                            System.out.println("  [Error] Faskes asal tidak ditemukan.");
                            break;
                        }
                        String tujuan = pilihFaskes("Pilih Faskes Tujuan (nomor atau nama): ");
                        if (tujuan == null) {
                            System.out.println("  [Error] Faskes tujuan tidak ditemukan.");
                            break;
                        }
                        int waktu = bacaIntRentang("Waktu tempuh dalam menit (> 0): ", 1, 1440);
                        if (grafFaskes.tambahJalur(asal, tujuan, waktu)) {
                            System.out.println("  [Sukses] Jalur dua arah " + asal + " <-> " + tujuan + " (" + waktu + " mnt) ditambahkan.");
                        } else {
                            System.out.println("  [Peringatan] Gagal menambah jalur (simpul sama atau jalur sudah ada).");
                        }
                    }
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    /**
     * Memudahkan pengguna memilih faskes baik melalui nomor urut (1..N) maupun nama langsung.
     */
    private String pilihFaskes(String prompt) {
        String input = bacaTeks(prompt);
        try {
            int nomor = Integer.parseInt(input);
            return grafFaskes.getFaskesByNomor(nomor);
        } catch (NumberFormatException e) {
            return (grafFaskes.cariIndex(input) != -1) ? input : null;
        }
    }

    // ==================== 6. RIWAYAT AKSI & UNDO (STACK) ====================

    private void menuRiwayatUndo() {
        boolean kembali = false;
        while (!kembali) {
            System.out.println("\n--- MENU 6: RIWAYAT AKSI & UNDO (STACK) ---");
            System.out.println("  1. Tampilkan Riwayat & Aksi Terakhir (Peek)");
            System.out.println("  2. Undo Aksi Terakhir (Pop)");
            System.out.println("  3. Kosongkan Riwayat (Clear)");
            System.out.println("  0. Kembali");

            int pilih = bacaInt("Pilih (0-3): ");
            switch (pilih) {
                case 1 -> {
                    riwayatAksi.tampil();
                    AksiRiwayat puncak = riwayatAksi.peek();
                    if (puncak != null) {
                        System.out.println("  Aksi teratas (peek): " + puncak);
                    }
                }
                case 2 -> lakukanUndo();
                case 3 -> {
                    if (riwayatAksi.isEmpty()) {
                        System.out.println("  [Info] Stack riwayat sudah kosong.");
                    } else {
                        riwayatAksi.clear();
                        System.out.println("  [Sukses] Seluruh riwayat aksi dikosongkan.");
                    }
                }
                case 0 -> kembali = true;
                default -> System.out.println("  [Peringatan] Pilihan tidak valid.");
            }
        }
    }

    private void catatRiwayat(AksiRiwayat aksi) {
        if (riwayatAksi.isFull()) {
            System.out.println("  [Catatan] Stack riwayat penuh (" + riwayatAksi.getCapacity() + "), aksi tidak dicatat.");
            return;
        }
        riwayatAksi.push(aksi);
    }

    private void lakukanUndo() {
        AksiRiwayat terakhir = riwayatAksi.pop();
        if (terakhir == null) {
            System.out.println("  [Info] Tidak ada aksi yang bisa di-undo (stack kosong).");
            return;
        }
        System.out.println("  Membatalkan aksi: " + terakhir);
        switch (terakhir.getJenisAksi()) {
            case AksiRiwayat.TAMBAH_OBAT -> {
                Obat obat = terakhir.getObatTerkait();
                if (obat != null && daftarObat.hapus(obat.getKodeObat())) {
                    System.out.println("  [Undo Sukses] Obat " + obat.getKodeObat() + " dihapus kembali dari daftar.");
                } else {
                    System.out.println("  [Undo Info] Obat sudah tidak berada di daftar.");
                }
            }
            case AksiRiwayat.HAPUS_OBAT -> {
                Obat obat = terakhir.getObatTerkait();
                if (obat != null && daftarObat.insertBelakang(obat)) {
                    System.out.println("  [Undo Sukses] Obat " + obat.getKodeObat() + " dikembalikan ke daftar.");
                } else {
                    System.out.println("  [Undo Info] Obat sudah ada kembali di daftar.");
                }
            }
            case AksiRiwayat.TAMBAH_ANTREAN -> {
                Pasien pasien = terakhir.getPasienTerkait();
                if (pasien != null && antreanPasien.hapusByNoRm(pasien.getNoRm())) {
                    System.out.println("  [Undo Sukses] Pasien " + pasien.getNoRm() + " dikeluarkan dari antrean.");
                } else {
                    System.out.println("  [Undo Info] Pasien sudah tidak berada dalam antrean.");
                }
            }
            case AksiRiwayat.PANGGIL_PASIEN -> {
                Pasien pasien = terakhir.getPasienTerkait();
                if (pasien != null && !antreanPasien.isFull()) {
                    if (!antreanPasien.contains(pasien.getNoRm()) && antreanPasien.enqueue(pasien)) {
                        System.out.println("  [Undo Sukses] Pasien " + pasien.getNoRm() + " dimasukkan kembali ke antrean.");
                    } else {
                        System.out.println("  [Undo Info] Pasien sudah ada di antrean.");
                    }
                } else {
                    System.out.println("  [Undo Peringatan] Antrean penuh, tidak bisa mengembalikan pasien.");
                }
            }
            default -> System.out.println("  [Undo Info] Jenis aksi tidak dikenali.");
        }
    }

    // ==================== 7. EKSPOR CSV ====================

    private void menuEksporCsv() {
        System.out.println("\n--- MENU 7: EKSPOR DATA KE CSV ---");
        int format = bacaIntRentang("Pilih format (1=Excel Indonesia ';' + BOM, 2=CSV Standar ','): ", 1, 2);
        if (format == 1) {
            eksporCsvDenganFormat(';', true, "Excel Indonesia (';' + UTF-8 BOM)");
        } else {
            eksporCsvDenganFormat(',', false, "CSV Standar (',')");
        }
    }

    private void eksporCsvDenganFormat(char delimiter, boolean pakaiBom, String labelFormat) {
        boolean suksesObat = CsvManager.simpanDataObat(daftarObat, FILE_OBAT_CSV, delimiter, pakaiBom);
        boolean suksesPasien = CsvManager.simpanDataPasien(rekamMedisBst, FILE_PASIEN_CSV, delimiter, pakaiBom);

        System.out.println("  Format Ekspor: " + labelFormat);
        if (suksesObat) {
            System.out.println("  [Sukses] Data obat (" + daftarObat.getSize() + " baris) -> "
                    + CsvManager.getLokasiAbsolut(FILE_OBAT_CSV));
        }
        if (suksesPasien) {
            System.out.println("  [Sukses] Data pasien inorder BST (" + rekamMedisBst.getSize() + " baris) -> "
                    + CsvManager.getLokasiAbsolut(FILE_PASIEN_CSV));
        }
        if (suksesObat && suksesPasien) {
            System.out.println();
            CsvManager.tampilPreviewObat(daftarObat);
            System.out.println();
            CsvManager.tampilPreviewPasien(rekamMedisBst);
        }
    }

    // ==================== HELPER VALIDASI INPUT ====================

    private int bacaInt(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String baris = scanner.nextLine().trim();
            try {
                return Integer.parseInt(baris);
            } catch (NumberFormatException e) {
                System.out.println("  [Input Tidak Valid] Harap masukkan angka bulat yang valid.");
            }
        }
    }

    private int bacaIntRentang(String prompt, int min, int max) {
        while (true) {
            int nilai = bacaInt(prompt);
            if (nilai >= min && nilai <= max) {
                return nilai;
            }
            System.out.printf("  [Input Di Luar Rentang] Harap masukkan angka antara %d dan %d.%n", min, max);
        }
    }

    private String bacaTeks(String prompt) {
        while (true) {
            System.out.print("  " + prompt);
            String teks = scanner.nextLine().trim();
            if (!teks.isEmpty()) {
                return teks;
            }
            System.out.println("  [Input Tidak Valid] Input tidak boleh kosong.");
        }
    }

    private boolean bacaYaTidak(String prompt) {
        while (true) {
            System.out.print("  " + prompt + " (y/n): ");
            String jawab = scanner.nextLine().trim().toLowerCase();
            if (jawab.equals("y") || jawab.equals("ya")) {
                return true;
            }
            if (jawab.equals("n") || jawab.equals("tidak")) {
                return false;
            }
            System.out.println("  [Input Tidak Valid] Jawab dengan 'y' atau 'n'.");
        }
    }
}
