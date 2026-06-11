package com.ipmf.barc_demo;

import static com.ipmf.barc_demo.rest_api.ApiClient.BASE_URL_APK;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.ipmf.barc_demo.activities.UpdateQuestions;
import com.ipmf.barc_demo.login.LoginActivity;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.utils.SharedPrefHelper;
import org.json.JSONException;
import org.json.JSONObject;
import butterknife.BindView;
import butterknife.ButterKnife;

public class SelectionActivity extends AppCompatActivity {

    @BindView(R.id.card_bi_listing)
    CardView card_bi_listing;
    @BindView(R.id.card_pp_listing)
    CardView card_pp_listing;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    SharedPrefHelper sharedPrefHelper;
    private boolean isProgressBar=false;
    private final int SPLASH_DISPLAY_LENGTH = 100;
    String version = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selection);
        ButterKnife.bind(this);

        sharedPrefHelper = new SharedPrefHelper(this);

        cardClicks();

        if(isInternetOn()) {

            downlaodVersionCode();
        }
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

    public String downlaodVersionCode() {
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, BASE_URL_APK+"rmappversion.php",
                new com.android.volley.Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            //getting the whole json object from the response
                            JSONObject obj = new JSONObject(response);
                            version = obj.getString("version");
                            Log.e("version", version);
                            sharedPrefHelper.setString("version", version);
                            checkLogin();
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
                ,
                new com.android.volley.Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                    }


                });
        requestQueue.add(stringRequest);
        return version;
    }

    private void checkLogin() {
        if (sharedPrefHelper.getString("isLogin", "").equals("1")) {
            isProgressBar=true;
            progressBar.setVisibility(View.VISIBLE);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isProgressBar) {
                        Intent intentMainActivity = new Intent(SelectionActivity.this, UpdateQuestions.class);
                        startActivity(intentMainActivity);
                        finish();
                    }
                }
            }, SPLASH_DISPLAY_LENGTH);
        }
    }

    private void cardClicks() {
        ApiClient.init(this, sharedPrefHelper);

        card_bi_listing.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SelectionActivity.this, LoginActivity.class);
                intent.putExtra("application_type", "bi");
                sharedPrefHelper.setString("application_type", "bi");
                ApiClient.setBaseUrl(getApplicationContext(), sharedPrefHelper, "https://ipmsbarc.indevconsultancy.in/api2/", "https://ipmsbarc.indevconsultancy.in/apk2/");
//                ApiClient.setBaseUrl(getApplicationContext(), sharedPrefHelper, "https://ppsurvey.barcindia.in/ipms/api2/", "https://ppsurvey.barcindia.in/ipms/apk2/");
                startActivity(intent);
            }
        });

        card_pp_listing.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(SelectionActivity.this, LoginActivity.class);
                intent.putExtra("application_type", "pp");
                sharedPrefHelper.setString("application_type", "pp");
                ApiClient.setBaseUrl(getApplicationContext(), sharedPrefHelper, "https://ipmsbarc.indevconsultancy.in/api2/", "https://ipmsbarc.indevconsultancy.in/apk2/");
//                ApiClient.setBaseUrl(getApplicationContext(), sharedPrefHelper,"https://ppsurvey.barcindia.in/ipms/api2/", "https://ppsurvey.barcindia.in/ipms/apk2/");
                startActivity(intent);
            }
        });
    }
}