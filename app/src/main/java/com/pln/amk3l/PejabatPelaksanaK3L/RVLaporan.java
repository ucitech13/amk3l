package com.pln.amk3l.PejabatPelaksanaK3L;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class RVLaporan extends RecyclerView.Adapter<RVLaporan.ViewHolder> {

    private List<ListItemLaporan>listItemLaporans;
    private Context context;
    private AsyncHttpClient client;

    public RVLaporan(List<ListItemLaporan> listItemLaporans, Context context) {
        this.listItemLaporans = listItemLaporans;
        this.context = context;
    }

    @NonNull
    @Override
    public RVLaporan.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_laporan, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVLaporan.ViewHolder viewHolder, final int i) {
        final ListItemLaporan listItemLaporan = listItemLaporans.get(i);

        viewHolder.tvNoDokumen.setText(listItemLaporan.getNo_dok());
        viewHolder.tvWaktu.setText(listItemLaporan.getWaktu_lapor());
        viewHolder.tvLaporan.setText(listItemLaporan.getLaporan());
        viewHolder.tvKategori.setText(listItemLaporan.getKategori());
        viewHolder.tvKeterangan.setText(listItemLaporan.getKeterangan());

        viewHolder.bCetak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlpdf = listItemLaporan.getCetak();
                String nodok = listItemLaporan.getNo_dok();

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
//                listItemLaporans.remove(i);
//                notifyDataSetChanged();

                new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                        .setTitleText("Apakah anda yakin?")
                        .setContentText("Anda akan approve data")
                        .setConfirmText("Ya!")
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                                String idne = listItemLaporan.getId();
                                approevLaporan(idne, i);
                            }
                        })
                        .setCancelButton("Minimize", new SweetAlertDialog.OnSweetClickListener() {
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
        return listItemLaporans.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public TextView tvNoDokumen, tvWaktu, tvLaporan, tvKategori, tvKeterangan;
        public Button bCetak, bSetuju;

        public ViewHolder(View itemView){
            super(itemView);

            tvNoDokumen = itemView.findViewById(R.id.nodokumen);
            tvWaktu = itemView.findViewById(R.id.waktulapor);
            tvLaporan = itemView.findViewById(R.id.detaillaporan);
            tvKategori = itemView.findViewById(R.id.detailkategori);
            tvKeterangan = itemView.findViewById(R.id.keterangan);

            bCetak = itemView.findViewById(R.id.btnCetak);
            bSetuju = itemView.findViewById(R.id.btnConfirm);

        }
    }

    private void approevLaporan(String idlaporan, final int posisine){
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
        params.put("id", idlaporan);

        client = new AsyncHttpClient();
        client.post(context, URLConstant.approveLaporanK3L, params, new TextHttpResponseHandler() {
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
                        listItemLaporans.remove(posisine);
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
