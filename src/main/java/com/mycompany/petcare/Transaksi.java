package com.mycompany.petcare;

import jakarta.persistence.*;

@Entity
@Table(name = "transaksi")
public class Transaksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_transaksi")
    private int idTransaksi;

    @Column(name = "nama_hewan")
    private String namaHewan;

    @Column(name = "jenis_hewan")
    private String jenisHewan;

    @Column(name = "catatan_khusus")
    private String catatanKhusus;

    @Column(name = "jenis_layanan")
    private String jenisLayanan;

    @Column(name = "detail_layanan")
    private String detailLayanan;

    @Column(name = "total_biaya")
    private double totalBiaya;

    @Column(name = "metode_pembayaran")
    private String metodePembayaran;

    @Column(name = "tanggal_jadwal", nullable = false)
    private String tanggalJadwal;

    @Column(name = "jam_jadwal", nullable = false)
    private String jamJadwal;

    @Column(name = "username", nullable = false)
    private String username;

    public Transaksi() {
    }

    public Transaksi(String username, String namaHewan, String jenisHewan, String catatanKhusus,
            String jenisLayanan, String detailLayanan, double totalBiaya,
            String metodePembayaran, String tanggalJadwal, String jamJadwal) {
        this.username = username;
        this.namaHewan = namaHewan;
        this.jenisHewan = jenisHewan;
        this.catatanKhusus = catatanKhusus;
        this.jenisLayanan = jenisLayanan;
        this.detailLayanan = detailLayanan;
        this.totalBiaya = totalBiaya;
        this.metodePembayaran = metodePembayaran;
        this.tanggalJadwal = tanggalJadwal;
        this.jamJadwal = jamJadwal;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTanggalJadwal() {
        return tanggalJadwal;
    }

    public void setTanggalJadwal(String tanggalJadwal) {
        this.tanggalJadwal = tanggalJadwal;
    }

    public String getJamJadwal() {
        return jamJadwal;
    }

    public void setJamJadwal(String jamJadwal) {
        this.jamJadwal = jamJadwal;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public String getNamaHewan() {
        return namaHewan;
    }

    public String getJenisHewan() {
        return jenisHewan;
    }

    public String getCatatanKhusus() {
        return catatanKhusus;
    }

    public String getJenisLayanan() {
        return jenisLayanan;
    }

    public String getDetailLayanan() {
        return detailLayanan;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }
}
