package com.pln.amk3l.AlatK3;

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

public class RVAlatK3 extends RecyclerView.Adapter<RVAlatK3.ViewHolder>  {

    private List<ListItemAlatK3> listItemAlatK3s;
    private Context context;
    onClickInterface onclickInterface;
    private List<String> listId = new ArrayList<String>();
    public boolean isSelectedAll;

    public RVAlatK3(List<ListItemAlatK3> listItemAlatK3s, Context context, onClickInterface onclickInterface) {
        this.listItemAlatK3s = listItemAlatK3s;
        this.context = context;
        this.onclickInterface = onclickInterface;
    }

    @NonNull
    @Override
    public RVAlatK3.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_alatk3, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RVAlatK3.ViewHolder viewHolder, int i) {
        final ListItemAlatK3 listItemAlatK3 = listItemAlatK3s.get(i);

        viewHolder.tvNama.setText(listItemAlatK3.getNama());
        viewHolder.tvJumlah.setText(listItemAlatK3.getJumlah());
        viewHolder.tvSatuan.setText(listItemAlatK3.getSatuan());

        if (!isSelectedAll) viewHolder.isSelected.setChecked(false);
        else viewHolder.isSelected.setChecked(true);

        String statusCentang = listItemAlatK3.getVerifiedsebelum();
        if (statusCentang.equals("1")){
            viewHolder.isSelected.setClickable(false);
            viewHolder.isSelected.setChecked(true);
        }

        viewHolder.isSelected.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
//                    Toast.makeText(context, "centang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAlatK3.getId();
                    listId.add(idne);
                    onclickInterface.setClick(listId.toString());
                } else {
//                    Toast.makeText(context, "UNcentang", Toast.LENGTH_SHORT).show();
                    String idne = listItemAlatK3.getId();
                    listId.remove(idne);
                    onclickInterface.setClick(listId.toString());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listItemAlatK3s.size();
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
