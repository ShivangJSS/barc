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

public class SecondaryVariable extends AppCompatActivity {

    @BindView(R.id.spn_census_code)
    Spinner spn_census_code;
    @BindView(R.id.rv_hh_size)
    RecyclerView rv_hh_size;
    @BindView(R.id.rv_highest_qualification)
    RecyclerView rv_highest_qualification;
    @BindView(R.id.rv_mosr)
    RecyclerView rv_mosr;
    @BindView(R.id.rv_language)
    RecyclerView rv_language;
    @BindView(R.id.spn_user_type)
    Spinner spn_user_type;
    @BindView(R.id.spn_state_group)
    Spinner spn_state_group;
    @BindView(R.id.spn_town_class)
    Spinner spn_town_class;
    @BindView(R.id.txt_census_code)
    TextView txt_census_code;
    @BindView(R.id.txt_town_name)
    TextView txt_town_name;
    ArrayList<String> censusAL;
    ArrayList<String> hhSizeAL;
    ArrayList<String> highestQualAL;
    ArrayList<String> mosrAL;
    ArrayList<String> languageAl;
    /*achievement*/
    ArrayList<String> hhSizeAchiAL;
    ArrayList<String> highestQualAchiAL;
    ArrayList<String> mosrAchiAL;
    ArrayList<String> languageAchiAl;
    ArrayList<String> stateGroupAl;
    String[] hhsize = {"1 - 2","3 - 4","5 +"};
    String[] highestQual = {"Graduate","School up to 9","SSC"};
    String[] mosr = {"Free DTH","Paid DTH","Cable","Normal Antenna"};
    String[] language = {"Eng & LMOS PL","Eng & LMOS English","Eng & LMOS Other","No Eng & LMOS PL","No Eng & LMOS Other"};
    String[] user = {"Select User", "All RM","Myself"};
    String[] townClassAl = {"Select Town Class","1-10L","10-75L","Below-1L","Megacity","Rural"};
    String user_type = "",census_code="",state_group="",town_class="";
    HashMap<String, String> censusHM;
    SharedPrefHelper sharedPrefHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_secondary_variable);
        ButterKnife.bind(this);
        setTitle("Secondary Variable");

        censusAL = new ArrayList<>();
        hhSizeAL = new ArrayList<>();
        highestQualAL = new ArrayList<>();
        mosrAL = new ArrayList<>();
        languageAl = new ArrayList<>();
        hhSizeAchiAL = new ArrayList<>();
        highestQualAchiAL = new ArrayList<>();
        mosrAchiAL = new ArrayList<>();
        languageAchiAl = new ArrayList<>();
        stateGroupAl = new ArrayList<>();
        censusHM = new HashMap<>();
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
        stateGroupSpinner();
        townClassSpinner();
        userSpinner();
        getSecondaryVariables();
    }

    private void getCensusCode(String user_id) {
//        AlertDialogClass.showProgressDialog(SecondaryVariable.this);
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
                        Toast.makeText(SecondaryVariable.this, "something wrong, please try again", Toast.LENGTH_SHORT).show();
                    }
                    AlertDialogClass.dismissProgressDialog();

                }catch (Exception e){
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(SecondaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(SecondaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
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
//                    getSecondaryVariables(town_class, state_group);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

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
//                    getSecondaryVariables(town_class, state_group);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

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
                if (!spn_census_code.getSelectedItem().toString().trim().equals("Select Census Name")){
                    //                    census_code = censusHM.get(spn_census_code.getSelectedItem().toString().trim());
                    census_code = censusHM.keySet().toArray()[i-1].toString().trim();
//                    census_code = spn_census_code.getSelectedItem().toString().trim();
//                    getSecondaryVariables(town_class, state_group);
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
//                        Toast.makeText(SecondaryVariable.this, "Please select census code", Toast.LENGTH_SHORT).show();
//                    } else {
//                        getSecondaryVariables(town_class, state_group);
//                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

//    private void getSecondaryVariables(String town_class, String state_group){
    private void getSecondaryVariables(){
        AlertDialogClass.showProgressDialog(SecondaryVariable.this);
        JSONObject data = new JSONObject();
        try {
            data.put("cluster_no", sharedPrefHelper.getString("cluster_no",""));
            data.put("user_id", Encrypted_User_id);
            /*data.put("census_code", "");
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
                    hhSizeAL.clear();highestQualAL.clear();mosrAL.clear();languageAl.clear();
                    hhSizeAchiAL.clear();highestQualAchiAL.clear();mosrAchiAL.clear();languageAchiAl.clear();

                    if (jsonArray.length()>0) {
                        rv_mosr.setMinimumHeight(350);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);
                            if (i==1){
                                hhSizeAL.add(jsonObject.get("hh_size_1_2").toString());
                                hhSizeAL.add(jsonObject.get("hh_size_3_4").toString());
                                hhSizeAL.add(jsonObject.get("hh_size_5").toString());
                                highestQualAL.add(jsonObject.get("he_graduation").toString());
                                highestQualAL.add(jsonObject.get("he_school").toString());
                                highestQualAL.add(jsonObject.get("he_ssc").toString());
                                mosrAL.add(jsonObject.get("mosr_free_dth").toString());
                                mosrAL.add(jsonObject.get("mosr_pay_dth").toString());
                                mosrAL.add(jsonObject.get("mosr_cable").toString());
                                mosrAL.add(jsonObject.get("mosr_normal_antenna").toString());
                                languageAl.add(jsonObject.get("lang_lsah_eng_lmos_pl").toString());
                                languageAl.add(jsonObject.get("lang_lsah_eng_loms_eng").toString());
                                languageAl.add(jsonObject.get("lang_lsah_eng_loms_others").toString());
                                languageAl.add(jsonObject.get("lang_lsah_no_eng_lmos_pl").toString());
                                languageAl.add(jsonObject.get("lang_lsah_no_eng_loms_others").toString());
                            }
                            if (i==2){
                                hhSizeAchiAL.add(jsonObject.get("hh_size_1_2").toString());
                                hhSizeAchiAL.add(jsonObject.get("hh_size_3_4").toString());
                                hhSizeAchiAL.add(jsonObject.get("hh_size_5").toString());
                                highestQualAchiAL.add(jsonObject.get("he_graduation").toString());
                                highestQualAchiAL.add(jsonObject.get("he_school").toString());
                                highestQualAchiAL.add(jsonObject.get("he_ssc").toString());
                                mosrAchiAL.add(jsonObject.get("mosr_free_dth").toString());
                                mosrAchiAL.add(jsonObject.get("mosr_pay_dth").toString());
                                mosrAchiAL.add(jsonObject.get("mosr_cable").toString());
                                mosrAchiAL.add(jsonObject.get("mosr_normal_antenna").toString());
                                languageAchiAl.add(jsonObject.get("lang_lsah_eng_lmos_pl").toString());
                                languageAchiAl.add(jsonObject.get("lang_lsah_eng_loms_eng").toString());
                                languageAchiAl.add(jsonObject.get("lang_lsah_eng_loms_others").toString());
                                languageAchiAl.add(jsonObject.get("lang_lsah_no_eng_lmos_pl").toString());
                                languageAchiAl.add(jsonObject.get("lang_lsah_no_eng_loms_others").toString());
                            }
                        }
                        AlertDialogClass.dismissProgressDialog();


                        /*hh size list*/
                        LinearLayoutManager mLayoutManager1 = new LinearLayoutManager(getApplicationContext());
                        VariableAdapter hh_size_adapter = new VariableAdapter(SecondaryVariable.this, hhSizeAL, hhsize, hhSizeAchiAL, "sec");
                        rv_hh_size.setLayoutManager(mLayoutManager1);
                        rv_hh_size.setAdapter(hh_size_adapter);
                        hh_size_adapter.notifyDataSetChanged();

                        /*highest qualification*/
                        LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(getApplicationContext());
                        VariableAdapter hq_adapter = new VariableAdapter(SecondaryVariable.this, highestQualAL, highestQual, highestQualAchiAL, "sec");
                        rv_highest_qualification.setLayoutManager(mLayoutManager2);
                        rv_highest_qualification.setAdapter(hq_adapter);
                        hq_adapter.notifyDataSetChanged();

                        /*mosr*/
                        LinearLayoutManager mLayoutManager3 = new LinearLayoutManager(getApplicationContext());
                        VariableAdapter mosr_adapter = new VariableAdapter(SecondaryVariable.this, mosrAL, mosr, mosrAchiAL, "sec");
                        rv_mosr.setLayoutManager(mLayoutManager3);
                        rv_mosr.setAdapter(mosr_adapter);
                        mosr_adapter.notifyDataSetChanged();

                        /*language*/
                        LinearLayoutManager mLayoutManager4 = new LinearLayoutManager(getApplicationContext());
                        VariableAdapter lang_adapter = new VariableAdapter(SecondaryVariable.this, languageAl, language, languageAchiAl, "sec");
                        rv_language.setLayoutManager(mLayoutManager4);
                        rv_language.setAdapter(lang_adapter);
                        lang_adapter.notifyDataSetChanged();

                    }else {
                        AlertDialogClass.dismissProgressDialog();
                        Toast.makeText(SecondaryVariable.this, "something wrong, please try again", Toast.LENGTH_SHORT).show();
                    }

                }catch (Exception e){
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(SecondaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                    Log.e("exception", ""+e);
                }
            }

            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(SecondaryVariable.this, "fail", Toast.LENGTH_SHORT).show();
                Log.e("exception", ""+t);
            }
        });
    }
}