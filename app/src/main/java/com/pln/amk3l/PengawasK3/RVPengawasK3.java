package com.pln.amk3l.PengawasK3;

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
import com.pln.amk3l.AlatK3.AlatK3Activity;
import com.pln.amk3l.CetakView.CetakActivity;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.Peserta.PesertaActivity;
import com.pln.amk3l.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class RVPengawasK3 extends RecyclerView.Adapter<RVPengawasK3.ViewHolder>  {

    private List<ListItemPengawasK3> listItemPengawasK3s;
    private Context context;
    private AsyncHttpClient client;

    public RVPengawasK3(List<ListItemPengawasK3> listItemPengawasK3s, Context context) {
        this.listItemPengawasK3s = listItemPengawasK3s;
        this.context = context;
    }

    @NonNull
    @Override
    public RVPengawasK3.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_pengawask3, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVPengawasK3.ViewHolder viewHolder, final int i) {
        final ListItemPengawasK3 listItemPengawasK3 = listItemPengawasK3s.get(i);

        viewHolder.tvNoPraktik.setText(listItemPengawasK3.getNo_prak());
        viewHolder.tvMateri.setText(listItemPengawasK3.getMateri());
        viewHolder.tvPraktikum.setText(listItemPengawasK3.getPraktikum());
        viewHolder.tvKelas.setText(listItemPengawasK3.getKelas());
        viewHolder.tvLokasi.setText(listItemPengawasK3.getLokasi());
        viewHolder.tvWaktu.setText(listItemPengawasK3.getWaktu());

        viewHolder.bCetak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlpdf = listItemPengawasK3.getCetak();
                String nodok = listItemPengawasK3.getNo_prak();

                Intent toCetak = new Intent(context, CetakActivity.class);
                toCetak.putExtra("pdfcetak", urlpdf);
                toCetak.putExtra("no_dok", nodok);
                context.startActivity(toCetak);
//                Toast.makeText(context, urlpdf, Toast.LENGTH_SHORT).show();
            }
        });

        viewHolder.bDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                Toast.makeText(context, "Detail", Toast.LENGTH_SHORT).show();

                String idpraktik = listItemPengawasK3.getId();
                String noprak = listItemPengawasK3.getNo_prak();
                String materi = listItemPengawasK3.getMateri();
                String praktikum = listItemPengawasK3.getPraktikum();
                String kelas = listItemPengawasK3.getKelas();
                String lokasi = listItemPengawasK3.getLokasi();
                String waktu = listItemPengawasK3.getWaktu();
//
                popupDetail(idpraktik, noprak, materi, praktikum, kelas, lokasi, waktu, context);
            }
        });

        viewHolder.bSetuju.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String idpraktik = listItemPengawasK3.getId();

//                approvePK3(idpraktik, i);
                Intent toAlatk3 = new Intent(context, AlatK3Activity.class);
                toAlatk3.putExtra("praktikum_id", idpraktik);
                context.startActivity(toAlatk3);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemPengawasK3s.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        public Button bCetak, bDetail, bSetuju;
        public TextView tvNoPraktik, tvMateri, tvPraktikum, tvKelas, tvLokasi, tvWaktu;

        public ViewHolder(View itemView){
            super(itemView);

            tvNoPraktik = itemView.findViewById(R.id.nopraktek);
            tvMateri = itemView.findViewById(R.id.tvmateri);
            tvPraktikum = itemView.findViewById(R.id.tvpraktikum);
            tvKelas = itemView.findViewById(R.id.tvkelas);
            tvLokasi = itemView.findViewById(R.id.tvlokasi);
            tvWaktu = itemView.findViewById(R.id.tvwaktu);

            bCetak = itemView.findViewById(R.id.btnCetak);
            bDetail = itemView.findViewById(R.id.btnDetail);
            bSetuju = itemView.findViewById(R.id.btnApprove);
        }
    }

    private void popupDetail(final String id_praktikum, String no_praktikum, String materi, String praktikum, String kelas, String lokasi,
                             String waktu, Context ctx){

        final Dialog dialog = new Dialog(ctx);
        dialog.requestWindowFeature(Window.FEATURE_ACTION_BAR_OVERLAY);
        dialog.setContentView(R.layout.detail_data_pengawask3);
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
        TextView tMateri = dialog.findViewById(R.id.tvmateri);
        tMateri.setText(materi);
        TextView tPraktikum = dialog.findViewById(R.id.tvpraktikum);
        tPraktikum.setText(praktikum);
        TextView tKelas = dialog.findViewById(R.id.tvkelas);
        tKelas.setText(kelas);
        TextView tLokasi = dialog.findViewById(R.id.tvlokasi);
        tLokasi.setText(lokasi);
        TextView tWaktu = dialog.findViewById(R.id.tvwaktu);
        tWaktu.setText(waktu);
//
        Button bAlatk3 = dialog.findViewById(R.id.btnAlatK3);
        bAlatk3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                Intent toAlatk3 = new Intent(context, AlatK3Activity.class);
                toAlatk3.putExtra("praktikum_id", id_praktikum);
                context.startActivity(toAlatk3);
            }
        });

        Button bPeserta = dialog.findViewById(R.id.btnPeserta);
        bPeserta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                Intent toPeserta = new Intent(context, PesertaActivity.class);
                toPeserta.putExtra("praktikum_id", id_praktikum);
                context.startActivity(toPeserta);
            }
        });

    }

    private void approvePK3(String idpraktikum, final int posisine){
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
        client.post(context, URLConstant.approvePK3, params, new TextHttpResponseHandler() {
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
                        listItemPengawasK3s.remove(posisine);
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
