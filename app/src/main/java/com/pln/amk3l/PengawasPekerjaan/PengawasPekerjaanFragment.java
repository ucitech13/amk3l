package com.pln.amk3l.PengawasPekerjaan;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class PengawasPekerjaanFragment extends Fragment implements View.OnClickListener {

    View rootView;
    private TextView lblTitle;
    private AsyncHttpClient client;
    private String sUserId;
    private ArrayList<String> itemsPeran = new ArrayList<>();
    private RelativeLayout relatNoAkses, relatMainContent;

    private RecyclerView.Adapter adapter;
    private RecyclerView rvPengawasPekerjaan;
    private List<ListItemPengawasPekerjaan> listItemPengawasPekerjaans;

    private Spinner spinFilter;
    private ArrayAdapter<String> spinFilterAdapter;
    private List<String> listFilter = new ArrayList<String>();

    private ImageView ivSearch;
    private static TextView tTglAwal, tTglAkhir;
    private static String sTglAwalFilter, sTglAkhirFilter;

    Context mCtx;

//    private RecyclerView rvKepalarOperasi;
//    private RelativeLayout relatNoAkses;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_pengawaspekerjaan, container, false);

        lblTitle = rootView.findViewById(R.id.lblTitle);
        Typeface typeFace = Typeface.createFromAsset(getActivity().getAssets(), "Sansation_Bold.ttf");
        lblTitle.setText("Pengawas Pekerjaan");
        lblTitle.setTypeface(typeFace);

        tTglAwal = rootView.findViewById(R.id.tvTglAwal);
        tTglAwal.setOnClickListener(this);
        tTglAkhir = rootView.findViewById(R.id.tvTglAkhir);
        tTglAkhir.setOnClickListener(this);

        rvPengawasPekerjaan = rootView.findViewById(R.id.recyclerviewPengawasPekerjaan);
        rvPengawasPekerjaan.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getActivity());
        rvPengawasPekerjaan.setLayoutManager(mLayoutManager);

        listItemPengawasPekerjaans = new ArrayList<>();

        relatNoAkses = rootView.findViewById(R.id.relatHasNoPermission);
        relatMainContent = rootView.findViewById(R.id.relatContent);

        spinFilter = rootView.findViewById(R.id.spinnerFilter);
        for (int i = 0; i < spinFilterJudul.length; i++) {
            listFilter.add(spinFilterJudul[i]);
        }
        spinFilterAdapter = new ArrayAdapter<String>(getActivity(), R.layout.spinner_item_black, listFilter);
        spinFilter.setAdapter(spinFilterAdapter);
        spinFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("cekSpinFilter", "Spin filter val: " + spinFilter.getSelectedItemPosition());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        ivSearch = rootView.findViewById(R.id.imageViewSearch);
        ivSearch.setOnClickListener(this);

        getPrefUser();
//        cekPeranUser(sUserId);

