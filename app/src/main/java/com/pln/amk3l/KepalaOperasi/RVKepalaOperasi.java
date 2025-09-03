package com.pln.amk3l.KepalaOperasi;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.CetakView.CetakActivity;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class RVKepalaOperasi extends RecyclerView.Adapter<RVKepalaOperasi.ViewHolder> {

    private List<ListItemKepalaOperasi> listItemKepalaOperasis;
    private Context context;
    private AsyncHttpClient client;

    public RVKepalaOperasi(List<ListItemKepalaOperasi> listItemKepalaOperasis, Context context) {
        this.listItemKepalaOperasis = listItemKepalaOperasis;
        this.context = context;
    }

    @NonNull
    @Override
    public RVKepalaOperasi.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_kepalaoperasi, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVKepalaOperasi.ViewHolder viewHolder, final int i) {
        final ListItemKepalaOperasi listItemKepalaOperasi = listItemKepalaOperasis.get(i);

        viewHolder.tvNoPraktik.setText(listItemKepalaOperasi.getNo_prak());
        viewHolder.tvMateri.setText(listItemKepalaOperasi.getMateri());
        viewHolder.tvPraktikum.setText(listItemKepalaOperasi.getPraktikum());
        viewHolder.tvKelas.setText(listItemKepalaOperasi.getKelas());
        viewHolder.tvLokasi.setText(listItemKepalaOperasi.getLokasi());
        viewHolder.tvWaktu.setText(listItemKepalaOperasi.getWaktu());
        viewHolder.tvNamaKO.setText(listItemKepalaOperasi.getKepala_operasi());
        viewHolder.tvNamaPP.setText(listItemKepalaOperasi.getPengawas_pekerjaan());
        viewHolder.tvNamaPK3.setText(listItemKepalaOperasi.getPengawas_k3());

        viewHolder.bCetak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlpdf = listItemKepalaOperasi.getCetak();
                String nodok = listItemKepalaOperasi.getNo_prak();

                Intent toCetak = new Intent(context, CetakActivity.class);
                toCetak.putExtra("pdfcetak", urlpdf);
                toCetak.putExtra("no_dok", nodok);
                context.startActivity(toCetak);
//                Toast.makeText(context, urlpdf, Toast.LENGTH_SHORT).show();
            }
        });

        viewHolder.bSetuju.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(context, "Setuju", Toast.LENGTH_SHORT).show();

                final String idpraktik = listItemKepalaOperasi.getId();
//                String noprak = listItemKepalaOperasi.getNo_prak();
//                String nama_ko = listItemKepalaOperasi.getKepala_operasi();
//                String nama_pp = listItemKepalaOperasi.getPengawas_pekerjaan();
//                String namaa_pk3 = listItemKepalaOperasi.getPengawas_k3();
//
//                popupDetail(idpraktik, i, noprak, nama_ko, nama_pp, namaa_pk3, context);

                new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                        .setTitleText("Apakah anda yakin?")
                        .setContentText("Data akan anda approve?")
                        .setConfirmText("Ya!")
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                                approevKepalaOperasi(idpraktik, i);
                            }
                        })
                        .setCancelButton("Batal", new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                            }
                        })
                        .show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemKepalaOperasis.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public Button bCetak, bSetuju;
        public TextView tvNoPraktik, tvMateri, tvPraktikum, tvKelas, tvLokasi, tvWaktu, tvNamaKO, tvNamaPP, tvNamaPK3;

        public ViewHolder(View itemView){
            super(itemView);

            tvNoPraktik = itemView.findViewById(R.id.nopraktek);
            tvMateri = itemView.findViewById(R.id.tvmateri);
            tvPraktikum = itemView.findViewById(R.id.tvpraktikum);
            tvKelas = itemView.findViewById(R.id.tvkelas);
            tvLokasi = itemView.findViewById(R.id.tvlokasi);
            tvWaktu = itemView.findViewById(R.id.tvwaktu);
            tvNamaKO = itemView.findViewById(R.id.tvNamaKO);
            tvNamaPP = itemView.findViewById(R.id.tvNamaPP);
            tvNamaPK3 = itemView.findViewById(R.id.tvNamaPK3);

            bCetak = itemView.findViewById(R.id.btnCetak);
            bSetuju = itemView.findViewById(R.id.btnConfirm);
        }
    }

    private void popupDetail(final String id_praktikum, final int posisi, String no_praktikum, String namako, String namapp, String namapk3, Context ctx){
        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        dialog.setContentView(R.layout.detail_data_kepalaoperasi);
        dialog.setCanceledOnTouchOutside(true);
        dialog.setTitle("Detail : " + no_praktikum);

        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();
        wlp.gravity = Gravity.CENTER;
        wlp.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        wlp.width = WindowManager.LayoutParams.MATCH_PARENT;
        window.setAttributes(wlp);

        dialog.show();

        TextView tNoPraktek = dialog.findViewById(R.id.tvNoPraktek);
        tNoPraktek.setText(no_praktikum);
        TextView tNamaKo = dialog.findViewById(R.id.namakepalaoperasi);
        tNamaKo.setText(namako);
        TextView tNamaPP = dialog.findViewById(R.id.namapengawaspekerjaan);
        tNamaPP.setText(namapp);
        TextView tNamaPK3 = dialog.findViewById(R.id.namapengawask3);
        tNamaPK3.setText(namapk3);

        Button bApprove = dialog.findViewById(R.id.btnApprove);
        bApprove.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                approevKepalaOperasi(id_praktikum, posisi);
                dialog.dismiss();
            }
        });

        Button bClose = dialog.findViewById(R.id.btnClose);
        bClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

    }

    private void approevKepalaOperasi(String idpraktikum, final int posisine){
        final ProgressDialog loading = new ProgressDialog(context);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(context, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", idpraktikum);

        client = new AsyncHttpClient();
        client.post(context, URLConstant.approveKO, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("approveGagal", statusCode + " " + throwable.getMessage());
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("approveSukses", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int status = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if(status == 1){
                        //sukses
                        Toasty.success(context, pesane, Toast.LENGTH_SHORT).show();
                        listItemKepalaOperasis.remove(posisine);
                        notifyDataSetChanged();
                    } else {
                        //gagal
                        Toasty.error(context, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }
}
