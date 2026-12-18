package uas.sehatantre.model;

/**
 * Merepresentasikan data dokter jaga di Puskesmas SehatAntre.
 */
public class Dokter {
    private String idDokter;
    private String nama;
    private String spesialisasi;
    private String poli;

    public Dokter(String idDokter, String nama, String spesialisasi, String poli) {
        this.idDokter = idDokter;
        this.nama = nama;
        this.spesialisasi = spesialisasi;
        this.poli = poli;
    }

    public String getIdDokter() {
        return idDokter;
    }

    public void setIdDokter(String idDokter) {
        this.idDokter = idDokter;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public String getPoli() {
        return poli;
    }

    public void setPoli(String poli) {
        this.poli = poli;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-22s | %-18s | %s",
                idDokter, nama, spesialisasi, poli);
    }
}
