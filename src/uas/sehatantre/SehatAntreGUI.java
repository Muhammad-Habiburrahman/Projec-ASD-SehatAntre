package uas.sehatantre;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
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
 * Antarmuka GUI Swing sederhana untuk aplikasi "SehatAntre"
 * (Sistem Manajemen Antrean, Rekam Medis, dan Rujukan Puskesmas).
 */
public class SehatAntreGUI extends JFrame {

    private static final int KAPASITAS_ANTREAN = 10;
    private static final int KAPASITAS_RIWAYAT = 30;
    private static final String FILE_OBAT_CSV = "data_obat.csv";
    private static final String FILE_PASIEN_CSV = "data_pasien.csv";

    private final ObatLinkedList daftarObat;
    private final DokterCircularList daftarDokter;
    private final RiwayatStack riwayatAksi;
    private final AntreanQueue antreanPasien;
    private final RekamMedisBST rekamMedisBst;
    private final FaskesGraf grafFaskes;

    // Header status
    private JLabel lblStatusHeader;

    // Tab 1: Antrean
    private JTextField txtNoRmAntrean;
    private JTextArea areaAntrean;

    // Tab 2: Dokter
    private JTextField txtIdDokter;
    private JTextField txtNamaDokter;
    private JTextField txtSpesialisDokter;
    private JTextField txtPoliDokter;
    private JTextField txtHapusIdDokter;
    private JTextArea areaDokter;

    // Tab 3: Rekam Medis BST
    private JTextField txtRmBaru;
    private JTextField txtNamaPasien;
    private JSpinner spnUmurPasien;
    private JTextField txtKeluhanPasien;
    private JTextField txtAlamatPasien;
    private JTextField txtCariRm;
    private JSpinner spnMinUmur;
    private JSpinner spnMaxUmur;
    private JComboBox<String> cmbTraversal;
    private DefaultTableModel modelTabelPasien;
    private JTextArea areaRekamMedis;

    // Tab 4: Inventaris Obat
    private JTextField txtKodeObat;
    private JTextField txtNamaObat;
    private JTextField txtKategoriObat;
    private JSpinner spnStokObat;
    private JTextField txtSatuanObat;
    private JComboBox<String> cmbPosisiObat;
    private JTextField txtCariKodeObat;
    private JSpinner spnBatasStok;
    private DefaultTableModel modelTabelObat;
    private JTextArea areaObat;

    // Tab 5: Rujukan Graf
    private JComboBox<String> cmbFaskesAsal;
    private JComboBox<String> cmbFaskesTujuan;
    private JTextField txtFaskesBaru;
    private JComboBox<String> cmbJalurAsal;
    private JComboBox<String> cmbJalurTujuan;
    private JSpinner spnWaktuJalur;
    private JTextArea areaGraf;

    // Tab 6: Riwayat & Undo
    private JTextArea areaRiwayat;

    // Tab 7: Ekspor CSV
    private JComboBox<String> cmbFormatCsv;
    private JTextArea areaCsv;

