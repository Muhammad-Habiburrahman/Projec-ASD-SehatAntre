package uas.sehatantre.model;

/**
 * Merepresentasikan data obat pada inventaris farmasi Puskesmas SehatAntre.
 */
public class Obat {
    private String kodeObat;
    private String namaObat;
    private String kategori;
    private int stok;
    private String satuan;

    public Obat(String kodeObat, String namaObat, String kategori, int stok, String satuan) {
        this.kodeObat = kodeObat;
        this.namaObat = namaObat;
        this.kategori = kategori;
        this.stok = stok;
        this.satuan = satuan;
    }

    public String getKodeObat() {
        return kodeObat;
    }

    public void setKodeObat(String kodeObat) {
        this.kodeObat = kodeObat;
    }

    public String getNamaObat() {
        return namaObat;
    }

    public void setNamaObat(String namaObat) {
        this.namaObat = namaObat;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | Kategori: %-14s | Stok: %3d %s",
                kodeObat, namaObat, kategori, stok, satuan);
    }
}
