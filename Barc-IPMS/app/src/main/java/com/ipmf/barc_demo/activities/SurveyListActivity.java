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
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.PopupWindow;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.accompaniment.SkipActivity;
import com.ipmf.barc_demo.adapters.PopupAdapter;
import com.ipmf.barc_demo.adapters.SurveyListAdapter;
import com.ipmf.barc_demo.designControl.DashBoard;
import com.ipmf.barc_demo.interfaces.ClickListener;
import com.ipmf.barc_demo.login.LoginActivity;
import com.ipmf.barc_demo.models.AnswerModel;
import com.ipmf.barc_demo.models.SurveyModel;
import com.ipmf.barc_demo.models.TimeSpendModel;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SurveyListActivity extends AppCompatActivity {
    private static final String TAG = "SurveyListActivity";
    @BindView(R.id.rv_survey_List)
    RecyclerView rv_survey_List;
    @BindView(R.id.tv_oops_no_data)
    MaterialTextView tv_oops_no_data;
    @BindView(R.id.btn_start_next_survey)
    MaterialButton btn_start_next_survey;
    @BindView(R.id.tb_layout)
    TableLayout tb_layout;
    @BindView(R.id.tv_SurveysHaltCount)
    TextView tv_SurveysHaltCount;
    @BindView(R.id.tv_SurveysCompletedcount)
    TextView tv_SurveysCompletedcount;
    @BindView(R.id.tv_SurveysRejectedCount)
    TextView tv_SurveysRejectedCount;
    @BindView(R.id.tv_HouseHoldcount)
    TextView tv_HouseHoldcount;
    @BindView(R.id.tv_teminated)
    TextView tv_teminated;
    @BindView(R.id.tv_survey_status_in_cluster)
    MaterialTextView tv_survey_status_in_cluster;
    @BindView(R.id.tv_supplementary_request)
    MaterialTextView tv_supplementary_request;
    @BindView(R.id.cv_sup_req)
    CardView cv_sup_req;
    @BindView(R.id.btn_skip)
    MaterialButton btn_skip;
    @BindView(R.id.cv_quota_control)
    CardView cv_quota_control;
    @BindView(R.id.tv_total_termination)
    TextView tv_total_termination;
    @BindView(R.id.tv_eligible_terminate)
    TextView tv_eligible_terminate;
    @BindView(R.id.tv_ineligible_terminate)
    TextView tv_ineligible_terminate;

    int strTotalSurvey;
    int countProgress;
    int countReject;
    int countComplete;
    int countHouseHold;
    int countTerminate;

    /*normal widgets*/
    private Context context=this;
    private SqliteHelper sqliteHelper;
    private SharedPrefHelper sharedPrefHelper;
    private ArrayList<SurveyModel> surveyModelAl;
    private SurveyListAdapter mSurveyListAdapter;
    private String surveyObjectJSON=null;
    private String surveyFamilyObjectJSON=null;
    private String surveyTVObjectJSON=null;
    JSONObject jsonAnswers=null;
    JSONObject jsonAnswersFamily=null;
    JSONObject jsonAnswersTV=null;
    JSONArray jsonArrayAnswers=null;
    JSONArray jsonFamilyArrayAnswers=null;
    JSONArray jsonTVArrayAnswers=null;
    int totalAnswers=0;
    ArrayList<AnswerModel> answerModelList;
    ArrayList<AnswerModel> answerModelHouseholdMemberList;
    ArrayList<AnswerModel> answerModelTVList;
    private String original_address="", cluster_id="", cluster_name="",
            next_address="", previous_address="";
    int sampleSize=0;
    int totalSurveyForCluster=0;
    LocationManager manager = null;
    Dialog requestPopup;
    String[] reasons = {"Select Reason","Low Population in Village","Village Exhausted after doing Part Field Work",
            "No Permission from Local Authorities","MOSR Issue","NCCS Issue","Not Able to conduct Surveys due to Social/Political issues",
            "Not Able to conduct Surveys due to Religious issues","Other issues"};
    String sup_reason="";
    int completed_survey = 0;
    int skipCount=0;
    String skipped_reason="";
    ArrayList<Integer> terminationCategory = new ArrayList<>();

    @SuppressLint("ResourceAsColor")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey_list);
