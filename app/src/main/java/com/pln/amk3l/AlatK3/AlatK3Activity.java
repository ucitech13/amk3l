package com.pln.amk3l.AlatK3;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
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
import com.pln.amk3l.Peserta.PesertaActivity;
import com.pln.amk3l.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class AlatK3Activity extends AppCompatActivity implements View.OnClickListener{

    private String sIdPraktikum;
    private String sIdSAlatPraktikum = "";
    private AsyncHttpClient client;

//    private RecyclerView.Adapter adapter;
    private RVAlatK3 adapter;
    private RecyclerView rvAlatK3;
    private List<ListItemAlatK3> listItemAlatK3s;

    private onClickInterface onclickInterface;

    private Button bSubmit;
    private CheckBox cbAllAlat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alat_k3);

        //get params from profile
        Bundle bundle = getIntent().getExtras();
        sIdPraktikum = bundle.getString("praktikum_id");

        initialize();

        onclickInterface = new onClickInterface() {
            @Override
            public void setClick(String abc) {
//                list.remove(abc);
//                Toast.makeText(AlatK3Activity.this,"Position is "+abc,Toast.LENGTH_SHORT).show();
                sIdSAlatPraktikum = abc;
            }
        };

        getAlatK3(sIdPraktikum);
    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarAlatK3);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Alat K3");

        rvAlatK3 = findViewById(R.id.recyclerviewAlatK3);
        rvAlatK3.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvAlatK3.setLayoutManager(mLayoutManager);

        listItemAlatK3s = new ArrayList<>();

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

    private void getAlatK3(String praktikumid){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(AlatK3Activity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("praktikum_id", praktikumid);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.getAlatK3, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalAlk3", statusCode + " " + throwable.getMessage());
                Toasty.error(AlatK3Activity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesAlk3", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemAlatK3 itemAlatk3 = new ListItemAlatK3(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("jumlah"),
                                    obj.getString("satuan"),
                                    obj.getString("verifiedsebelum"),
                                    obj.getString("verifiedsesudah")
                            );
                            listItemAlatK3s.add(itemAlatk3);
                        }

                        adapter = new RVAlatK3(listItemAlatK3s, getApplicationContext(), onclickInterface);
//                        adapter.notifyDataSetChanged();
                        rvAlatK3.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(AlatK3Activity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void verifAlatK3(String ididnya){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(AlatK3Activity.this, true);
            }
        });
        loading.show();

        String fix = ididnya.replace("[", "");
        String fixidid = fix.replace("]", "");

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", fixidid);
        Log.d("paramsVerifK3", params.toString());

        client = new AsyncHttpClient();
        client.post(this, URLConstant.verifAlatK3, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("verifGagal", statusCode + " " + throwable.getMessage());
                Toasty.error(AlatK3Activity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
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
                        Toasty.success(AlatK3Activity.this, pesane, Toast.LENGTH_SHORT).show();
                        finish();

                        Intent toPeserta = new Intent(AlatK3Activity.this, PesertaActivity.class);
                        toPeserta.putExtra("praktikum_id", sIdPraktikum);
                        startActivity(toPeserta);
                    } else {
                        //gagal
                        Toasty.error(AlatK3Activity.this, pesane, Toast.LENGTH_SHORT).show();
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
                verifAlatK3(sIdSAlatPraktikum);
            } else {
                Toasty.info(this, "Pastikan ada data yang anda pilih", Toast.LENGTH_SHORT).show();
            }

        }
    }
}
