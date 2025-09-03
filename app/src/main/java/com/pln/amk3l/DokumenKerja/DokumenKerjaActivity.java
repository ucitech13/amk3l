package com.pln.amk3l.DokumenKerja;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.support.v4.app.DialogFragment;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.KepalaOperasi.ListItemKepalaOperasi;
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

public class DokumenKerjaActivity extends AppCompatActivity implements View.OnClickListener {


    private AsyncHttpClient client;

    private RVDokumenKerja adapter;
    private RecyclerView rvDokumenKerja;
    private List<ListItemKepalaOperasi> listItemKepalaOperasis;

    private Spinner spinFilter;
    private ArrayAdapter<String> spinFilterAdapter;
    private List<String> listFilter = new ArrayList<String>();

    private ImageView ivSearch;
    private static TextView tTglAwal, tTglAkhir;
    private static String sTglAwalFilter, sTglAkhirFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dokumen_kerja);

        initialize();

        getRekapDokKerja();
    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarDokumenKerja);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Dokumen Kerja");

        tTglAwal = findViewById(R.id.tvTglAwal);
        tTglAwal.setOnClickListener(this);
        tTglAkhir = findViewById(R.id.tvTglAkhir);
        tTglAkhir.setOnClickListener(this);

        rvDokumenKerja = findViewById(R.id.recyclerviewDokumenKerja);
        rvDokumenKerja.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvDokumenKerja.setLayoutManager(mLayoutManager);

        listItemKepalaOperasis = new ArrayList<>();

        spinFilter = findViewById(R.id.spinnerFilter);
        for (int i = 0; i < spinFilterJudul.length; i++) {
            listFilter.add(spinFilterJudul[i]);
        }
        spinFilterAdapter = new ArrayAdapter<String>(this, R.layout.spinner_item_black, listFilter);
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

        ivSearch = findViewById(R.id.imageViewSearch);
        ivSearch.setOnClickListener(this);
    }

    private String[] spinFilterJudul = new String[] {
            "Belum lengkap",
            "Lengkap"
    };

    private void getRekapDokKerja(){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(DokumenKerjaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("filter", "0");

        client = new AsyncHttpClient();
        client.post(this, URLConstant.rekapDokKerja, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeran", statusCode + " " + throwable.getMessage());
                Toasty.error(DokumenKerjaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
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
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemKepalaOperasi itemKO = new ListItemKepalaOperasi(
                                    obj.getString("id"),
                                    obj.getString("no_prak"),
                                    obj.getString("materi"),
                                    obj.getString("praktikum"),
                                    obj.getString("kelas"),
                                    obj.getString("lokasi"),
                                    obj.getString("waktu"),
                                    obj.getString("cetak"),
                                    obj.getString("kepala_operasi"),
                                    obj.getString("pengawas_pekerjaan"),
                                    obj.getString("pengawas_k3"),
                                    obj.getString("verif_ko"),
                                    obj.getString("verif_pp"),
                                    obj.getString("verif_pk3")
                            );
                            listItemKepalaOperasis.add(itemKO);
                        }

                        adapter = new RVDokumenKerja(listItemKepalaOperasis, getApplicationContext());
                        adapter.notifyDataSetChanged();
                        rvDokumenKerja.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(DokumenKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void getRekapDokKerjaFilter(String filter, String awal, String akhir){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(DokumenKerjaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("filter", filter);
        params.put("tgl_awal", awal);
        params.put("tgl_akhir", akhir);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.rekapDokKerja, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeran", statusCode + " " + throwable.getMessage());
                Toasty.error(DokumenKerjaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                listItemKepalaOperasis.clear();
                Log.d("suksesPeran", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemKepalaOperasi itemKO = new ListItemKepalaOperasi(
                                    obj.getString("id"),
                                    obj.getString("no_prak"),
                                    obj.getString("materi"),
                                    obj.getString("praktikum"),
                                    obj.getString("kelas"),
                                    obj.getString("lokasi"),
                                    obj.getString("waktu"),
                                    obj.getString("cetak"),
                                    obj.getString("kepala_operasi"),
                                    obj.getString("pengawas_pekerjaan"),
                                    obj.getString("pengawas_k3"),
                                    obj.getString("verif_ko"),
                                    obj.getString("verif_pp"),
                                    obj.getString("verif_pk3")
                            );
                            listItemKepalaOperasis.add(itemKO);
                        }

                        adapter = new RVDokumenKerja(listItemKepalaOperasis, getApplicationContext());
                        adapter.notifyDataSetChanged();
                        rvDokumenKerja.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(DokumenKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    public void getTanggalAwal(){
        DatePickerFragment mDatePicker = new DatePickerFragment();
        mDatePicker.show(getSupportFragmentManager(), "Pilih Tanggal Awal");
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
        mDatePickerAkhir.show(getSupportFragmentManager(), "Pilih Tanggal Akhir");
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
                Toast.makeText(DokumenKerjaActivity.this, "Pastikan semua filter terisi", Toast.LENGTH_SHORT).show();
            } else {
                getRekapDokKerjaFilter(filter, awal, akhir);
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

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }
}
