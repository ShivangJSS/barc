/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textview.MaterialTextView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.SelectionActivity;
import com.ipmf.barc_demo.location_gps.GpsUtils;
import com.ipmf.barc_demo.login.DataDownloadInput;
import com.ipmf.barc_demo.login.LoginActivity;
import com.ipmf.barc_demo.models.LogoutModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.CommonClass;
import com.ipmf.barc_demo.utils.MyJSON;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;

import butterknife.BindView;
import butterknife.ButterKnife;
import cn.pedant.SweetAlert.SweetAlertDialog;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UpdateQuestions extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, LocationListener {
    private static final String TAG = "Update_Survey";
    @BindView(R.id.btn_submit)
    MaterialButton btn_submit;
    @BindView(R.id.btn_start_survey)
    MaterialButton btn_start_survey;
    @BindView(R.id.spn_select_survey)
    Spinner spn_select_survey;
    @BindView(R.id.tv_person_name)
    MaterialTextView tv_person_name;

    /*normal widgets*/
    private Context context=this;
    private SharedPrefHelper sharedPrefHelper;
    private ArrayList<String> surveySpnAL;
    //for location GPS
    private GoogleApiClient mGoogleApiClient;
    private LocationRequest mLocationRequest;
    Location mLastLocation;
    String altitude;
    private String latitude;
    private String longitude;
    private boolean isGPS;
    LocationManager manager = null;
    public static String Encrypted_User_id = "";
    public static String Encrypted_User_name = "";
    public static String Encrypted_supervisor_id = "";
    public static String Encrypted_supervisor_name = "";
    public static String Encrypted_token = "";
    SqliteHelper sqliteHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_questions);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        ButterKnife.bind(this);
        setTitle(R.string.main_menu);
        initialization();
        sqliteHelper = new SqliteHelper(getApplicationContext());
        /*get intent values here*/
        Bundle bundle=getIntent().getExtras();
        if (bundle!=null) {
        }

        try {
            Encrypted_User_id = sharedPrefHelper.getString("user_id", "");
            Encrypted_User_name = sharedPrefHelper.getString("user_name", "");
            Encrypted_supervisor_id = sharedPrefHelper.getString("supervisor_id", "");
            Encrypted_supervisor_name = sharedPrefHelper.getString("supervisor_name", "");
            Encrypted_token = sharedPrefHelper.getString("Token", "");
//            Encrypted_User_id = EncryptionUtil.decrypt(sharedPrefHelper.getString("user_id", ""), SECRET_KEY2);;
//            Encrypted_User_name = EncryptionUtil.decrypt(sharedPrefHelper.getString("user_name", ""), SECRET_KEY2);;
//            Encrypted_supervisor_id = EncryptionUtil.decrypt(sharedPrefHelper.getString("supervisor_id", ""), SECRET_KEY2);;
//            Encrypted_supervisor_name = EncryptionUtil.decrypt(sharedPrefHelper.getString("supervisor_name", ""), SECRET_KEY2);;
//            Encrypted_token = EncryptionUtil.decrypt(sharedPrefHelper.getString("Token", ""), SECRET_KEY2);
        } catch (Exception e) {
            Log.d("fsf" , ""+e);
        }

        getGPS();
        setSurveySpinner();
        setButtonClick();

        tv_person_name.setText( "Welcome "+Encrypted_User_name);
    }
    @Override
    protected void onResume() {
        super.onResume();
//        int count = sqliteHelper.getRowCount("nccs_matrix");
//        if (count < 143) {
//            download_city("nccs_matrix", sharedPrefHelper.getString("user_id", ""));
//        }
        PackageInfo pInfo = null;
        try {
            pInfo = context.getPackageManager().getPackageInfo(getPackageName(), 0);
            String app_version = pInfo.versionName;
            Log.i(TAG, "onResume: "+app_version);
            sharedPrefHelper.setString("build_version", app_version);
            String version=sharedPrefHelper.getString("version", app_version);
            if (!version.equalsIgnoreCase(app_version)) {
                Intent intent = new Intent(UpdateQuestions.this, UpdateAppActivity.class);
                startActivity(intent);
                finish();
            }

        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void download_city(String table, String user_id) {
        DataDownloadInput dataDownloadInput = new DataDownloadInput();
        dataDownloadInput.setTable_name(table);
        dataDownloadInput.setUser_id(user_id);

        Gson gson = new Gson();
        String data = gson.toJson(dataDownloadInput);
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, data);

        ApiClient.getClient().create(BARC_API.class).saveCities(body).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    JsonArray data = response.body();
                    if (data != null && data.size() > 0) {
                        Log.d("City Download", "Downloaded " + data.size() + " rows from table: " + table);

                        // Drop old data and save new one
                        sqliteHelper.dropTable(table);
                        for (int i = 0; i < data.size(); i++) {
                            JSONObject singleData = new JSONObject(data.get(i).toString());
                            Iterator<String> keys = singleData.keys();
                            ContentValues contentValues = new ContentValues();
                            while (keys.hasNext()) {
                                String key = keys.next();
                                contentValues.put(key, singleData.getString(key));
                            }
                            sqliteHelper.saveMasterTable(contentValues, table);
                        }
                    } else {
                        Log.w("City Download", "No data found to download for table: " + table);
                    }

                } catch (Exception e) {
                    Log.e("City Download", "Error parsing or saving city data", e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                Log.e("City Download", "Failed to download city data", t);
            }
        });
    }

    private void setSurveySpinner() {
        //surveySpnAL.add(0, getString(R.string.select_survey));
        surveySpnAL.add(0, "Survey");
        ArrayAdapter arrayAdapter=new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, surveySpnAL);
        spn_select_survey.setAdapter(arrayAdapter);
        spn_select_survey.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setButtonClick() {
        btn_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CommonClass.isInternetOn(context)) {
                    if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
                        callDownloadSurveyApiPP();
                    } else {
                        callDownloadSurveyApi();
                    }
                } else {
                    CommonClass.showPopupForNoInternet(context);
                }
            }
        });
        btn_start_survey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                downloadBlockQuestions();
                if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    buildAlertMessageNoGps();
                }else if(sharedPrefHelper.getString("download_survey", "").equals("download_survey")){
                    showPopupDownloadSurvey();
                }
                else {
                    Intent intent = new Intent(UpdateQuestions.this, MainMenu.class);
                    startActivity(intent);
                }

            }
        });
    }

    public void downloadBlockQuestions() {
        ApiClient.getClient().create(BARC_API.class).getBlockQuestions().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    //JSONObject data=new JSONObject(response.body().toString().trim());
                    JsonObject data = response.body();
                    if (data != null) {
                        sqliteHelper.dropTable("block_question");
                        Log.i("City Data ", data.toString());

                        // Get the JsonArray from the JsonObject

                        // Step 1: Retrieve the "language_group" JsonArray
                        JsonArray languageGroupArray = data.getAsJsonArray("language_group");

                        if (languageGroupArray != null && languageGroupArray.size() > 0) {
                            // Step 2: Loop through each "language_group" object
                            for (int i = 0; i < languageGroupArray.size(); i++) {
                                JsonObject languageGroupObject = languageGroupArray.get(i).getAsJsonObject();

                                // Step 3: Retrieve the "group" JsonArray from the language group object
                                JsonArray groupArray = languageGroupObject.getAsJsonArray("group");

                                if (groupArray != null && groupArray.size() > 0) {
                                    // Step 4: Loop through each "group" object
                                    for (int j = 0; j < groupArray.size(); j++) {
                                        JsonObject groupObject = groupArray.get(j).getAsJsonObject();

                                        // Step 5: Retrieve the "questions" JsonArray from the group object
                                        JsonArray questionsArray = groupObject.getAsJsonArray("questions");

                                        if (questionsArray != null) {
                                            // Step 6: Iterate through the questions array and log each question
                                            for (int k = 0; k < questionsArray.size(); k++) {
                                                try {
//                                                    String question = questionsArray.get(k).getAsString();
//                                                    Log.i("Question", question);
                                                    JsonObject jo = questionsArray.get(k).getAsJsonObject();
                                                    String questionId = jo.get("question_id").getAsString();
                                                    String questionText = jo.get("question_name").getAsString();
                                                    String questionLang = jo.get("language_id").getAsString();
                                                    JsonArray optionArray = jo.getAsJsonArray("question_options");
                                                    String questionOptions = "";
                                                    for (int l = 0; l < optionArray.size(); l++) {
                                                        JsonObject jsonOption = optionArray.get(l).getAsJsonObject();
                                                        if (questionOptions.equals("")) {
                                                            questionOptions = jsonOption.get("option_value").getAsString();
                                                        } else {
                                                            questionOptions = questionOptions + ",," + jsonOption.get("option_value").getAsString();
                                                        }
                                                        Log.i("Option", questionOptions);
                                                    }
                                                    sqliteHelper.saveBlockQuestionsData(questionId, questionText, questionLang, questionOptions);
                                                } catch (Exception e ){
                                                    Log.d("dsf", ""+e);
                                                    Log.d("dsf", ""+e);
                                                }
                                            }
                                        } else {
                                            Log.e("Error", "Questions array not found.");
                                        }
                                    }
                                } else {
                                    Log.e("Error", "Group array not found.");
                                }
                            }

                        } else {
                            Log.e("Error", "language_group array not found.");
                        }
                    } else {
                        Log.e("Error", "Response body is null.");
                    }

//                    for (int i = 0; i < data.size(); i++) {
//                        JSONObject singledata = new JSONObject(data.get(i).toString());
//                        Iterator keys = singledata.keys();
//                        ContentValues contentValues = new ContentValues();
//                        while (keys.hasNext()) {
//                            String currentDynamicKey = (String) keys.next();
//                            contentValues.put(currentDynamicKey, singledata.get(currentDynamicKey).toString());
//                        }
//                        sqliteHelper.saveMasterTable(contentValues, table);
//                    }


                } catch (Exception s) {
                    s.printStackTrace();
                    Log.d("fdsf", ""+s);
//                    mprogressDialog.dismiss();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
//                mprogressDialog.dismiss();
//                mprogressDialog.dismiss();
            }
        });
    }

    private void buildAlertMessageNoGps() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Your GPS seems to be disabled, do you want to enable it?")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(@SuppressWarnings("unused") final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                        dialog.cancel();
                        //exit form app while choosing 'No'
                        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                        homeIntent.addCategory( Intent.CATEGORY_HOME );
                        homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(homeIntent);
                        finish();
                    }
                });
        final AlertDialog alert = builder.create();
        alert.show();
    }

    private void getGPS() {
        new GpsUtils(this).turnGPSOn(new GpsUtils.onGpsListener() {
            @Override
            public void gpsStatus(boolean isGPSEnable) {
                // turn on GPS
                isGPS = isGPSEnable;
            }
        });
        buildGoogleApiClient();
    }
    synchronized void buildGoogleApiClient() {
        mGoogleApiClient = new GoogleApiClient.Builder(this)
                .addConnectionCallbacks((GoogleApiClient.ConnectionCallbacks) this)
                .addOnConnectionFailedListener((GoogleApiClient.OnConnectionFailedListener) this)
                .addApi(LocationServices.API)
                .build();
        //mGoogleApiClient.connect();

    }
    @Override
    public void onConnected(Bundle bundle) {
        mLocationRequest = LocationRequest.create();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(100); // Update location every second
        if (ActivityCompat.checkSelfPermission(UpdateQuestions.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        LocationServices.FusedLocationApi.requestLocationUpdates(mGoogleApiClient, mLocationRequest, (com.google.android.gms.location.LocationListener) this);
        mLastLocation = LocationServices.FusedLocationApi.getLastLocation(
                mGoogleApiClient);
        if (mLastLocation != null) {
            latitude = String.valueOf(mLastLocation.getLatitude());
            longitude = String.valueOf(mLastLocation.getLongitude());
            altitude = String.valueOf(mLastLocation.getAltitude());
            sharedPrefHelper.setString("LAT", latitude);
            sharedPrefHelper.setString("LONG", longitude);
            sharedPrefHelper.setString("ALTI", altitude);
        }
    }

    @Override
    public void onConnectionSuspended(int i) {

    }

    @Override
    public void onLocationChanged(Location location) {
        latitude = String.valueOf(location.getLatitude());
        longitude = String.valueOf(location.getLongitude());

        System.out.println("latitude>>>>" + latitude);
        altitude = String.valueOf(location.getAltitude());
        //String Address=cf.getAddress(Double.parseDouble(latitude), Double.parseDouble(longitude));
        SharedPreferences pref = getApplicationContext().getSharedPreferences("GCMSetting", MODE_PRIVATE); // 0 - for private mode
        SharedPreferences.Editor editor = pref.edit();

        editor.putString("LATTITUDE>>>", latitude);
        editor.putString("LONGITUDE>>>", longitude);
        editor.putString("ALTITUDE>>>", altitude);
        sharedPrefHelper.setString("LAT", latitude);
        sharedPrefHelper.setString("LONG", longitude);
        sharedPrefHelper.setString("ALTI", altitude);


        //editor.putString("Address", Address);

        editor.commit(); // commit changes

        /*GlobalVars.LATTITUDE = Double.parseDouble(latitude);
        GlobalVars.LONGITUDE = Double.parseDouble(longitude);
        GlobalVars.ALTITUDE = Double.parseDouble(altitude);
        new Thread(new Runnable() {
            @Override
            public void run() {
                GlobalVars.Address=cf.getAddress(GlobalVars.LATTITUDE, GlobalVars.LONGITUDE);
            }
        });*/

       /* Float thespeed = location.getSpeed();
        Double lat=location.getLatitude();
        Double lng=location.getLongitude();*/
        // tv.setText("Location -"+String.valueOf(lat)+String.valueOf(lng)+"\n Speed: "+String.valueOf(thespeed));

        //Log.v("speed", String.valueOf(thespeed));

    }

    @Override
    protected void onStart() {
        super.onStart();
        if(!mGoogleApiClient.isConnected())
            mGoogleApiClient.connect();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // mGoogleApiClient.disconnect();
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    private void initialization() {
        sharedPrefHelper=new SharedPrefHelper(this);
        surveySpnAL=new ArrayList<>();
        manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (isInternetOn()) {
            checkStatus();
        }
    }

    private void callDownloadSurveyApi() {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).getBarcDemoJson().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "onResponse: "+jsonObject.toString());
                    String surveyJSON=jsonObject.toString();
                    //to save all JSON into json file
                    if (surveyJSON.length()>0) {
                        sharedPrefHelper.setString("download_survey", "done");
                        AlertDialogClass.dismissProgressDialog();
                        MyJSON.saveJSONToAsset(context, surveyJSON);
                        Intent intent=new Intent(UpdateQuestions.this, MainMenu.class);
                        startActivity(intent);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });
    }

    private void callDownloadSurveyApiPP() {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).getBarcDemoJsonPP().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "onResponse: "+jsonObject.toString());
                    String surveyJSON=jsonObject.toString();
                    //to save all JSON into json file
                    if (surveyJSON.length()>0) {
                        sharedPrefHelper.setString("download_survey", "done");
                        AlertDialogClass.dismissProgressDialog();
                        MyJSON.saveJSONToAsset(context, surveyJSON);
                        Intent intent=new Intent(UpdateQuestions.this, MainMenu.class);
                        startActivity(intent);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        if (item.getItemId()==R.id.home_icon) {
            if(sharedPrefHelper.getString("download_survey", "").equals("download_survey")){
                showPopupDownloadSurvey();
            }
            else {
                Intent intentMainMenu=new Intent(context, MainMenu.class);
                intentMainMenu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intentMainMenu);
            }
        }
        if (item.getItemId()==R.id.logout){
            sharedPrefHelper.setString("user_name_password", "");
            sharedPrefHelper.setString("user_name", "");
            sharedPrefHelper.setString("isLogin", "");
            Intent i=new Intent(context, SelectionActivity.class);
            // set the new task and clear flags
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
            //Logout(sharedPrefHelper.getString("user_id", ""));
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        MenuItem logoutItem = menu.findItem(R.id.logout);
        if (logoutItem != null) {
            logoutItem.setVisible(true); // ensure it's visible
        }
        return true;
    }

    private void showPopupDownloadSurvey() {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        pDialog.setTitleText("Download Survey!!")
                .setContentText("Download survey first before start the survey.")
                .setConfirmText("Ok")
                //.setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }
    private boolean isInternetOn() {

        ConnectivityManager connec = (ConnectivityManager) getSystemService(getBaseContext().CONNECTIVITY_SERVICE);

        assert connec != null;
        if (connec.getNetworkInfo(0).getState() == android.net.NetworkInfo.State.CONNECTED
                || connec.getNetworkInfo(0).getState() == android.net.NetworkInfo.State.CONNECTING
                || connec.getNetworkInfo(1).getState() == android.net.NetworkInfo.State.CONNECTING
                || connec.getNetworkInfo(1).getState() == android.net.NetworkInfo.State.CONNECTED) {
            return true;

        } else if (connec.getNetworkInfo(0).getState() == android.net.NetworkInfo.State.DISCONNECTED
                || connec.getNetworkInfo(1).getState() == android.net.NetworkInfo.State.DISCONNECTED) {
            return false;
        }
        return false;
    }
    private void Logout(String user_id){
        if (isInternetOn()) {
            LogoutModel logoutModel = new LogoutModel();
            logoutModel.setUser_id(user_id);
            //logoutModel.setFirebase_token(sharedPrefHelper.getString("Token",""));
            Gson gson = new Gson();
            String data = gson.toJson(logoutModel);
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(JSON, data);
            ProgressDialog mprogressDialog = ProgressDialog.show(context, "", getString(R.string.Please_wait), true);
            ApiClient.getClient().create(BARC_API.class).callLogout(body).enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    try {
                        JSONObject jsonObject = new JSONObject(response.body().toString().trim());
                        Log.e(TAG, "onResponse: " + jsonObject.toString());
                        String success = jsonObject.optString("success");
                        if (Integer.valueOf(success) == 1) {
                            sharedPrefHelper.setString("isLogin", "");
                            sharedPrefHelper.setString("user_id", "");
                            sharedPrefHelper.setString("user_name", "");
                            sharedPrefHelper.setString("user_name_password", "");
                            Intent i = new Intent(UpdateQuestions.this, LoginActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                            finish();
                        } else {
                            Snackbar.make(findViewById(android.R.id.content), "Please Enter Valid User & Password ", Snackbar.LENGTH_LONG).show();
                            mprogressDialog.dismiss();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    if (mprogressDialog.isShowing()) {
                        mprogressDialog.dismiss();
                    }
                }
            });
        }
        else{
            Snackbar.make(findViewById(android.R.id.content), "Internet is not available please try again!", Snackbar.LENGTH_LONG).show();
        }
    }
    private void checkStatus(){
        LogoutModel logoutModel = new LogoutModel();
        logoutModel.setUser_id(Encrypted_User_id);
        logoutModel.setFirebase_token(Encrypted_token);
        Gson gson = new Gson();
        String data = gson.toJson(logoutModel);
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, data);
        ApiClient.getClient2().create(BARC_API.class).callCheckStatus(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString().trim());
                    Log.e(TAG, "onResponse: " + jsonObject.toString());
                    String success = jsonObject.optString("success");
                    if (Integer.valueOf(success) == 2) {
                        sharedPrefHelper.setString("isLogin", "");
                        sharedPrefHelper.setString("user_id", "");
                        sharedPrefHelper.setString("user_name", "");
                        sharedPrefHelper.setString("user_name_password", "");
                        Intent i = new Intent(UpdateQuestions.this, LoginActivity.class);
                        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                        finish();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                //
            }
        });
    }
}
