package com.pln.amk3l.Login;

import android.annotation.TargetApi;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.Lapork3l.LaporActivity;
import com.pln.amk3l.MainActivity;
import com.pln.amk3l.R;
import com.pln.amk3l.Wv.WvActivity;

import org.json.JSONException;
import org.json.JSONObject;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    private Button bLapor, bJadwal, bLogin;
    private EditText etUsername, etPassword;
    private AsyncHttpClient client;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initialize();

        if (shouldAskPermissions()) {
            askPermissions();
        }

        getPrefUser();
        prefNotNull();
    }

    private void initialize(){
        bLapor = findViewById(R.id.btnLaporK3L);
        bLapor.setOnClickListener(this);

        bJadwal = findViewById(R.id.btnJadwal);
        bJadwal.setOnClickListener(this);

        bLogin = findViewById(R.id.btnLogin);
        bLogin.setOnClickListener(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPassword.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                final int DRAWABLE_LEFT = 0;
                final int DRAWABLE_TOP = 1;
                final int DRAWABLE_RIGHT = 2;
                final int DRAWABLE_BOTTOM = 3;

                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (event.getRawX() >= (etPassword.getRight() - etPassword.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {
                        if (etPassword.getTransformationMethod() == null) {
                            etPassword.setTransformationMethod(new PasswordTransformationMethod());
                        } else {
                            etPassword.setTransformationMethod(null);
                        }
                        etPassword.requestFocus();
                        return true;
                    }
                }
                return false;
            }
        });
    }

    protected boolean shouldAskPermissions() {
        return (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1);
    }

    @TargetApi(23)
    protected void askPermissions() {
        String[] permissions = {
                "android.permission.CAMERA",
                "android.permission.READ_EXTERNAL_STORAGE",
                "android.permission.WRITE_EXTERNAL_STORAGE",
        };
        int requestCode = URLConstant.MY_PERMISSIONS_REQUEST_LOCATION;
        requestPermissions(permissions, requestCode);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case URLConstant.MY_PERMISSIONS_REQUEST_LOCATION:
                if (grantResults.length > 0 && grantResults[1] == PackageManager.PERMISSION_GRANTED
                        && grantResults[2] == PackageManager.PERMISSION_GRANTED) {
                    if (ContextCompat.checkSelfPermission(this,
                            android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED &&
                            ContextCompat.checkSelfPermission(this,
                                    android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    }
                }
                break;
            default:
                break;
        }
    }

    private void getPrefUser(){
        SharedPreferences custDetails = getSharedPreferences(URLConstant.loginPref, MODE_PRIVATE);
        String username = custDetails.getString("username", "");
        etUsername.setText(username);
    }

    private void prefNotNull(){
        String cek1 = etUsername.getText().toString().trim();

        if (cek1.length() > 0){
            Intent i = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(i);
            finish();
        }
    }

    private void actLogin(String uname, String pass){
        final ProgressDialog loading = new ProgressDialog(this);
        loading.setMessage("Mohon tunggu...");
        loading.setCancelable(true);
        loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                client.cancelRequests(LoginActivity.this, true);
            }
        });
        loading.show();

        RequestParams params = new RequestParams();
        params.put("username", uname);
        params.put("password", pass);

        client = new AsyncHttpClient();
        client.post(this, URLConstant.login, params, new TextHttpResponseHandler() {
            @Override
            public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                loading.dismiss();
                Log.d("gagalLogin", statusCode + " " + throwable.getMessage());
                Toasty.error(LoginActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(int statusCode, Header[] headers, String responseString) {
                loading.dismiss();
                Log.d("suksesLogin", responseString);

                try {
                    JSONObject jsonObject = new JSONObject(responseString);
                    int statuse = jsonObject.getInt("status");
                    String pesane = jsonObject.getString("message");

                    if (statuse == 1){
                        //sukses
                        JSONObject dataObject = jsonObject.getJSONObject("data");
                        String userid = dataObject.getString("id");
                        String uname = dataObject.getString("username");
                        String email = dataObject.getString("email");

                        saveAttUser(userid, uname, email);

                        Intent toMain = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(toMain);
                        finish();

                    } else {
                        //gagal
                        Toasty.error(LoginActivity.this, pesane, Toast.LENGTH_SHORT).show();
                    }

                } catch (JSONException e){
                    e.printStackTrace();
                }
            }
        });
    }

    private void saveAttUser(String userid, String username, String email){
        SharedPreferences sharedPreferences = getApplicationContext().getSharedPreferences(URLConstant.loginPref, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("userid", userid);
        editor.putString("username", username);
        editor.putString("email", email);
        editor.commit();
    }

    @Override
    public void onClick(View v) {
        if (v == bLapor){
            Intent toLapor = new Intent(this, LaporActivity.class);
            startActivity(toLapor);
        }

        if(v == bJadwal){
            Intent toWv = new Intent(this, WvActivity.class);
            startActivity(toWv);
        }

        if(v == bLogin){
            String uname = etUsername.getText().toString();
            String pass = etPassword.getText().toString();

            if(uname.isEmpty() || pass.isEmpty()){
                Toasty.info(this, "Pastikan semua kolom terisi", Toast.LENGTH_SHORT).show();
            } else {
                actLogin(uname, pass);
            }
        }
    }
}
