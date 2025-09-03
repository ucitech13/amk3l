package com.pln.amk3l.Lapork3l;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.ProgressDialog;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.media.MediaScannerConnection;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.FileProvider;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.RequestParams;
import com.loopj.android.http.TextHttpResponseHandler;
import com.pln.amk3l.BuildConfig;
import com.pln.amk3l.Data.URLConstant;
import com.pln.amk3l.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import cz.msebera.android.httpclient.Header;
import es.dmoral.toasty.Toasty;

public class LaporActivity extends AppCompatActivity implements View.OnClickListener{

    private Spinner spinJudul, spinKategori;
    private ArrayAdapter<String> spinJudulAdapter, spinKategoriAdapter;
    private List<String> listJudul = new ArrayList<String>();
    private List<String> listKategori = new ArrayList<String>();
    private TextView tPath;
    private Button bSubmit;
    private EditText etKeterangan;
    private ImageView ivAdd, ivThumb;
    private String sRealPathFile;
    private AsyncHttpClient client;
    private static final String IMAGE_DIRECTORY = "/AMK3L";

    private File mediaFile;

//    Uri fileUri;
//    Bitmap bitmap, decoded;
    public final int REQUEST_CAMERA = 0;
    public final int SELECT_FILE = 1;
    int bitmap_size = 40; // image quality 1 - 100;
    int max_resolution_image = 800;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lapor);

        initialize();

        if (shouldAskPermissions()) {
            askPermissions();
        }
    }

    private void initialize(){
        //init toolbar
        Toolbar toolbar = findViewById(R.id.toolbarLapor);
        setSupportActionBar(toolbar);
        TextView toolbarTitle = (TextView)toolbar.getChildAt(0);
        Typeface typeFace = Typeface.createFromAsset(getAssets(), "Sansation_Bold.ttf");
        toolbarTitle.setTypeface(typeFace);
        getSupportActionBar().setTitle("Lapor K3L");

        spinJudul = findViewById(R.id.spinnerLaporan);
        spinKategori = findViewById(R.id.spinnerKategori);

        for (int i = 0; i < spinLabelJudul.length; i++) {
            listJudul.add(spinLabelJudul[i]);
        }

        spinJudulAdapter = new ArrayAdapter<String>(this, R.layout.spinner_item_black, listJudul);
        spinJudul.setAdapter(spinJudulAdapter);
        spinJudul.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("cekSpinJudul", "Spin judul val: " + spinJudul.getSelectedItemPosition());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        for (int i = 0; i < spinLabelKategori.length; i++) {
            listKategori.add(spinLabelKategori[i]);
        }

        spinKategoriAdapter= new ArrayAdapter<String>(this, R.layout.spinner_item_black, listKategori);
        spinKategori.setAdapter(spinKategoriAdapter);
        spinKategori.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Log.d("cekSpinKateg", "Spin kateg val: " + spinKategori.getSelectedItemPosition());
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });


        tPath = findViewById(R.id.txtPathThumb);

        bSubmit = findViewById(R.id.btnSubmit);
        bSubmit.setOnClickListener(this);

        etKeterangan = findViewById(R.id.txtKeterangan);

        ivAdd = findViewById(R.id.btnAddGambar);
        ivAdd.setOnClickListener(this);

        ivThumb = findViewById(R.id.ivThumb);
    }

    private String[] spinLabelJudul = new String[] {
            "Keselamatan Kerja",
            "Kesehatan Kerja",
            "Keamanan",
            "Lingkungan"
    };

    private String[] spinLabelKategori = new String[] {
            "Unsafe Action",
            "Safe Action",
            "Unsafe Condition",
            "Safe Condition"
    };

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

    private void actSubmitLaporan(String kodelaporan, String kodekategori, String pathfile, String keterangan){
        try{
            final ProgressDialog loading = new ProgressDialog(this);
            loading.setMessage("Mohon tunggu...");
            loading.setCancelable(true);
            loading.setOnCancelListener(new DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(DialogInterface dialog) {
                    client.cancelRequests(LaporActivity.this, true);
                }
            });
            loading.show();

            String tokene = "ms6HBFuZ%e>8v43Ha]Gy56eY7PrC9*(R";

            File myLampiran = new File(pathfile);

            RequestParams params = new RequestParams();

            params.put("token", tokene);
            params.put("judul", kodelaporan);
            params.put("kategori", kodekategori);
            params.put("keterangan", keterangan);
            params.put("file_laporans", myLampiran);
            Log.d("cekParamLapor", params.toString());

            client = new AsyncHttpClient();
            client.post(this, URLConstant.lapor, params, new TextHttpResponseHandler() {
                @Override
                public void onFailure(int statusCode, Header[] headers, String responseString, Throwable throwable) {
                    loading.dismiss();
                    Log.d("gagalLapor", statusCode + " " + throwable.getMessage());
                    Toasty.error(LaporActivity.this, throwable.getMessage() + " " + statusCode, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onSuccess(int statusCode, Header[] headers, String responseString) {
                    loading.dismiss();
                    Log.d("suksesLapor", responseString);
                    try {
                        JSONObject jsonObject = new JSONObject(responseString);
                        int statuse = jsonObject.getInt("status");
                        String pesane = jsonObject.getString("message");

                        if (statuse == 1){
                            Toasty.success(LaporActivity.this, pesane, Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toasty.error(LaporActivity.this, pesane, Toast.LENGTH_SHORT).show();
                            finish();
                        }

                    } catch (JSONException ex){
                        ex.printStackTrace();
                    }
                }
            });


        } catch (FileNotFoundException e){
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        if (v == bSubmit){
            String path = tPath.getText().toString();
            String kode_judullaporan = String.valueOf(spinJudul.getSelectedItemPosition());
            String kode_Kategori = String.valueOf(spinKategori.getSelectedItemPosition());
            String ket = etKeterangan.getText().toString();

            if(path.isEmpty()){
                Toasty.warning(this, "File pendukung wajib ada", Toast.LENGTH_SHORT).show();
            } else {
                actSubmitLaporan(kode_judullaporan, kode_Kategori, sRealPathFile, ket);
            }

//            Log.d("cekpet", sRealPathFile);
        }

        if (v == ivAdd){
            selectImage();
        }
    }

    private void selectImage() {
        final CharSequence[] options = { "Ambil Foto", "Pilih dari Galeri","Batal" };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih file");

        builder.setItems(options, new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int item) {

                if (options[item].equals("Ambil Foto")) {
//                    Intent takePicture = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
//                    startActivityForResult(takePicture, 0);
                    showTakeCamera();

                } else if (options[item].equals("Pilih dari Galeri")) {
//                    Intent pickPhoto = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//                    startActivityForResult(pickPhoto , 1);
                    showChooser();

                } else if (options[item].equals("Batal")) {
                    dialog.dismiss();
                }
            }
        });
        builder.show();
    }

    private void showTakeCamera(){
//        Intent takePicture = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//        startActivityForResult(takePicture, URLConstant.INTENT_OPEN_CAMERA);

        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(new Date());
        mediaFile = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "Foto_Laporan_" + timeStamp + ".jpg");
        Intent takePicture = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
//            takePicture.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(mediaFile));
        takePicture.putExtra(MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(LaporActivity.this, BuildConfig.APPLICATION_ID + ".provider", mediaFile.getAbsoluteFile()));
        takePicture.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivityForResult(takePicture, URLConstant.INTENT_OPEN_CAMERA);
    }

    // Untuk resize bitmap
    public Bitmap getResizedBitmap(Bitmap image, int maxSize) {
        int width = image.getWidth();
        int height = image.getHeight();

        float bitmapRatio = (float) width / (float) height;
        if (bitmapRatio > 1) {
            width = maxSize;
            height = (int) (width / bitmapRatio);
        } else {
            height = maxSize;
            width = (int) (height * bitmapRatio);
        }
        return Bitmap.createScaledBitmap(image, width, height, true);
    }

    // Untuk menampilkan bitmap pada ImageView
