package com.pln.amk3l.ApprovalPelaksanaInspeksi;

public class ListItemAppPelaksInspeksi {

    private String id;
    private String nama;
    private String verified;

    public ListItemAppPelaksInspeksi(String id, String nama, String verified) {
        this.id = id;
        this.nama = nama;
        this.verified = verified;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getVerified() {
        return verified;
    }
}
