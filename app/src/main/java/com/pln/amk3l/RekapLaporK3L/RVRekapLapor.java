package com.pln.amk3l.RekapLaporK3L;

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
import com.pln.amk3l.PejabatPelaksanaK3L.ListItemLaporan;
import com.pln.amk3l.R;

import java.util.List;

public class RVRekapLapor extends RecyclerView.Adapter<RVRekapLapor.ViewHolder> {

    private List<ListItemLaporan> listItemLaporans;
    private Context context;

    public RVRekapLapor(List<ListItemLaporan> listItemLaporans, Context context) {
        this.listItemLaporans = listItemLaporans;
        this.context = context;
    }

    @NonNull
    @Override
    public RVRekapLapor.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_rekaplapor, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVRekapLapor.ViewHolder viewHolder, int i) {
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
                toCetak.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(toCetak);
//                Toast.makeText(context, urlpdf, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemLaporans.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public TextView tvNoDokumen, tvWaktu, tvLaporan, tvKategori, tvKeterangan;
        public Button bCetak;

        public ViewHolder(View itemView){
            super(itemView);

            tvNoDokumen = itemView.findViewById(R.id.nodokumen);
            tvWaktu = itemView.findViewById(R.id.waktulapor);
            tvLaporan = itemView.findViewById(R.id.detaillaporan);
            tvKategori = itemView.findViewById(R.id.detailkategori);
            tvKeterangan = itemView.findViewById(R.id.keterangan);

            bCetak = itemView.findViewById(R.id.btnCetak);

        }
    }
}
