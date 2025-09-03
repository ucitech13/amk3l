package com.pln.amk3l.RekapInspeksiK3L;

public class ListItemRekapInspeksi {

    private String id;
    private String no_dok;
    private String status_verif_inspeksi;
    private String waktu_inspeksi;
    private String pelaksana;
    private String materi;
    private String praktikum;
    private String kelas;
    private String lokasi;
    private String cetak;

    public ListItemRekapInspeksi(String id, String no_dok, String status_verif_inspeksi, String waktu_inspeksi, String pelaksana,
                                 String materi, String praktikum, String kelas, String lokasi, String cetak) {
        this.id = id;
        this.no_dok = no_dok;
        this.status_verif_inspeksi = status_verif_inspeksi;
        this.waktu_inspeksi = waktu_inspeksi;
        this.pelaksana = pelaksana;
        this.materi = materi;
        this.praktikum = praktikum;
        this.kelas = kelas;
        this.lokasi = lokasi;
        this.cetak = cetak;
    }

    public String getId() {
        return id;
    }

    public String getNo_dok() {
        return no_dok;
    }

    public String getStatus_verif_inspeksi() {
        return status_verif_inspeksi;
    }

    public String getWaktu_inspeksi() {
        return waktu_inspeksi;
    }

    public String getPelaksana() {
        return pelaksana;
    }

    public String getMateri() {
        return materi;
    }

    public String getPraktikum() {
        return praktikum;
    }

    public String getKelas() {
        return kelas;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getCetak() {
        return cetak;
    }
}
