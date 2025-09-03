package com.pln.amk3l;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.KepalaOperasi.KepalaOperasiFragment;
import com.pln.amk3l.Login.LoginActivity;
import com.pln.amk3l.PejabatPelaksanaK3L.PejabatPelaksanaK3LFragment;
import com.pln.amk3l.PelaksanaInspeksi.PelaksanaInspeksiFragment;
import com.pln.amk3l.PengawasK3.PengawasK3Fragment;
import com.pln.amk3l.PengawasPekerjaan.PengawasPekerjaanFragment;
import com.pln.amk3l.Preparator.PreparatorFragment;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import cn.pedant.SweetAlert.SweetAlertDialog;
import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Fragment fragment;
    private FragmentManager fm;
    private FragmentTransaction ft;
    private ImageView ivPejabatPelaksana, ivKepalaOperasi, ivPengawasPekerjaan, ivPengawasK3, ivPelaksanaInspeksi, ivPreparator;
    private Animation animBounce;
    private String sUserId;
    private AsyncHttpClient client;
//    ArrayList<String> itemsPeran = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initialize();

        getPrefUser();
//        getPeranUser(sUserId);

        cekPeranUser(sUserId);
    }

    private void initialize(){
        animBounce = AnimationUtils.loadAnimation(this, R.anim.bounce);

        ivPejabatPelaksana = findViewById(R.id.icPejabatPelaksana);
        ivPejabatPelaksana.setOnClickListener(this);

        ivKepalaOperasi = findViewById(R.id.icKepalaOperasi);
        ivKepalaOperasi.setOnClickListener(this);

        ivPengawasPekerjaan = findViewById(R.id.icPengawasPekerjaan);
        ivPengawasPekerjaan.setOnClickListener(this);

        ivPengawasK3 = findViewById(R.id.icPengawasK3);
        ivPengawasK3.setOnClickListener(this);

        ivPelaksanaInspeksi = findViewById(R.id.icPelaksanaInspeksi);
        ivPelaksanaInspeksi.setOnClickListener(this);

        ivPreparator = findViewById(R.id.icPreparator);
        ivPreparator.setOnClickListener(this);
    }

    private void getPrefUser(){
        SharedPreferences custDetails = getSharedPreferences(URLConstant.loginPref, MODE_PRIVATE);
        sUserId = custDetails.getString("userid", "");
    }

    private void loadFragment(String kodeperan) {

        switch (kodeperan) {
            case "3":
                //admin preparator
                fragment = new PreparatorFragment();
                break;
            case "4":
                //kepala operasi
                fragment = new KepalaOperasiFragment();
                break;
            case "5":
                //pengawas k3
                fragment = new PengawasK3Fragment();
                break;
            case "6":
                //pelaksana inspeksi
                fragment = new PelaksanaInspeksiFragment();
                break;
            case "7":
                //pejabat pelaksana laporan k3l
                fragment = new PejabatPelaksanaK3LFragment();
                break;
            case "8":
                //pengawas pekerjaan
                fragment = new PengawasPekerjaanFragment();
                break;
        }


        fm = getSupportFragmentManager();
        ft = fm.beginTransaction();
        ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
    }

    @Override
    public void onBackPressed() {
//        super.onBackPressed();
        new SweetAlertDialog(MainActivity.this, SweetAlertDialog.WARNING_TYPE)
            .setTitleText("Apakah anda yakin?")
            .setContentText("Silahkan pilih opsi dibawah ini")
            .setConfirmText("Logout!")
            .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                @Override
                public void onClick(SweetAlertDialog sDialog) {
                    clearAttributeUser();
                    sDialog.dismissWithAnimation();
                    Intent toLogin = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(toLogin);
                    finish();
                }
            })
            .setCancelButton("Minimize", new SweetAlertDialog.OnSweetClickListener() {
                @Override
                public void onClick(SweetAlertDialog sDialog) {
                    sDialog.dismissWithAnimation();
                    finish();
                }
            })
            .show();
    }

    private void cekPeranUser(String userid){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(MainActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("token", "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R");
        params.put("user_id", userid);

        client = new AsyncHttpClient();
        client.post(MainActivity.this, URLConstant.getPeran, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeran", statusCode + " " + throwable.getMessage());
                Toasty.error(MainActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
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
                            JSONObject dataObject = jsonArray.getJSONObject(0);

                            String peranpertama = dataObject.getString("role_id");
                            loadFragment(peranpertama);
                        }

                    } else {
                        //gagal
                        Toasty.error(MainActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException ex){
                    ex.printStackTrace();
                }
            }
        });
    }

    private void clearAttributeUser(){
        SharedPreferences sharedPreferences = getSharedPreferences(URLConstant.loginPref, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.commit();
    }

    @Override
    public void onClick(View v) {
        if (v == ivKepalaOperasi){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new KepalaOperasiFragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivKepalaOperasi.startAnimation(animBounce);
        }

        if (v == ivPejabatPelaksana){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new PejabatPelaksanaK3LFragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivPejabatPelaksana.startAnimation(animBounce);
        }

        if (v == ivPengawasPekerjaan){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new PengawasPekerjaanFragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivPengawasPekerjaan.startAnimation(animBounce);
        }

        if (v == ivPengawasK3){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new PengawasK3Fragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivPengawasK3.startAnimation(animBounce);
        }

        if (v == ivPelaksanaInspeksi){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new PelaksanaInspeksiFragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivPelaksanaInspeksi.startAnimation(animBounce);
        }

        if (v == ivPreparator){
            animBounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {

                }

                @Override
                public void onAnimationEnd(Animation animation) {
                    fragment = new PreparatorFragment();
                    fm = getSupportFragmentManager();
                    ft = fm.beginTransaction();
                    ft.replace(R.id.fl_container, fragment, fragment.getClass().toString()).commitAllowingStateLoss();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {

                }
            });
            ivPreparator.startAnimation(animBounce);
        }
    }
}
