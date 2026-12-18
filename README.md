# SehatAntre — Sistem Manajemen Antrean, Rekam Medis, dan Rujukan Puskesmas

Proyek aplikasi konsol Java 17+ untuk memenuhi Tugas UAS PjBL Struktur Data bertema **SDGs 3 (Kehidupan Sehat dan Sejahtera)**.

Seluruh struktur data inti (P09–P15) diimplementasikan secara mandiri dari nol (*from scratch*) tanpa menggunakan `java.util.LinkedList`, `Stack`, `ArrayDeque`, atau `TreeMap`.

## Fitur & Pemetaan Struktur Data

| Topik | Kelas | Implementasi & Operasi Utama |
| :--- | :--- | :--- |
| **P09 (Rekursi)** | `ObatLinkedList`, `RekamMedisBST` | `hitungStokMenipisRekursif(batas)`, `hitungPasienKelompokUmur(minUmur, maxUmur)` |
| **P10 (Single Linked List)** | `ObatLinkedList` | `insertDepan`, `insertBelakang`, `hapus`, `cari`, `tampil` |
| **P11 (Circular Linked List)** | `DokterCircularList` | `insert`, `hapus`, `putarBerikutnya`, `tampil` |
| **P12 (Stack Array)** | `RiwayatStack` | `push`, `pop`, `peek`, `isEmpty`, `isFull`, `clear` (untuk Undo aksi) |
| **P13 (Circular Array Queue)** | `AntreanQueue` | `enqueue`, `dequeue`, `isEmpty`, `isFull`, `clear`, `print` |
| **P14 (Binary Search Tree)** | `RekamMedisBST` | `insert`, `search`, `inorder`, `preorder`, `postorder`, `getMin`, `getMax` |
| **P15 (Graf Berbobot)** | `FaskesGraf` | Adjacency List (`ArrayList`), `tambahFaskes`, `tambahJalur`, `tampilDaftarFaskes`, `bfs`, `dijkstra` |
| **Pengayaan (1 Fitur)** | `CsvManager` | Simpan/ekspor data obat ke `data_obat.csv` dan data pasien (inorder BST) ke `data_pasien.csv` |

## Analisis Kompleksitas (Big-O)

| Operasi Utama | Struktur Data | Kompleksitas Waktu | Catatan |
| :--- | :--- | :--- | :--- |
| Tambah obat depan / belakang | `ObatLinkedList` (SLL) | `O(1)` depan / `O(n)` belakang | Setelah cek duplikat `O(n)` |
| Hitung stok menipis rekursif | `ObatLinkedList` | `O(n)` | Mengunjungi tiap node tepat 1 kali |
| Putar giliran dokter | `DokterCircularList` | `O(1)` | Menggeser pointer `current = current.next` |
| Push / Pop / Peek / Clear riwayat | `RiwayatStack` (Array) | `O(1)` push/pop/peek, `O(n)` clear | Menggunakan array statis berkapasitas tetap |
| Enqueue / Dequeue antrean | `AntreanQueue` (Circular Array) | `O(1)` | Indeks melingkar `(idx + 1) % capacity` |
| Cari / Sisip pasien | `RekamMedisBST` | `O(log n)` rata-rata, `O(n)` terburuk | Seimbang karena data awal disisipkan acak |
| Traversal & hitung kelompok umur | `RekamMedisBST` | `O(n)` | Mengunjungi seluruh simpul BST |
| Penelusuran graf (BFS) | `FaskesGraf` | `O(V + E)` | Adjacency list dengan queue array |
| Rute rujukan tercepat (Dijkstra) | `FaskesGraf` | `O((V + E) log V)` | Menggunakan `PriorityQueue` |

## Struktur Folder

```text
src/
└── uas/
    └── sehatantre/
        ├── Main.java
        ├── model/
        │   ├── AksiRiwayat.java
        │   ├── Dokter.java
        │   ├── Obat.java
        │   └── Pasien.java
        ├── ds/
        │   ├── AntreanQueue.java
        │   ├── DokterCircularList.java
        │   ├── FaskesGraf.java
        │   ├── ObatLinkedList.java
        │   ├── RekamMedisBST.java
        │   └── RiwayatStack.java
        └── util/
            └── CsvManager.java
```

## Cara Compile dan Run (Terminal)

Pastikan JDK 17 atau lebih baru telah terpasang.

### Windows (PowerShell / CMD)

```powershell
# 1. Buat folder output kompilasi (bin) dan kompilasi seluruh file .java
mkdir -Force bin
javac --release 17 -encoding UTF-8 -d bin (Get-ChildItem -Path src -Filter *.java -Recurse | ForEach-Object { $_.FullName })

# 2. Jalankan aplikasi
java -cp bin uas.sehatantre.Main
```

Atau menggunakan CMD:

```cmd
mkdir bin
dir /s /B src\*.java > sources.txt
javac --release 17 -encoding UTF-8 -d bin @sources.txt
java -cp bin uas.sehatantre.Main
```

### Linux / macOS

```bash
mkdir -p bin
javac --release 17 -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin uas.sehatantre.Main
```

## Data Awal Otomatis

Saat program dijalankan, sistem otomatis memuat:
- **20 data pasien** (`RM001`–`RM020`) yang disisipkan tidak berurutan agar BST tetap seimbang.
- **5 pasien awal dalam antrean** (`RM010`, `RM005`, `RM003`, `RM011`, `RM018`) beserta **5 riwayat aksi awal** pada stack agar fitur antrean, panggilan dokter, dan undo langsung siap diuji.
- **5 data obat** inventaris farmasi Puskesmas.
- **3 data dokter jaga** dalam rotasi melingkar.
- **8 simpul fasilitas kesehatan** dengan **12 jalur rujukan dua arah** berbobot waktu tempuh (menit).
