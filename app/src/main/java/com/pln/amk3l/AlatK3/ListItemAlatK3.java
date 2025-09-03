package com.pln.amk3l.AlatK3;

public class ListItemAlatK3 {
    private String id;
    private String nama;
    private String jumlah;
    private String satuan;
    private String verifiedsebelum;
    private String verifiedsesudah;

    public ListItemAlatK3(String id, String nama, String jumlah, String satuan, String verifiedsebelum, String verifiedsesudah) {
        this.id = id;
        this.nama = nama;
        this.jumlah = jumlah;
        this.satuan = satuan;
        this.verifiedsebelum = verifiedsebelum;
        this.verifiedsesudah = verifiedsesudah;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getJumlah() {
        return jumlah;
    }

    public String getSatuan() {
        return satuan;
    }

    public String getVerifiedsebelum() {
        return verifiedsebelum;
    }

    public String getVerifiedsesudah() {
        return verifiedsesudah;
    }
}
