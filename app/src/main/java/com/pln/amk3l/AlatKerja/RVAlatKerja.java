package com.pln.amk3l.AlatKerja;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.pln.amk3l.InterfaceUtils.onClickInterface;
import com.pln.amk3l.R;

import java.util.ArrayList;
import java.util.List;

public class RVAlatKerja extends RecyclerView.Adapter<RVAlatKerja.ViewHolder> {

    private List<ListItemAlatKerja> listItemAlatKerjas;
    private Context context;
//    private int counterICDone = 0;
    onClickInterface onclickInterface;
    private List<String> listId = new ArrayList<String>();

    public boolean isSelectedAll;

    public RVAlatKerja(List<ListItemAlatKerja> listItemAlatKerjas, Context context, onClickInterface onclickInterface) {
        this.listItemAlatKerjas = listItemAlatKerjas;
        this.context = context;
        this.onclickInterface = onclickInterface;
    }

    @NonNull
    @Override
    public RVAlatKerja.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_alatkerja, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final RVAlatKerja.ViewHolder viewHolder, final int i) {
        final ListItemAlatKerja listItemAlatKerja = listItemAlatKerjas.get(i);

        viewHolder.tvNama.setText(listItemAlatKerja.getNama());
        viewHolder.tvJumlah.setText(listItemAlatKerja.getJumlah());
        viewHolder.tvSatuan.setText(listItemAlatKerja.getSatuan());

        if (!isSelectedAll) viewHolder.isSelected.setChecked(false);
        else viewHolder.isSelected.setChecked(true);

        String statusCentang = listItemAlatKerja.getVerifiedsebelum();
        if (statusCentang.equals("1")){
            viewHolder.isSelected.setClickable(false);
            viewHolder.isSelected.setChecked(true);
        }

        viewHolder.isSelected.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
//                    Toast.makeText(context, "centang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAlatKerja.getId();
                    listId.add(idne);
                    onclickInterface.setClick(listId.toString());
                } else {
//                    Toast.makeText(context, "UNcentang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAlatKerja.getId();
                    listId.remove(idne);
                    onclickInterface.setClick(listId.toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemAlatKerjas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        public TextView tvNama, tvJumlah, tvSatuan;
        public CheckBox isSelected;

        public ViewHolder(View itemView){
            super(itemView);

            tvNama = itemView.findViewById(R.id.tvNama);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvSatuan = itemView.findViewById(R.id.tvSatuan);
            isSelected = itemView.findViewById(R.id.alatkerjaCb);
        }
    }

    public void selectAll(){
        Log.e("onClickSelectAll","yes");
        isSelectedAll = true;
        notifyDataSetChanged();
    }

    public void unselectall(){
        Log.e("onClickSelectAll","no");
        isSelectedAll = false;
        notifyDataSetChanged();
    }
}
