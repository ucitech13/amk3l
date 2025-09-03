package com.pln.amk3l.Peserta;

public class ListItemPeserta {
    private String id;
    private String nama;
    private String nip;
    private String tensi;
    private String suhu_tubuh;

    public ListItemPeserta(String id, String nama, String nip, String tensi, String suhu_tubuh) {
        this.id = id;
        this.nama = nama;
        this.nip = nip;
        this.tensi = tensi;
        this.suhu_tubuh = suhu_tubuh;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNip() {
        return nip;
    }

    public String getTensi() {
        return tensi;
    }

    public String getSuhu_tubuh() {
        return suhu_tubuh;
    }
}
