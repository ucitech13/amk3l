package com.pln.amk3l.ApprovalPelaksanaInspeksi;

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
import android.widget.EditText;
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

public class ApprovalPelaksanaInspeksiActivity extends AppCompatActivity implements View.OnClickListener {

    private String sIdInspek;
    private String sIdSAllInspek = "";
    private AsyncHttpClient client;

    private RVAppPelaksInspeksi adapter;
    private RecyclerView rvApprovePelaksInspek;
    private List<ListItemAppPelaksInspeksi> listItemAppPelaksInspeksis;

    private onClickInterface onclickInterface;

    private Button bSubmit;
    private CheckBox cbAllData, cbDokKerja;

    private EditText etPP, etPK3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_approval_pelaksana_inspeksi);

        //get params from profile
        Bundle bundle = getIntent().getExtras();
        sIdInspek = bundle.getString("inspek_id");

        initialize();

        onclickInterface = new onClickInterface() {
            @Override
            public void setClick(String abc) {
//                list.remove(abc);
//                Toast.makeText(ApprovalPelaksanaInspeksiActivity.this,"ID alat approve is "+abc,Toast.LENGTH_SHORT).show();
                sIdSAllInspek = abc;
                Log.d("daftarId", sIdSAllInspek);
            }
        };

        getData(sIdInspek);
    }

    private void initialize(){
        Toolbar toolbar = findViewById(R.id.toolbarApprovPelaksanaInspeksi);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null){
            //getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_silang);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Pelaksana Inspeksi");

        rvApprovePelaksInspek = findViewById(R.id.recyclerviewAppPelaksInspeksi);
        rvApprovePelaksInspek.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(this);
        rvApprovePelaksInspek.setLayoutManager(mLayoutManager);

        listItemAppPelaksInspeksis = new ArrayList<>();

        bSubmit = findViewById(R.id.btnSubmit);
        bSubmit.setOnClickListener(this);

        cbAllData = findViewById(R.id.checkboxAllData);
        cbAllData.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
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

        cbDokKerja = findViewById(R.id.checkboxDokKerja);
        cbDokKerja.setClickable(false);

        etPP = findViewById(R.id.etPassPP);
        etPK3 = findViewById(R.id.etPassPK3);
    }

    private void getData(String inspek_id){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(ApprovalPelaksanaInspeksiActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", inspek_id);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.getDataAlat, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalAlatInspek", statusCode + " " + throwable.getMessage());
                Toasty.error(ApprovalPelaksanaInspeksiActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                listItemAppPelaksInspeksis.clear();
                Log.d("doneAlatInspek", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        for (int x=0; x<jsonArray.length(); x++){
                            JSONObject obj = jsonArray.getJSONObject(x);

                            ListItemAppPelaksInspeksi itemAlatInspek = new ListItemAppPelaksInspeksi(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("verified")
                            );
                            listItemAppPelaksInspeksis.add(itemAlatInspek);
                        }

                        adapter = new RVAppPelaksInspeksi(listItemAppPelaksInspeksis, getApplicationContext(), onclickInterface);
//                        adapter.notifyDataSetChanged();
                        rvApprovePelaksInspek.setAdapter(adapter);

                    } else {
                        //gagal
                        Toasty.error(ApprovalPelaksanaInspeksiActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void verifPelaksInspeksi(String ididnya, String inspek_id, String passPP, String passPK3){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(ApprovalPelaksanaInspeksiActivity.this, true);
            }
        });
        loading.show();

        String fix = ididnya.replace("[", "");
        String fixidid = fix.replace("]", "");

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("id", fixidid);
        params.put("id_inspeks", inspek_id);
        params.put("pass_pp", passPP);
        params.put("pass_pk3", passPK3);

        Log.d("paramsVerifInspek", params.toString());

        client = new AsyncHttpClient();
        client.post(this, URLConstant.veriPelaksanaInspeksi, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("verifGagal", statusCode + " " + throwable.getMessage());
                Toasty.error(ApprovalPelaksanaInspeksiActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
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
                        Toasty.success(ApprovalPelaksanaInspeksiActivity.this, pesane, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        //gagal
                        Toasty.error(ApprovalPelaksanaInspeksiActivity.this, pesane, Toast.LENGTH_SHORT).show();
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

            String pp = etPP.getText().toString();
            String pk3 = etPK3.getText().toString();

            if (sIdSAllInspek.length() > 0 && !sIdSAllInspek.equals("") && sIdSAllInspek != null){
                verifPelaksInspeksi(sIdSAllInspek, sIdInspek, pp, pk3);
            } else {
                Toasty.info(this, "Pastikan ada data yang anda pilih", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