//        rvKepalarOperasi = rootView.findViewById(R.id.recyclerviewKepalaOperasi);
//
//        relatNoAkses = rootView.findViewById(R.id.relatHasNoPermission);
//


        return rootView;
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("FragmentPP", "On Resume");
        cekPeranUser(sUserId);
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mCtx = context;
    }

    private void getPrefUser(){
        SharedPreferences custDetails = this.getActivity().getSharedPreferences(URLConstant.loginPref, Context.MODE_PRIVATE);
        sUserId = custDetails.getString("userid", "");
    }

    private String[] spinFilterJudul = new String[] {
            "Belum lengkap",
            "Lengkap"
    };

    private void cekPeranUser(String userid){
        final ProgressDialog loading = new ProgressDialog(mCtx);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(getActivity(), true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("user_id", userid);

        client = new AsyncHttpClient();
        client.post(getActivity(), URLConstant.getPeran, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeran", statusCode + " " + throwable.getMessage());
                Toasty.error(mCtx, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesPeran", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject dataObject = jsonArray.getJSONObject(x);

                            String role_id = dataObject.getString("role_id");
                            itemsPeran.add(role_id);
                        }

                        boolean rolematch = itemsPeran.contains("8");
                        if (!rolematch){
//                            Toast.makeText(getActivity(), "Maaf anda tidak ada akses menu ini", Toast.LENGTH_SHORT).show();
                            relatNoAkses.setVisibility(View.VISIBLE);
//                            rvPengawasPekerjaan.setVisibility(View.GONE);
                            relatMainContent.setVisibility(View.GONE);
                        } else {
                            relatNoAkses.setVisibility(View.GONE);
//                            rvPengawasPekerjaan.setVisibility(View.VISIBLE);
                            relatMainContent.setVisibility(View.VISIBLE);
                            getDataPengawasPekerjaan(sUserId);
                        }

                    } else {
                        //gagal
                        Toasty.error(getActivity(), pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void getDataPengawasPekerjaan(String userid){
        final ProgressDialog loading = new ProgressDialog(mCtx);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(getActivity(), true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("user_id", userid);
        params.put("filter", "0");

        client = new AsyncHttpClient();
        client.post(getActivity(), URLConstant.getDataPengawasPekerjaan, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPP", statusCode + " " + throwable.getMessage());
                Toasty.error(getActivity(), throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                listItemPengawasPekerjaans.clear();
                Log.d("suksesPP", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemPengawasPekerjaan itemPP = new ListItemPengawasPekerjaan(
                                    obj.getString("id"),
                                    obj.getString("no_prak"),
                                    obj.getString("materi"),
                                    obj.getString("praktikum"),
                                    obj.getString("kelas"),
                                    obj.getString("lokasi"),
                                    obj.getString("waktu"),
                                    obj.getString("cetak"),
                                    obj.getString("pengawas_pekerjaan"),
                                    obj.getString("pengawas_k3"),
                                    obj.getString("verif_ko"),
                                    obj.getString("verif_pp"),
                                    obj.getString("verif_pk3")
                            );
                            listItemPengawasPekerjaans.add(itemPP);
                        }

                        adapter = new RVPengawasPekerjaan(listItemPengawasPekerjaans, getActivity());
                        adapter.notifyDataSetChanged();
                        rvPengawasPekerjaan.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(getActivity(), pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void getDataPengawasPekerjaanFilter(String filter, String awal, String akhir, String userid){
        final ProgressDialog loading = new ProgressDialog(getActivity());
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(getActivity(), true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("user_id", userid);
        params.put("filter", filter);
        params.put("tgl_awal", awal);
        params.put("tgl_akhir", akhir);

        client = new AsyncHttpClient();
        client.post(getActivity(), URLConstant.getDataPengawasPekerjaan, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPP", statusCode + " " + throwable.getMessage());
                Toasty.error(getActivity(), throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                listItemPengawasPekerjaans.clear();
                Log.d("suksesPP", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemPengawasPekerjaan itemPP = new ListItemPengawasPekerjaan(
                                    obj.getString("id"),
                                    obj.getString("no_prak"),
                                    obj.getString("materi"),
                                    obj.getString("praktikum"),
                                    obj.getString("kelas"),
                                    obj.getString("lokasi"),
                                    obj.getString("waktu"),
                                    obj.getString("cetak"),
                                    obj.getString("pengawas_pekerjaan"),
                                    obj.getString("pengawas_k3"),
                                    obj.getString("verif_ko"),
                                    obj.getString("verif_pp"),
                                    obj.getString("verif_pk3")
                            );
                            listItemPengawasPekerjaans.add(itemPP);
                        }

                        adapter = new RVPengawasPekerjaan(listItemPengawasPekerjaans, getActivity());
                        adapter.notifyDataSetChanged();
                        rvPengawasPekerjaan.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(getActivity(), pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    public void getTanggalAwal(){
        DatePickerFragment mDatePicker = new DatePickerFragment();
        mDatePicker.show(getFragmentManager(), "Pilih Tanggal Awal");
    }

    public static class DatePickerFragment extends DialogFragment implements DatePickerDialog.OnDateSetListener {
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            Date today = new Date();
            final Calendar c = Calendar.getInstance();

            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

           /* c.setTime(today);
            c.add(Calendar.MONTH,1);
            long minDate = c.getTime().getTime();
            //return new DatePickerDialog(getActivity(), this, year, month, day);
            DatePickerDialog pickerDialog = new DatePickerDialog(getActivity(), this, year, month, day);
            pickerDialog.getDatePicker().setMinDate(minDate);*/

            final DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), this, year, month, day);
            DatePicker datePicker = datePickerDialog.getDatePicker();

            // c.add(Calendar.MONTH, +1);
            c.add(Calendar.DAY_OF_MONTH,+20);
//            long oneMonthAhead = c.getTimeInMillis();
//            datePicker.setMaxDate(oneMonthAhead);
//            datePicker.setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();

            return datePickerDialog;
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
//            lblTglPerbaikan.setText(String.valueOf(year)+"-"+String.valueOf(month+1)+"-"+String.valueOf(day));
            populateSetDate(year, month +1, day);
        }

        public void populateSetDate(int year, int month, int day) {

            String monthString = String.valueOf(month);
            if (monthString.length() == 1) {
                monthString = "0" + monthString;
            }

            String dayString = String.valueOf(day);
            if (dayString.length() == 1){
                dayString = "0" + dayString;
            }

            tTglAwal.setText(new StringBuilder().append(year).append("-")
                    .append(monthString).append("-").append(dayString).append(" "));

            sTglAwalFilter = tTglAwal.getText().toString();
        }
    }

    public void getTanggalAkhir(){
        DatePickerFragmentAkhir mDatePickerAkhir = new DatePickerFragmentAkhir();
        mDatePickerAkhir.show(getFragmentManager(), "Pilih Tanggal Akhir");
    }

    public static class DatePickerFragmentAkhir extends DialogFragment implements DatePickerDialog.OnDateSetListener {
        @Override
        public Dialog onCreateDialog(Bundle savedInstanceState) {
            Date today = new Date();
            final Calendar c = Calendar.getInstance();

            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

           /* c.setTime(today);
            c.add(Calendar.MONTH,1);
            long minDate = c.getTime().getTime();
            //return new DatePickerDialog(getActivity(), this, year, month, day);
            DatePickerDialog pickerDialog = new DatePickerDialog(getActivity(), this, year, month, day);
            pickerDialog.getDatePicker().setMinDate(minDate);*/

            final DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), this, year, month, day);
            DatePicker datePicker = datePickerDialog.getDatePicker();

            // c.add(Calendar.MONTH, +1);
            c.add(Calendar.DAY_OF_MONTH,+20);
//            long oneMonthAhead = c.getTimeInMillis();
//            datePicker.setMaxDate(oneMonthAhead);
//            datePicker.setMinDate(System.currentTimeMillis() - 1000);
            datePickerDialog.show();

            return datePickerDialog;
        }

        public void onDateSet(DatePicker view, int year, int month, int day) {
//            lblTglPerbaikan.setText(String.valueOf(year)+"-"+String.valueOf(month+1)+"-"+String.valueOf(day));
            populateSetDate(year, month +1, day);
        }

        public void populateSetDate(int year, int month, int day) {

            String monthString = String.valueOf(month);
            if (monthString.length() == 1) {
                monthString = "0" + monthString;
            }

            String dayString = String.valueOf(day);
            if (dayString.length() == 1){
                dayString = "0" + dayString;
            }

            tTglAkhir.setText(new StringBuilder().append(year).append("-")
                    .append(monthString).append("-").append(dayString).append(" "));

            sTglAkhirFilter = tTglAkhir.getText().toString();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == ivSearch){
            String awal = tTglAwal.getText().toString();
            String akhir = tTglAkhir.getText().toString();
            String filter = String.valueOf(spinFilter.getSelectedItemPosition());

            if (awal.isEmpty() || akhir.isEmpty()){
                Toast.makeText(getActivity(), "Pastikan semua filter terisi", Toast.LENGTH_SHORT).show();
            } else {
                getDataPengawasPekerjaanFilter(filter, awal, akhir, sUserId);
//                Toast.makeText(getActivity(), "Action filter !", Toast.LENGTH_SHORT).show();
            }
        }

        if (v == tTglAwal){
            getTanggalAwal();
        }

        if (v == tTglAkhir){
            getTanggalAkhir();
        }
    }
}
