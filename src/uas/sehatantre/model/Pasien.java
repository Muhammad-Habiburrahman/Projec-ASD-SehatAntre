package uas.sehatantre.model;

/**
 * Merepresentasikan data pasien dan rekam medis di Puskesmas SehatAntre.
 */
public class Pasien {
    private String noRm;
    private String nama;
    private int umur;
    private String keluhan;
    private String alamat;

    public Pasien(String noRm, String nama, int umur, String keluhan, String alamat) {
        this.noRm = noRm;
        this.nama = nama;
        this.umur = umur;
        this.keluhan = keluhan;
        this.alamat = alamat;
    }

    public String getNoRm() {
        return noRm;
    }

    public void setNoRm(String noRm) {
        this.noRm = noRm;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getUmur() {
        return umur;
    }

    public void setUmur(int umur) {
        this.umur = umur;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-20s | Umur: %2d th | Keluhan: %-22s | Alamat: %s",
                noRm, nama, umur, keluhan, alamat);
    }
}