//        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//        getSupportActionBar().setDisplayShowHomeEnabled(true);
        ButterKnife.bind(this);
        setTitle(R.string.survey_list);
        initialization();
        /*get intent values here*/
        Bundle bundle=getIntent().getExtras();
        if (bundle!=null) {
            /*original_address=bundle.getString("original_address", "");
            next_address=bundle.getString("next_address", "");
            previous_address=bundle.getString("previous_address", "");
            cluster_id=bundle.getString("cluster_id", "");
            cluster_name=bundle.getString("cluster_name", "");*/
        }
        if (!sharedPrefHelper.getString("phase_name", "").equals("")){
            setTitle("Survey List ("+sharedPrefHelper.getString("phase_name", "")+")");
        }

        setValues();
        checkSkipCount();
        setSurveyAdapter();
        setButtonClick();
        terminationCategory = sqliteHelper.getCategoryCount();
        if (!terminationCategory.isEmpty()) {
            tv_total_termination.setText(terminationCategory.get(0) + terminationCategory.get(1)+"");
            tv_eligible_terminate.setText(terminationCategory.get(0)+"");
            tv_ineligible_terminate.setText(terminationCategory.get(1)+"");
        }

        /*get survey sample from table*/
        sampleSize=sqliteHelper.getClusterSampleSizeFromTable(sharedPrefHelper.getString("cluster_no", ""));
        //totalSurveyForCluster=sqliteHelper.getTotalSurveyForCluster(sharedPrefHelper.getString("cluster_no", ""));
        totalSurveyForCluster=sqliteHelper.getClusterCompletedFromTable(sharedPrefHelper.getString("cluster_no", ""),"completed_record");
        countReject=sqliteHelper.getClusterCompletedFromTable(sharedPrefHelper.getString("cluster_no", ""),"tot_rejected");
        sharedPrefHelper.setInt("sampleSize",sampleSize);
        sharedPrefHelper.setInt("totalSurvey",totalSurveyForCluster);

        countProgress = sqliteHelper.getTotalchartInprogress(1);
        tv_SurveysHaltCount.setText(""+countProgress);
        //countReject = sqliteHelper.getChartValue(4,1);
        tv_SurveysRejectedCount.setText(""+countReject);
        countComplete = totalSurveyForCluster;//sqliteHelper.getChartValue(1,1);
        tv_SurveysCompletedcount.setText(""+countComplete);
        countTerminate = sqliteHelper.getTotalchart4(3,1);
        tv_teminated.setText(""+countTerminate);
        countHouseHold = countProgress+countTerminate+countComplete+countReject;//sqliteHelper.getTotalsurveyhousehold(1);
        tv_HouseHoldcount.setText(""+countHouseHold);

        if (sharedPrefHelper.getString("supplymentry_status", "0").equals("1")){
            tv_supplementary_request.setBackgroundTintList(ContextCompat.getColorStateList(SurveyListActivity.this, R.color.color_yellow_google));
            cv_sup_req.setBackgroundTintList(ContextCompat.getColorStateList(SurveyListActivity.this, R.color.color_yellow_google));
        }

        tv_supplementary_request.setOnClickListener(v ->{
            if (sharedPrefHelper.getString("supplymentry_status", "0").equals("1")){
                Toast.makeText(getApplicationContext(), "Already send a request", Toast.LENGTH_LONG).show();
            }else {
                startActivity(new Intent(getApplicationContext(), SupplementaryRequest.class));
//                requestPopup();
            }
        });

    }

    /*private void requestPopup(){
        requestPopup = new Dialog(SurveyListActivity.this);
        requestPopup.setContentView(R.layout.custom_request_popup);
//        requestPopup.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        WindowManager.LayoutParams params = requestPopup.getWindow().getAttributes();
        params.gravity = Gravity.CENTER | Gravity.CENTER_HORIZONTAL;
        EditText clu_no = requestPopup.findViewById(R.id.etxt_clu_no);
        clu_no.setText(sharedPrefHelper.getString("cluster_no",""));
        clu_no.setEnabled(false);
        EditText user_code = requestPopup.findViewById(R.id.etxt_user_code);
        user_code.setText(sharedPrefHelper.getString("user_name", ""));
        user_code.setEnabled(false);
        TextView txt_reason = requestPopup.findViewById(R.id.txt_specify);
        EditText reason = requestPopup.findViewById(R.id.etxt_reason);
        Spinner spn_reason = requestPopup.findViewById(R.id.spn_sup_reason);
        ImageView close_btn = requestPopup.findViewById(R.id.close_btn);
        Button submit = requestPopup.findViewById(R.id.btn_submit);
        supplementaryReason(spn_reason,txt_reason,reason);
        submit.setOnClickListener(v -> {
//            requestPopup.dismiss();
            try {
                if (sup_reason.equals("")){
                    Toast.makeText(context, "Please select reason", Toast.LENGTH_SHORT).show();
                }else if (sup_reason.equals("Other issues")){
                    if (reason.getText().toString().trim().length()==0){
                        Toast.makeText(context, "Please specify reason", Toast.LENGTH_SHORT).show();
                    }else {
                        requestPopup.dismiss();
                        sup_reason = reason.getText().toString().trim();
                        sendSupplymentryRequest(sharedPrefHelper.getString("cluster_no", ""), sharedPrefHelper.getString("user_name", ""),
                                sup_reason);
                    }
                }else {
                    requestPopup.dismiss();
                    sendSupplymentryRequest(sharedPrefHelper.getString("cluster_no", ""), sharedPrefHelper.getString("user_name", ""),
                            sup_reason);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
        close_btn.setOnClickListener(v -> {
            requestPopup.dismiss();
        });
        requestPopup.show();
        requestPopup.setCanceledOnTouchOutside(false);
    }*/

    /*private void sendSupplymentryRequest(String cluster_no, String user_name, String reason) throws JSONException {
        AlertDialogClass.showProgressDialog(context);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("cluster_code",cluster_no);
        jsonObject.put("rm_code",user_name);
        jsonObject.put("reason",reason);

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(jsonObject));

        ApiClient.getClient().create(BARC_API.class).sendSupplymentryRequest(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    String success = jsonObject.optString("success");
                    String message = jsonObject.optString("message");
                    if (success.equals("1")){
                        String supplymentry_status = jsonObject.optString("supplymentry_status");
                        Toast.makeText(getApplicationContext(), ""+message, Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                    }else {
                        Toast.makeText(getApplicationContext(), "Please try again", Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                    }
                } catch (Exception e) {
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
    }*/

    @SuppressLint("SetTextI18n")
    private void setValues() {
//        tv_survey_status_in_cluster.setText("Survey status in your cluster"+" "+sharedPrefHelper.getString("cluster_no",""));
        tv_survey_status_in_cluster.setText(sharedPrefHelper.getString("cluster_no",""));
    }

    private void setButtonClick() {
        btn_start_next_survey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*if (totalSurveyForCluster!=0 && sampleSize!=0){
                    if (totalSurveyForCluster>=sampleSize){
                        Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }*/
                sharedPrefHelper.setString("This_is_hh", "");
                sharedPrefHelper.setString("value_of_Q8ai", "");
                sharedPrefHelper.setString("value_of_Q8", "");
                sharedPrefHelper.setString("cwe_using_internet", "");
                sharedPrefHelper.setString("hh_using_internet", "");
                sharedPrefHelper.setInt("how_many_hh_using_internet", 0);
                sharedPrefHelper.setString("cwe_member_number", "0");
                sharedPrefHelper.setString("value_of_Q8", "");
                sharedPrefHelper.setString("value_of_Q8ai", "");
                if (totalSurveyForCluster>=sampleSize){
                    Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
                    return;
                }
                else if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    buildAlertMessageNoGps();
                }
                else{
//                    if (completed_survey>=6){
//                        Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
//                        return;
//                    }else {
                    String lastAddress = sqliteHelper.getLastAddress();
                    DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
                    Calendar cal = Calendar.getInstance();
                    sharedPrefHelper.setString("current_date", dateFormat.format(cal.getTime()));
                    DateFormat surveydateFormat = new SimpleDateFormat("yyyy/MM/dd");
                    Calendar cal1 = Calendar.getInstance();
                    sharedPrefHelper.setString("survey_date", surveydateFormat.format(cal1.getTime()));
                    DateFormat surveytimeFormat = new SimpleDateFormat("HH:mm:ss");
                    Calendar cal2 = Calendar.getInstance();
                    sharedPrefHelper.setString("survey_time", surveytimeFormat.format(cal2.getTime()));
                    DateFormat date = new SimpleDateFormat("EEEE", Locale.getDefault());
                    String day = date.format(cal1.getTime());
                    sharedPrefHelper.setString("survey_day", day);
                    Intent intentAddressSelection = new Intent(context, AddressSelection.class);
                /*intentAddressSelection.putExtra("original_address", original_address);
                intentAddressSelection.putExtra("previous_address", previous_address);
                intentAddressSelection.putExtra("next_address", next_address);
                intentAddressSelection.putExtra("cluster_id", cluster_id);
                intentAddressSelection.putExtra("cluster_name", cluster_name);*/
                    intentAddressSelection.putExtra("screen_type", "survey");
                    intentAddressSelection.putExtra("last_address", lastAddress);
                    startActivity(intentAddressSelection);
//                    }
                }
            }
        });

        btn_skip.setOnClickListener(v -> {
            if (totalSurveyForCluster>=sampleSize){
                Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
                return;
            } else {
                if (surveyModelAl.size()>0) {
                    int i = surveyModelAl.size() - 1;
                    Intent intent = new Intent(getApplicationContext(), SkipActivity.class);
                    intent.putExtra("survey_id", surveyModelAl.get(i).getSurvey_id());
                    startActivity(intent);
                }else {
                    Intent intent = new Intent(getApplicationContext(), SkipActivity.class);
                    startActivity(intent);
                }
            }
            /*else {
                if (completed_survey>=6){
                    Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
                    return;
                }
            }*/
        });

        cv_quota_control.setOnClickListener(v -> {
            startActivity(new Intent(getApplicationContext(), DashBoard.class));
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

    /*private String getTimeTaken(String startTime, String endTime) throws ParseException {
        // Define the date format
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        // Parse the start and end times
        Date startDate = sdf.parse(startTime);
        Date endDate = sdf.parse(endTime);

        // Calculate the difference in milliseconds
        long differenceInMillis = endDate.getTime() - startDate.getTime();

        // Calculate hours, minutes, and seconds
        long hours = TimeUnit.MILLISECONDS.toHours(differenceInMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(differenceInMillis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(differenceInMillis) % 60;

        // Format the result as HH:mm:ss
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }*/

    private String getTimeTaken(String startDateTime, String endDateTime) throws ParseException {
        // Define the date-time format (considering both date and time)
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        startDateTime = startDateTime.replace("/", "-");
        endDateTime = endDateTime.replace("/", "-");
        // Parse the start and end date-time strings
        Date startDate = sdf.parse(startDateTime);
        Date endDate = sdf.parse(endDateTime);

        // Calculate the difference in milliseconds
        long differenceInMillis = endDate.getTime() - startDate.getTime();

        // Calculate hours, minutes, and seconds
        long hours = TimeUnit.MILLISECONDS.toHours(differenceInMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(differenceInMillis) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(differenceInMillis) % 60;

        // Format the result as HH:mm:ss
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    private void setSurveyAdapter() {
        surveyModelAl=sqliteHelper.getSurveyList();

        if (surveyModelAl.size()>0) {
            String firstSurveyStartTime = surveyModelAl.get(0).getSurvey_start_time();
            String lastSurveyEndTime = "";
            if (surveyModelAl.size()==1) {
                lastSurveyEndTime = surveyModelAl.get(0).getSurvey_end_time();
            } else {
                for (int k=surveyModelAl.size()-1;k>=0;k--) {
                    lastSurveyEndTime = surveyModelAl.get(k).getSurvey_end_time();
                    if (lastSurveyEndTime!=null) {
                        break;
                    }
                }
            }
            if (firstSurveyStartTime != null && lastSurveyEndTime != null) {
                String timeTaken = "";
                try {
                    timeTaken = getTimeTaken(firstSurveyStartTime, lastSurveyEndTime);
                    Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45// Outputs: 01:44:45
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                tv_survey_status_in_cluster.setText(sharedPrefHelper.getString("cluster_no", ""));
            }
            completed_survey=0;
            for (int i=0;i<surveyModelAl.size();i++){
                if (surveyModelAl.get(i).getStatus().equals("1")) {
                    completed_survey++;
                }
            }
            tb_layout.setVisibility(View.VISIBLE);
            LinearLayoutManager mLayoutManager = new LinearLayoutManager(this);
            mSurveyListAdapter = new SurveyListAdapter(context, surveyModelAl);
            rv_survey_List.setLayoutManager(mLayoutManager);
            rv_survey_List.setAdapter(mSurveyListAdapter);

            mSurveyListAdapter.onItemClick(new ClickListener() {
                @Override
                public void onItemClick(int position) {
                    sharedPrefHelper.setString("This_is_hh", "");
                    sharedPrefHelper.setString("tv_selected", "");
                    sharedPrefHelper.setString("value_of_Q8ai", "");
                    sharedPrefHelper.setString("value_of_Q8", "");
                    sharedPrefHelper.setString("cwe_using_internet", "");
                    sharedPrefHelper.setString("hh_using_internet", "");
                    sharedPrefHelper.setInt("how_many_hh_using_internet", 0);
                    sharedPrefHelper.setString("cwe_member_number", "0");
                    sharedPrefHelper.setString("value_of_Q8", "");
                    sharedPrefHelper.setString("value_of_Q8ai", "");
//                    if (surveyModelAl.get(position).getStatus().equals("2")||surveyModelAl.get(position).getStatus().equals("0")) {
                    if (surveyModelAl.get(position).getStatus().equals("0")) {
                        if (totalSurveyForCluster>=sampleSize) {
                            Toast.makeText(context, "You have completed all survey for this cluster.", Toast.LENGTH_SHORT).show();
                            return;
                        }else{
                            sharedPrefHelper.setInt("startPosition", 0);
                            sharedPrefHelper.setInt("endPosition", 0);
                            Intent intentSurveyActivity = new Intent(context, HouseholdSurveyActivity.class);
                            intentSurveyActivity.putExtra("survey_id", surveyModelAl.get(position).getSurvey_id());
                            sharedPrefHelper.setString("survey_id", surveyModelAl.get(position).getSurvey_id());
                            getAllSurveyDataFromTable(surveyModelAl.get(position).getSurvey_id());
                            intentSurveyActivity.putExtra("answerModelList", answerModelList);
                            intentSurveyActivity.putExtra("answerModelListFamily", answerModelHouseholdMemberList);
                            intentSurveyActivity.putExtra("answerModelListTV", answerModelTVList);
                            intentSurveyActivity.putExtra("screen_type", "survey_list");
                           /* String dateTime=surveyModelAl.get(position).getDate_time();
                            if(dateTime.equals("")){
                                DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                                Calendar cal = Calendar.getInstance();
                                dateTime=dateFormat.format(cal.getTime());
                            }
//                            sharedPrefHelper.setString("dateTime", dateTime);*/
                            startActivity(intentSurveyActivity);
                        }
                    }else{
                        Toast.makeText(context, "You are not able to edit this survey.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

        } else {
            //tv_oops_no_data.setVisibility(View.VISIBLE);
            tb_layout.setVisibility(View.GONE);
        }
    }

    private void getAllSurveyDataFromTable(String survey_id) {
        surveyObjectJSON = sqliteHelper.getSurveyData(survey_id);
        surveyFamilyObjectJSON = sqliteHelper.getSurveyFamilyData(survey_id);
        surveyTVObjectJSON = sqliteHelper.getSurveyTvData(survey_id);
        try {
            jsonAnswers= new JSONObject(surveyObjectJSON);
            if (jsonAnswers.has("survey_data")) {
                jsonArrayAnswers=jsonAnswers.getJSONArray("survey_data");
                Log.e("survey_data", "onCreate: " + jsonArrayAnswers.toString());
                if(jsonArrayAnswers.length()>0){
                    for (int i = 0; i < jsonArrayAnswers.length(); i++) {
                        JSONObject jsonObjectAns=jsonArrayAnswers.getJSONObject(i);
                        AnswerModel answerModel=new AnswerModel();
                        answerModel.setOption_id(jsonObjectAns.getString("option_id"));
                        answerModel.setOption_value(jsonObjectAns.getString("option_value"));
                        answerModel.setQuestionID(jsonObjectAns.getString("question_id"));
                        answerModel.setPre_field(jsonObjectAns.getString("pre_field"));
                        answerModel.setField_name(jsonObjectAns.getString("field_name"));
                        answerModelList.add(answerModel);
                    }
                }
            }
            if (surveyFamilyObjectJSON!=null&&!surveyFamilyObjectJSON.isEmpty()) {
                jsonAnswersFamily = new JSONObject(surveyFamilyObjectJSON);
                if (jsonAnswersFamily.has("family_data")) {
                    jsonFamilyArrayAnswers = jsonAnswersFamily.getJSONArray("family_data");
                    Log.e("family_data", "onCreate: " + jsonFamilyArrayAnswers.toString());
                    if (jsonFamilyArrayAnswers.length() > 0) {
                        for (int i = 0; i < jsonFamilyArrayAnswers.length(); i++) {
                            JSONObject jsonObjectF = jsonFamilyArrayAnswers.getJSONObject(i);
                            AnswerModel answerModel = new AnswerModel();
                            answerModel.setOption_id(jsonObjectF.getString("option_id"));
                            answerModel.setOption_value(jsonObjectF.getString("option_value"));
                            answerModel.setQuestionID(jsonObjectF.getString("question_id"));
                            answerModel.setPre_field(jsonObjectF.getString("pre_field"));
                            answerModel.setField_name(jsonObjectF.getString("field_name"));
                            answerModelHouseholdMemberList.add(answerModel);
                        }
                    }
                }
            }
            if (surveyTVObjectJSON!=null&&!surveyTVObjectJSON.isEmpty()) {
                jsonAnswersTV = new JSONObject(surveyTVObjectJSON);
                if (jsonAnswersTV.has("tv_data")) {
                    jsonTVArrayAnswers=jsonAnswersTV.getJSONArray("tv_data");
                    Log.e("tv_data", "onCreate: " + jsonTVArrayAnswers.toString());
                    if(jsonTVArrayAnswers.length()>0){
                        for (int i = 0; i < jsonTVArrayAnswers.length(); i++) {
                            JSONObject jsonObjectT = jsonTVArrayAnswers.getJSONObject(i);
                            AnswerModel answerModel = new AnswerModel();
                            answerModel.setOption_id(jsonObjectT.getString("option_id"));
                            answerModel.setOption_value(jsonObjectT.getString("option_value"));
                            answerModel.setQuestionID(jsonObjectT.getString("question_id"));
                            answerModel.setPre_field(jsonObjectT.getString("pre_field"));
                            answerModel.setField_name(jsonObjectT.getString("field_name"));
                            answerModelTVList.add(answerModel);
                        }
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void initialization() {
        sqliteHelper=new SqliteHelper(this);
        sharedPrefHelper=new SharedPrefHelper(this);
        surveyModelAl=new ArrayList<>();
        answerModelList=new ArrayList<>();
        answerModelHouseholdMemberList=new ArrayList<>();
        answerModelTVList=new ArrayList<>();
        manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        if (item.getItemId()==R.id.home_icon) {
            Intent intentMainMenu=new Intent(context, MainMenu.class);
            intentMainMenu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intentMainMenu);
        }
        if (item.getItemId()==R.id.logout){
            /*sharedPrefHelper.setString("user_name_password", "");
            sharedPrefHelper.setString("user_name", "");*/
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

    /*private void supplementaryReason(Spinner spn_reason, TextView txt_reason, EditText reason){
        ArrayAdapter adapter = new ArrayAdapter(this, R.layout.support_simple_spinner, reasons);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_reason.setAdapter(adapter);

        spn_reason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                sup_reason="";
                if (!spn_reason.getSelectedItem().toString().trim().equals("Select Reason")){
                    sup_reason = spn_reason.getSelectedItem().toString().trim();
                    if (sup_reason.equals("Other issues")){
                        txt_reason.setVisibility(View.VISIBLE);
                        reason.setVisibility(View.VISIBLE);
                    }else {
                        txt_reason.setVisibility(View.GONE);
                        reason.setVisibility(View.GONE);
                    }
                }else {
                    txt_reason.setVisibility(View.GONE);
                    reason.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }*/

    @Override
    protected void onPostResume() {
        if (sharedPrefHelper.getString("supplymentry_status", "0").equals("1")){
            tv_supplementary_request.setBackgroundTintList(ContextCompat.getColorStateList(SurveyListActivity.this, R.color.color_yellow_google));
            cv_sup_req.setBackgroundTintList(ContextCompat.getColorStateList(SurveyListActivity.this, R.color.color_yellow_google));
        }
        checkSkipCount();
        super.onPostResume();
    }

    private void checkSkipCount(){
//        skipCount = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
        skipped_reason = sqliteHelper.getSkipReason(sharedPrefHelper.getString("cluster_no",""));
        setCountOnButton();
//        if (skipCount>0 || skipped_reason.equals("Submitted")){
//        if (skipped_reason.equals("Submitted")){
//            btn_skip.setVisibility(View.VISIBLE);
//            btn_start_next_survey.setVisibility(View.GONE);
//        }else {
        if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Urban")) {
//                if (skipped_reason.contains("5")||skipped_reason.equals("")) {
//                    btn_skip.setVisibility(View.GONE);
//                    btn_start_next_survey.setVisibility(View.VISIBLE);
//                } else {
//                    btn_skip.setVisibility(View.VISIBLE);
//                    btn_start_next_survey.setVisibility(View.GONE);
//                }
            btn_skip.setVisibility(View.GONE);
            btn_start_next_survey.setVisibility(View.VISIBLE);
        } else if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Rural")) {
//                if (skipped_reason.contains("3")||skipped_reason.equals("")) {
//                    btn_skip.setVisibility(View.GONE);
//                    btn_start_next_survey.setVisibility(View.VISIBLE);
//                } else {
//                    btn_skip.setVisibility(View.VISIBLE);
//                    btn_start_next_survey.setVisibility(View.GONE);
//                }
            btn_skip.setVisibility(View.GONE);
            btn_start_next_survey.setVisibility(View.VISIBLE);
        }

//        }
    }

    private void setCountOnButton() {
        if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Rural")) {
//            int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
            if (skipped_reason.equals("Submitted")) {
                btn_skip.setText("Skip (3)");
            } else if (skipped_reason.contains("1")) {
                btn_skip.setText("Skip (2)");
            }else if (skipped_reason.contains("2")) {
                btn_skip.setText("Skip (1)");
            }
        } else if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Urban")) {
//            int skip_count = sqliteHelper.getSkipCount(sharedPrefHelper.getString("cluster_no",""));
            if (skipped_reason.equals("Submitted")) {
                btn_skip.setText("Skip (5)");
            } else if (skipped_reason.contains("1")) {
                btn_skip.setText("Skip (4)");
            }else if (skipped_reason.contains("2")) {
                btn_skip.setText("Skip (3)");
            } else if (skipped_reason.contains("3")) {
                btn_skip.setText("Skip (2)");
            } else if (skipped_reason.contains("4")) {
                btn_skip.setText("Skip (1)");
            }
        }
    }
}
