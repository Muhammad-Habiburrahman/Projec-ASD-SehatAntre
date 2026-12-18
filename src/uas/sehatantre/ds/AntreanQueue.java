package uas.sehatantre.ds;

import uas.sehatantre.model.Pasien;

/**
 * Implementasi Queue berbasis circular array dari nol untuk antrean pasien Puskesmas (P13).
 */
public class AntreanQueue {
    private final Pasien[] data;
    private int front;
    private int rear;
    private int size;
    private final int capacity;

    public AntreanQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas antrean harus lebih dari 0.");
        }
        this.capacity = capacity;
        this.data = new Pasien[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == capacity;
    }

    /**
     * Menambahkan pasien ke bagian belakang antrean (circular array).
     *
     * @return false jika antrean penuh atau pasien null
     */
    public boolean enqueue(Pasien pasien) {
        if (pasien == null || isFull()) {
            return false;
        }
        rear = (rear + 1) % capacity;
        data[rear] = pasien;
        size++;
        return true;
    }

    /**
     * Memanggil dan mengeluarkan pasien terdepan dari antrean.
     *
     * @return null jika antrean kosong
     */
    public Pasien dequeue() {
        if (isEmpty()) {
            return null;
        }
        Pasien pasienDepan = data[front];
        data[front] = null;
        front = (front + 1) % capacity;
        size--;
        if (size == 0) {
            front = 0;
            rear = -1;
        }
        return pasienDepan;
    }

    /**
     * Mengosongkan seluruh antrean.
     */
    public void clear() {
        for (int i = 0; i < capacity; i++) {
            data[i] = null;
        }
        front = 0;
        rear = -1;
        size = 0;
    }

    /**
     * Menampilkan daftar pasien yang sedang menunggu dalam antrean dari depan ke belakang.
     */
    public void print() {
        if (isEmpty()) {
            System.out.println("  [Info] Antrean pasien saat ini kosong.");
            return;
        }
        System.out.println("  Daftar Antrean Pasien (" + size + "/" + capacity + " slot terisi):");
        System.out.println("  --------------------------------------------------------------------------------");
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            String keterangan = (i == 0) ? " <-- [BERIKUTNYA DIPANGGIL]" : "";
            System.out.printf("  Antrean #%d: %s%s%n", (i + 1), data[idx], keterangan);
        }
        System.out.println("  --------------------------------------------------------------------------------");
    }

    /**
     * Mengecek apakah pasien dengan nomor rekam medis tertentu sudah berada di dalam antrean.
     */
    public boolean contains(String noRm) {
        if (noRm == null || isEmpty()) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            if (data[idx].getNoRm().equalsIgnoreCase(noRm.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Menghapus pasien tertentu dari antrean berdasarkan nomor RM (digunakan untuk fitur Undo).
     */
    public boolean hapusByNoRm(String noRm) {
        if (noRm == null || isEmpty()) {
            return false;
        }
        int posisiDitemukan = -1;
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            if (data[idx].getNoRm().equalsIgnoreCase(noRm.trim())) {
                posisiDitemukan = i;
                break;
            }
        }
        if (posisiDitemukan == -1) {
            return false;
        }

        // Geser elemen setelah posisi yang dihapus ke depan
        for (int i = posisiDitemukan; i < size - 1; i++) {
            int currIdx = (front + i) % capacity;
            int nextIdx = (front + i + 1) % capacity;
            data[currIdx] = data[nextIdx];
        }
        int lastIdx = (front + size - 1) % capacity;
        data[lastIdx] = null;
        size--;
        if (size == 0) {
            front = 0;
            rear = -1;
        } else {
            rear = (front + size - 1) % capacity;
        }
        return true;
    }

    public Pasien peek() {
        return isEmpty() ? null : data[front];
    }

    public int getSize() {
        return size;
    }

    public int getCapacity() {
        return capacity;
    }
}
