package com.pln.amk3l.Rambu;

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
import com.pln.amk3l.InterfaceUtils.onClickInterface;
import com.pln.amk3l.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class RambuActivity extends AppCompatActivity implements View.OnClickListener {

    private String sIdPraktikum;
    private String sIdSAlatPraktikum = "";
    private AsyncHttpClient client;

    private RecyclerView.Adapter adapter;
    private RecyclerView rvRambu;
    private List<ListItemRambu> listItemRambus;

    private onClickInterface onclickInterface;

    private Button bSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rambu);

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
                adapter.notifyDataSetChanged();
            }
        };

        getRambu(sIdPraktikum);

    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarRambu);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Rambu");

        rvRambu = findViewById(R.id.recyclerviewRambu);
        rvRambu.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvRambu.setLayoutManager(mLayoutManager);

        listItemRambus = new ArrayList<>();

        bSubmit = findViewById(R.id.btnSubmit);
        bSubmit.setOnClickListener(this);

    }

    private void getRambu(String praktikumid){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(RambuActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("praktikum_id", praktikumid);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.getRambu, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalRambu", statusCode + " " + throwable.getMessage());
                Toasty.error(RambuActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesRambu", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemRambu itemRambu = new ListItemRambu(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("jumlah"),
                                    obj.getString("satuan"),
                                    obj.getString("verifiedsebelum"),
                                    obj.getString("verifiedsesudah")
                            );
                            listItemRambus.add(itemRambu);
                        }

                        adapter = new RVRambu(listItemRambus, getApplicationContext(), onclickInterface);
                        adapter.notifyDataSetChanged();
                        rvRambu.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(RambuActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void verifRambu(String ididnya){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(RambuActivity.this, true);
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
                Log.d("verifGagalR", statusCode + " " + throwable.getMessage());
                Toasty.error(RambuActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("verifSuksesR", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int status = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if(status == 1){
                        //sukses
                        Toasty.success(RambuActivity.this, pesane, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        //gagal
                        Toasty.error(RambuActivity.this, pesane, Toast.LENGTH_SHORT).show();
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
                verifRambu(sIdSAlatPraktikum);
            } else {
                Toasty.info(this, "Pastikan ada data yang anda pilih", Toast.LENGTH_SHORT).show();
            }

        }
    }
}
