package com.ipmf.barc_demo.designControl;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonArray;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.adapters.VariableAdapter;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PrimaryVariable extends AppCompatActivity {

    @BindView(R.id.spn_census_code)
    Spinner spn_census_code;
    @BindView(R.id.spn_user_type)
    Spinner spn_user_type;
    @BindView(R.id.rv_primary_var)
    RecyclerView rv_primary_var;
    @BindView(R.id.spn_state_group)
    Spinner spn_state_group;
    @BindView(R.id.spn_town_class)
    Spinner spn_town_class;
    @BindView(R.id.txt_census_code)
    TextView txt_census_code;
    @BindView(R.id.txt_town_name)
    TextView txt_town_name;
    ArrayList<String> censusAL;
    ArrayList<String> targetAL;
    ArrayList<String> achiAL;
    HashMap<String, String> censusHM;
    String[] type = {"nccsA","nccsB","nccsC","nccsD"};
    String[] user = {"Select User", "All RM","Myself"};
    String[] townClassAl = {"Select Town Class","1-10L","10-75L","Below-1L","Megacity","Rural"};
    String user_type = "",census_code="";
    SharedPrefHelper sharedPrefHelper;
    ArrayList<String> stateGroupAl;
    String state_group="",town_class="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_primary_variable);
        ButterKnife.bind(this);
        setTitle("Primary Variable");

        censusAL = new ArrayList<>();
        targetAL = new ArrayList<>();
        achiAL = new ArrayList<>();
        censusHM = new HashMap<>();
        stateGroupAl = new ArrayList<>();
        sharedPrefHelper = new SharedPrefHelper(getApplicationContext());

//        Bundle bundle = getIntent().getExtras();
//        if (bundle != null){
//            String[] al = bundle.getString("census_code_al", "").split(",");
//            censusAL.add("Select Census Code");
//            for (int i=0; i<al.length; i++){
//                censusAL.add(al[i].replaceAll("\\[","").replaceAll("\\]",""));
//            }
//            getCensusCode(sharedPrefHelper.getString("user_id", ""));
//            censusCodeSpinner();
//            userSpinner();
//        }

//        txt_census_code.setText("Census Code : "+sharedPrefHelper.getString("cluster_no",""));
        txt_census_code.setText("Town Code : "+sharedPrefHelper.getString("census_village_town_code", ""));
        txt_town_name.setText("Town Name : "+sharedPrefHelper.getString("census_village_town_name", ""));
        getCensusCode(Encrypted_User_id);
        censusCodeSpinner();
        userSpinner();
        stateGroupSpinner();
        townClassSpinner();
        getPrimaryVariables();
    }

    private void getCensusCode(String user_id) {
//        AlertDialogClass.showProgressDialog(PrimaryVariable.this);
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
                    censusHM.clear();
                    stateGroupAl.clear();
                    JSONArray jsonArray = new JSONArray(response.body().toString());
                    if (jsonArray.length()>0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);
                            censusHM.put(jsonObject.getString("census_code"),jsonObject.getString("census_name"));
                            if (!stateGroupAl.contains(jsonObject.getString("state_group_name"))) {
                                stateGroupAl.add(jsonObject.getString("state_group_name"));
                            }
                        }
                        stateGroupSpinner();
                        censusCodeSpinner();
                    }else {
                        Toast.makeText(PrimaryVariable.this, "something wrong, please try again", Toast.LENGTH_SHORT).show();
                    }
                    AlertDialogClass.dismissProgressDialog();

                }catch (Exception e){
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(PrimaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(PrimaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
            }
        });
    }


    private void censusCodeSpinner(){
        censusAL.clear();
        for (int i = 0; i < censusHM.size(); i++) {
            censusAL.add(censusHM.values().toArray()[i].toString().trim());
//            censusAL.add(String.valueOf(medicalHM.get(medicalAl.get(i))));
        }
        censusAL.add(0, "Select Census Name");
        ArrayAdapter vv = new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, censusAL);
        vv.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_census_code.setAdapter(vv);

        spn_census_code.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                census_code="";
                if (!spn_census_code.getSelectedItem().toString().trim().equals("Select Census Name")){
//                    census_code = censusHM.get(spn_census_code.getSelectedItem().toString().trim());
                    census_code = censusHM.keySet().toArray()[i-1].toString().trim();
//                    census_code = spn_census_code.getSelectedItem().toString().trim();
//                    getPrimaryVariables(census_code, state_group, town_class);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void userSpinner(){
        ArrayAdapter vv = new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, user);
        vv.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_user_type.setAdapter(vv);

        spn_user_type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                user_type="";
                if (!spn_user_type.getSelectedItem().toString().trim().equals("Select User")){
                    user_type = spn_user_type.getSelectedItem().toString().trim();
//                    if (census_code.equals("")){
//                        Toast.makeText(PrimaryVariable.this, "Please select census code", Toast.LENGTH_SHORT).show();
//                    } else {
//                        getPrimaryVariables(census_code, state_group, town_class);
//                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

//    private void getPrimaryVariables(String census_code, String state_group, String town_class){
    private void getPrimaryVariables(){
        AlertDialogClass.showProgressDialog(PrimaryVariable.this);
        JSONObject data = new JSONObject();
        try {
            data.put("cluster_no", sharedPrefHelper.getString("cluster_no",""));
            data.put("user_id", Encrypted_User_id);
            /*data.put("census_code", census_code);
            data.put("state_group", state_group);
            data.put("town_class", town_class);
            if (user_type.equals("Myself")){
                data.put("user_id", sharedPrefHelper.getString("user_id", ""));
            } else {
                data.put("user_id", "");
            }*/
        } catch (JSONException e) {
            e.printStackTrace();
        }

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(data));
        ApiClient.getClient().create(BARC_API.class).getListingControl(body).enqueue(new Callback<JsonArray>() {

            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    JSONArray jsonArray = new JSONArray(response.body().toString());
                    targetAL.clear();achiAL.clear();
                    if (jsonArray.length()>0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);
                            if (i==0){
                                targetAL.add(jsonObject.get("nccsA").toString());
                                targetAL.add(jsonObject.get("nccsB").toString());
                                targetAL.add(jsonObject.get("nccsC").toString());
                                targetAL.add(jsonObject.get("nccsD").toString());
                            }
                            if (i==2){
                                achiAL.add(jsonObject.get("nccsA").toString());
                                achiAL.add(jsonObject.get("nccsB").toString());
                                achiAL.add(jsonObject.get("nccsC").toString());
                                achiAL.add(jsonObject.get("nccsD").toString());
                            }
                        }
                        AlertDialogClass.dismissProgressDialog();
                        LinearLayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
                        VariableAdapter adapter = new VariableAdapter(PrimaryVariable.this, targetAL, type, achiAL, "pri");
                        rv_primary_var.setLayoutManager(mLayoutManager);
                        rv_primary_var.setAdapter(adapter);
                        adapter.notifyDataSetChanged();

                    }else {
                        AlertDialogClass.dismissProgressDialog();
                        Toast.makeText(PrimaryVariable.this, "something wrong, please try again", Toast.LENGTH_SHORT).show();
                    }

                }catch (Exception e){
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(PrimaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(PrimaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
            }
        });
    }

    private void stateGroupSpinner(){
        stateGroupAl.add(0, "Select State Group");
        ArrayAdapter vv = new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, stateGroupAl);
        vv.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_state_group.setAdapter(vv);



        spn_state_group.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                state_group="";
                if (!spn_state_group.getSelectedItem().toString().trim().equals("Select State Group")){
                    state_group = spn_state_group.getSelectedItem().toString().trim();
//                    getPrimaryVariables(census_code,state_group,town_class);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void townClassSpinner(){
        ArrayAdapter vv = new ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, townClassAl);
        vv.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_town_class.setAdapter(vv);

        spn_town_class.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                town_class="";
                if (!spn_town_class.getSelectedItem().toString().trim().equals("Select Town Class")){
                    town_class = spn_town_class.getSelectedItem().toString().trim();
//                    getPrimaryVariables(census_code,state_group,town_class);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }
}