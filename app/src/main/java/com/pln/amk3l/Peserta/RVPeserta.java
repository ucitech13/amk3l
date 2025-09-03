package com.pln.amk3l.Peserta;

import android.content.Context;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import com.pln.amk3l.InterfaceUtils.onClickInterfacePeserta;
import com.pln.amk3l.R;

import java.util.ArrayList;
import java.util.List;

public class RVPeserta extends RecyclerView.Adapter<RVPeserta.ViewHolder> {

    private List<ListItemPeserta> listItemPesertas;
    private Context context;
//    onClickInterface onclickInterface;
    onClickInterfacePeserta onClickInterfacePeserta;


    private List<String> listIdPeserta = new ArrayList<String>();
    private List<String> listTensiPeserta = new ArrayList<String>();
    private List<String> listSuhuPeserta = new ArrayList<String>();

//    long delay = 2000; // 2 seconds after user stops typing
//    long last_text_edit = 0;
//    Handler handler = new Handler();
//    Runnable input_finish_checker;

    public RVPeserta(List<ListItemPeserta> listItemPesertas, Context context,
                     com.pln.amk3l.InterfaceUtils.onClickInterfacePeserta onClickInterfacePeserta) {
        this.listItemPesertas = listItemPesertas;
        this.context = context;
        this.onClickInterfacePeserta = onClickInterfacePeserta;
    }

    @NonNull
    @Override
    public RVPeserta.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        View v = LayoutInflater.from(viewGroup.getContext())
                .inflate(R.layout.list_item_peserta, viewGroup, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull final RVPeserta.ViewHolder viewHolder, final int i) {
        final ListItemPeserta listItemPeserta = listItemPesertas.get(i);

        viewHolder.tvNama.setText(listItemPeserta.getNama());
        viewHolder.tvNip.setText(listItemPeserta.getNip());

        String sTensi = listItemPeserta.getTensi();
        if (sTensi.equals("null")){
            viewHolder.etTensi.setText("");
        } else {
            viewHolder.etTensi.setText(sTensi);
        }

        String sSuhu = listItemPeserta.getSuhu_tubuh();
        if (sSuhu.equals("null")){
            viewHolder.etSuhu.setText("");
        } else {
            viewHolder.etSuhu.setText(sSuhu);
        }

        viewHolder.finishCb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
                    //trigger add here
                    String idne = listItemPeserta.getId();
                    listIdPeserta.add(idne);

                    String tensi = viewHolder.etTensi.getText().toString();
                    listTensiPeserta.add(tensi);

                    String suhu = viewHolder.etSuhu.getText().toString();
                    listSuhuPeserta.add(suhu);

                    onClickInterfacePeserta.setClickPeserta(listIdPeserta.toString(), listTensiPeserta.toString(), listSuhuPeserta.toString());
                } else {
                    //trigger remove
                    try {
                        String idne = listItemPeserta.getId();
                        listIdPeserta.remove(idne);

                        listTensiPeserta.remove(i);
                        listSuhuPeserta.remove(i);

                        viewHolder.etTensi.getText().clear();
                        viewHolder.etSuhu.getText().clear();

                        onClickInterfacePeserta.setClickPeserta(listIdPeserta.toString(), listTensiPeserta.toString(), listSuhuPeserta.toString());
                    } catch (Exception ex){
                        ex.printStackTrace();
                    }
                }
            }
        });

//        viewHolder.etSuhu.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence s, int start, int before, int count) {
////                handler.removeCallbacks(input_finish_checker);
//            }
//
//            @Override
//            public void afterTextChanged(Editable s) {
//
//                if (s.length() > 0) {
//
//                    input_finish_checker = new Runnable() {
//                        public void run() {
//                            if (System.currentTimeMillis() > (last_text_edit + delay - 500)) {
//                                // TODO: do what you need here
//                                // ............
//                                // ............
//                                String idne = listItemPeserta.getId();
//                                listIdPeserta.add(idne);
//
//                                String tensi = viewHolder.etTensi.getText().toString();
//                                listTensiPeserta.add(tensi);
//
//                                String suhu = viewHolder.etSuhu.getText().toString();
//                                listSuhuPeserta.add(suhu);
//
//                                onClickInterfacePeserta.setClickPeserta(listIdPeserta.toString(), listTensiPeserta.toString(), listSuhuPeserta.toString());
//                            }
//                        }
//                    };
//
//                    last_text_edit = System.currentTimeMillis();
//                    handler.postDelayed(input_finish_checker, delay);
//
////
//                } else {
////                    String idneR = listItemPeserta.getId();
//                    listIdPeserta.clear();
//
////                    String tensiR = viewHolder.etTensi.getText().toString();
//                    listTensiPeserta.clear();
//
////                    String suhuR = viewHolder.etSuhu.getText().toString();
//                    listSuhuPeserta.clear();
//
//                    onClickInterfacePeserta.setClickPeserta(listIdPeserta.toString(), listTensiPeserta.toString(), listSuhuPeserta.toString());
//                }
//            }
//        });
    }

    @Override
    public int getItemCount() {
        return listItemPesertas.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        public TextView tvNama, tvNip;
        public EditText etTensi, etSuhu;
        public CheckBox finishCb;

        public ViewHolder(View itemView){
            super(itemView);

            tvNama = itemView.findViewById(R.id.tvNama);
            tvNip = itemView.findViewById(R.id.tvNip);
            etTensi = itemView.findViewById(R.id.etTensi);
            etSuhu = itemView.findViewById(R.id.etSuhu);
            finishCb = itemView.findViewById(R.id.finishCb);
        }
    }
}