    public SehatAntreGUI() {
        this.daftarObat = new ObatLinkedList();
        this.daftarDokter = new DokterCircularList();
        this.riwayatAksi = new RiwayatStack(KAPASITAS_RIWAYAT);
        this.antreanPasien = new AntreanQueue(KAPASITAS_ANTREAN);
        this.rekamMedisBst = new RekamMedisBST();
        this.grafFaskes = new FaskesGraf();

        muatDataAwal();
        initUI();
        refreshSemuaTampilan();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            SehatAntreGUI frame = new SehatAntreGUI();
            frame.setVisible(true);
        });
    }

    private void muatDataAwal() {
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

        daftarObat.insertBelakang(new Obat("OBT01", "Paracetamol 500mg", "Analgesik", 120, "Tablet"));
        daftarObat.insertBelakang(new Obat("OBT02", "Amoxicillin 500mg", "Antibiotik", 18, "Kapsul"));
        daftarObat.insertBelakang(new Obat("OBT03", "Amlodipine 5mg", "Antihipertensi", 12, "Tablet"));
        daftarObat.insertBelakang(new Obat("OBT04", "Oralit Sachet", "Elektrolit", 45, "Sachet"));
        daftarObat.insertBelakang(new Obat("OBT05", "Salbutamol Inhaler", "Bronkodilator", 8, "Botol"));

        daftarDokter.insert(new Dokter("DR01", "dr. Andi Pratama", "Dokter Umum", "Poli Umum"));
        daftarDokter.insert(new Dokter("DR02", "dr. Ratna Dewi", "Kesehatan Ibu & Anak", "Poli KIA"));
        daftarDokter.insert(new Dokter("DR03", "drg. Bagus Setiawan", "Dokter Gigi", "Poli Gigi"));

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

    private void initUI() {
        setTitle("SehatAntre - Sistem Manajemen Puskesmas (SDGs 3)");
        setSize(980, 680);
        setMinimumSize(new Dimension(860, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(22, 101, 109));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel("SEHATANTRE - Sistem Antrean, Rekam Medis & Rujukan Puskesmas");
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));

        lblStatusHeader = new JLabel("Status: -");
        lblStatusHeader.setForeground(new Color(224, 247, 250));
        lblStatusHeader.setFont(new Font("SansSerif", Font.PLAIN, 13));

        headerPanel.add(lblJudul, BorderLayout.NORTH);
        headerPanel.add(lblStatusHeader, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.addTab("1. Antrean Loket", buatTabAntrean());
        tabs.addTab("2. Dokter Jaga", buatTabDokter());
        tabs.addTab("3. Rekam Medis (BST)", buatTabRekamMedis());
        tabs.addTab("4. Stok Obat", buatTabObat());
        tabs.addTab("5. Rujukan Faskes", buatTabGraf());
        tabs.addTab("6. Riwayat & Undo", buatTabRiwayat());
        tabs.addTab("7. Ekspor CSV", buatTabCsv());

        add(tabs, BorderLayout.CENTER);
    }

    // ==================== TAB 1: ANTREAN ====================

    private JPanel buatTabAntrean() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        atas.setBorder(BorderFactory.createTitledBorder("Kontrol Antrean Loket"));

        atas.add(new JLabel("No. RM:"));
        txtNoRmAntrean = new JTextField(10);
        atas.add(txtNoRmAntrean);

        JButton btnDaftar = new JButton("Daftar Antrean");
        btnDaftar.addActionListener(e -> aksiTambahAntrean());
        atas.add(btnDaftar);

        JButton btnPanggil = new JButton("Panggil Pasien (+ Putar Dokter)");
        btnPanggil.addActionListener(e -> aksiPanggilPasien());
        atas.add(btnPanggil);

        JButton btnKosongkan = new JButton("Kosongkan Antrean");
        btnKosongkan.addActionListener(e -> {
            if (antreanPasien.isEmpty()) {
                info("Antrean sudah kosong.");
            } else {
                int konfirm = JOptionPane.showConfirmDialog(this,
                        "Kosongkan seluruh antrean?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (konfirm == JOptionPane.YES_OPTION) {
                    antreanPasien.clear();
                    refreshAntrean();
                    refreshHeader();
                }
            }
        });
        atas.add(btnKosongkan);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshAntrean());
        atas.add(btnRefresh);

        areaAntrean = buatTextAreaMonospace();
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaAntrean), BorderLayout.CENTER);
        return panel;
    }

    private void aksiTambahAntrean() {
        if (antreanPasien.isFull()) {
            peringatan("Antrean penuh (" + antreanPasien.getCapacity() + " pasien). Panggil pasien terlebih dahulu.");
            return;
        }
        String noRm = txtNoRmAntrean.getText().trim().toUpperCase();
        if (noRm.isEmpty()) {
            peringatan("Masukkan No. RM pasien terlebih dahulu.");
            return;
        }

        Pasien pasien = rekamMedisBst.search(noRm);
        if (pasien == null) {
            int jawab = JOptionPane.showConfirmDialog(this,
                    "No. RM \"" + noRm + "\" belum terdaftar di Rekam Medis.\nDaftarkan pasien baru sekarang?",
                    "Pasien Belum Terdaftar", JOptionPane.YES_NO_OPTION);
            if (jawab != JOptionPane.YES_OPTION) {
                return;
            }
            pasien = dialogInputPasienBaru(noRm);
            if (pasien == null || !rekamMedisBst.insert(pasien)) {
                peringatan("Gagal mendaftarkan pasien baru ke Rekam Medis.");
                return;
            }
            refreshTabelPasien();
        }

        if (antreanPasien.contains(pasien.getNoRm())) {
            peringatan("Pasien " + pasien.getNama() + " (" + pasien.getNoRm() + ") sudah berada dalam antrean.");
            return;
        }

        if (antreanPasien.enqueue(pasien)) {
            catatRiwayat(new AksiRiwayat(
                    AksiRiwayat.TAMBAH_ANTREAN,
                    "Mendaftarkan " + pasien.getNoRm() + " - " + pasien.getNama() + " ke antrean",
                    null,
                    pasien));
            txtNoRmAntrean.setText("");
            refreshSemuaTampilan();
            info("Pasien masuk antrean: " + pasien.getNama() + " [" + pasien.getNoRm() + "]");
        }
    }

    private void aksiPanggilPasien() {
        if (antreanPasien.isEmpty()) {
            peringatan("Antrean kosong. Tidak ada pasien yang dapat dipanggil.");
            return;
        }
        Pasien dipanggil = antreanPasien.dequeue();
        Dokter dokterBertugas = daftarDokter.getDokterAktif();

        StringBuilder msg = new StringBuilder();
        msg.append("PANGGILAN PASIEN: ").append(dipanggil.getNoRm()).append(" - ").append(dipanggil.getNama()).append("\n");
        msg.append("Keluhan: ").append(dipanggil.getKeluhan()).append("\n");
        if (dokterBertugas != null) {
            msg.append("Ditangani oleh: ").append(dokterBertugas.getNama()).append(" (").append(dokterBertugas.getPoli()).append(")\n");
            Dokter berikutnya = daftarDokter.putarBerikutnya();
            msg.append("Giliran Dokter Berikutnya: ").append(berikutnya.getNama()).append(" (").append(berikutnya.getPoli()).append(")");
        } else {
            msg.append("Catatan: Belum ada dokter jaga yang terdaftar.");
        }

        catatRiwayat(new AksiRiwayat(
                AksiRiwayat.PANGGIL_PASIEN,
                "Memanggil " + dipanggil.getNoRm() + " - " + dipanggil.getNama(),
                null,
                dipanggil));

        refreshSemuaTampilan();
        info(msg.toString());

        // Opsional resep obat
        if (!daftarObat.isEmpty()) {
            int beriObat = JOptionPane.showConfirmDialog(this,
                    "Apakah pasien memerlukan resep obat dari farmasi?",
                    "Resep Obat", JOptionPane.YES_NO_OPTION);
            if (beriObat == JOptionPane.YES_OPTION) {
                prosesResepObatDialog();
            }
        }

        // Opsional rujukan faskes
        if (grafFaskes.getJumlahFaskes() > 1) {
            int rujuk = JOptionPane.showConfirmDialog(this,
                    "Apakah pasien perlu dirujuk ke faskes lanjutan?",
                    "Rujukan Faskes", JOptionPane.YES_NO_OPTION);
            if (rujuk == JOptionPane.YES_OPTION) {
                prosesRujukanDialog();
            }
        }

        refreshSemuaTampilan();
    }

    private void prosesResepObatDialog() {
        Obat[] items = daftarObat.toArray();
        String[] pilihan = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            pilihan[i] = items[i].getKodeObat() + " - " + items[i].getNamaObat()
                    + " (Stok: " + items[i].getStok() + " " + items[i].getSatuan() + ")";
        }
        String dipilih = (String) JOptionPane.showInputDialog(this,
                "Pilih Obat:", "Resep Farmasi", JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[0]);
        if (dipilih == null) {
            return;
        }
        String kode = dipilih.split(" - ")[0].trim();
        Obat obat = daftarObat.cari(kode);
        if (obat == null || obat.getStok() <= 0) {
            peringatan("Stok obat habis atau tidak ditemukan.");
            return;
        }
        String jmlStr = JOptionPane.showInputDialog(this,
                "Jumlah diberikan (1-" + obat.getStok() + " " + obat.getSatuan() + "):", "1");
        if (jmlStr == null) {
            return;
        }
        try {
            int jumlah = Integer.parseInt(jmlStr.trim());
            if (jumlah < 1 || jumlah > obat.getStok()) {
                peringatan("Jumlah harus antara 1 dan " + obat.getStok() + ".");
                return;
            }
            obat.setStok(obat.getStok() - jumlah);
            StringBuilder infoStok = new StringBuilder();
            infoStok.append("Diberikan ").append(jumlah).append(" ").append(obat.getSatuan())
                    .append(" ").append(obat.getNamaObat()).append(".\nSisa stok: ")
                    .append(obat.getStok()).append(" ").append(obat.getSatuan());
            if (obat.getStok() <= CsvManager.BATAS_STOK_MENIPIS) {
                int totalMenipis = daftarObat.hitungStokMenipisRekursif(CsvManager.BATAS_STOK_MENIPIS);
                infoStok.append("\n[Peringatan] Stok menipis! Total jenis obat stok <= ")
                        .append(CsvManager.BATAS_STOK_MENIPIS).append(": ").append(totalMenipis);
            }
            info(infoStok.toString());
        } catch (NumberFormatException ex) {
            peringatan("Masukkan angka bulat yang valid.");
        }
    }

    private void prosesRujukanDialog() {
        int n = grafFaskes.getJumlahFaskes();
        String[] daftar = new String[n];
        for (int i = 0; i < n; i++) {
            daftar[i] = grafFaskes.getFaskesByNomor(i + 1);
        }
        String tujuan = (String) JOptionPane.showInputDialog(this,
                "Pilih Faskes Tujuan Rujukan:", "Rujukan Faskes",
                JOptionPane.QUESTION_MESSAGE, null, daftar, daftar[0]);
        if (tujuan == null) {
            return;
        }
        String hasil = tangkapOutput(() -> grafFaskes.dijkstra("Puskesmas SehatAntre", tujuan));
        areaGraf.setText(hasil);
        info(hasil);
    }

    // ==================== TAB 2: DOKTER JAGA ====================

    private JPanel buatTabDokter() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kelola Dokter Jaga (Circular Linked List)"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;

        txtIdDokter = new JTextField(8);
        txtNamaDokter = new JTextField(15);
        txtSpesialisDokter = new JTextField(14);
        txtPoliDokter = new JTextField(12);
        txtHapusIdDokter = new JTextField(8);

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("ID Dokter:"), g);
        g.gridx = 1; form.add(txtIdDokter, g);
        g.gridx = 2; form.add(new JLabel("Nama:"), g);
        g.gridx = 3; form.add(txtNamaDokter, g);
        g.gridx = 4; form.add(new JLabel("Spesialisasi:"), g);
        g.gridx = 5; form.add(txtSpesialisDokter, g);
        g.gridx = 6; form.add(new JLabel("Poli:"), g);
        g.gridx = 7; form.add(txtPoliDokter, g);

        JButton btnTambah = new JButton("Tambah Dokter");
        btnTambah.addActionListener(e -> aksiTambahDokter());
        g.gridx = 8; form.add(btnTambah, g);

        JPanel kontrolBawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnPutar = new JButton("Putar Giliran Dokter");
        btnPutar.addActionListener(e -> {
            if (daftarDokter.isEmpty()) {
                info("Daftar dokter kosong.");
            } else {
                Dokter next = daftarDokter.putarBerikutnya();
                refreshDokter();
                refreshHeader();
                info("Giliran dokter sekarang: " + next);
            }
        });
        kontrolBawah.add(btnPutar);

        kontrolBawah.add(Box.createHorizontalStrut(16));
        kontrolBawah.add(new JLabel("Hapus ID Dokter:"));
        kontrolBawah.add(txtHapusIdDokter);
        JButton btnHapus = new JButton("Hapus");
        btnHapus.addActionListener(e -> {
            String id = txtHapusIdDokter.getText().trim();
            if (id.isEmpty()) {
                peringatan("Masukkan ID dokter yang akan dihapus.");
                return;
            }
            if (daftarDokter.hapus(id)) {
                txtHapusIdDokter.setText("");
                refreshDokter();
                refreshHeader();
                info("Dokter \"" + id + "\" berhasil dihapus.");
            } else {
                peringatan("Dokter dengan ID \"" + id + "\" tidak ditemukan.");
            }
        });
        kontrolBawah.add(btnHapus);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.NORTH);
        north.add(kontrolBawah, BorderLayout.SOUTH);

        areaDokter = buatTextAreaMonospace();
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaDokter), BorderLayout.CENTER);
        return panel;
    }

    private void aksiTambahDokter() {
        String id = txtIdDokter.getText().trim().toUpperCase();
        String nama = txtNamaDokter.getText().trim();
        String spesialis = txtSpesialisDokter.getText().trim();
        String poli = txtPoliDokter.getText().trim();

        if (id.isEmpty() || nama.isEmpty() || spesialis.isEmpty() || poli.isEmpty()) {
            peringatan("Semua kolom data dokter harus diisi.");
            return;
        }
        if (daftarDokter.cari(id) != null) {
            peringatan("ID Dokter \"" + id + "\" sudah terdaftar.");
            return;
        }
        Dokter baru = new Dokter(id, nama, spesialis, poli);
        if (daftarDokter.insert(baru)) {
            txtIdDokter.setText("");
            txtNamaDokter.setText("");
            txtSpesialisDokter.setText("");
            txtPoliDokter.setText("");
            refreshDokter();
            refreshHeader();
            info("Dokter berhasil ditambahkan: " + baru);
        }
    }

    // ==================== TAB 3: REKAM MEDIS (BST) ====================

    private JPanel buatTabRekamMedis() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form tambah pasien
        JPanel formPasien = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        formPasien.setBorder(BorderFactory.createTitledBorder("Tambah Pasien Baru ke BST"));
        txtRmBaru = new JTextField(6);
        txtNamaPasien = new JTextField(12);
        spnUmurPasien = new JSpinner(new SpinnerNumberModel(25, 0, 120, 1));
        txtKeluhanPasien = new JTextField(14);
        txtAlamatPasien = new JTextField(14);
        JButton btnTambahPasien = new JButton("Simpan Pasien");
        btnTambahPasien.addActionListener(e -> aksiTambahPasienBst());

        formPasien.add(new JLabel("No.RM:")); formPasien.add(txtRmBaru);
        formPasien.add(new JLabel("Nama:")); formPasien.add(txtNamaPasien);
        formPasien.add(new JLabel("Umur:")); formPasien.add(spnUmurPasien);
        formPasien.add(new JLabel("Keluhan:")); formPasien.add(txtKeluhanPasien);
        formPasien.add(new JLabel("Alamat:")); formPasien.add(txtAlamatPasien);
        formPasien.add(btnTambahPasien);

        // Baris pencarian, traversal, dan kelompok umur
        JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panelAksi.setBorder(BorderFactory.createTitledBorder("Cari, Traversal & Rekursi Kelompok Umur"));

        txtCariRm = new JTextField(7);
        JButton btnCari = new JButton("Cari No. RM");
        btnCari.addActionListener(e -> {
            String rm = txtCariRm.getText().trim();
            if (rm.isEmpty()) {
                peringatan("Masukkan No. RM yang dicari.");
                return;
            }
            Pasien hasil = rekamMedisBst.search(rm);
            if (hasil != null) {
                areaRekamMedis.setText("[Ditemukan]\n" + hasil);
            } else {
                areaRekamMedis.setText("[Info] Pasien dengan No. RM \"" + rm + "\" tidak ditemukan.");
            }
        });

        cmbTraversal = new JComboBox<>(new String[]{"Inorder", "Preorder", "Postorder"});
        JButton btnTraversal = new JButton("Laporan Traversal + Min/Max");
        btnTraversal.addActionListener(e -> aksiTampilTraversal());

        spnMinUmur = new JSpinner(new SpinnerNumberModel(0, 0, 120, 1));
        spnMaxUmur = new JSpinner(new SpinnerNumberModel(18, 0, 120, 1));
        JButton btnHitungUmur = new JButton("Hitung Umur (Rekursi)");
        btnHitungUmur.addActionListener(e -> {
            int min = (Integer) spnMinUmur.getValue();
            int max = (Integer) spnMaxUmur.getValue();
            if (min > max) {
                peringatan("Umur minimum tidak boleh lebih besar dari umur maksimum.");
                return;
            }
            int jumlah = rekamMedisBst.hitungPasienKelompokUmur(min, max);
            areaRekamMedis.setText(String.format(
                    "[Hasil Rekursif] Pasien umur %d-%d tahun: %d dari %d pasien.",
                    min, max, jumlah, rekamMedisBst.getSize()));
        });

        panelAksi.add(new JLabel("Cari RM:")); panelAksi.add(txtCariRm); panelAksi.add(btnCari);
        panelAksi.add(Box.createHorizontalStrut(8));
        panelAksi.add(cmbTraversal); panelAksi.add(btnTraversal);
        panelAksi.add(Box.createHorizontalStrut(8));
        panelAksi.add(new JLabel("Umur:")); panelAksi.add(spnMinUmur);
        panelAksi.add(new JLabel("-")); panelAksi.add(spnMaxUmur);
        panelAksi.add(btnHitungUmur);

        JPanel north = new JPanel(new BorderLayout());
        north.add(formPasien, BorderLayout.NORTH);
        north.add(panelAksi, BorderLayout.SOUTH);

        modelTabelPasien = new DefaultTableModel(new String[]{"No. RM", "Nama", "Umur", "Keluhan", "Alamat"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelPasien = new JTable(modelTabelPasien);
        tabelPasien.setFillsViewportHeight(true);

        areaRekamMedis = buatTextAreaMonospace();
        areaRekamMedis.setRows(7);

        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelPasien), BorderLayout.CENTER);
        panel.add(new JScrollPane(areaRekamMedis), BorderLayout.SOUTH);
        return panel;
    }

    private void aksiTambahPasienBst() {
        String rm = txtRmBaru.getText().trim().toUpperCase();
        String nama = txtNamaPasien.getText().trim();
        int umur = (Integer) spnUmurPasien.getValue();
        String keluhan = txtKeluhanPasien.getText().trim();
        String alamat = txtAlamatPasien.getText().trim();

        if (rm.isEmpty() || nama.isEmpty() || keluhan.isEmpty() || alamat.isEmpty()) {
            peringatan("Semua kolom pasien harus diisi.");
            return;
        }
        if (rekamMedisBst.search(rm) != null) {
            peringatan("No. RM \"" + rm + "\" sudah terdaftar.");
            return;
        }
        Pasien baru = new Pasien(rm, nama, umur, keluhan, alamat);
        if (rekamMedisBst.insert(baru)) {
            txtRmBaru.setText("");
            txtNamaPasien.setText("");
            txtKeluhanPasien.setText("");
            txtAlamatPasien.setText("");
            refreshTabelPasien();
            areaRekamMedis.setText("[Sukses] Pasien ditambahkan ke BST: " + baru);
        }
    }

    private void aksiTampilTraversal() {
        String mode = (String) cmbTraversal.getSelectedItem();
        String hasil = tangkapOutput(() -> {
            if ("Inorder".equals(mode)) {
                rekamMedisBst.inorder();
            } else if ("Preorder".equals(mode)) {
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
        });
        areaRekamMedis.setText(hasil);
        areaRekamMedis.setCaretPosition(0);
    }

    // ==================== TAB 4: STOK OBAT ====================

    private JPanel buatTabObat() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel formObat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        formObat.setBorder(BorderFactory.createTitledBorder("Tambah Obat (Single Linked List)"));
        txtKodeObat = new JTextField(6);
        txtNamaObat = new JTextField(13);
        txtKategoriObat = new JTextField(10);
        spnStokObat = new JSpinner(new SpinnerNumberModel(10, 0, 100000, 1));
        txtSatuanObat = new JTextField(7);
        cmbPosisiObat = new JComboBox<>(new String[]{"Belakang", "Depan"});
        JButton btnTambahObat = new JButton("Tambah Obat");
        btnTambahObat.addActionListener(e -> aksiTambahObat());

        formObat.add(new JLabel("Kode:")); formObat.add(txtKodeObat);
        formObat.add(new JLabel("Nama:")); formObat.add(txtNamaObat);
        formObat.add(new JLabel("Kategori:")); formObat.add(txtKategoriObat);
        formObat.add(new JLabel("Stok:")); formObat.add(spnStokObat);
        formObat.add(new JLabel("Satuan:")); formObat.add(txtSatuanObat);
        formObat.add(cmbPosisiObat);
        formObat.add(btnTambahObat);

        JPanel aksiObat = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aksiObat.setBorder(BorderFactory.createTitledBorder("Cari / Hapus & Cek Stok Menipis (Rekursi)"));
        txtCariKodeObat = new JTextField(7);
        JButton btnCariObat = new JButton("Cari");
        btnCariObat.addActionListener(e -> {
            String kode = txtCariKodeObat.getText().trim();
            Obat o = daftarObat.cari(kode);
            areaObat.setText(o != null ? "[Ditemukan] " + o : "[Info] Obat \"" + kode + "\" tidak ditemukan.");
        });

        JButton btnHapusObat = new JButton("Hapus");
        btnHapusObat.addActionListener(e -> aksiHapusObat());

        spnBatasStok = new JSpinner(new SpinnerNumberModel(20, 0, 100000, 1));
        JButton btnCekMenipis = new JButton("Cek Stok <= Batas (Rekursi)");
        btnCekMenipis.addActionListener(e -> {
            int batas = (Integer) spnBatasStok.getValue();
            int jumlah = daftarObat.hitungStokMenipisRekursif(batas);
            areaObat.setText(String.format(
                    "[Hasil Rekursif] Obat dengan stok <= %d: %d dari %d jenis obat.",
                    batas, jumlah, daftarObat.getSize()));
        });

        aksiObat.add(new JLabel("Kode Obat:")); aksiObat.add(txtCariKodeObat);
        aksiObat.add(btnCariObat); aksiObat.add(btnHapusObat);
        aksiObat.add(Box.createHorizontalStrut(12));
        aksiObat.add(new JLabel("Batas Stok:")); aksiObat.add(spnBatasStok);
        aksiObat.add(btnCekMenipis);

        JPanel north = new JPanel(new BorderLayout());
        north.add(formObat, BorderLayout.NORTH);
        north.add(aksiObat, BorderLayout.SOUTH);

        modelTabelObat = new DefaultTableModel(new String[]{"Kode", "Nama Obat", "Kategori", "Stok", "Satuan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelObat = new JTable(modelTabelObat);
        tabelObat.setFillsViewportHeight(true);

        areaObat = buatTextAreaMonospace();
        areaObat.setRows(5);

        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelObat), BorderLayout.CENTER);
        panel.add(new JScrollPane(areaObat), BorderLayout.SOUTH);
        return panel;
    }

    private void aksiTambahObat() {
        String kode = txtKodeObat.getText().trim().toUpperCase();
        String nama = txtNamaObat.getText().trim();
        String kategori = txtKategoriObat.getText().trim();
        int stok = (Integer) spnStokObat.getValue();
        String satuan = txtSatuanObat.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || kategori.isEmpty() || satuan.isEmpty()) {
            peringatan("Semua kolom obat harus diisi.");
            return;
        }
        if (daftarObat.cari(kode) != null) {
            peringatan("Kode obat \"" + kode + "\" sudah terdaftar.");
            return;
        }
        Obat baru = new Obat(kode, nama, kategori, stok, satuan);
        boolean diDepan = "Depan".equals(cmbPosisiObat.getSelectedItem());
        boolean ok = diDepan ? daftarObat.insertDepan(baru) : daftarObat.insertBelakang(baru);
        if (ok) {
            catatRiwayat(new AksiRiwayat(
                    AksiRiwayat.TAMBAH_OBAT,
                    "Menambah obat " + baru.getKodeObat() + " (" + baru.getNamaObat() + ")",
                    baru,
                    null));
            txtKodeObat.setText("");
            txtNamaObat.setText("");
            txtKategoriObat.setText("");
            txtSatuanObat.setText("");
            refreshSemuaTampilan();
            areaObat.setText("[Sukses] Obat ditambahkan (" + (diDepan ? "Depan" : "Belakang") + "): " + baru);
        }
    }

    private void aksiHapusObat() {
        String kode = txtCariKodeObat.getText().trim();
        if (kode.isEmpty()) {
            peringatan("Masukkan Kode Obat yang akan dihapus.");
            return;
        }
        Obat target = daftarObat.cari(kode);
        if (target == null) {
            peringatan("Obat dengan kode \"" + kode + "\" tidak ditemukan.");
            return;
        }
        if (daftarObat.hapus(kode)) {
            catatRiwayat(new AksiRiwayat(
                    AksiRiwayat.HAPUS_OBAT,
                    "Menghapus obat " + target.getKodeObat() + " (" + target.getNamaObat() + ")",
                    target,
                    null));
            txtCariKodeObat.setText("");
            refreshSemuaTampilan();
            areaObat.setText("[Sukses] Obat dihapus: " + target);
        }
    }

    // ==================== TAB 5: RUJUKAN FASKES (GRAF) ====================

    private JPanel buatTabGraf() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atasRute = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        atasRute.setBorder(BorderFactory.createTitledBorder("Penelusuran BFS & Rute Tercepat Dijkstra"));
        cmbFaskesAsal = new JComboBox<>();
        cmbFaskesTujuan = new JComboBox<>();

        JButton btnDijkstra = new JButton("Cari Rute Tercepat (Dijkstra)");
        btnDijkstra.addActionListener(e -> {
            String asal = (String) cmbFaskesAsal.getSelectedItem();
            String tujuan = (String) cmbFaskesTujuan.getSelectedItem();
            if (asal != null && tujuan != null) {
                areaGraf.setText(tangkapOutput(() -> grafFaskes.dijkstra(asal, tujuan)));
            }
        });

        JButton btnBfs = new JButton("Jalankan BFS (dari Asal)");
        btnBfs.addActionListener(e -> {
            String asal = (String) cmbFaskesAsal.getSelectedItem();
            if (asal != null) {
                areaGraf.setText(tangkapOutput(() -> grafFaskes.bfs(asal)));
            }
        });

        JButton btnTampilGraf = new JButton("Tampilkan Jaringan");
        btnTampilGraf.addActionListener(e -> refreshGrafArea());

        atasRute.add(new JLabel("Asal:")); atasRute.add(cmbFaskesAsal);
        atasRute.add(new JLabel("Tujuan:")); atasRute.add(cmbFaskesTujuan);
        atasRute.add(btnDijkstra);
        atasRute.add(btnBfs);
        atasRute.add(btnTampilGraf);

        JPanel tambahPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        tambahPanel.setBorder(BorderFactory.createTitledBorder("Tambah Faskes / Jalur Dua Arah"));
        txtFaskesBaru = new JTextField(14);
        JButton btnTambahFaskes = new JButton("Tambah Faskes");
        btnTambahFaskes.addActionListener(e -> {
            String nama = txtFaskesBaru.getText().trim();
            if (grafFaskes.tambahFaskes(nama)) {
                txtFaskesBaru.setText("");
                refreshFaskesCombos();
                refreshGrafArea();
                info("Faskes \"" + nama + "\" berhasil ditambahkan.");
            } else {
                peringatan("Nama faskes tidak valid atau sudah terdaftar.");
            }
        });

        cmbJalurAsal = new JComboBox<>();
        cmbJalurTujuan = new JComboBox<>();
        spnWaktuJalur = new JSpinner(new SpinnerNumberModel(10, 1, 1440, 1));
        JButton btnTambahJalur = new JButton("Tambah Jalur");
        btnTambahJalur.addActionListener(e -> {
            String asal = (String) cmbJalurAsal.getSelectedItem();
            String tujuan = (String) cmbJalurTujuan.getSelectedItem();
            int waktu = (Integer) spnWaktuJalur.getValue();
            if (grafFaskes.tambahJalur(asal, tujuan, waktu)) {
                refreshGrafArea();
                info("Jalur dua arah " + asal + " <-> " + tujuan + " (" + waktu + " mnt) ditambahkan.");
            } else {
                peringatan("Gagal menambah jalur (simpul sama atau jalur sudah ada).");
            }
        });

        tambahPanel.add(new JLabel("Faskes Baru:")); tambahPanel.add(txtFaskesBaru);
        tambahPanel.add(btnTambahFaskes);
        tambahPanel.add(Box.createHorizontalStrut(8));
        tambahPanel.add(cmbJalurAsal);
        tambahPanel.add(new JLabel("<->"));
        tambahPanel.add(cmbJalurTujuan);
        tambahPanel.add(new JLabel("Menit:")); tambahPanel.add(spnWaktuJalur);
        tambahPanel.add(btnTambahJalur);

        JPanel north = new JPanel(new BorderLayout());
        north.add(atasRute, BorderLayout.NORTH);
        north.add(tambahPanel, BorderLayout.SOUTH);

        areaGraf = buatTextAreaMonospace();
        panel.add(north, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaGraf), BorderLayout.CENTER);
        return panel;
    }

    // ==================== TAB 6: RIWAYAT & UNDO ====================

    private JPanel buatTabRiwayat() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        atas.setBorder(BorderFactory.createTitledBorder("Riwayat Aksi & Undo (Stack)"));

        JButton btnUndo = new JButton("Undo Aksi Terakhir (Pop)");
        btnUndo.addActionListener(e -> aksiUndo());
        atas.add(btnUndo);

        JButton btnClear = new JButton("Kosongkan Riwayat");
        btnClear.addActionListener(e -> {
            if (riwayatAksi.isEmpty()) {
                info("Stack riwayat sudah kosong.");
            } else {
                riwayatAksi.clear();
                refreshRiwayat();
                info("Seluruh riwayat aksi dikosongkan.");
            }
        });
        atas.add(btnClear);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshRiwayat());
        atas.add(btnRefresh);

        areaRiwayat = buatTextAreaMonospace();
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaRiwayat), BorderLayout.CENTER);
        return panel;
    }

    private void aksiUndo() {
        AksiRiwayat terakhir = riwayatAksi.pop();
        if (terakhir == null) {
            info("Tidak ada aksi yang bisa di-undo (stack kosong).");
            return;
        }
        String pesan;
        switch (terakhir.getJenisAksi()) {
            case AksiRiwayat.TAMBAH_OBAT -> {
                Obat o = terakhir.getObatTerkait();
                pesan = (o != null && daftarObat.hapus(o.getKodeObat()))
                        ? "[Undo Sukses] Obat " + o.getKodeObat() + " dihapus kembali dari daftar."
                        : "[Undo Info] Obat sudah tidak berada di daftar.";
            }
            case AksiRiwayat.HAPUS_OBAT -> {
                Obat o = terakhir.getObatTerkait();
                pesan = (o != null && daftarObat.insertBelakang(o))
                        ? "[Undo Sukses] Obat " + o.getKodeObat() + " dikembalikan ke daftar."
                        : "[Undo Info] Obat sudah ada kembali di daftar.";
            }
            case AksiRiwayat.TAMBAH_ANTREAN -> {
                Pasien p = terakhir.getPasienTerkait();
                pesan = (p != null && antreanPasien.hapusByNoRm(p.getNoRm()))
                        ? "[Undo Sukses] Pasien " + p.getNoRm() + " dikeluarkan dari antrean."
                        : "[Undo Info] Pasien sudah tidak berada dalam antrean.";
            }
            case AksiRiwayat.PANGGIL_PASIEN -> {
                Pasien p = terakhir.getPasienTerkait();
                if (p != null && !antreanPasien.isFull()) {
                    pesan = (!antreanPasien.contains(p.getNoRm()) && antreanPasien.enqueue(p))
                            ? "[Undo Sukses] Pasien " + p.getNoRm() + " dimasukkan kembali ke antrean."
                            : "[Undo Info] Pasien sudah ada di antrean.";
                } else {
                    pesan = "[Undo Peringatan] Antrean penuh, tidak bisa mengembalikan pasien.";
                }
            }
            default -> pesan = "[Undo Info] Jenis aksi tidak dikenali.";
        }
        refreshSemuaTampilan();
        info("Membatalkan: " + terakhir + "\n" + pesan);
    }

    // ==================== TAB 7: EKSPOR CSV ====================

    private JPanel buatTabCsv() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        atas.setBorder(BorderFactory.createTitledBorder("Ekspor Data ke CSV"));

        cmbFormatCsv = new JComboBox<>(new String[]{
            "Excel Indonesia (';' + UTF-8 BOM)",
            "CSV Standar (',')"
        });
        JButton btnEkspor = new JButton("Ekspor data_obat.csv & data_pasien.csv");
        btnEkspor.addActionListener(e -> aksiEksporCsv());

        atas.add(new JLabel("Format:"));
        atas.add(cmbFormatCsv);
        atas.add(btnEkspor);

        areaCsv = buatTextAreaMonospace();
        panel.add(atas, BorderLayout.NORTH);
        panel.add(new JScrollPane(areaCsv), BorderLayout.CENTER);
        return panel;
    }

    private void aksiEksporCsv() {
        boolean excelIndo = cmbFormatCsv.getSelectedIndex() == 0;
        char delimiter = excelIndo ? ';' : ',';
        boolean pakaiBom = excelIndo;
        String label = (String) cmbFormatCsv.getSelectedItem();

        boolean suksesObat = CsvManager.simpanDataObat(daftarObat, FILE_OBAT_CSV, delimiter, pakaiBom);
        boolean suksesPasien = CsvManager.simpanDataPasien(rekamMedisBst, FILE_PASIEN_CSV, delimiter, pakaiBom);

        String hasil = tangkapOutput(() -> {
            System.out.println("Format Ekspor: " + label);
            if (suksesObat) {
                System.out.println("[Sukses] Data obat (" + daftarObat.getSize() + " baris) -> "
                        + CsvManager.getLokasiAbsolut(FILE_OBAT_CSV));
            }
            if (suksesPasien) {
                System.out.println("[Sukses] Data pasien inorder BST (" + rekamMedisBst.getSize() + " baris) -> "
                        + CsvManager.getLokasiAbsolut(FILE_PASIEN_CSV));
            }
            if (suksesObat && suksesPasien) {
                System.out.println();
                CsvManager.tampilPreviewObat(daftarObat);
                System.out.println();
                CsvManager.tampilPreviewPasien(rekamMedisBst);
            }
        });
        areaCsv.setText(hasil);
        areaCsv.setCaretPosition(0);
    }

    // ==================== HELPER & REFRESH ====================

    private Pasien dialogInputPasienBaru(String noRm) {
        JTextField fNama = new JTextField();
        JSpinner fUmur = new JSpinner(new SpinnerNumberModel(25, 0, 120, 1));
        JTextField fKeluhan = new JTextField();
        JTextField fAlamat = new JTextField();

        Object[] fields = {
            "No. RM: " + noRm,
            "Nama Pasien:", fNama,
            "Umur (0-120):", fUmur,
            "Keluhan:", fKeluhan,
            "Alamat:", fAlamat
        };

        int res = JOptionPane.showConfirmDialog(this, fields, "Daftar Pasien Baru", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) {
            return null;
        }
        String nama = fNama.getText().trim();
        String keluhan = fKeluhan.getText().trim();
        String alamat = fAlamat.getText().trim();
        if (nama.isEmpty() || keluhan.isEmpty() || alamat.isEmpty()) {
            peringatan("Nama, keluhan, dan alamat tidak boleh kosong.");
            return null;
        }
        return new Pasien(noRm.trim().toUpperCase(), nama, (Integer) fUmur.getValue(), keluhan, alamat);
    }

    private void catatRiwayat(AksiRiwayat aksi) {
        if (!riwayatAksi.isFull()) {
            riwayatAksi.push(aksi);
        }
    }

    private void refreshSemuaTampilan() {
        refreshHeader();
        refreshAntrean();
        refreshDokter();
        refreshTabelPasien();
        refreshTabelObat();
        refreshFaskesCombos();
        refreshGrafArea();
        refreshRiwayat();
    }

    private void refreshHeader() {
        Dokter dokterAktif = daftarDokter.getDokterAktif();
        String infoDokter = (dokterAktif != null)
                ? dokterAktif.getNama() + " (" + dokterAktif.getPoli() + ")"
                : "Belum ada dokter";
        lblStatusHeader.setText(String.format(
                "Antrean: %d/%d | Pasien (BST): %d | Obat: %d | Faskes: %d | Dokter Aktif: %s",
                antreanPasien.getSize(), antreanPasien.getCapacity(),
                rekamMedisBst.getSize(), daftarObat.getSize(),
                grafFaskes.getJumlahFaskes(), infoDokter));
    }

    private void refreshAntrean() {
        areaAntrean.setText(tangkapOutput(antreanPasien::print));
        areaAntrean.setCaretPosition(0);
    }

    private void refreshDokter() {
        areaDokter.setText(tangkapOutput(daftarDokter::tampil));
        areaDokter.setCaretPosition(0);
    }

    private void refreshTabelPasien() {
        modelTabelPasien.setRowCount(0);
        for (Pasien p : rekamMedisBst.toInorderArray()) {
            modelTabelPasien.addRow(new Object[]{p.getNoRm(), p.getNama(), p.getUmur(), p.getKeluhan(), p.getAlamat()});
        }
    }

    private void refreshTabelObat() {
        modelTabelObat.setRowCount(0);
        for (Obat o : daftarObat.toArray()) {
            modelTabelObat.addRow(new Object[]{o.getKodeObat(), o.getNamaObat(), o.getKategori(), o.getStok(), o.getSatuan()});
        }
    }

    private void refreshFaskesCombos() {
        cmbFaskesAsal.removeAllItems();
        cmbFaskesTujuan.removeAllItems();
        cmbJalurAsal.removeAllItems();
        cmbJalurTujuan.removeAllItems();
        int n = grafFaskes.getJumlahFaskes();
        for (int i = 1; i <= n; i++) {
            String f = grafFaskes.getFaskesByNomor(i);
            cmbFaskesAsal.addItem(f);
            cmbFaskesTujuan.addItem(f);
            cmbJalurAsal.addItem(f);
            cmbJalurTujuan.addItem(f);
        }
        if (n > 1) {
            cmbFaskesTujuan.setSelectedIndex(n - 1);
            cmbJalurTujuan.setSelectedIndex(1);
        }
    }

    private void refreshGrafArea() {
        areaGraf.setText(tangkapOutput(grafFaskes::tampilDaftarFaskes));
        areaGraf.setCaretPosition(0);
    }

    private void refreshRiwayat() {
        String teks = tangkapOutput(() -> {
            riwayatAksi.tampil();
            AksiRiwayat puncak = riwayatAksi.peek();
            if (puncak != null) {
                System.out.println("  Aksi teratas (peek): " + puncak);
            }
        });
        areaRiwayat.setText(teks);
        areaRiwayat.setCaretPosition(0);
    }

    private JTextArea buatTextAreaMonospace() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setMargin(new Insets(8, 8, 8, 8));
        return area;
    }

    private String tangkapOutput(Runnable aksi) {
        PrintStream asli = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            aksi.run();
        } finally {
            System.setOut(asli);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
