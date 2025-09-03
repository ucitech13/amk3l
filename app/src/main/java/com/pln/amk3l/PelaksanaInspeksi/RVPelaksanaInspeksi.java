package com.pln.amk3l.PelaksanaInspeksi;

import android.content.Context;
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

import com.pln.amk3l.ApprovalPelaksanaInspeksi.ApprovalPelaksanaInspeksiActivity;
import com.pln.amk3l.CetakView.CetakActivity;
import com.pln.amk3l.R;
import com.pln.amk3l.RekapInspeksiK3L.ListItemRekapInspeksi;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import es.dmoral.toasty.Toasty;

public class RVPelaksanaInspeksi extends RecyclerView.Adapter<RVPelaksanaInspeksi.ViewHolder> {

    private List<ListItemRekapInspeksi> listItemRekapInspeksis;
    private Context context;

    public RVPelaksanaInspeksi(List<ListItemRekapInspeksi> listItemRekapInspeksis, Context context) {
        this.listItemRekapInspeksis = listItemRekapInspeksis;
        this.context = context;
    }

    @NonNull
    @Override
    public RVPelaksanaInspeksi.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_pelaksanainspeksi, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVPelaksanaInspeksi.ViewHolder viewHolder, int i) {
        final ListItemRekapInspeksi listItemRekapInspeksi = listItemRekapInspeksis.get(i);

        viewHolder.tvNoPraktik.setText(listItemRekapInspeksi.getNo_dok());
        viewHolder.tvMateri.setText(listItemRekapInspeksi.getMateri());
        viewHolder.tvPraktikum.setText(listItemRekapInspeksi.getPraktikum());
        viewHolder.tvKelas.setText(listItemRekapInspeksi.getKelas());
        viewHolder.tvLokasi.setText(listItemRekapInspeksi.getLokasi());
        viewHolder.tvWaktuInspeksi.setText(listItemRekapInspeksi.getWaktu_inspeksi());
        viewHolder.tvPelaksana.setText(listItemRekapInspeksi.getPelaksana());

        viewHolder.bCetak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlpdf = listItemRekapInspeksi.getCetak();
                String nodok = listItemRekapInspeksi.getNo_dok();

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
                String id = listItemRekapInspeksi.getId();
                String wktu_inspek = listItemRekapInspeksi.getWaktu_inspeksi();

                Date c = Calendar.getInstance().getTime();

                SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String formattedDate = df.format(c);
                Log.d("wktunya", formattedDate);

                if (!formattedDate.equals(wktu_inspek)){
                    Toasty.info(context, "Waktu pelaksanaan tidak sesuai", Toast.LENGTH_SHORT).show();
                } else {
                    Intent toDetail = new Intent(context, ApprovalPelaksanaInspeksiActivity.class);
                    toDetail.putExtra("inspek_id", id);
                    context.startActivity(toDetail);
                }

//                Toast.makeText(context, "Ke detail data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemRekapInspeksis.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public Button bCetak, bSetuju;
        public TextView tvNoPraktik, tvWaktuInspeksi, tvPelaksana, tvMateri, tvPraktikum, tvKelas, tvLokasi;

        public ViewHolder(View itemView){
            super(itemView);

            tvNoPraktik = itemView.findViewById(R.id.nopraktek);
            tvWaktuInspeksi = itemView.findViewById(R.id.tvwaktuinspeksi);
            tvPelaksana = itemView.findViewById(R.id.tvpelakana);
            tvMateri = itemView.findViewById(R.id.tvmateri);
            tvPraktikum = itemView.findViewById(R.id.tvpraktikum);
            tvKelas = itemView.findViewById(R.id.tvkelas);
            tvLokasi = itemView.findViewById(R.id.tvlokasi);

            bCetak = itemView.findViewById(R.id.btnCetak);
            bSetuju = itemView.findViewById(R.id.btnSetuju);
        }
    }

}
