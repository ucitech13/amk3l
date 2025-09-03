package com.pln.amk3l.DokumenKerja;

import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.pln.amk3l.CetakView.CetakActivity;
import com.pln.amk3l.KepalaOperasi.ListItemKepalaOperasi;
import com.pln.amk3l.R;

import java.util.List;

public class RVDokumenKerja extends RecyclerView.Adapter<RVDokumenKerja.ViewHolder> {

    private List<ListItemKepalaOperasi> listItemKepalaOperasis;
    private Context context;

    public RVDokumenKerja(List<ListItemKepalaOperasi> listItemKepalaOperasis, Context context) {
        this.listItemKepalaOperasis = listItemKepalaOperasis;
        this.context = context;
    }

    @NonNull
    @Override
    public RVDokumenKerja.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_rekapdokumenkerja, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVDokumenKerja.ViewHolder viewHolder, int i) {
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

        String stsKO = listItemKepalaOperasi.getVerif_ko();
        if (stsKO.equals("1")){
            viewHolder.tvNamaKO.setBackgroundResource(R.color.colorHijau);
        }

        String stsPP = listItemKepalaOperasi.getVerif_pp();
        if (stsPP.equals("1")){
            viewHolder.tvNamaPP.setBackgroundResource(R.color.colorHijau);
        }

        String stsPK3 = listItemKepalaOperasi.getVerif_pk3();
        if (stsPK3.equals("1")){
            viewHolder.tvNamaPK3.setBackgroundResource(R.color.colorHijau);
        }

        viewHolder.bCetak.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String urlpdf = listItemKepalaOperasi.getCetak();
                String nodok = listItemKepalaOperasi.getNo_prak();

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
        return listItemKepalaOperasis.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public Button bCetak;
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
        }
    }
}
