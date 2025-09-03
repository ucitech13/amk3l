package com.pln.amk3l.RekapInspeksiK3L;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.pln.amk3l.CetakView.CetakActivity;
import com.pln.amk3l.R;

import java.util.List;

public class RVRekapInspeksi extends RecyclerView.Adapter<RVRekapInspeksi.ViewHolder> {

    private List<ListItemRekapInspeksi> listItemRekapInspeksis;
    private Context context;

    public RVRekapInspeksi(List<ListItemRekapInspeksi> listItemRekapInspeksis, Context context) {
        this.listItemRekapInspeksis = listItemRekapInspeksis;
        this.context = context;
    }

    @NonNull
    @Override
    public RVRekapInspeksi.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_rekapinspeksi, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVRekapInspeksi.ViewHolder viewHolder, int i) {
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
                toCetak.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(toCetak);
//                Toast.makeText(context, urlpdf, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemRekapInspeksis.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public Button bCetak;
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
        }
    }
}
