package keuanganpribadi;

public class Transaction {
    private String tanggal;
    private String deskripsi;
    private double jumlah;

    public Transaction(String tanggal, String deskripsi, double jumlah) {
        this.tanggal = tanggal;
        this.deskripsi = deskripsi;
        this.jumlah = jumlah;
    }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }

    @Override
    public String toString() {
        return String.format("%s — %s — Rp %, .2f", tanggal, deskripsi, jumlah).replaceAll(", ", ",");
    }
}
