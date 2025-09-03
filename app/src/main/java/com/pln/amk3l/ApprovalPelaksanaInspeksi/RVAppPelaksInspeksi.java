package com.pln.amk3l.ApprovalPelaksanaInspeksi;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import com.pln.amk3l.InterfaceUtils.onClickInterface;
import com.pln.amk3l.R;

import java.util.ArrayList;
import java.util.List;

public class RVAppPelaksInspeksi extends RecyclerView.Adapter<RVAppPelaksInspeksi.ViewHolder>  {

    private List<ListItemAppPelaksInspeksi> listItemAppPelaksInspeksis;
    private Context context;
    onClickInterface onclickInterface;

    private List<String> listId = new ArrayList<String>();
    public boolean isSelectedAll = false;


    public RVAppPelaksInspeksi(List<ListItemAppPelaksInspeksi> listItemAppPelaksInspeksis, Context context, onClickInterface onclickInterface) {
        this.listItemAppPelaksInspeksis = listItemAppPelaksInspeksis;
        this.context = context;
        this.onclickInterface = onclickInterface;
    }

    @NonNull
    @Override
    public RVAppPelaksInspeksi.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_alatpelaksinspeksi, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVAppPelaksInspeksi.ViewHolder viewHolder, int i) {
        final ListItemAppPelaksInspeksi listItemAppPelaksInspeksi = listItemAppPelaksInspeksis.get(i);

        viewHolder.tvNama.setText(listItemAppPelaksInspeksi.getNama());
//        viewHolder.tvJumlah.setText(listItemAppPelaksInspeksi.get());
//        viewHolder.tvSatuan.setText(listItemAlatK3.getSatuan());

//        if (!isSelectedAll) viewHolder.isSelected.setChecked(false);
//        else viewHolder.isSelected.setChecked(true);

        if (isSelectedAll){
            viewHolder.isSelected.setChecked(true);
//            for (int p = 0; p < listItemAppPelaksInspeksis.size(); p++){
                listId.add(listItemAppPelaksInspeksi.getId());
                onclickInterface.setClick(listId.toString());
//            }
        } else {
            viewHolder.isSelected.setChecked(false);
//            for (int p = 0; p < listItemAppPelaksInspeksis.size(); p++){
                listId.remove(listItemAppPelaksInspeksi.getId());
                onclickInterface.setClick(listId.toString());
//            }
        }

        String statusCentang = listItemAppPelaksInspeksi.getVerified();
        if (statusCentang.equals("1")){
            viewHolder.isSelected.setClickable(false);
            viewHolder.isSelected.setChecked(true);
        }

        viewHolder.isSelected.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
//                    Toast.makeText(context, "centang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAppPelaksInspeksi.getId();
                    listId.add(idne);
                    onclickInterface.setClick(listId.toString());
                } else {
//                    Toast.makeText(context, "UNcentang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAppPelaksInspeksi.getId();
                    listId.remove(idne);
                    onclickInterface.setClick(listId.toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemAppPelaksInspeksis.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        public TextView tvNama, tvJumlah, tvSatuan;
        public CheckBox isSelected;

        public ViewHolder(View itemView){
            super(itemView);

            tvNama = itemView.findViewById(R.id.tvNama);
//            tvJumlah = itemView.findViewById(R.id.tvJumlah);
//            tvSatuan = itemView.findViewById(R.id.tvSatuan);
            isSelected = itemView.findViewById(R.id.alatkerjaPelaksInspek);
        }
    }

    public void selectAll(){
        Log.e("onClickSelectAll","yes bner");
        isSelectedAll = true;
//        for (int p = 0; p < listItemAppPelaksInspeksis.size(); p++){
////            selectedValues.add(listItemAppPelaksInspeksis.get(p).getId());
//            listId.add(listItemAppPelaksInspeksis.get(p).getId());
//        }
//        Log.d("cekkk", listId.toString());
       notifyDataSetChanged();
    }

    public void unselectall(){
        Log.e("onClickSelectAll","no salah");
        isSelectedAll = false;
        notifyDataSetChanged();
    }
}
