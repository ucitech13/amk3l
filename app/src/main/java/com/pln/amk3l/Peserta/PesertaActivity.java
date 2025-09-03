package com.pln.amk3l.Peserta;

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
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.InterfaceUtils.onClickInterfacePeserta;
import com.pln.amk3l.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cn.pedant.SweetAlert.SweetAlertDialog;
import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class PesertaActivity extends AppCompatActivity implements View.OnClickListener {

    private String sIdPraktikum;
    private String sIdSPeserta = "";
    private String sTensiSPeserta = "";
    private String sSuhuSPeserta = "";
    private AsyncHttpClient client;

    private RecyclerView.Adapter adapter;
    private RecyclerView rvPeserta;
    private List<ListItemPeserta> listItemPesertas;

//    private onClickInterface onclickInterface;
    private onClickInterfacePeserta onClickInterfacePeserta;

    private Button bSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_peserta);

        //get params from profile
        Bundle bundle = getIntent().getExtras();
        sIdPraktikum = bundle.getString("praktikum_id");

        initialize();

        onClickInterfacePeserta = new onClickInterfacePeserta() {
            @Override
            public void setClickPeserta(String id, String tensi, String suhu) {
                sIdSPeserta = id;
                sTensiSPeserta = tensi;
                sSuhuSPeserta = suhu;

//                Toast.makeText(PesertaActivity.this, "idnya : " + id + " tensi : " + tensi + " suhu : " + suhu, Toast.LENGTH_SHORT).show();
            }
        };

//        onclickInterface = new onClickInterface() {
//            @Override
//            public void setClick(String abc) {
////                list.remove(abc);
////                Toast.makeText(AlatKerjaActivity.this,"Position is "+abc,Toast.LENGTH_LONG).show();
//                sIdSPeserta = abc;
//            }
//        };

        getPeserta(sIdPraktikum);
    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarPeserta);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Peserta");

        rvPeserta = findViewById(R.id.recyclerviewPeserta);
        rvPeserta.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvPeserta.setLayoutManager(mLayoutManager);

        listItemPesertas = new ArrayList<>();

        bSubmit = findViewById(R.id.btnSubmit);
        bSubmit.setOnClickListener(this);
    }

    private void getPeserta(String praktikumid){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(PesertaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("praktikum_id", praktikumid);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.getPeserta, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeserta", statusCode + " " + throwable.getMessage());
                Toasty.error(PesertaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesPeserta", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemPeserta itemPeserta = new ListItemPeserta(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("nip"),
                                    obj.getString("tensi"),
                                    obj.getString("suhu_tubuh")
                            );
                            listItemPesertas.add(itemPeserta);
                        }

                        adapter = new RVPeserta(listItemPesertas, getApplicationContext(), onClickInterfacePeserta);
                        adapter.notifyDataSetChanged();
                        rvPeserta.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(PesertaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void updateDataPeserta(String ididnya, String tensitensinya, String suhusuhunya){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(PesertaActivity.this, true);
            }
        });
        loading.show();

        String fix = ididnya.replace("[", "");
        String fixidid = fix.replace("]", "");

        String fixtensi = tensitensinya.replace("[", "");
        String fixtensitensi = fixtensi.replace("]", "");

        String fixsuhu = suhusuhunya.replace("[", "");
        String fixsuhusuhu = fixsuhu.replace("]", "");

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", fixidid);
        params.put("tensi", fixtensitensi);
        params.put("suhu_tubuh", fixsuhusuhu);
        Log.d("paramsPeserta", params.toString());

        client = new AsyncHttpClient();
        client.post(this, URLConstant.updatePeserta, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("updateGagal", statusCode + " " + throwable.getMessage());
                Toasty.error(PesertaActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("updateSukses", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int status = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if(status == 1){
                        //sukses
                        Toasty.success(PesertaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                        approvePK3(sIdPraktikum);
                    } else {
                        //gagal
                        Toasty.error(PesertaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void approvePK3(String idpraktikum){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(PesertaActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", idpraktikum);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.approvePK3, params, new TextHttpResponseHandler() {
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
                        Toasty.success(PesertaActivity.this, pesane, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        //gagal
                        Toasty.error(PesertaActivity.this, pesane, Toast.LENGTH_SHORT).show();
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
            if (sIdSPeserta.length() > 0 && !sIdSPeserta.equals("") && sIdSPeserta != null){
                new SweetAlertDialog(PesertaActivity.this, SweetAlertDialog.WARNING_TYPE)
                        .setTitleText("Apakah anda yakin?")
                        .setContentText("Anda akan approve data?")
                        .setConfirmText("Ya!")
                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                                updateDataPeserta(sIdSPeserta, sTensiSPeserta, sSuhuSPeserta);
                            }
                        })
                        .setCancelButton("Minimize", new SweetAlertDialog.OnSweetClickListener() {
                            @Override
                            public void onClick(SweetAlertDialog sDialog) {
                                sDialog.dismissWithAnimation();
                            }
                        })
                        .show();
            } else {
                Toasty.info(this, "Pastikan semua kolom terisi", Toast.LENGTH_SHORT).show();
            }

        }
    }
}
