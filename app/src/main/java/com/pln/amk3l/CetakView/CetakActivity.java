package com.pln.amk3l.CetakView;

import android.app.DownloadManager;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;

import com.pln.amk3l.R;

public class CetakActivity extends AppCompatActivity implements View.OnClickListener {

    private ProgressDialog progressDialog;
    private WebView webView;
    private String pdfUrl, sNoDokumen;
    private Button bDownload;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cetak);

        //get params from profile
        Bundle bundle = getIntent().getExtras();
        pdfUrl = bundle.getString("pdfcetak");
        sNoDokumen = bundle.getString("no_dok");

//        String sFullpath_pdf = "https://docs.google.com/viewerng/viewer?url=" + pdfUrl;
        String sFullpath_pdf = "https://docs.google.com/gview?embedded=true&url=" + pdfUrl;

        initialize();
        actionLoadPdf(sFullpath_pdf);
    }

    private void initialize(){

        webView = findViewById(R.id.webviewCetak);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        //webSettings.setDisplayZoomControls(true);
        //webSettings.setBuiltInZoomControls(true);

        bDownload = findViewById(R.id.btnDownload);
        bDownload.setOnClickListener(this);
    }

    private void actionLoadPdf(String path){
        progressDialog = ProgressDialog.show(CetakActivity.this, "", "Mohon tunggu ...", true);
        webView.setWebViewClient(new WebViewClient(){

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                //super.onPageStarted(view, url, favicon);
                progressDialog.show();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                //super.onPageFinished(view, url);
                webView.loadUrl("javascript:(function() { " +
                        "document.querySelector('[role=\"toolbar\"]').remove();})()");
                progressDialog.dismiss();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                //super.onReceivedError(view, request, error);
                Toast.makeText(CetakActivity.this, error.toString(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
        webView.loadUrl(path);
    }

    private void downloadDok(String dokUrl, String title){
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(dokUrl));
        String judul = title.replace("/", "_");
        request.setTitle(judul);

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB){
            request.allowScanningByMediaScanner();
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        }

        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, judul + ".pdf");
        DownloadManager downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        request.setMimeType("application/pdf");
        request.allowScanningByMediaScanner();
        request.setAllowedNetworkTypes(DownloadManager.Request.NETWORK_MOBILE | DownloadManager.Request.NETWORK_WIFI);
        downloadManager.enqueue(request);

    }

    @Override
    public void onClick(View v) {
        if (v == bDownload){
            downloadDok(pdfUrl, sNoDokumen);
        }
    }
}
