package com.pln.amk3l.Data;

public class URLConstant {

    private static String url_main = "https://amk3l-pln.com/jembatan/api/";

    public static final String lapor = url_main + "lapor/add";
    public static final String login = url_main + "user/auth";
    public static final String getPeran = url_main + "user/getperan";

    public static final String getLaporan = url_main + "laporan/getlapork3l";
    public static final String approveLaporanK3L = url_main + "laporan/approve";

    public static final String getDataKO = url_main + "kepala_operasi/getdatako";
    public static final String approveKO = url_main + "kepala_operasi/approve";

    public static final String getDataPengawasPekerjaan = url_main + "pengawas_pekerjaan/getdata";
    public static final String getAlatKerja = url_main + "pengawas_pekerjaan/getalatkerja";
    public static final String getRambu = url_main + "pengawas_pekerjaan/getrambu";
    public static final String verifAlatKerja = url_main + "pengawas_pekerjaan/verialatkerja";
    public static final String approvePP = url_main + "pengawas_pekerjaan/approve";

    public static final String getDataPengawasK3 = url_main + "pengawas_k3/getdata";
    public static final String getAlatK3 = url_main + "pengawas_k3/getalatk3";
    public static final String verifAlatK3 = url_main + "pengawas_k3/verifalatk3";
    public static final String getPeserta = url_main + "pengawas_k3/getpeserta";
    public static final String updatePeserta = url_main + "pengawas_k3/updatepeserta";
    public static final String approvePK3 = url_main + "pengawas_k3/approve";

    public static final String rekapDokKerja = url_main + "preparator/getrekapdokumenkerja";
    public static final String rekapDokInspeksi = url_main + "preparator/getrekapinspeksi";
    public static final String rekapDokLaporK3 = url_main + "preparator/getrekaplapork3l";

    public static final String getDataPelaksanaInspeksi = url_main + "pelaksana_inspeksi/getdatainspeksi";
    public static final String getDataAlat = url_main + "pelaksana_inspeksi/getalatbyinspeksiid";
    public static final String veriPelaksanaInspeksi = url_main + "pelaksana_inspeksi/verifalat";

    //intent code
    public static final int INTENT_FILEMANAGER = 5000;
    public static final int INTENT_OPEN_CAMERA = 3000;
    public static final int MY_PERMISSIONS_REQUEST_LOCATION = 99;

    //session
    public static final String loginPref = "login";
}
