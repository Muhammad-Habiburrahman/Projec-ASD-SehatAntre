package uas.sehatantre.ds;

import uas.sehatantre.model.Dokter;

/**
 * Implementasi Circular Linked List dari nol untuk rotasi giliran dokter jaga (P11).
 */
public class DokterCircularList {

    private static class Node {
        Dokter data;
        Node next;

        Node(Dokter data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private Node current;
    private int size;

    public DokterCircularList() {
        this.head = null;
        this.tail = null;
        this.current = null;
        this.size = 0;
    }

    /**
     * Menambahkan dokter baru ke dalam circular linked list.
     *
     * @return false jika data tidak valid atau ID dokter sudah terdaftar
     */
    public boolean insert(Dokter dokter) {
        if (dokter == null || dokter.getIdDokter() == null || dokter.getIdDokter().isBlank()) {
            return false;
        }
        if (cari(dokter.getIdDokter()) != null) {
            return false;
        }

        Node baru = new Node(dokter);
        if (head == null) {
            head = baru;
            tail = baru;
            baru.next = head;
            current = head;
        } else {
            tail.next = baru;
            tail = baru;
            tail.next = head;
        }
        size++;
        return true;
    }

    /**
     * Menghapus dokter berdasarkan ID dokter dari circular linked list.
     */
    public boolean hapus(String idDokter) {
        if (head == null || idDokter == null) {
            return false;
        }

        String target = idDokter.trim();

        // Kasus hanya ada 1 node
        if (head == tail) {
            if (head.data.getIdDokter().equalsIgnoreCase(target)) {
                head = null;
                tail = null;
                current = null;
                size = 0;
                return true;
            }
            return false;
        }

        Node prev = tail;
        Node curr = head;
        for (int i = 0; i < size; i++) {
            if (curr.data.getIdDokter().equalsIgnoreCase(target)) {
                if (curr == head) {
                    head = head.next;
                    tail.next = head;
                } else if (curr == tail) {
                    tail = prev;
                    tail.next = head;
                } else {
                    prev.next = curr.next;
                }

                if (current == curr) {
                    current = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    /**
     * Memutar pointer giliran dokter ke dokter berikutnya dalam lingkaran.
     *
     * @return dokter yang mendapat giliran berikutnya, atau null jika daftar kosong
     */
    public Dokter putarBerikutnya() {
        if (current == null) {
            return null;
        }
        current = current.next;
        return current.data;
    }

    /**
     * Mengambil dokter yang sedang bertugas saat ini tanpa memutar giliran.
     */
    public Dokter getDokterAktif() {
        return (current != null) ? current.data : null;
    }

    /**
     * Mencari dokter berdasarkan ID.
     */
    public Dokter cari(String idDokter) {
        if (head == null || idDokter == null) {
            return null;
        }
        Node curr = head;
        for (int i = 0; i < size; i++) {
            if (curr.data.getIdDokter().equalsIgnoreCase(idDokter.trim())) {
                return curr.data;
            }
            curr = curr.next;
        }
        return null;
    }

    /**
     * Menampilkan seluruh dokter jaga beserta penanda dokter yang sedang aktif.
     */
    public void tampil() {
        if (head == null) {
            System.out.println("  [Info] Daftar dokter jaga masih kosong.");
            return;
        }
        System.out.println("  Daftar Giliran Dokter Jaga (" + size + " dokter):");
        System.out.println("  --------------------------------------------------------------------------------");
        Node curr = head;
        int no = 1;
        do {
            String penanda = (curr == current) ? " <-- [GILIRAN AKTIF]" : "";
            System.out.printf("  %2d. %s%s%n", no++, curr.data, penanda);
            curr = curr.next;
        } while (curr != head);
        System.out.println("  --------------------------------------------------------------------------------");
    }

    public int getSize() {
        return size;
    }

    public boolean isEmpty() {
        return head == null;
    }
}
