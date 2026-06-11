package com.ipmf.barc_demo.accompaniment;



import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationListener;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.location_gps.GpsUtils;
import com.ipmf.barc_demo.models.SkipPojo;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.CommonClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SkipActivity extends AppCompatActivity implements GoogleApiClient.ConnectionCallbacks,
        GoogleApiClient.OnConnectionFailedListener, LocationListener {

    @BindView(R.id.spn_skip)
    Spinner spn_skip;
    @BindView(R.id.etxt_other)
    EditText etxt_other;
    @BindView(R.id.txt_other)
    TextView txt_other;
    @BindView(R.id.etxt_survey_id)
    EditText etxt_survey_id;
    @BindView(R.id.btn_submit)
    Button btn_submit;
    String skip_type="";
    String[] reason = {"Select Skip Type","Skip – 1 Household",
            "Open Plot","Building (entry not allowed)","Shop","Skipped - Student/Hostel","Ineligible - Student/Hostel","Other"};
    SqliteHelper sqliteHelper;
    SharedPrefHelper sharedPrefHelper;
    Context context = this;
    String user_id="";
    private GoogleApiClient mGoogleApiClient;
    private LocationRequest mLocationRequest;
    Location mLastLocation;
    String altitude;
    private String latitude;
    private String longitude;
    private boolean isGPS;
    String survey_id = "";
    String skip_status = "0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_skip);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        ButterKnife.bind(this);
        setTitle(R.string.skip);
        sqliteHelper = new SqliteHelper(SkipActivity.this);
        sharedPrefHelper = new SharedPrefHelper(SkipActivity.this);
        Bundle bundle = getIntent().getExtras();
        if (bundle!=null){
            survey_id = bundle.getString("survey_id", "");
            etxt_survey_id.setText(survey_id);
        }

        if (etxt_survey_id.getText().toString().trim().length()==0){
//            etxt_survey_id.setEnabled(true);
            etxt_survey_id.setText(sharedPrefHelper.getString("last_survey_id", ""));
        }


        user_id = Encrypted_User_id;

        getGPS();
        skipSpinner();



        btn_submit.setOnClickListener(v -> {
            Date c = Calendar.getInstance().getTime();
            SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.getDefault());
            String formattedDate = df.format(c);
            SkipPojo skipPojo = new SkipPojo();
            skipPojo.setUser_id(user_id);
            skipPojo.setCluster_name(sharedPrefHelper.getString("cluster_no",""));
            skipPojo.setTown_type(sharedPrefHelper.getString("town_village_class", ""));
            skipPojo.setSkipped_reason(skip_type);
//            skipPojo.setOther_reason(etxt_other.getText().toString().trim());
            skipPojo.setOther_reason(sharedPrefHelper.getString("phase_name",""));
            skipPojo.setSkipped_at(formattedDate);
            skipPojo.setLattitude(latitude);
            skipPojo.setLongitude(longitude);
            skipPojo.setSkip_status(skip_status);
            skipPojo.setSurvey_id(etxt_survey_id.getText().toString().trim());
            if (!skip_type.equals("")) {
                if (etxt_other.getVisibility()==View.VISIBLE) {
                    if (etxt_other.getText().toString().trim().length()!=0) {
                        long local_id = sqliteHelper.saveSkipDataInTable(skipPojo);
                        if (CommonClass.isInternetOn(context)) {
                            if (etxt_survey_id.getText().toString().trim().length()>0) {
                                sendSkipData(skipPojo, local_id);
                            }else {
                                etxt_survey_id.setError("Please enter survey id");
                                etxt_survey_id.requestFocus();
                            }
                        } else {
                            if (etxt_survey_id.getText().toString().trim().length()==0){
                                etxt_survey_id.setError("Please enter survey id");
                                etxt_survey_id.requestFocus();
                            } else {
                                int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no", ""));
                                if (skip_type.equalsIgnoreCase("Skip – 1 Household") || skip_type.equalsIgnoreCase("Skip – 2 Household") ||
                                        skip_type.equalsIgnoreCase("Skip – 3 Household") || skip_type.equalsIgnoreCase("Skip – 4 Household") || skip_type.equalsIgnoreCase("Skip – 5 Household")) {
                                    skip_count++;
                                }
                                if (skip_status.equals("1")) {
                                    sqliteHelper.updateSkipCount2("cluster", skip_count, "cluster_no", sharedPrefHelper.getString("cluster_no", ""), skip_type);
                                }
//                                sqliteHelper.updateSkipCount2("cluster", skip_count, "cluster_no", sharedPrefHelper.getString("cluster_no", ""), skip_type);
                                Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
                                onBackPressed();
                            }
                        }
//                        sendSkipData();
                    } else {
                        etxt_other.setError("Please Specify");
                        etxt_other.requestFocus();
                    }
                }else {
                    long local_id = sqliteHelper.saveSkipDataInTable(skipPojo);
                    if (CommonClass.isInternetOn(context)) {
                        if (etxt_survey_id.getText().toString().trim().length()>0) {
                            sendSkipData(skipPojo, local_id);
                        }else {
                            etxt_survey_id.setError("Please enter survey id");
                            etxt_survey_id.requestFocus();
                        }
                    } else {
                        if (etxt_survey_id.getText().toString().trim().length()==0){
                            etxt_survey_id.setError("Please enter survey id");
                            etxt_survey_id.requestFocus();
                        } else {
                            int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no", ""));
                            if (skip_type.equalsIgnoreCase("Skip – 1 Household") || skip_type.equalsIgnoreCase("Skip – 2 Household") ||
                                    skip_type.equalsIgnoreCase("Skip – 3 Household") || skip_type.equalsIgnoreCase("Skip – 4 Household") || skip_type.equalsIgnoreCase("Skip – 5 Household")) {
                                skip_count++;
                            }
                            if (skip_status.equals("1")) {
                                sqliteHelper.updateSkipCount2("cluster", skip_count, "cluster_no", sharedPrefHelper.getString("cluster_no", ""), skip_type);
                            }
//                            sqliteHelper.updateSkipCount2("cluster", skip_count, "cluster_no", sharedPrefHelper.getString("cluster_no", ""), skip_type);
                            Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        }
                    }
//                    sendSkipData();
                }
            } else {
                Toast.makeText(getApplicationContext(), "Please select skip type", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendSkipData(SkipPojo skipPojo, long local_id) {
        AlertDialogClass.showProgressDialog(context);
        /*JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("user_id", user_id);
            jsonObject.put("cluster_name", sharedPrefHelper.getString("cluster_no",""));
            jsonObject.put("town_type", sharedPrefHelper.getString("town_village_class", ""));
            jsonObject.put("skipped_reason", skip_type);
            jsonObject.put("other_reason", etxt_other.getText().toString().trim());
            jsonObject.put("skipped_at", formattedDate);
            jsonObject.put("lattitude", latitude);
            jsonObject.put("longitude", longitude);

        } catch (JSONException e) {
            e.printStackTrace();
        }*/
        Gson gson = new Gson();
        String data = gson.toJson(skipPojo);
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, data);

        ApiClient.getClient().create(BARC_API.class).sendSkipData(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    String success = jsonObject.optString("success");
                    String message = jsonObject.optString("message");
                    if (success.equals("1")) {
                        Toast.makeText(getApplicationContext(), "" + message, Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                        int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
                        if (skip_type.equalsIgnoreCase("Skip – 1 Household") || skip_type.equalsIgnoreCase("Skip – 2 Household") ||
                                skip_type.equalsIgnoreCase("Skip – 3 Household") || skip_type.equalsIgnoreCase("Skip – 4 Household") || skip_type.equalsIgnoreCase("Skip – 5 Household")) {
                            skip_count++;
                        }
                        if (skip_status.equals("1")) {
                            sqliteHelper.updateSkipCount2("cluster", skip_count, "cluster_no", sharedPrefHelper.getString("cluster_no", ""), skip_type);
                        }
                        sqliteHelper.updateFlag("skip", "local_id = '"+local_id+"'");
                        onBackPressed();
                    } else {
                        Toast.makeText(getApplicationContext(), "Please try again", Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                    }
                } catch (Exception e) {
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(getApplicationContext(), "Fail", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(getApplicationContext(), "Fail", Toast.LENGTH_SHORT).show();
                AlertDialogClass.showProgressDialog(context);
            }
        });
    }

    private void skipSpinner(){
        String skipped_reason = sqliteHelper.getSkipReason(sharedPrefHelper.getString("cluster_no",""));
        if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Rural")) {
//            int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
            if (skipped_reason.equals("Submitted")) {
                reason[1] = "Skip – 1 Household";
            } else if (skipped_reason.contains("1")) {
                reason[1] = "Skip – 2 Household";
            }else if (skipped_reason.contains("2")) {
                reason[1] = "Skip – 3 Household";
            }
        } else if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Urban")) {
//            int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
            if (skipped_reason.equals("Submitted")) {
                reason[1] = "Skip – 1 Household";
            } else if (skipped_reason.contains("1")) {
                reason[1] = "Skip – 2 Household";
            }else if (skipped_reason.contains("2")) {
                reason[1] = "Skip – 3 Household";
            } else if (skipped_reason.contains("3")) {
                reason[1] = "Skip – 4 Household";
            } else if (skipped_reason.contains("4")) {
                reason[1] = "Skip – 5 Household";
            }
        }
        ArrayAdapter skipAdapter = new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, reason);
        skipAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_skip.setAdapter(skipAdapter);

        spn_skip.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                skip_type="";
                if (!spn_skip.getSelectedItem().toString().trim().equals("Select Skip Type")){
                    skip_type = spn_skip.getSelectedItem().toString().trim();
                    if (skip_type.contains("Household")){
                        skip_status = "1";
                    } else {
                        skip_status = "0";
                    }

                    if (spn_skip.getSelectedItem().toString().trim().equals("Other")) {
                        txt_other.setVisibility(View.VISIBLE);
                        etxt_other.setVisibility(View.VISIBLE);
                    } else {
                        txt_other.setVisibility(View.GONE);
                        etxt_other.setVisibility(View.GONE);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) onBackPressed();
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        MenuItem home = menu.findItem(R.id.home_icon);
        home.setVisible(false);
        MenuItem logout = menu.findItem(R.id.logout);
        logout.setVisible(false);
        return true;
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
        if (ActivityCompat.checkSelfPermission(SkipActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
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
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }
}