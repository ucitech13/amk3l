package com.pln.amk3l.PejabatPelaksanaK3L;

public class ListItemLaporan {
    private String id;
    private String no_dok;
    private String status;
    private String laporan;
    private String kategori;
    private String files;
    private String keterangan;
    private String waktu_lapor;
    private String cetak;

    public ListItemLaporan(String id, String no_dok, String status, String laporan, String kategori, String files, String keterangan,
                           String waktu_lapor, String cetak) {
        this.id = id;
        this.no_dok = no_dok;
        this.status = status;
        this.laporan = laporan;
        this.kategori = kategori;
        this.files = files;
        this.keterangan = keterangan;
        this.waktu_lapor = waktu_lapor;
        this.cetak = cetak;
    }

    public String getId() {
        return id;
    }

    public String getNo_dok() {
        return no_dok;
    }

    public String getStatus() {
        return status;
    }

    public String getLaporan() {
        return laporan;
    }

    public String getKategori() {
        return kategori;
    }

    public String getFiles() {
        return files;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getWaktu_lapor() {
        return waktu_lapor;
    }

    public String getCetak() {
        return cetak;
    }
}
