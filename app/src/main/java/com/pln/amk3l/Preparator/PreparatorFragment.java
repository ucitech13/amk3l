package com.pln.amk3l.Preparator;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.DokumenKerja.DokumenKerjaActivity;
import com.pln.amk3l.R;
import com.pln.amk3l.RekapInspeksiK3L.RekapInspeksiK3lActivity;
import com.pln.amk3l.RekapLaporK3L.RekapLaporK3l;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class PreparatorFragment extends Fragment implements View.OnClickListener {

    View rootView;
    private TextView lblTitle;
    private AsyncHttpClient client;
    private String sUserId;
    private ArrayList<String> itemsPeran = new ArrayList<>();
    private RelativeLayout relatNoAkses, relatContent;
    private ImageView ivDokKerja, ivInspeksi, ivLapor;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_preparator, container, false);

        lblTitle = rootView.findViewById(R.id.lblTitle);
        Typeface typeFace = Typeface.createFromAsset(getActivity().getAssets(), "Sansation_Bold.ttf");
        lblTitle.setText("Preparator");
        lblTitle.setTypeface(typeFace);

        relatNoAkses = rootView.findViewById(R.id.relatHasNoPermission);
        relatContent = rootView.findViewById(R.id.relatContent);

        getPrefUser();
        cekPeranUser(sUserId);

        ivDokKerja = rootView.findViewById(R.id.ivDokumenKerja);
        ivDokKerja.setOnClickListener(this);
        ivInspeksi = rootView.findViewById(R.id.ivInspeksiK3);
        ivInspeksi.setOnClickListener(this);
        ivLapor = rootView.findViewById(R.id.ivLaporK3);
        ivLapor.setOnClickListener(this);

        return rootView;
    }

    private void getPrefUser(){
        SharedPreferences custDetails = this.getActivity().getSharedPreferences(URLConstant.loginPref, Context.MODE_PRIVATE);
        sUserId = custDetails.getString("userid", "");
    }

    private void cekPeranUser(String userid){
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

        client = new AsyncHttpClient();
        client.post(getActivity(), URLConstant.getPeran, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalPeran", statusCode + " " + throwable.getMessage());
                Toasty.error(getActivity(), throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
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

                        boolean rolematch = itemsPeran.contains("3");
                        if (!rolematch){
//                            Toast.makeText(getActivity(), "Maaf anda tidak ada akses menu ini", Toast.LENGTH_SHORT).show();
                            relatNoAkses.setVisibility(View.VISIBLE);
//                            rvKepalarOperasi.setVisibility(View.GONE);
                            relatContent.setVisibility(View.GONE);
                        } else {
                            relatNoAkses.setVisibility(View.GONE);
//                            rvKepalarOperasi.setVisibility(View.VISIBLE);
                            relatContent.setVisibility(View.VISIBLE);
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

    @Override
    public void onClick(View v) {
        if (v == ivDokKerja){
            Intent toDokKerja = new Intent(getActivity(), DokumenKerjaActivity.class);
            startActivity(toDokKerja);
        }

        if (v == ivInspeksi){
            Intent toRekapInspek = new Intent(getActivity(), RekapInspeksiK3lActivity.class);
            startActivity(toRekapInspek);
        }

        if (v == ivLapor){
            Intent toRekapK3l = new Intent(getActivity(), RekapLaporK3l.class);
            startActivity(toRekapK3l);
        }
    }
}