//    private void setToImageView(Bitmap bmp) {
//        //compress image
//        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
//        bmp.compress(Bitmap.CompressFormat.JPEG, bitmap_size, bytes);
//        decoded = BitmapFactory.decodeStream(new ByteArrayInputStream(bytes.toByteArray()));
//
//        //menampilkan gambar yang dipilih dari camera/gallery ke ImageView
//        ivThumb.setImageBitmap(decoded);
//    }


    private void showChooser(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(
                    Intent.createChooser(intent, "Select a File to Upload"),
                    URLConstant.INTENT_FILEMANAGER);
        } catch (android.content.ActivityNotFoundException ex) {
            // Potentially direct the user to the Market with a Dialog
            Toast.makeText(this, "Please install a File Manager.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d("onActivityResult", "requestCode " + requestCode + ", resultCode " + resultCode);

        switch (requestCode) {
            case URLConstant.INTENT_FILEMANAGER:
                if (resultCode == RESULT_OK && data != null) {
                    // Get the Uri of the selected file
                    Uri uri = data.getData();
                    Log.d("ikiUri", "File Uri: " + uri.toString());
                    // Get the path
                    String path = getPathFromURI(LaporActivity.this ,uri);
                    Log.d("ikiPath", "File Path: " + path);

                    sRealPathFile = path;
                    tPath.setText(path);

                    //set to iv
                    final Uri imageUri = data.getData();
//                        final InputStream imageStream = getContentResolver().openInputStream(imageUri);
//                        final Bitmap selectedImage = BitmapFactory.decodeStream(imageStream);
//                        ivThumb.setImageBitmap(selectedImage);
                    ivThumb.setImageURI(imageUri);
//                    try {
//
//                    } catch (FileNotFoundException e) {
//                        e.printStackTrace();
//                        Toast.makeText(LaporActivity.this, "Something went wrong", Toast.LENGTH_LONG).show();
//                    }
                }
                break;
            case URLConstant.INTENT_OPEN_CAMERA:
//                if (resultCode == RESULT_OK && data != null) {
//                    Log.e("cekRest", data.toString());
//                    Bitmap selectedImage = (Bitmap) data.getExtras().get("data");
////                    ivThumb.setImageBitmap(selectedImage);
//
//                    Uri uri = getImageUri(this, selectedImage);
//                    Log.d("ikiUriF", "File Uri: " + uri.toString());
//                    // Get the path
////                    String path = getPathFromURI(LaporActivity.this ,uri);
//                    String path = getRealPathFromURI(uri);
//                    Log.d("ikiPathF", "File Path: " + path);
//
//                    sRealPathFile = path;
//                    tPath.setText(path);
//
//                    //set to iv
//                    ivThumb.setImageURI(uri);

//                    Bundle extras = data.getExtras();
//                    Bitmap imageBitmap = (Bitmap) extras.get("data");
//                    ivThumb.setImageBitmap(imageBitmap);
//
//                    try {
//                        Log.e("CAMERA", fileUri.getPath());
//
//                        bitmap = BitmapFactory.decodeFile(fileUri.getPath());
//                        setToImageView(getResizedBitmap(bitmap, max_resolution_image));
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                    }

                    try {
                        BitmapFactory.Options options = new BitmapFactory.Options();
                        options.inJustDecodeBounds = false;
                        options.inPreferredConfig = Bitmap.Config.RGB_565;
                        options.inDither = true;
                        Bitmap myBitmap = BitmapFactory.decodeFile(mediaFile.getAbsolutePath(), options);
                        myBitmap = ThumbnailUtils.extractThumbnail(myBitmap, 100, 100);
                        Matrix m = new Matrix();
//                        m.postRotate(neededRotation(mediaFile));
                        myBitmap = Bitmap.createBitmap(myBitmap,
                                0, 0, myBitmap.getWidth(), myBitmap.getHeight(),
                                m, false);

//                        ivThumb.setImageBitmap(myBitmap);
                        if(mediaFile.exists()){

                            Bitmap bitmapThumb = BitmapFactory.decodeFile(mediaFile.getAbsolutePath());
                            ivThumb.setImageBitmap(bitmapThumb);

                        }
                        sRealPathFile = mediaFile.getAbsolutePath();
                        tPath.setText(sRealPathFile);
                        Log.d("ikilho", sRealPathFile);

//                    OutputStream os = new BufferedOutputStream(new FileOutputStream(mediaFile));
//                    myBitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);
//                    os.close();
//                        ImageList xImageList = new ImageList();
//                        xImageList.setFile(mediaFile.getAbsolutePath());
//                        xImageList.setBitmap(myBitmap);
//                        xImageList.setId(imageList.size() + 1);
//                        imageList.add(xImageList);
//                        Collections.sort(imageList, new Comparator<ImageList>() {
//                            @Override
//                            public int compare(ImageList lhs, ImageList rhs) {
//                                String xID1 = String.valueOf(lhs.getId());
//                                String xID2 = String.valueOf(rhs.getId());
//                                return xID2.compareTo(xID1);
//                            }
//                        });
//                        cardMedia.setVisibility(View.VISIBLE);
//                        recyclerView.setVisibility(View.VISIBLE);
//                        imageAdapter.notifyDataSetChanged();
//                        recyclerView.getLayoutManager().scrollToPosition(0);
                    } catch (Exception e) {
                        Log.e("", "FC: " + e.getMessage());
                        e.printStackTrace();
                    }

//                }
                break;
        }
    }

    public String getRealPathFromURI(Uri contentUri) {
        String[] proj = { MediaStore.Images.Media.DATA };
        Cursor cursor = managedQuery(contentUri, proj, null, null, null);
        int column_index = cursor
                .getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        return cursor.getString(column_index);
    }

    public Uri getImageUri(Context inContext, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "K3L_Foto", null);
        return Uri.parse(path);
    }

    public static String getPathFromURI(final Context context, final Uri uri) {

        final boolean isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT;

        // DocumentProvider
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            // ExternalStorageProvider
            if (isExternalStorageDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                final String type = split[0];

                if ("primary".equalsIgnoreCase(type)) {
                    return Environment.getExternalStorageDirectory() + "/" + split[1];
                }
            }
            // DownloadsProvider
            else if (isDownloadsDocument(uri)) {

                final String id = DocumentsContract.getDocumentId(uri);
                final Uri contentUri = ContentUris.withAppendedId(Uri.parse("content://downloads/public_downloads"), Long.valueOf(id));

                return getDataColumn(context, contentUri, null, null);
            }
            // MediaProvider
            else if (isMediaDocument(uri)) {
                final String docId = DocumentsContract.getDocumentId(uri);
                final String[] split = docId.split(":");
                final String type = split[0];

                Uri contentUri = null;
                if ("image".equals(type)) {
                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                } else if ("video".equals(type)) {
                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                } else if ("audio".equals(type)) {
                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
                }

                final String selection = "_id=?";
                final String[] selectionArgs = new String[] {
                        split[1]
                };

                return getDataColumn(context, contentUri, selection, selectionArgs);
            }
        }
        // MediaStore (and general)
        else if ("content".equalsIgnoreCase(uri.getScheme())) {
            return getDataColumn(context, uri, null, null);
        }
        // File
        else if ("file".equalsIgnoreCase(uri.getScheme())) {
            return uri.getPath();
        }

        return null;
    }

    public static String getDataColumn(Context context, Uri uri, String selection,
                                       String[] selectionArgs) {

        Cursor cursor = null;
        final String column = "_data";
        final String[] projection = {
                column
        };

        try {
            cursor = context.getContentResolver().query(uri, projection, selection, selectionArgs,
                    null);
            if (cursor != null && cursor.moveToFirst()) {
                final int column_index = cursor.getColumnIndexOrThrow(column);
                return cursor.getString(column_index);
            }
        } finally {
            if (cursor != null)
                cursor.close();
        }
        return null;
    }

    public static boolean isExternalStorageDocument(Uri uri) {
        return "com.android.externalstorage.documents".equals(uri.getAuthority());
    }

    public static boolean isDownloadsDocument(Uri uri) {
        return "com.android.providers.downloads.documents".equals(uri.getAuthority());
    }

    public static boolean isMediaDocument(Uri uri) {
        return "com.android.providers.media.documents".equals(uri.getAuthority());
    }
}
