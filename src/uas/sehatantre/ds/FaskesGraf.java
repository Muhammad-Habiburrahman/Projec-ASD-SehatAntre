package uas.sehatantre.ds;

import java.util.ArrayList;
import java.util.PriorityQueue;

/**
 * Implementasi Graf Berbobot Tak Berarah menggunakan Adjacency List (ArrayList)
 * untuk jaringan rujukan fasilitas kesehatan (P15).
 * BFS menggunakan queue array internal (tanpa LinkedList/ArrayDeque),
 * sedangkan Dijkstra menggunakan PriorityQueue sesuai ketentuan.
 */
public class FaskesGraf {

    private static class Edge {
        int tujuanIndex;
        int waktuMenit;

        Edge(int tujuanIndex, int waktuMenit) {
            this.tujuanIndex = tujuanIndex;
            this.waktuMenit = waktuMenit;
        }
    }

    private static class DijkstraNode implements Comparable<DijkstraNode> {
        int faskesIndex;
        int jarakMenit;

        DijkstraNode(int faskesIndex, int jarakMenit) {
            this.faskesIndex = faskesIndex;
            this.jarakMenit = jarakMenit;
        }

        @Override
        public int compareTo(DijkstraNode other) {
            return Integer.compare(this.jarakMenit, other.jarakMenit);
        }
    }

    private final ArrayList<String> daftarFaskes;
    private final ArrayList<ArrayList<Edge>> adjacencyList;

    public FaskesGraf() {
        this.daftarFaskes = new ArrayList<>();
        this.adjacencyList = new ArrayList<>();
    }

    /**
     * Menambahkan simpul faskes baru ke dalam graf.
     *
     * @return false jika nama kosong atau sudah terdaftar
     */
    public boolean tambahFaskes(String namaFaskes) {
        if (namaFaskes == null || namaFaskes.isBlank()) {
            return false;
        }
        String bersih = namaFaskes.trim();
        if (cariIndex(bersih) != -1) {
            return false;
        }
        daftarFaskes.add(bersih);
        adjacencyList.add(new ArrayList<>());
        return true;
    }

    /**
     * Menambahkan jalur rujukan dua arah dengan bobot waktu tempuh (menit).
     *
     * @return false jika salah satu faskes tidak ditemukan, sama, bobot <= 0, atau jalur sudah ada
     */
    public boolean tambahJalur(String asal, String tujuan, int waktuMenit) {
        int idxAsal = cariIndex(asal);
        int idxTujuan = cariIndex(tujuan);
        if (idxAsal == -1 || idxTujuan == -1 || idxAsal == idxTujuan || waktuMenit <= 0) {
            return false;
        }
        // Cegah duplikasi sisi antara dua simpul yang sama
        for (Edge e : adjacencyList.get(idxAsal)) {
            if (e.tujuanIndex == idxTujuan) {
                return false;
            }
        }
        adjacencyList.get(idxAsal).add(new Edge(idxTujuan, waktuMenit));
        adjacencyList.get(idxTujuan).add(new Edge(idxAsal, waktuMenit));
        return true;
    }

