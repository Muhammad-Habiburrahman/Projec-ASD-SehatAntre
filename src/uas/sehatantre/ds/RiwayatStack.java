package uas.sehatantre.ds;

import uas.sehatantre.model.AksiRiwayat;

/**
 * Implementasi Stack berbasis array dari nol untuk menyimpan riwayat aksi
 * guna mendukung fitur Undo (P12).
 */
public class RiwayatStack {
    private final AksiRiwayat[] data;
    private int top;
    private final int capacity;

    public RiwayatStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas stack harus lebih dari 0.");
        }
        this.capacity = capacity;
        this.data = new AksiRiwayat[capacity];
        this.top = -1;
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public boolean isFull() {
        return top == capacity - 1;
    }

    /**
     * Menambahkan riwayat aksi ke puncak stack.
     *
     * @return false jika stack penuh
     */
    public boolean push(AksiRiwayat aksi) {
        if (aksi == null || isFull()) {
            return false;
        }
        data[++top] = aksi;
        return true;
    }

    /**
     * Mengambil dan menghapus aksi terakhir dari puncak stack.
     *
     * @return null jika stack kosong
     */
    public AksiRiwayat pop() {
        if (isEmpty()) {
            return null;
        }
        AksiRiwayat item = data[top];
        data[top--] = null;
        return item;
    }

    /**
     * Melihat aksi terakhir di puncak stack tanpa menghapusnya.
     *
     * @return null jika stack kosong
     */
    public AksiRiwayat peek() {
        if (isEmpty()) {
            return null;
        }
        return data[top];
    }

    /**
     * Mengosongkan seluruh riwayat aksi pada stack.
     */
    public void clear() {
        for (int i = 0; i <= top; i++) {
            data[i] = null;
        }
        top = -1;
    }

    /**
     * Menampilkan isi stack riwayat dari aksi terbaru ke terlama.
     */
    public void tampil() {
        if (isEmpty()) {
            System.out.println("  [Info] Riwayat aksi masih kosong.");
            return;
        }
        System.out.println("  Riwayat Aksi (Terbaru -> Terlama, " + (top + 1) + "/" + capacity + "):");
        System.out.println("  --------------------------------------------------------------------------------");
        for (int i = top; i >= 0; i--) {
            String penanda = (i == top) ? " [TOP]" : "";
            System.out.printf("  %2d. %s%s%n", (top - i + 1), data[i], penanda);
        }
        System.out.println("  --------------------------------------------------------------------------------");
    }

    public int getSize() {
        return top + 1;
    }

    public int getCapacity() {
        return capacity;
    }
}
