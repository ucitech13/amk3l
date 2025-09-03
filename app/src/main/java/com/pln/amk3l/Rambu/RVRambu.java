package com.pln.amk3l.Rambu;

import android.content.Context;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import com.pln.amk3l.InterfaceUtils.onClickInterface;
import com.pln.amk3l.R;

import java.util.ArrayList;
import java.util.List;

public class RVRambu extends RecyclerView.Adapter<RVRambu.ViewHolder> {

    private List<ListItemRambu> listItemRambus;
    private Context context;
    onClickInterface onclickInterface;
    private List<String> listId = new ArrayList<String>();

    public RVRambu(List<ListItemRambu> listItemRambus, Context context, onClickInterface onclickInterface) {
        this.listItemRambus = listItemRambus;
        this.context = context;
        this.onclickInterface = onclickInterface;
    }

    @NonNull
    @Override
    public RVRambu.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_rambu, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final RVRambu.ViewHolder viewHolder, int i) {
        final ListItemRambu listItemRambu = listItemRambus.get(i);

        viewHolder.tvNama.setText(listItemRambu.getNama());
        viewHolder.tvJumlah.setText(listItemRambu.getJumlah());
        viewHolder.tvSatuan.setText(listItemRambu.getSatuan());

//        String statusCentang = listItemRambu.getVerifiedsebelum();
//        if (statusCentang.equals("1")){
//            viewHolder.isSelected.setChecked(true);
//        } else {
//            viewHolder.isSelected.setChecked(false);
//        }

        viewHolder.isSelected.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean centang = viewHolder.isSelected.isChecked();
                if (centang){
//                    Toast.makeText(context, "centang TRUE", Toast.LENGTH_SHORT).show();
                    String idne = listItemRambu.getId();
                    listId.add(idne);
                    onclickInterface.setClick(listId.toString());
                } else {
                    String idne = listItemRambu.getId();
                    listId.remove(idne);
                    onclickInterface.setClick(listId.toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemRambus.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        public TextView tvNama, tvJumlah, tvSatuan;
        public CheckBox isSelected;

        public ViewHolder(View itemView){
            super(itemView);

            tvNama = itemView.findViewById(R.id.tvNama);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvSatuan = itemView.findViewById(R.id.tvSatuan);
            isSelected = itemView.findViewById(R.id.pilihCb);
        }
    }
}