    /**
     * Menampilkan daftar seluruh simpul faskes dan koneksi jalur rujukannya.
     */
    public void tampilDaftarFaskes() {
        int n = daftarFaskes.size();
        if (n == 0) {
            System.out.println("  [Info] Belum ada fasilitas kesehatan dalam graf.");
            return;
        }
        System.out.println("  Jaringan Rujukan Faskes (" + n + " simpul):");
        System.out.println("  --------------------------------------------------------------------------------");
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder();
            ArrayList<Edge> tetangga = adjacencyList.get(i);
            if (tetangga.isEmpty()) {
                sb.append("(Belum terhubung ke faskes lain)");
            } else {
                for (int j = 0; j < tetangga.size(); j++) {
                    Edge e = tetangga.get(j);
                    if (j > 0) {
                        sb.append(", ");
                    }
                    sb.append(daftarFaskes.get(e.tujuanIndex))
                      .append(" (")
                      .append(e.waktuMenit)
                      .append(" mnt)");
                }
            }
            System.out.printf("  %2d. %-26s -> %s%n", (i + 1), daftarFaskes.get(i), sb);
        }
        System.out.println("  --------------------------------------------------------------------------------");
    }

    /**
     * Penelusuran Breadth-First Search (BFS) dari faskes asal menggunakan queue array internal.
     */
    public void bfs(String faskesAsal) {
        int startIdx = cariIndex(faskesAsal);
        if (startIdx == -1) {
            System.out.println("  [Error] Faskes asal \"" + faskesAsal + "\" tidak ditemukan.");
            return;
        }

        int n = daftarFaskes.size();
        boolean[] visited = new boolean[n];
        int[] level = new int[n];
        int[] queue = new int[n];
        int front = 0;
        int rear = 0;

        visited[startIdx] = true;
        level[startIdx] = 0;
        queue[rear++] = startIdx;

        System.out.println("  Penelusuran BFS dari [" + daftarFaskes.get(startIdx) + "]:");
        System.out.println("  --------------------------------------------------------------------------------");
        int dikunjungi = 0;
        while (front < rear) {
            int curr = queue[front++];
            dikunjungi++;
            System.out.printf("  - Hop %d: %s%n", level[curr], daftarFaskes.get(curr));

            for (Edge e : adjacencyList.get(curr)) {
                if (!visited[e.tujuanIndex]) {
                    visited[e.tujuanIndex] = true;
                    level[e.tujuanIndex] = level[curr] + 1;
                    queue[rear++] = e.tujuanIndex;
                }
            }
        }

        if (dikunjungi < n) {
            System.out.println("  [Catatan] Terdapat faskes yang tidak terhubung (terisolasi) dari asal:");
            for (int i = 0; i < n; i++) {
                if (!visited[i]) {
                    System.out.println("    * " + daftarFaskes.get(i));
                }
            }
        }
        System.out.println("  --------------------------------------------------------------------------------");
    }

    /**
     * Menghitung rute rujukan tercepat (dalam menit) dari faskesAsal ke faskesTujuan
     * menggunakan algoritma Dijkstra dengan PriorityQueue.
     */
    public void dijkstra(String faskesAsal, String faskesTujuan) {
        int startIdx = cariIndex(faskesAsal);
        int endIdx = cariIndex(faskesTujuan);

        if (startIdx == -1) {
            System.out.println("  [Error] Faskes asal \"" + faskesAsal + "\" tidak ditemukan.");
            return;
        }
        if (endIdx == -1) {
            System.out.println("  [Error] Faskes tujuan \"" + faskesTujuan + "\" tidak ditemukan.");
            return;
        }
        if (startIdx == endIdx) {
            System.out.println("  [Info] Faskes asal dan tujuan sama (" + daftarFaskes.get(startIdx) + "), waktu tempuh: 0 menit.");
            return;
        }

        int n = daftarFaskes.size();
        int[] dist = new int[n];
        int[] prev = new int[n];
        boolean[] visited = new boolean[n];

        for (int i = 0; i < n; i++) {
            dist[i] = Integer.MAX_VALUE;
            prev[i] = -1;
        }
        dist[startIdx] = 0;

        PriorityQueue<DijkstraNode> pq = new PriorityQueue<>();
        pq.add(new DijkstraNode(startIdx, 0));

        while (!pq.isEmpty()) {
            DijkstraNode current = pq.poll();
            int u = current.faskesIndex;

            if (visited[u]) {
                continue;
            }
            visited[u] = true;

            if (u == endIdx) {
                break;
            }

            for (Edge edge : adjacencyList.get(u)) {
                int v = edge.tujuanIndex;
                if (!visited[v] && dist[u] != Integer.MAX_VALUE) {
                    int jarakBaru = dist[u] + edge.waktuMenit;
                    if (jarakBaru < dist[v]) {
                        dist[v] = jarakBaru;
                        prev[v] = u;
                        pq.add(new DijkstraNode(v, jarakBaru));
                    }
                }
            }
        }

        if (dist[endIdx] == Integer.MAX_VALUE) {
            System.out.println("  [Peringatan] Graf tak terhubung: Tidak ada jalur rujukan dari \""
                    + daftarFaskes.get(startIdx) + "\" ke \"" + daftarFaskes.get(endIdx) + "\".");
            return;
        }

        // Rekonstruksi jalur secara manual menggunakan array (tanpa Stack/LinkedList Java)
        int[] rute = new int[n];
        int panjangRute = 0;
        int curr = endIdx;
        while (curr != -1) {
            rute[panjangRute++] = curr;
            curr = prev[curr];
        }

        System.out.println("  Hasil Rute Rujukan Tercepat (Dijkstra):");
        System.out.println("  --------------------------------------------------------------------------------");
        StringBuilder jalurStr = new StringBuilder();
        for (int i = panjangRute - 1; i >= 0; i--) {
            jalurStr.append(daftarFaskes.get(rute[i]));
            if (i > 0) {
                int waktuSegmen = cariBobotJalur(rute[i], rute[i - 1]);
                jalurStr.append(" --(").append(waktuSegmen).append(" mnt)--> ");
            }
        }
        System.out.println("  Rute       : " + jalurStr);
        System.out.println("  Total Waktu: " + dist[endIdx] + " menit");
        System.out.println("  --------------------------------------------------------------------------------");
    }

    private int cariBobotJalur(int idxU, int idxV) {
        for (Edge e : adjacencyList.get(idxU)) {
            if (e.tujuanIndex == idxV) {
                return e.waktuMenit;
            }
        }
        return -1;
    }

    /**
     * Mengembalikan nama faskes berdasarkan nomor urut menu (1..N), atau null jika di luar rentang.
     */
    public String getFaskesByNomor(int nomor) {
        if (nomor < 1 || nomor > daftarFaskes.size()) {
            return null;
        }
        return daftarFaskes.get(nomor - 1);
    }

    public int cariIndex(String namaFaskes) {
        if (namaFaskes == null) {
            return -1;
        }
        String target = namaFaskes.trim();
        for (int i = 0; i < daftarFaskes.size(); i++) {
            if (daftarFaskes.get(i).equalsIgnoreCase(target)) {
                return i;
            }
        }
        return -1;
    }

    public int getJumlahFaskes() {
        return daftarFaskes.size();
    }
}
