package com.pln.amk3l.AlatKerja;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.InterfaceUtils.onClickInterface;
import com.pln.amk3l.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class AlatKerjaActivity extends AppCompatActivity implements View.OnClickListener {

    private String sIdPraktikum;
    private String sIdSAlatPraktikum = "";
    private AsyncHttpClient client;

//    private RecyclerView.Adapter adapter;
    private RVAlatKerja adapter;
    private RecyclerView rvAlatKerja;
    private List<ListItemAlatKerja> listItemAlatKerjas;

    private onClickInterface onclickInterface;

    private Button bSubmit;

    private CheckBox cbAllAlat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alat_kerja);

        //get params from profile
        Bundle bundle = getIntent().getExtras();
        sIdPraktikum = bundle.getString("praktikum_id");

        initialize();

        onclickInterface = new onClickInterface() {
            @Override
            public void setClick(String abc) {
//                list.remove(abc);
//                Toast.makeText(AlatKerjaActivity.this,"Position is "+abc,Toast.LENGTH_LONG).show();
                sIdSAlatPraktikum = abc;
            }
        };

//        rvAlatKerja.post(new Runnable() {
//            @Override
//            public void run() {
//                adapter.notifyDataSetChanged();
//            }
//        });

        getAlatKerja(sIdPraktikum);
    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarAlatKerja);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Alat Kerja dan Rambu");

        rvAlatKerja = findViewById(R.id.recyclerviewAlatKerja);
        rvAlatKerja.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvAlatKerja.setLayoutManager(mLayoutManager);

        listItemAlatKerjas = new ArrayList<>();

        bSubmit = findViewById(R.id.btnSubmit);
        bSubmit.setOnClickListener(this);

        cbAllAlat = findViewById(R.id.checkboxAllAlatKerja);
        cbAllAlat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked){
//                    Toast.makeText(AlatK3Activity.this, "centang", Toast.LENGTH_SHORT).show();
                    adapter.selectAll();
//                    adapter.notifyDataSetChanged();
                } else {
//                    Toast.makeText(AlatK3Activity.this, "UNcentang", Toast.LENGTH_SHORT).show();
                    adapter.unselectall();
//                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    private void getAlatKerja(String praktikumid){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(AlatKerjaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("praktikum_id", praktikumid);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.getAlatKerja, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalAlker", statusCode + " " + throwable.getMessage());
                Toasty.error(AlatKerjaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesAlker", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemAlatKerja itemAlatkerja = new ListItemAlatKerja(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("jumlah"),
                                    obj.getString("satuan"),
                                    obj.getString("verifiedsebelum"),
                                    obj.getString("verifiedsesudah")
                            );
                            listItemAlatKerjas.add(itemAlatkerja);
                        }

                        adapter = new RVAlatKerja(listItemAlatKerjas, getApplicationContext(), onclickInterface);
                        adapter.notifyDataSetChanged();
                        rvAlatKerja.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(AlatKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void verifAlatKerja(String ididnya){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(AlatKerjaActivity.this, true);
            }
        });
        loading.show();

        String fix = ididnya.replace("[", "");
        String fixidid = fix.replace("]", "");

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", fixidid);
        Log.d("paramsVerif", params.toString());

        client = new AsyncHttpClient();
        client.post(this, URLConstant.verifAlatKerja, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("verifGagal", statusCode + " " + throwable.getMessage());
                Toasty.error(AlatKerjaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("verifSukses", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int status = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if(status == 1){
                        //sukses
                        Toasty.success(AlatKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();

                        approvePP(sIdPraktikum);
                    } else {
                        //gagal
                        Toasty.error(AlatKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void approvePP(String idpraktikum){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(AlatKerjaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", idpraktikum);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.approvePP, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("approveGagal", statusCode + " " + throwable.getMessage());
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("approveSukses", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int status = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if(status == 1){
                        //sukses
                        Toasty.success(AlatKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        //gagal
                        Toasty.error(AlatKerjaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home)
            finish();
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        if (v == bSubmit){
            if (sIdSAlatPraktikum.length() > 0 && !sIdSAlatPraktikum.equals("") && sIdSAlatPraktikum != null){
                new SweetAlertDialog(AlatKerjaActivity.this, SweetAlertDialog.WARNING_TYPE)
                        .setTitleText("Apakah anda yakin?")
                        .setContentText("Anda akan verifikasi alat dan approve data?")
                        .setConfirmText("Ya!")
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                                verifAlatKerja(sIdSAlatPraktikum);
                            }
                        })
                        .setCancelButton("Batal", new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                            }
                        })
                        .show();
            } else {
                Toasty.info(this, "Pastikan ada data yang anda pilih", Toast.LENGTH_SHORT).show();
            }

        }
    }
}
