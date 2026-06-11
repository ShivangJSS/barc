/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.activities;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.google.android.material.textview.MaterialTextView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.adapters.ClusterAdapter;
import com.ipmf.barc_demo.interfaces.ClickListener;
import com.ipmf.barc_demo.login.LoginActivity;
import com.ipmf.barc_demo.models.ClusterModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.CommonClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;

import butterknife.BindView;
import butterknife.ButterKnife;
import cn.pedant.SweetAlert.SweetAlertDialog;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClusterListActivity extends AppCompatActivity {
    private static final String TAG = "ClusterListActivity";
    @BindView(R.id.rv_cluster_list)
    RecyclerView rv_cluster_list;
    @BindView(R.id.tv_oops_no_data)
    MaterialTextView tv_oops_no_data;

    /*normal widgets*/
    private Context context=this;
    private SqliteHelper sqliteHelper;
    private SharedPrefHelper sharedPrefHelper;
    private ArrayList<ClusterModel> clusterModelAL;
    private ClusterAdapter mClusterAdapter;
    ClusterModel clusterModel;
    int cityCLU ;
    String CluCode = "";
    String phaseName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cluster_list);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        ButterKnife.bind(this);
        setTitle(R.string.dashboard);
        initialization();
        clusterModel=new ClusterModel();
        /*get intent values here*/
        Bundle bundle=getIntent().getExtras();
        if (bundle!=null) {
            cityCLU = bundle.getInt("City",0);
            CluCode = bundle.getString("clucode","");
            phaseName = bundle.getString("phase","");
            if (!phaseName.equals("")) {
                setTitle("Dashboard (" + phaseName+")");
            }
        }

        if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
            setClusterAdapter();
        } else {
            setClusterAdapter2();
        }
    }

    private void setClusterAdapter2() {
        clusterModel.setClu_code(CluCode);
//        clusterModel.setCity_code(cityCLU);
//        clusterModel.setCity_id(cityCLU);
        clusterModel.setPhase_name(phaseName);
        clusterModel.setUser_id(Encrypted_User_id);
//        clusterModel.setUser_id(sharedPrefHelper.getString("user_id","" ));
        if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
            clusterModel.setAppliction_type("2");
        } else {
            clusterModel.setAppliction_type("1");
        }
        if (CommonClass.isInternetOn(context)) {
            Gson gson = new Gson();
            String data = gson.toJson(clusterModel);
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(JSON, data);
            callClusterApi2(body);
        }
        else {
            clusterModelAL = sqliteHelper.getClusterList();
            if (clusterModelAL.size()>0) {
                tv_oops_no_data.setVisibility(View.GONE);
                LinearLayoutManager mLayoutManager = new LinearLayoutManager(context);
                mClusterAdapter = new ClusterAdapter(context, clusterModelAL);
                rv_cluster_list.setLayoutManager(mLayoutManager);
                rv_cluster_list.setAdapter(mClusterAdapter);

                mClusterAdapter.onItemClick(new ClickListener() {
                    @Override
                    public void onItemClick(int position) {
                        if (clusterModelAL.get(position).getLock_status().equals("0")) {
                            new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                    .setTitleText("Are you sure?")
                                    .setContentText("Want to assign" + "\n" + clusterModelAL.get(position).getCluster_no())
                                    .setConfirmText("Submit")
                                    .setCancelText("Cancel")
                                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                        @Override
                                        public void onClick(SweetAlertDialog sDialog) {
                                            sDialog.dismiss();

                                            //call api to lock cluster
                                            if (CommonClass.isInternetOn(context)) {
                                                ClusterModel clusterModel = new ClusterModel();
                                                clusterModel.setCluster_no(clusterModelAL.get(position).getCluster_no());
//                                                clusterModel.setUser_id(sharedPrefHelper.getString("user_id", ""));
                                                clusterModel.setUser_id(Encrypted_User_id);
                                                Gson gson = new Gson();
                                                String data = gson.toJson(clusterModel);
                                                MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                                RequestBody body = RequestBody.create(JSON, data);

                                                callLockLusterApi2(body, position);

                                            } else {
                                                CommonClass.showPopupForNoInternet(context);
                                            }

                                        }
                                    })
                                    .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                        @Override
                                        public void onClick(SweetAlertDialog sDialog) {
                                            sDialog.dismiss();
                                        }
                                    })
                                    .show();
                        }
                        else {
                            if (clusterModelAL.get(position).getUser_id().equals(Encrypted_User_id)) {
                                Intent intentSurveyList = new Intent(context, SurveyListActivity.class);
                                            /*intentSurveyList.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                                            intentSurveyList.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                                            intentSurveyList.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                                            intentSurveyList.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                                            intentSurveyList.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                                intentSurveyList.putExtra("screen_type", "survey");

                                /*set preference data*/
                                String cluster_no = clusterModelAL.get(position).getCluster_no();
                                String censusStateCode = clusterModelAL.get(position).getCensus_State_Code();
                                String State_Name = clusterModelAL.get(position).getState_Name();
                                String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                                String Census_District_Code = clusterModelAL.get(position).getCensus_District_Code();
                                String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                                String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                                String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                                String UA_Component = clusterModelAL.get(position).getUA_Component();
                                String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                                String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                                String original_address = clusterModelAL.get(position).getOriginal_address();
                                String next_address = clusterModelAL.get(position).getAfter_10_Voter_Address();
                                String previous_address = clusterModelAL.get(position).getPrevious_10_Voter_Address();
                                String cluster_name = clusterModelAL.get(position).getOriginal_Town_Village();
                                String NCC_catagory = clusterModelAL.get(position).getNCCCatagory();
                                String sample_size = clusterModelAL.get(position).getsample_size();
                                String user_id = clusterModelAL.get(position).getUser_id();
                                String BI_Weighting_town_class = clusterModelAL.get(position).getBI_Weighting_town_class();
                                String EP_address = clusterModelAL.get(position).getEP_address();
                                String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                                String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                                String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                                String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                                String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                                String Status_Type=clusterModelAL.get(position).getStatus_Type();
                                String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                                String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                                String phase_name=clusterModelAL.get(position).getPhase_name();
                                String pincode=clusterModelAL.get(position).getPincode();
                                String lastAddress =clusterModelAL.get(position).getLastAddress();
                                String State_Group_id =clusterModelAL.get(position).getState_Group_id();
                                String Sampling_town_class =clusterModelAL.get(position).getSampling_town_class();
                                String detailed_tc =clusterModelAL.get(position).getDetailed_tc();
//                                String state_id = "";
                                String state_id =clusterModelAL.get(position).getState_id();

                                setAllDataInPreferences2(cluster_no, State_Name, Town_Village_Class, Census_District_Code,
                                        Census_District_Name, Census_Village_Town_Code, Census_Village_Town_Name,
                                        UA_Component, UA_Component_code, BARC_Town_Code, original_address, next_address,
                                        previous_address, cluster_name, NCC_catagory, sample_size, user_id,
                                        BI_Weighting_town_class, EP_address,supplymentry_status,
                                        SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name, pincode,censusStateCode,lastAddress,State_Group_id,Sampling_town_class, detailed_tc, state_id);
                                startActivity(intentSurveyList);

                            } else {
                                new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                        .setTitleText("Cluster already locked by different user")
                                        .setContentText("Cluster No." + "\n" + clusterModelAL.get(position).getCluster_no())
                                        .setConfirmText("OK")
                                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismiss();

                                            }
                                        })
                                        /*.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismiss();
                                            }
                                        })*/
                                        .show();
                            }
                        }

                    }
                });
            }
            else {
                tv_oops_no_data.setVisibility(View.VISIBLE);
            }
        }
    }


    private void setAllDataInPreferences2(String cluster_no, String state_name, String town_village_class,
                                         String census_district_code, String census_district_name,
                                         String census_village_town_code, String census_village_town_name,
                                         String ua_component, String ua_component_code, String barc_town_code,
                                         String original_address, String next_address, String previous_address,
                                         String cluster_name, String nccs_matrix, String sample_size,
                                         String user_id, String BI_Weighting_town_class, String EP_address, String supplymentry_status,
                                         String SPL_census_code, String SPL_priority, String SPL_bark_town_code, String SPL_reason, String Status_Type, String Original_Town_Village_Code, String last_survey_id, String phase_name, String pincode, String censusStateCode, String lastAddress, String State_Group_id, String Sampling_town_class, String detailed_tc, String state_id) {
        sharedPrefHelper.setString("cluster_no", cluster_no);
        sharedPrefHelper.setString("state_name", state_name);
        sharedPrefHelper.setString("town_village_class", town_village_class);
        sharedPrefHelper.setString("census_district_code", census_district_code);
        sharedPrefHelper.setString("census_district_name", census_district_name);
        sharedPrefHelper.setString("census_village_town_code", census_village_town_code);
        sharedPrefHelper.setString("census_village_town_name", census_village_town_name);
        sharedPrefHelper.setString("ua_component", ua_component);
        sharedPrefHelper.setString("ua_component_code", ua_component_code);
        sharedPrefHelper.setString("barc_town_code", barc_town_code);
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        sharedPrefHelper.setString("current_date", dateFormat.format(cal.getTime()));
        sharedPrefHelper.setString("original_address", original_address);
        sharedPrefHelper.setString("next_address", next_address);
        sharedPrefHelper.setString("previous_address", previous_address);
        sharedPrefHelper.setString("cluster_name", cluster_name);
        sharedPrefHelper.setString("nccs_hh", nccs_matrix);
        sharedPrefHelper.setString("nccs_matrix", nccs_matrix);
        sharedPrefHelper.setString("sample_size", sample_size);
        sharedPrefHelper.setString("BI_Weighting_town_class", BI_Weighting_town_class);
        sharedPrefHelper.setString("EP_address", EP_address);
        sharedPrefHelper.setString("supplymentry_status", supplymentry_status);
        sharedPrefHelper.setString("SPL_census_code", SPL_census_code);
        sharedPrefHelper.setString("SPL_priority", SPL_priority);
        sharedPrefHelper.setString("SPL_bark_town_code", SPL_bark_town_code);
        sharedPrefHelper.setString("SPL_reason", SPL_reason);
        sharedPrefHelper.setString("Status_Type", Status_Type);
        sharedPrefHelper.setString("Original_Town_Village_Code", Original_Town_Village_Code);
        sharedPrefHelper.setString("last_survey_id", last_survey_id);
        sharedPrefHelper.setString("phase_name", phase_name);
        sharedPrefHelper.setString("pincode", pincode);
        sharedPrefHelper.setString("censusStateCode", censusStateCode);
        sharedPrefHelper.setString("block_detailed_tc", detailed_tc);
        sharedPrefHelper.setString("state_id", state_id);
        if (lastAddress==null) {
            sharedPrefHelper.setString("lastAddress", "");
        } else {
            sharedPrefHelper.setString("lastAddress", lastAddress);
        }
        sharedPrefHelper.setString("State_Group_id", State_Group_id);
        sharedPrefHelper.setString("Sampling_town_class", Sampling_town_class);
    }

    private void callClusterApi2(RequestBody body) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).getClusterList(body).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    clusterModelAL.clear();
                    JSONArray jsonArray = new JSONArray(response.body().toString());
                    Log.e(TAG, "onResponse: "+jsonArray.toString());
                    AlertDialogClass.dismissProgressDialog();
                    sqliteHelper.dropTable("cluster");
                    if (jsonArray.length()>0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);

                            //save data cluster in table.
                            Iterator keys = jsonObject.keys();
                            ContentValues contentValues = new ContentValues();
                            while (keys.hasNext()) {
                                String currentDynamicKey = (String) keys.next();
                                if(!currentDynamicKey.equalsIgnoreCase("NCC_catagory") && !currentDynamicKey.equalsIgnoreCase("tot_submitted") && !currentDynamicKey.equalsIgnoreCase("tot_halted") && !currentDynamicKey.equalsIgnoreCase("tot_accepted") && !currentDynamicKey.equalsIgnoreCase("rejected_list"))
                                    contentValues.put(currentDynamicKey, jsonObject.get(currentDynamicKey).toString());
                            }
                            sqliteHelper.saveMasterTable(contentValues, "cluster");
                            JSONArray jsonArray1 = new JSONArray(jsonObject.getString("rejected_list"));
                            for(int k=0;k<jsonArray1.length();k++){
                                String id=jsonArray1.getString(k);
                                Log.e("id",id);
                                sqliteHelper.updateStatus("survey",id,4);
                            }

                            ClusterModel clusterModel=new ClusterModel();
                            clusterModel.setCluster_no(jsonObject.getString("cluster_no"));
                            clusterModel.setCensus_State_Code(jsonObject.getString("Census_State_Code"));
                            clusterModel.setState_Name(jsonObject.getString("State_Name"));
                            clusterModel.setTown_Village_Class(jsonObject.getString("Town_Village_Class"));
                            clusterModel.setCensus_District_Code(jsonObject.getString("Census_District_Code"));
                            clusterModel.setCensus_District_Name(jsonObject.getString("Census_District_Name"));
                            clusterModel.setCensus_Village_Town_Code(jsonObject.getString("Census_Village_Town_Code"));
                            clusterModel.setCensus_Village_Town_Name(jsonObject.getString("Census_Village_Town_Name"));
                            clusterModel.setUA_Component(jsonObject.getString("UA_Component"));
                            clusterModel.setUA_Component_code(jsonObject.getString("UA_Component_code"));
                            clusterModel.setBARC_Town_Code(jsonObject.getString("BARC_Town_Code"));
                            clusterModel.setOriginal_Town_Village(jsonObject.getString("Original_Town_Village"));
                            clusterModel.setOriginal_Town_Village_Code(jsonObject.getString("Original_Town_Village_Code"));
                            clusterModel.setSampling_town_class(jsonObject.getString("Sampling_town_class"));
                            clusterModel.setSP_No(jsonObject.getString("SP_No"));
                            clusterModel.setOriginal_address(jsonObject.getString("Original_address"));
                            clusterModel.setAfter_10_Voter_Address(jsonObject.getString("After_10_Voter_Address"));
                            clusterModel.setPrevious_10_Voter_Address(jsonObject.getString("Previous_10_Voter_Address"));
                            clusterModel.setPincode(jsonObject.getString("Pincode"));
                            clusterModel.setOperator_Agency(jsonObject.getString("Operator_Agency"));
                            clusterModel.setLock_status(jsonObject.getString("lock_status"));
                            clusterModel.setsample_size(jsonObject.getString("sample_size"));
                            clusterModel.setNCCCatagory(jsonObject.getString("nccs_category"));
                            clusterModel.setUser_id(jsonObject.getString("user_id"));
                            clusterModel.setBI_Weighting_town_class(jsonObject.getString("BI_Weighting_town_class"));
                            clusterModel.setEP_address(jsonObject.getString("EP_address"));
                            clusterModel.setSupplementary_status(jsonObject.getString("supplementary_status"));
                            clusterModel.setStatus_Type(jsonObject.getString("Status_Type"));
                            clusterModel.setSPL_reason(jsonObject.getString("spl_reason"));
                            clusterModel.setLast_survey_id(jsonObject.getString("last_survey_id"));
                            clusterModel.setPhase_name(jsonObject.getString("phase_name"));
                            clusterModel.setLastAddress(jsonObject.getString("latest_address"));
                            clusterModel.setState_Group_id(jsonObject.getString("State_Group_id"));
                            clusterModel.setDetailed_tc(jsonObject.getString("detailed_tc"));
                            clusterModel.setState_id(jsonObject.getString("state_id"));
                            /*clusterModel.setSPL_census_code(jsonObject.getString("SPL_census_code"));
                            clusterModel.setSPL_priority(jsonObject.getString("SPL_priority"));
                            clusterModel.setSPL_bark_town_code(jsonObject.getString("SPL_bark_town_code"));
                            clusterModel.setSPL_requester(jsonObject.getString("SPL_requester"));
                            clusterModel.setSPL_request_id(jsonObject.getString("SPL_request_id"));
                            clusterModel.setRejected_reason(jsonObject.getString("rejected_reason"));*/
                            clusterModelAL.add(clusterModel);
                        }

                        if (clusterModelAL.size()>0) {
                            tv_oops_no_data.setVisibility(View.GONE);
                            LinearLayoutManager mLayoutManager = new LinearLayoutManager(context);
                            mClusterAdapter = new ClusterAdapter(context, clusterModelAL);
                            rv_cluster_list.setLayoutManager(mLayoutManager);
                            rv_cluster_list.setAdapter(mClusterAdapter);

                            mClusterAdapter.onItemClick(new ClickListener() {
                                @Override
                                public void onItemClick(int position) {
                                    if (clusterModelAL.get(position).getLock_status().equals("0")) {
                                        new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                                .setTitleText("Are you sure?")
                                                .setContentText("Want to attempt" + "\n" + clusterModelAL.get(position).getCluster_no())
                                                .setConfirmText("Submit")
                                                .setCancelText("Cancel")
                                                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                    @Override
                                                    public void onClick(SweetAlertDialog sDialog) {
                                                        sDialog.dismiss();

                                                        //call api to lock cluster
                                                        if (CommonClass.isInternetOn(context)) {
                                                            ClusterModel clusterModel = new ClusterModel();
                                                            clusterModel.setCluster_no(clusterModelAL.get(position).getCluster_no());
                                                            clusterModel.setUser_id(Encrypted_User_id);
                                                            Gson gson = new Gson();
                                                            String data = gson.toJson(clusterModel);
                                                            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                                            RequestBody body = RequestBody.create(JSON, data);

                                                            callLockLusterApi2(body, position);


                                                        } else {
                                                            CommonClass.showPopupForNoInternet(context);
                                                        }

                                                    }
                                                })
                                                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                    @Override
                                                    public void onClick(SweetAlertDialog sDialog) {
                                                        sDialog.dismiss();
                                                    }
                                                })
                                                .show();
                                    } else {
                                        if (clusterModelAL.get(position).getUser_id().equals(Encrypted_User_id)) {
                                            Intent intentSurveyList = new Intent(context, SurveyListActivity.class);
                                            /*intentSurveyList.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                                            intentSurveyList.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                                            intentSurveyList.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                                            intentSurveyList.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                                            intentSurveyList.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                                            intentSurveyList.putExtra("screen_type", "survey");

                                            /*set preference data*/
                                            String cluster_no = clusterModelAL.get(position).getCluster_no();
                                            String State_Name = clusterModelAL.get(position).getState_Name();
                                            String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                                            String Census_District_Code = clusterModelAL.get(position).getCensus_District_Code();
                                            String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                                            String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                                            String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                                            String UA_Component = clusterModelAL.get(position).getUA_Component();
                                            String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                                            String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                                            String original_address = clusterModelAL.get(position).getOriginal_address();
                                            String next_address = clusterModelAL.get(position).getAfter_10_Voter_Address();
                                            String previous_address = clusterModelAL.get(position).getPrevious_10_Voter_Address();
                                            String cluster_name = clusterModelAL.get(position).getOriginal_Town_Village();
                                            String NCC_catagory = clusterModelAL.get(position).getNCCCatagory();
                                            String sample_size = clusterModelAL.get(position).getsample_size();
                                            String user_id = clusterModelAL.get(position).getUser_id();
                                            String BI_Weighting_town_class = clusterModelAL.get(position).getBI_Weighting_town_class();
                                            String EP_address = clusterModelAL.get(position).getEP_address();
                                            String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                                            String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                                            String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                                            String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                                            String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                                            String rejected_reason=clusterModelAL.get(position).getRejected_reason();
                                            String Status_Type=clusterModelAL.get(position).getStatus_Type();
                                            String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                                            String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                                            String phase_name=clusterModelAL.get(position).getPhase_name();
                                            String pincode=clusterModelAL.get(position).getPincode();
                                            String censusStateCode = clusterModelAL.get(position).getCensus_State_Code();
                                            String lastAddress = clusterModelAL.get(position).getLastAddress();
                                            String State_Group_id =clusterModelAL.get(position).getState_Group_id();
                                            String Sampling_town_class =clusterModelAL.get(position).getSampling_town_class();
                                            String detailed_tc =clusterModelAL.get(position).getDetailed_tc();
//                                            String state_id = "";
                                            String state_id =clusterModelAL.get(position).getState_id();

                                            setAllDataInPreferences2(cluster_no, State_Name, Town_Village_Class, Census_District_Code,
                                                    Census_District_Name, Census_Village_Town_Code, Census_Village_Town_Name,
                                                    UA_Component, UA_Component_code, BARC_Town_Code, original_address, next_address,
                                                    previous_address, cluster_name, NCC_catagory, sample_size, user_id,
                                                    BI_Weighting_town_class, EP_address,supplymentry_status,
                                                    SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name,pincode,censusStateCode,lastAddress,State_Group_id,Sampling_town_class,detailed_tc,state_id);
                                            startActivity(intentSurveyList);

                                        } else {
                                            new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                                    .setTitleText("Cluster already locked by different user")
                                                    .setContentText("Cluster No." + "\n" + clusterModelAL.get(position).getCluster_no())
                                                    .setConfirmText("OK")
                                                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                        @Override
                                                        public void onClick(SweetAlertDialog sDialog) {
                                                            sDialog.dismiss();

                                                        }
                                                    })
                                                    /*.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                        @Override
                                                        public void onClick(SweetAlertDialog sDialog) {
                                                            sDialog.dismiss();
                                                        }
                                                    })*/
                                                    .show();
                                        }
                                    }

                                }
                            });
                        }
                        else {
                            tv_oops_no_data.setVisibility(View.VISIBLE);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });
    }

    private void callLockLusterApi2(RequestBody body, int position) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).lockCluster(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "lock_cluster-: "+jsonObject.toString());
                    String success=jsonObject.getString("success");
                    String message=jsonObject.getString("message");
                    if (success.equals("1")) {
                        AlertDialogClass.dismissProgressDialog();
                        Intent intentAddressSelection=new Intent(context, SurveyListActivity.class);
                        /*intentAddressSelection.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                        intentAddressSelection.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                        intentAddressSelection.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                        intentAddressSelection.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                        intentAddressSelection.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                        intentAddressSelection.putExtra("screen_type", "survey");
                        /*save data in preferences*//*
                        sharedPrefHelper.setString("original_address", clusterModelAL.get(position).getOriginal_address());
                        sharedPrefHelper.setString("next_address", clusterModelAL.get(position).getAfter_10_Voter_Address());
                        sharedPrefHelper.setString("previous_address", clusterModelAL.get(position).getPrevious_10_Voter_Address());
                        sharedPrefHelper.setString("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());
                        sharedPrefHelper.setString("cluster_no", clusterModelAL.get(position).getCluster_no());*/
                        /*set preference data*/
                        String cluster_no = clusterModelAL.get(position).getCluster_no();
                        String State_Name = clusterModelAL.get(position).getState_Name();
                        String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                        String Census_District_Code=clusterModelAL.get(position).getCensus_District_Code();
                        String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                        String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                        String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                        String UA_Component = clusterModelAL.get(position).getUA_Component();
                        String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                        String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                        String original_address=clusterModelAL.get(position).getOriginal_address();
                        String next_address=clusterModelAL.get(position).getAfter_10_Voter_Address();
                        String previous_address=clusterModelAL.get(position).getPrevious_10_Voter_Address();
                        String cluster_name=clusterModelAL.get(position).getOriginal_Town_Village();
                        String NCC_catagory=clusterModelAL.get(position).getNCCCatagory();
                        String sample_size=clusterModelAL.get(position).getsample_size();
                        String user_id=clusterModelAL.get(position).getUser_id();
                        String BI_Weighting_town_class=clusterModelAL.get(position).getBI_Weighting_town_class();
                        String EP_address=clusterModelAL.get(position).getEP_address();
                        String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                        String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                        String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                        String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                        String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                        String Status_Type=clusterModelAL.get(position).getStatus_Type();
                        String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                        String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                        String phase_name=clusterModelAL.get(position).getPhase_name();
                        String pincode=clusterModelAL.get(position).getPincode();
                        String censusStateCode = clusterModelAL.get(position).getCensus_State_Code();
                        String lastAddress = clusterModelAL.get(position).getLastAddress();
                        String State_Group_id =clusterModelAL.get(position).getState_Group_id();
                        String Sampling_town_class =clusterModelAL.get(position).getSampling_town_class();
                        String detailed_tc =clusterModelAL.get(position).getDetailed_tc();
//                        String state_id = "";
                        String state_id =clusterModelAL.get(position).getState_id();

                        setAllDataInPreferences2(cluster_no,State_Name,Town_Village_Class,Census_District_Code,
                                Census_District_Name, Census_Village_Town_Code,Census_Village_Town_Name,
                                UA_Component,UA_Component_code, BARC_Town_Code,original_address,next_address,
                                previous_address,cluster_name,NCC_catagory,sample_size,user_id,
                                BI_Weighting_town_class,EP_address,supplymentry_status,
                                SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name, pincode,censusStateCode,lastAddress,State_Group_id,Sampling_town_class, detailed_tc,state_id);


                        startActivity(intentAddressSelection);
                        Toast.makeText(context, ""+message, Toast.LENGTH_SHORT).show();
                    } else {
                        AlertDialogClass.dismissProgressDialog();
                        CommonClass.showPopupForNoInternet(context);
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

    private void setClusterAdapter() {
        clusterModel.setClu_code(CluCode);
//        clusterModel.setCity_code(cityCLU);
//        clusterModel.setCity_id(cityCLU);
        clusterModel.setPhase_name(phaseName);
        clusterModel.setUser_id(Encrypted_User_id);
//        clusterModel.setUser_id(sharedPrefHelper.getString("user_id","" ));
        if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
            clusterModel.setAppliction_type("2");
        } else {
            clusterModel.setAppliction_type("1");
        }

        if (CommonClass.isInternetOn(context)) {
            Gson gson = new Gson();
            String data = gson.toJson(clusterModel);
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(JSON, data);
            callClusterApi(body);
        }
        else {
            clusterModelAL = sqliteHelper.getClusterList();
            if (clusterModelAL.size()>0) {
                tv_oops_no_data.setVisibility(View.GONE);
                LinearLayoutManager mLayoutManager = new LinearLayoutManager(context);
                mClusterAdapter = new ClusterAdapter(context, clusterModelAL);
                rv_cluster_list.setLayoutManager(mLayoutManager);
                rv_cluster_list.setAdapter(mClusterAdapter);

                mClusterAdapter.onItemClick(new ClickListener() {
                    @Override
                    public void onItemClick(int position) {
                        if (clusterModelAL.get(position).getLock_status().equals("0")) {
                            new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                    .setTitleText("Are you sure?")
                                    .setContentText("Want to assign" + "\n" + clusterModelAL.get(position).getCluster_no())
                                    .setConfirmText("Submit")
                                    .setCancelText("Cancel")
                                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                        @Override
                                        public void onClick(SweetAlertDialog sDialog) {
                                            sDialog.dismiss();

                                            //call api to lock cluster
                                            if (CommonClass.isInternetOn(context)) {
                                                ClusterModel clusterModel = new ClusterModel();
                                                clusterModel.setCluster_no(clusterModelAL.get(position).getCluster_no());
//                                                clusterModel.setUser_id(sharedPrefHelper.getString("user_id", ""));
                                                clusterModel.setUser_id(Encrypted_User_id);
                                                Gson gson = new Gson();
                                                String data = gson.toJson(clusterModel);
                                                MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                                RequestBody body = RequestBody.create(JSON, data);

                                                callLockLusterApi(body, position);

                                            } else {
                                                CommonClass.showPopupForNoInternet(context);
                                            }

                                        }
                                    })
                                    .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                        @Override
                                        public void onClick(SweetAlertDialog sDialog) {
                                            sDialog.dismiss();
                                        }
                                    })
                                    .show();
                        }
                        else {
                            if (clusterModelAL.get(position).getUser_id().equals(Encrypted_User_id)) {
                                Intent intentSurveyList = new Intent(context, SurveyListActivity.class);
                                            /*intentSurveyList.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                                            intentSurveyList.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                                            intentSurveyList.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                                            intentSurveyList.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                                            intentSurveyList.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                                intentSurveyList.putExtra("screen_type", "survey");

                                /*set preference data*/
                                String cluster_no = clusterModelAL.get(position).getCluster_no();
                                String State_Name = clusterModelAL.get(position).getState_Name();
                                String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                                String Census_District_Code = clusterModelAL.get(position).getCensus_District_Code();
                                String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                                String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                                String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                                String UA_Component = clusterModelAL.get(position).getUA_Component();
                                String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                                String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                                String original_address = clusterModelAL.get(position).getOriginal_address();
                                String next_address = clusterModelAL.get(position).getAfter_10_Voter_Address();
                                String previous_address = clusterModelAL.get(position).getPrevious_10_Voter_Address();
                                String cluster_name = clusterModelAL.get(position).getOriginal_Town_Village();
                                String NCC_catagory = clusterModelAL.get(position).getNCCCatagory();
                                String sample_size = clusterModelAL.get(position).getsample_size();
                                String user_id = clusterModelAL.get(position).getUser_id();
                                String BI_Weighting_town_class = clusterModelAL.get(position).getBI_Weighting_town_class();
                                String EP_address = clusterModelAL.get(position).getEP_address();
                                String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                                String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                                String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                                String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                                String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                                String Status_Type=clusterModelAL.get(position).getStatus_Type();
                                String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                                String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                                String phase_name=clusterModelAL.get(position).getPhase_name();
                                String pincode=clusterModelAL.get(position).getPincode();
                                String city_name=clusterModelAL.get(position).getCity_name();
                                String landmark=clusterModelAL.get(position).getLandmark();

                                String name = clusterModelAL.get(position).getName();
                                String email = clusterModelAL.get(position).getEmail();
                                String age = clusterModelAL.get(position).getAge();
                                String gender = clusterModelAL.get(position).getGender();
                                String pincode2 = clusterModelAL.get(position).getPincode2();
                                String phone_number = clusterModelAL.get(position).getPhone_number();
                                String how_many_bedroom_h = clusterModelAL.get(position).getHow_many_bedroom_h();
                                String purchase_price_car = clusterModelAL.get(position).getPurchase_price_car();
                                String television_tv = clusterModelAL.get(position).getTelevision_tv();
                                String refrigerator = clusterModelAL.get(position).getRefrigerator();
                                String washing_machine = clusterModelAL.get(position).getWashing_machine();
                                String air_conditioner = clusterModelAL.get(position).getAir_conditioner();
                                String microwave_oven = clusterModelAL.get(position).getMicrowave_oven();
                                String laptop_desktop_t = clusterModelAL.get(position).getLaptop_desktop_t();
                                String mobile_phone = clusterModelAL.get(position).getMobile_phone();
                                String electric_fan = clusterModelAL.get(position).getElectric_fan();
                                String how_many_tv_set = clusterModelAL.get(position).getHow_many_tv_set();
                                String msor = clusterModelAL.get(position).getMsor();
                                String household_is_located = clusterModelAL.get(position).getHousehold_is_located();
//                                String state_id = "";
                                String state_id = clusterModelAL.get(position).getState_id();

                                setAllDataInPreferences(cluster_no, State_Name, Town_Village_Class, Census_District_Code,
                                        Census_District_Name, Census_Village_Town_Code, Census_Village_Town_Name,
                                        UA_Component, UA_Component_code, BARC_Town_Code, original_address, next_address,
                                        previous_address, cluster_name, NCC_catagory, sample_size, user_id,
                                        BI_Weighting_town_class, EP_address,supplymentry_status,
                                        SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name, pincode,city_name,landmark,
                                        name, email,age,gender,pincode2,phone_number,how_many_bedroom_h,purchase_price_car,television_tv,refrigerator,washing_machine,
                                        air_conditioner,microwave_oven,laptop_desktop_t,mobile_phone,electric_fan,how_many_tv_set,msor,household_is_located, state_id);
                                startActivity(intentSurveyList);

                            } else {
                                new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                        .setTitleText("Cluster already locked by different user")
                                        .setContentText("Cluster No." + "\n" + clusterModelAL.get(position).getCluster_no())
                                        .setConfirmText("OK")
                                        .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismiss();

                                            }
                                        })
                                        /*.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                            @Override
                                            public void onClick(SweetAlertDialog sDialog) {
                                                sDialog.dismiss();
                                            }
                                        })*/
                                        .show();
                            }
                        }

                    }
                });
            }
            else {
                tv_oops_no_data.setVisibility(View.VISIBLE);
            }
        }
    }

    private void callClusterApi(RequestBody body) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).getClusterList(body).enqueue(new Callback<JsonArray>() {
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    clusterModelAL.clear();
                    JSONArray jsonArray = new JSONArray(response.body().toString());
                    Log.e(TAG, "onResponse: "+jsonArray.toString());
                    AlertDialogClass.dismissProgressDialog();
                    sqliteHelper.dropTable("cluster");
                    if (jsonArray.length()>0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject=jsonArray.getJSONObject(i);

                            //save data cluster in table.
                            Iterator keys = jsonObject.keys();
                            ContentValues contentValues = new ContentValues();
                            while (keys.hasNext()) {
                                String currentDynamicKey = (String) keys.next();
                                if(!currentDynamicKey.equalsIgnoreCase("NCC_catagory") && !currentDynamicKey.equalsIgnoreCase("tot_submitted") && !currentDynamicKey.equalsIgnoreCase("tot_halted") && !currentDynamicKey.equalsIgnoreCase("tot_accepted") && !currentDynamicKey.equalsIgnoreCase("rejected_list"))
                                    contentValues.put(currentDynamicKey, jsonObject.get(currentDynamicKey).toString());
                            }
                            sqliteHelper.saveMasterTable(contentValues, "cluster");
                            JSONArray jsonArray1 = new JSONArray(jsonObject.getString("rejected_list"));
                            for(int k=0;k<jsonArray1.length();k++){
                                String id=jsonArray1.getString(k);
                                Log.e("id",id);
                                sqliteHelper.updateStatus("survey",id,4);
                            }

                            ClusterModel clusterModel=new ClusterModel();
                            clusterModel.setCluster_no(jsonObject.getString("cluster_no"));
                            clusterModel.setCensus_State_Code(jsonObject.getString("Census_State_Code"));
                            clusterModel.setState_Name(jsonObject.getString("State_Name"));
                            clusterModel.setTown_Village_Class(jsonObject.getString("Town_Village_Class"));
                            clusterModel.setCensus_District_Code(jsonObject.getString("Census_District_Code"));
                            clusterModel.setCensus_District_Name(jsonObject.getString("Census_District_Name"));
                            clusterModel.setCensus_Village_Town_Code(jsonObject.getString("Census_Village_Town_Code"));
                            clusterModel.setCensus_Village_Town_Name(jsonObject.getString("Census_Village_Town_Name"));
                            clusterModel.setUA_Component(jsonObject.getString("UA_Component"));
                            clusterModel.setUA_Component_code(jsonObject.getString("UA_Component_code"));
                            clusterModel.setBARC_Town_Code(jsonObject.getString("BARC_Town_Code"));
                            clusterModel.setOriginal_Town_Village(jsonObject.getString("Original_Town_Village"));
                            clusterModel.setOriginal_Town_Village_Code(jsonObject.getString("Original_Town_Village_Code"));
                            clusterModel.setSampling_town_class(jsonObject.getString("Sampling_town_class"));
                            clusterModel.setSP_No(jsonObject.getString("SP_No"));
                            clusterModel.setOriginal_address(jsonObject.getString("Original_address"));
                            clusterModel.setAfter_10_Voter_Address(jsonObject.getString("After_10_Voter_Address"));
                            clusterModel.setPrevious_10_Voter_Address(jsonObject.getString("Previous_10_Voter_Address"));
                            clusterModel.setPincode(jsonObject.getString("Pincode"));
                            clusterModel.setOperator_Agency(jsonObject.getString("Operator_Agency"));
                            clusterModel.setLock_status(jsonObject.getString("lock_status"));
                            clusterModel.setsample_size(jsonObject.getString("sample_size"));
                            clusterModel.setNCCCatagory(jsonObject.getString("nccs_category"));
                            clusterModel.setUser_id(jsonObject.getString("user_id"));
                            clusterModel.setBI_Weighting_town_class(jsonObject.getString("BI_Weighting_town_class"));
                            clusterModel.setEP_address(jsonObject.getString("EP_address"));
                            clusterModel.setSupplementary_status(jsonObject.getString("supplementary_status"));
                            clusterModel.setStatus_Type(jsonObject.getString("Status_Type"));
                            clusterModel.setSPL_reason(jsonObject.getString("spl_reason"));
                            clusterModel.setLast_survey_id(jsonObject.getString("last_survey_id"));
                            clusterModel.setPhase_name(jsonObject.getString("phase_name"));
                            clusterModel.setCity_name(jsonObject.getString("city_name"));
                            clusterModel.setLandmark(jsonObject.getString("landmark"));

                            clusterModel.setName(jsonObject.getString("name"));
                            clusterModel.setEmail(jsonObject.getString("email"));
                            clusterModel.setAge(jsonObject.getString("age"));
                            clusterModel.setGender(jsonObject.getString("gender"));
                            clusterModel.setPincode2(jsonObject.getString("pincode"));
                            clusterModel.setPhone_number(jsonObject.getString("phone_number"));
                            clusterModel.setHow_many_bedroom_h(jsonObject.getString("how_many_bedroom_h"));
                            clusterModel.setPurchase_price_car(jsonObject.getString("purchase_price_car"));
                            clusterModel.setTelevision_tv(jsonObject.getString("television_tv"));
                            clusterModel.setRefrigerator(jsonObject.getString("refrigerator"));
                            clusterModel.setWashing_machine(jsonObject.getString("washing_machine"));
                            clusterModel.setAir_conditioner(jsonObject.getString("air_conditioner"));
                            clusterModel.setMicrowave_oven(jsonObject.getString("microwave_oven"));
                            clusterModel.setLaptop_desktop_t(jsonObject.getString("laptop_desktop_t"));
                            clusterModel.setMobile_phone(jsonObject.getString("mobile_phone"));
                            clusterModel.setElectric_fan(jsonObject.getString("electric_fan"));
                            clusterModel.setHow_many_tv_set(jsonObject.getString("how_many_tv_set"));
                            clusterModel.setMsor(jsonObject.getString("msor"));
                            clusterModel.setHousehold_is_located(jsonObject.getString("household_is_located"));
                            clusterModel.setState_id(jsonObject.getString("state_id"));



                            /*clusterModel.setSPL_census_code(jsonObject.getString("SPL_census_code"));
                            clusterModel.setSPL_priority(jsonObject.getString("SPL_priority"));
                            clusterModel.setSPL_bark_town_code(jsonObject.getString("SPL_bark_town_code"));
                            clusterModel.setSPL_requester(jsonObject.getString("SPL_requester"));
                            clusterModel.setSPL_request_id(jsonObject.getString("SPL_request_id"));
                            clusterModel.setRejected_reason(jsonObject.getString("rejected_reason"));*/
                            clusterModelAL.add(clusterModel);
                        }

                        if (clusterModelAL.size()>0) {
                            tv_oops_no_data.setVisibility(View.GONE);
                            LinearLayoutManager mLayoutManager = new LinearLayoutManager(context);
                            mClusterAdapter = new ClusterAdapter(context, clusterModelAL);
                            rv_cluster_list.setLayoutManager(mLayoutManager);
                            rv_cluster_list.setAdapter(mClusterAdapter);

                            mClusterAdapter.onItemClick(new ClickListener() {
                                @Override
                                public void onItemClick(int position) {
                                    if (clusterModelAL.get(position).getLock_status().equals("0")) {
                                        new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                                .setTitleText("Are you sure?")
                                                .setContentText("Want to attempt" + "\n" + clusterModelAL.get(position).getCluster_no())
                                                .setConfirmText("Submit")
                                                .setCancelText("Cancel")
                                                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                    @Override
                                                    public void onClick(SweetAlertDialog sDialog) {
                                                        sDialog.dismiss();

                                                        //call api to lock cluster
                                                        if (CommonClass.isInternetOn(context)) {
                                                            ClusterModel clusterModel = new ClusterModel();
                                                            clusterModel.setCluster_no(clusterModelAL.get(position).getCluster_no());
                                                            clusterModel.setUser_id(Encrypted_User_id);
                                                            Gson gson = new Gson();
                                                            String data = gson.toJson(clusterModel);
                                                            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                                            RequestBody body = RequestBody.create(JSON, data);

                                                            callLockLusterApi(body, position);


                                                        } else {
                                                            CommonClass.showPopupForNoInternet(context);
                                                        }

                                                    }
                                                })
                                                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                    @Override
                                                    public void onClick(SweetAlertDialog sDialog) {
                                                        sDialog.dismiss();
                                                    }
                                                })
                                                .show();
                                    } else {
                                        if (clusterModelAL.get(position).getUser_id().equals(Encrypted_User_id)) {
                                            Intent intentSurveyList = new Intent(context, SurveyListActivity.class);
                                            /*intentSurveyList.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                                            intentSurveyList.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                                            intentSurveyList.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                                            intentSurveyList.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                                            intentSurveyList.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                                            intentSurveyList.putExtra("screen_type", "survey");

                                            /*set preference data*/
                                            String cluster_no = clusterModelAL.get(position).getCluster_no();
                                            String State_Name = clusterModelAL.get(position).getState_Name();
                                            String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                                            String Census_District_Code = clusterModelAL.get(position).getCensus_District_Code();
                                            String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                                            String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                                            String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                                            String UA_Component = clusterModelAL.get(position).getUA_Component();
                                            String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                                            String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                                            String original_address = clusterModelAL.get(position).getOriginal_address();
                                            String next_address = clusterModelAL.get(position).getAfter_10_Voter_Address();
                                            String previous_address = clusterModelAL.get(position).getPrevious_10_Voter_Address();
                                            String cluster_name = clusterModelAL.get(position).getOriginal_Town_Village();
                                            String NCC_catagory = clusterModelAL.get(position).getNCCCatagory();
                                            String sample_size = clusterModelAL.get(position).getsample_size();
                                            String user_id = clusterModelAL.get(position).getUser_id();
                                            String BI_Weighting_town_class = clusterModelAL.get(position).getBI_Weighting_town_class();
                                            String EP_address = clusterModelAL.get(position).getEP_address();
                                            String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                                            String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                                            String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                                            String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                                            String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                                            String rejected_reason=clusterModelAL.get(position).getRejected_reason();
                                            String Status_Type=clusterModelAL.get(position).getStatus_Type();
                                            String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                                            String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                                            String phase_name=clusterModelAL.get(position).getPhase_name();
                                            String pincode=clusterModelAL.get(position).getPincode();
                                            String city_name=clusterModelAL.get(position).getCity_name();
                                            String landmark=clusterModelAL.get(position).getLandmark();

                                            String name = clusterModelAL.get(position).getName();
                                            String email = clusterModelAL.get(position).getEmail();
                                            String age = clusterModelAL.get(position).getAge();
                                            String gender = clusterModelAL.get(position).getGender();
                                            String pincode2 = clusterModelAL.get(position).getPincode2();
                                            String phone_number = clusterModelAL.get(position).getPhone_number();
                                            String how_many_bedroom_h = clusterModelAL.get(position).getHow_many_bedroom_h();
                                            String purchase_price_car = clusterModelAL.get(position).getPurchase_price_car();
                                            String television_tv = clusterModelAL.get(position).getTelevision_tv();
                                            String refrigerator = clusterModelAL.get(position).getRefrigerator();
                                            String washing_machine = clusterModelAL.get(position).getWashing_machine();
                                            String air_conditioner = clusterModelAL.get(position).getAir_conditioner();
                                            String microwave_oven = clusterModelAL.get(position).getMicrowave_oven();
                                            String laptop_desktop_t = clusterModelAL.get(position).getLaptop_desktop_t();
                                            String mobile_phone = clusterModelAL.get(position).getMobile_phone();
                                            String electric_fan = clusterModelAL.get(position).getElectric_fan();
                                            String how_many_tv_set = clusterModelAL.get(position).getHow_many_tv_set();
                                            String msor = clusterModelAL.get(position).getMsor();
                                            String household_is_located = clusterModelAL.get(position).getHousehold_is_located();
//                                            String state_id = "";
                                            String state_id = clusterModelAL.get(position).getState_id();

                                            setAllDataInPreferences(cluster_no, State_Name, Town_Village_Class, Census_District_Code,
                                                    Census_District_Name, Census_Village_Town_Code, Census_Village_Town_Name,
                                                    UA_Component, UA_Component_code, BARC_Town_Code, original_address, next_address,
                                                    previous_address, cluster_name, NCC_catagory, sample_size, user_id,
                                                    BI_Weighting_town_class, EP_address,supplymentry_status,
                                                    SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name,pincode,city_name,landmark,
                                                    name, email,age,gender,pincode2,phone_number,how_many_bedroom_h,purchase_price_car,television_tv,refrigerator,washing_machine,
                                                    air_conditioner,microwave_oven,laptop_desktop_t,mobile_phone,electric_fan,how_many_tv_set,msor,household_is_located,state_id);
                                            startActivity(intentSurveyList);

                                        } else {
                                            new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
                                                    .setTitleText("Cluster already locker by different user")
                                                    .setContentText("Cluster No." + "\n" + clusterModelAL.get(position).getCluster_no())
                                                    .setConfirmText("OK")
                                                    .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                        @Override
                                                        public void onClick(SweetAlertDialog sDialog) {
                                                            sDialog.dismiss();

                                                        }
                                                    })
                                                    /*.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                                                        @Override
                                                        public void onClick(SweetAlertDialog sDialog) {
                                                            sDialog.dismiss();
                                                        }
                                                    })*/
                                                    .show();
                                        }
                                    }

                                }
                            });
                        }
                        else {
                            tv_oops_no_data.setVisibility(View.VISIBLE);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Log.d("gdfgd", ""+e.getMessage());
                    Log.d("gdfgd", ""+e.toString());
                }
            }
            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });
    }

    private void callLockLusterApi(RequestBody body, int position) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).lockCluster(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "lock_cluster-: "+jsonObject.toString());
                    String success=jsonObject.getString("success");
                    String message=jsonObject.getString("message");
                    if (success.equals("1")) {
                        AlertDialogClass.dismissProgressDialog();
                        Intent intentAddressSelection=new Intent(context, SurveyListActivity.class);
                        /*intentAddressSelection.putExtra("original_address", clusterModelAL.get(position).getOriginal_address());
                        intentAddressSelection.putExtra("next_address", clusterModelAL.get(position).getNext_address());
                        intentAddressSelection.putExtra("previous_address", clusterModelAL.get(position).getPrevious_address());
                        intentAddressSelection.putExtra("cluster_id", clusterModelAL.get(position).getCluster_no());
                        intentAddressSelection.putExtra("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());*/
                        intentAddressSelection.putExtra("screen_type", "survey");
                        /*save data in preferences*//*
                        sharedPrefHelper.setString("original_address", clusterModelAL.get(position).getOriginal_address());
                        sharedPrefHelper.setString("next_address", clusterModelAL.get(position).getAfter_10_Voter_Address());
                        sharedPrefHelper.setString("previous_address", clusterModelAL.get(position).getPrevious_10_Voter_Address());
                        sharedPrefHelper.setString("cluster_name", clusterModelAL.get(position).getOriginal_Town_Village());
                        sharedPrefHelper.setString("cluster_no", clusterModelAL.get(position).getCluster_no());*/
                        /*set preference data*/
                        String cluster_no = clusterModelAL.get(position).getCluster_no();
                        String State_Name = clusterModelAL.get(position).getState_Name();
                        String Town_Village_Class = clusterModelAL.get(position).getTown_Village_Class();
                        String Census_District_Code=clusterModelAL.get(position).getCensus_District_Code();
                        String Census_District_Name = clusterModelAL.get(position).getCensus_District_Name();
                        String Census_Village_Town_Code = clusterModelAL.get(position).getCensus_Village_Town_Code();
                        String Census_Village_Town_Name = clusterModelAL.get(position).getCensus_Village_Town_Name();
                        String UA_Component = clusterModelAL.get(position).getUA_Component();
                        String UA_Component_code = clusterModelAL.get(position).getUA_Component_code();
                        String BARC_Town_Code = clusterModelAL.get(position).getBARC_Town_Code();
                        String original_address=clusterModelAL.get(position).getOriginal_address();
                        String next_address=clusterModelAL.get(position).getAfter_10_Voter_Address();
                        String previous_address=clusterModelAL.get(position).getPrevious_10_Voter_Address();
                        String cluster_name=clusterModelAL.get(position).getOriginal_Town_Village();
                        String NCC_catagory=clusterModelAL.get(position).getNCCCatagory();
                        String sample_size=clusterModelAL.get(position).getsample_size();
                        String user_id=clusterModelAL.get(position).getUser_id();
                        String BI_Weighting_town_class=clusterModelAL.get(position).getBI_Weighting_town_class();
                        String EP_address=clusterModelAL.get(position).getEP_address();
                        String supplymentry_status=clusterModelAL.get(position).getSupplementary_status();
                        String SPL_census_code=clusterModelAL.get(position).getSPL_census_code();
                        String SPL_priority=clusterModelAL.get(position).getSPL_priority();
                        String SPL_bark_town_code=clusterModelAL.get(position).getSPL_bark_town_code();
                        String SPL_reason=clusterModelAL.get(position).getSPL_reason();
                        String Status_Type=clusterModelAL.get(position).getStatus_Type();
                        String Original_Town_Village_Code=clusterModelAL.get(position).getOriginal_Town_Village_Code();
                        String last_survey_id=clusterModelAL.get(position).getLast_survey_id();
                        String phase_name=clusterModelAL.get(position).getPhase_name();
                        String pincode=clusterModelAL.get(position).getPincode();
                        String city_name=clusterModelAL.get(position).getCity_name();
                        String landmark=clusterModelAL.get(position).getLandmark();

                        String name = clusterModelAL.get(position).getName();
                        String email = clusterModelAL.get(position).getEmail();
                        String age = clusterModelAL.get(position).getAge();
                        String gender = clusterModelAL.get(position).getGender();
                        String pincode2 = clusterModelAL.get(position).getPincode2();
                        String phone_number = clusterModelAL.get(position).getPhone_number();
                        String how_many_bedroom_h = clusterModelAL.get(position).getHow_many_bedroom_h();
                        String purchase_price_car = clusterModelAL.get(position).getPurchase_price_car();
                        String television_tv = clusterModelAL.get(position).getTelevision_tv();
                        String refrigerator = clusterModelAL.get(position).getRefrigerator();
                        String washing_machine = clusterModelAL.get(position).getWashing_machine();
                        String air_conditioner = clusterModelAL.get(position).getAir_conditioner();
                        String microwave_oven = clusterModelAL.get(position).getMicrowave_oven();
                        String laptop_desktop_t = clusterModelAL.get(position).getLaptop_desktop_t();
                        String mobile_phone = clusterModelAL.get(position).getMobile_phone();
                        String electric_fan = clusterModelAL.get(position).getElectric_fan();
                        String how_many_tv_set = clusterModelAL.get(position).getHow_many_tv_set();
                        String msor = clusterModelAL.get(position).getMsor();
                        String household_is_located = clusterModelAL.get(position).getHousehold_is_located();
//                        String state_id = "";
                        String state_id = clusterModelAL.get(position).getState_id();

                        setAllDataInPreferences(cluster_no,State_Name,Town_Village_Class,Census_District_Code,
                                Census_District_Name, Census_Village_Town_Code,Census_Village_Town_Name,
                                UA_Component,UA_Component_code, BARC_Town_Code,original_address,next_address,
                                previous_address,cluster_name,NCC_catagory,sample_size,user_id,
                                BI_Weighting_town_class,EP_address,supplymentry_status,
                                SPL_census_code,SPL_priority,SPL_bark_town_code,SPL_reason,Status_Type,Original_Town_Village_Code,last_survey_id,phase_name, pincode,city_name,landmark,
                                name, email,age,gender,pincode2,phone_number,how_many_bedroom_h,purchase_price_car,television_tv,refrigerator,washing_machine,
                                air_conditioner,microwave_oven,laptop_desktop_t,mobile_phone,electric_fan,how_many_tv_set,msor,household_is_located,state_id);


                        startActivity(intentAddressSelection);
                        Toast.makeText(context, ""+message, Toast.LENGTH_SHORT).show();
                    } else {
                        AlertDialogClass.dismissProgressDialog();
                        CommonClass.showPopupForNoInternet(context);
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

    private void setAllDataInPreferences(String cluster_no, String state_name, String town_village_class,
                                         String census_district_code, String census_district_name,
                                         String census_village_town_code, String census_village_town_name,
                                         String ua_component, String ua_component_code, String barc_town_code,
                                         String original_address, String next_address, String previous_address,
                                         String cluster_name, String nccs_matrix, String sample_size,
                                         String user_id, String BI_Weighting_town_class, String EP_address, String supplymentry_status,
                                         String SPL_census_code, String SPL_priority, String SPL_bark_town_code, String SPL_reason, String Status_Type, String Original_Town_Village_Code, String last_survey_id, String phase_name, String pincode, String city_name, String landmark,
                                         String name, String email,String age,String gender,String pincode2,String phone_number,String how_many_bedroom_h,String purchase_price_car,String television_tv,String refrigerator,String washing_machine,
                                         String air_conditioner,String microwave_oven,String laptop_desktop_t,String mobile_phone,String electric_fan,String how_many_tv_set,String msor,String household_is_located, String state_id) {

        sharedPrefHelper.setString("state_id", state_id);
        sharedPrefHelper.setString("qname", name);
        sharedPrefHelper.setString("qemail", email);
        sharedPrefHelper.setString("qage", age);
        sharedPrefHelper.setString("qgender", gender);
        sharedPrefHelper.setString("qpincode2", pincode2);
        sharedPrefHelper.setString("qphone_number", phone_number);
        sharedPrefHelper.setString("qhow_many_bedroom_h", how_many_bedroom_h);
        sharedPrefHelper.setString("qpurchase_price_car", purchase_price_car);
        sharedPrefHelper.setString("qtelevision_tv", television_tv);
        sharedPrefHelper.setString("qrefrigerator", refrigerator);
        sharedPrefHelper.setString("qwashing_machine", washing_machine);
        sharedPrefHelper.setString("qair_conditioner", air_conditioner);
        sharedPrefHelper.setString("qmicrowave_oven", microwave_oven);//pending
        sharedPrefHelper.setString("qlaptop_desktop_t", laptop_desktop_t);
        sharedPrefHelper.setString("qmobile_phone", mobile_phone);//pending not found
        sharedPrefHelper.setString("qelectric_fan", electric_fan);
        sharedPrefHelper.setString("qhow_many_tv_set", how_many_tv_set);
        sharedPrefHelper.setString("qmsor", msor);
        sharedPrefHelper.setString("qhousehold_is_located", household_is_located);


        sharedPrefHelper.setString("cluster_no", cluster_no);
        sharedPrefHelper.setString("state_name", state_name);
        sharedPrefHelper.setString("town_village_class", town_village_class);
        sharedPrefHelper.setString("census_district_code", census_district_code);
        sharedPrefHelper.setString("census_district_name", census_district_name);
        sharedPrefHelper.setString("census_village_town_code", census_village_town_code);
        sharedPrefHelper.setString("census_village_town_name", census_village_town_name);
        sharedPrefHelper.setString("ua_component", ua_component);
        sharedPrefHelper.setString("ua_component_code", ua_component_code);
        sharedPrefHelper.setString("barc_town_code", barc_town_code);
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        sharedPrefHelper.setString("current_date", dateFormat.format(cal.getTime()));
        sharedPrefHelper.setString("original_address", original_address);
        sharedPrefHelper.setString("next_address", next_address);
        sharedPrefHelper.setString("previous_address", previous_address);
        sharedPrefHelper.setString("cluster_name", cluster_name);
        sharedPrefHelper.setString("nccs_hh", nccs_matrix);
        sharedPrefHelper.setString("nccs_matrix", nccs_matrix);
        sharedPrefHelper.setString("sample_size", sample_size);
        sharedPrefHelper.setString("BI_Weighting_town_class", BI_Weighting_town_class);
        sharedPrefHelper.setString("EP_address", EP_address);
        sharedPrefHelper.setString("supplymentry_status", supplymentry_status);
        sharedPrefHelper.setString("SPL_census_code", SPL_census_code);
        sharedPrefHelper.setString("SPL_priority", SPL_priority);
        sharedPrefHelper.setString("SPL_bark_town_code", SPL_bark_town_code);
        sharedPrefHelper.setString("SPL_reason", SPL_reason);
        sharedPrefHelper.setString("Status_Type", Status_Type);
        sharedPrefHelper.setString("Original_Town_Village_Code", Original_Town_Village_Code);
        sharedPrefHelper.setString("last_survey_id", last_survey_id);
        sharedPrefHelper.setString("phase_name", phase_name);
        sharedPrefHelper.setString("pincode", pincode);
        if (city_name.equals("NOIDA (CT)")
                || city_name.equals("FARIDABAD (M CORP.)")
                || city_name.equals("GURGAON UA")
                || city_name.equals("DELHI UA")
                || city_name.equals("GHAZIABAD UA")
        ) {
            city_name = "Delhi(Faridabad, Noida, Ghaziabad, Gurgaon)";
        } else if (city_name.equals("KHARGHAR (CT)")
                || city_name.equals("VASAI-VIRAR CITY (M CORP)")
                || city_name.equals("PANVEL (M CL)")
                || city_name.equals("MUMBAI UA")
        ) {
            city_name = "Mumbai(Thane, Navi Mumbai, Vasai - Virar)";
        } else if (city_name.equals("HYDERABAD UA")) {
            city_name = "Hyderabad";
        } else if (city_name.equals("BANGALORE UA")) {
            city_name = "Bangalore";
        } else if (city_name.equals("CHENNAI UA")) {
            city_name = "Chennai";
        } else if (city_name.equals("KOLKATA UA")) {
            city_name = "Kolkata";
        }
        sharedPrefHelper.setString("city_name_pl", city_name);
        sharedPrefHelper.setString("landmark", landmark);
    }

    private void initialization() {
        sqliteHelper=new SqliteHelper(this);
        sharedPrefHelper=new SharedPrefHelper(this);
        clusterModelAL=new ArrayList<>();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        if (item.getItemId()==R.id.home_icon) {
            Intent intentMainMenu=new Intent(context, MainMenu.class);
            intentMainMenu.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intentMainMenu);
        }
        if (item.getItemId()==R.id.logout){
            sharedPrefHelper.setString("user_name_password", "");
            sharedPrefHelper.setString("user_name", "");
            sharedPrefHelper.setString("isLogin", "");
            Intent intentLoginActivity=new Intent(context, LoginActivity.class);
            intentLoginActivity.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intentLoginActivity);
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        return true;
    }
}
