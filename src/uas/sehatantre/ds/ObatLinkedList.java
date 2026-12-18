package uas.sehatantre.ds;

import uas.sehatantre.model.Obat;

/**
 * Implementasi Single Linked List non-circular dari nol untuk mengelola data obat (P10)
 * beserta method rekursif untuk menghitung obat dengan stok menipis (P09).
 */
public class ObatLinkedList {

    private static class Node {
        Obat data;
        Node next;

        Node(Obat data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public ObatLinkedList() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Menyisipkan obat baru di bagian depan linked list.
     *
     * @return false jika kode obat null/kosong atau sudah terdaftar
     */
    public boolean insertDepan(Obat obat) {
        if (obat == null || obat.getKodeObat() == null || obat.getKodeObat().isBlank()) {
            return false;
        }
        if (cari(obat.getKodeObat()) != null) {
            return false;
        }
        Node baru = new Node(obat);
        baru.next = head;
        head = baru;
        size++;
        return true;
    }

    /**
     * Menyisipkan obat baru di bagian belakang linked list.
     *
     * @return false jika kode obat null/kosong atau sudah terdaftar
     */
    public boolean insertBelakang(Obat obat) {
        if (obat == null || obat.getKodeObat() == null || obat.getKodeObat().isBlank()) {
            return false;
        }
        if (cari(obat.getKodeObat()) != null) {
            return false;
        }
        Node baru = new Node(obat);
        if (head == null) {
            head = baru;
        } else {
            Node curr = head;
            while (curr.next != null) {
                curr = curr.next;
            }
            curr.next = baru;
        }
        size++;
        return true;
    }

    /**
     * Menghapus data obat berdasarkan kode obat.
     *
     * @return true jika obat ditemukan dan berhasil dihapus
     */
    public boolean hapus(String kodeObat) {
        if (head == null || kodeObat == null) {
            return false;
        }
        if (head.data.getKodeObat().equalsIgnoreCase(kodeObat.trim())) {
            head = head.next;
            size--;
            return true;
        }
        Node prev = head;
        Node curr = head.next;
        while (curr != null) {
            if (curr.data.getKodeObat().equalsIgnoreCase(kodeObat.trim())) {
                prev.next = curr.next;
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    /**
     * Mencari obat berdasarkan kode obat.
     */
    public Obat cari(String kodeObat) {
        if (kodeObat == null) {
            return null;
        }
        Node curr = head;
        while (curr != null) {
            if (curr.data.getKodeObat().equalsIgnoreCase(kodeObat.trim())) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    /**
     * Menampilkan seluruh daftar obat dari head hingga tail.
     */
    public void tampil() {
        if (head == null) {
            System.out.println("  [Info] Daftar obat masih kosong.");
            return;
        }
        System.out.println("  Daftar Inventaris Obat (" + size + " item):");
        System.out.println("  --------------------------------------------------------------------------------");
        Node curr = head;
        int no = 1;
        while (curr != null) {
            System.out.printf("  %2d. %s%n", no++, curr.data);
            curr = curr.next;
        }
        System.out.println("  --------------------------------------------------------------------------------");
    }

    /**
     * P09 (Rekursi): Menghitung jumlah jenis obat yang memiliki stok <= batas secara rekursif.
     */
    public int hitungStokMenipisRekursif(int batas) {
        return hitungStokMenipisRekursifHelper(head, batas);
    }

    private int hitungStokMenipisRekursifHelper(Node node, int batas) {
        // Base case: mencapai akhir linked list
        if (node == null) {
            return 0;
        }
        int cocok = (node.data.getStok() <= batas) ? 1 : 0;
        return cocok + hitungStokMenipisRekursifHelper(node.next, batas);
    }

    /**
     * Mengembalikan seluruh data obat dalam bentuk array untuk ekspor CSV.
     */
    public Obat[] toArray() {
        Obat[] hasil = new Obat[size];
        Node curr = head;
        int idx = 0;
        while (curr != null) {
            hasil[idx++] = curr.data;
            curr = curr.next;
        }
        return hasil;
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }
}
