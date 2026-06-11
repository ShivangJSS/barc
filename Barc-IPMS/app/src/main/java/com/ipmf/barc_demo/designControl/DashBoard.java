package com.ipmf.barc_demo.designControl;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IValueFormatter;
import com.github.mikephil.charting.utils.ViewPortHandler;
import com.google.android.material.button.MaterialButton;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashBoard extends AppCompatActivity {

    @BindView(R.id.btn_prim_var)
    MaterialButton btn_prim_var;
    @BindView(R.id.btn_sec_var)
    MaterialButton btn_sec_var;
    @BindView(R.id.pieChart)
    PieChart pieChart;
    SharedPrefHelper sharedPrefHelper;
    ArrayList<String> censusAL;
    String target="",achieved="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dash_board);
        ButterKnife.bind(this);
        setTitle(R.string.designcontrol);
        sharedPrefHelper=new SharedPrefHelper(getApplicationContext());
        censusAL=new ArrayList<>();
        pieChart = findViewById(R.id.pieChart);

//        getCensusCode(sharedPrefHelper.getString("user_id", ""));

        getTargetVsAchievment(Encrypted_User_id);

        onClick();
    }

    private void getCensusCode(String user_id) {
//        AlertDialogClass.showProgressDialog(DashBoard.this);
        JSONObject data = new JSONObject();
        try {
            data.put("user_id", user_id);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(data));
        ApiClient.getClient().create(BARC_API.class).getUserCensus(body).enqueue(new Callback<JsonArray>() {

            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    censusAL.clear();
                    JSONArray jsonArray = new JSONArray(response.body().toString());
                    if (jsonArray.length()>0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);
                            censusAL.add(jsonObject.getString("census_code"));
                        }
                    }else {
                        Toast.makeText(DashBoard.this, "something wrong, please try again", Toast.LENGTH_SHORT).show();
                    }
//                    AlertDialogClass.dismissProgressDialog();

                }catch (Exception e){
//                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(DashBoard.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
//                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(DashBoard.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
            }
        });
    }

    private void getTargetVsAchievment(String user_id){
        AlertDialogClass.showProgressDialog(DashBoard.this);
        JSONObject data = new JSONObject();
        try {
            data.put("user_id", user_id);
            data.put("cluster_no", sharedPrefHelper.getString("cluster_no",""));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(data));
        ApiClient.getClient().create(BARC_API.class).getTargetVsAchieved(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    target = jsonObject.optString("target");
                    achieved = jsonObject.optString("achieved");
                }catch (Exception e){
                    Toast.makeText(DashBoard.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
                AlertDialogClass.dismissProgressDialog();
                setPieChart();
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(DashBoard.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
            }
        });
    }

    private void onClick(){
        btn_prim_var.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), PrimaryVariable.class);
            intent.putExtra("census_code_al", censusAL.toString());
            startActivity(intent);
        });

        btn_sec_var.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), SecondaryVariable.class);
            intent.putExtra("census_code_al", censusAL.toString());
            startActivity(intent);
        });
    }

    private void setPieChart() {

        if (target.equals("")){
            target="0";
        }
        if (achieved.equals("")){
            achieved="0";
        }

        float pending = Float.parseFloat(target) - Float.parseFloat(achieved);


        ArrayList Entryes = new ArrayList();
        Entryes.add(new PieEntry(Float.parseFloat(target),  ""));
        Entryes.add(new PieEntry(Float.parseFloat(achieved), ""));
        Entryes.add(new PieEntry(pending, ""));
        PieDataSet set = new PieDataSet(Entryes, "");
        set.setValueFormatter(new IValueFormatter() {
            @Override
            public String getFormattedValue(float value, Entry entry, int dataSetIndex, ViewPortHandler viewPortHandler) {
                return String.valueOf((int) value);
            }
        });


        PieData data = new PieData(set);
        data.setValueTextSize(10);
        pieChart.setData(data);
//        set.setColors(new int[]{R.color.color_green_google, R.color.color_red_google, R.color.color_yellow_google}, DashBoard.this);
        set.setColors(new int[]{R.color.color_yellow_google, R.color.color_green_google, R.color.color_red_google}, DashBoard.this);
        pieChart.getDescription().setEnabled(false);

        pieChart.animateXY(800, 800);
    }
}