package com.pln.amk3l.KepalaOperasi;

public class ListItemKepalaOperasi {

    private String id;
    private String no_prak;
    private String materi;
    private String praktikum;
    private String kelas;
    private String lokasi;
    private String waktu;
    private String cetak;
    private String kepala_operasi;
    private String pengawas_pekerjaan;
    private String pengawas_k3;
    private String verif_ko;
    private String verif_pp;
    private String verif_pk3;

    public ListItemKepalaOperasi(String id, String no_prak, String materi, String praktikum, String kelas, String lokasi, String waktu,
                                 String cetak, String kepala_operasi, String pengawas_pekerjaan, String pengawas_k3, String verif_ko,
                                 String verif_pp, String verif_pk3) {
        this.id = id;
        this.no_prak = no_prak;
        this.materi = materi;
        this.praktikum = praktikum;
        this.kelas = kelas;
        this.lokasi = lokasi;
        this.waktu = waktu;
        this.cetak = cetak;
        this.kepala_operasi = kepala_operasi;
        this.pengawas_pekerjaan = pengawas_pekerjaan;
        this.pengawas_k3 = pengawas_k3;
        this.verif_ko = verif_ko;
        this.verif_pp = verif_pp;
        this.verif_pk3 = verif_pk3;
    }

    public String getId() {
        return id;
    }

    public String getNo_prak() {
        return no_prak;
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

    public String getWaktu() {
        return waktu;
    }

    public String getCetak() {
        return cetak;
    }

    public String getKepala_operasi() {
        return kepala_operasi;
    }

    public String getPengawas_pekerjaan() {
        return pengawas_pekerjaan;
    }

    public String getPengawas_k3() {
        return pengawas_k3;
    }

    public String getVerif_ko() {
        return verif_ko;
    }

    public String getVerif_pp() {
        return verif_pp;
    }

    public String getVerif_pk3() {
        return verif_pk3;
    }
}
