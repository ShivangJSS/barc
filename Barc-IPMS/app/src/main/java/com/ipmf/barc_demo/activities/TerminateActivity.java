/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.activities;

import static android.app.PendingIntent.getActivity;
import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;
import static com.ipmf.barc_demo.service.RecordingService.QuestionAudioSavePathInDevice;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.textview.MaterialTextView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.models.AnswerModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.CommonClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TerminateActivity extends AppCompatActivity {
    private static final String TAG = "Terminate>>";
    @BindView(R.id.cl_terminate)
    ConstraintLayout cl_terminate;
    @BindView(R.id.btn_next)
    MaterialButton btn_next;
    @BindView(R.id.tv_survey_terminate)
    MaterialTextView tv_survey_terminate;
    @BindView(R.id.btn_start_new_survey)
    MaterialButton btn_start_new_survey;
    @BindView(R.id.et_date_time)
    TextInputEditText et_date_time;
    @BindView(R.id.et_name)
    TextInputEditText et_name;
    @BindView(R.id.et_address)
    TextInputEditText et_address;
    @BindView(R.id.et_comment)
    TextInputEditText et_comment;
    @BindView(R.id.rg_terminate)
    RadioGroup rg_terminate;
    @BindView(R.id.rb_door_lock)
    RadioButton rb_door_lock;
    @BindView(R.id.rb_not_available_at_home)
    RadioButton rb_not_available_at_home;
    @BindView(R.id.rb_refused)
    RadioButton rb_refused;
    @BindView(R.id.rb_in_eligible_nccs)
    RadioButton rb_in_eligible_nccs;
    @BindView(R.id.rb_refused_to_continue)
    RadioButton rb_refused_to_continue;
    @BindView(R.id.rb_address_not_found)
    RadioButton rb_address_not_found;
    @BindView(R.id.rb_in_eligible_age)
    RadioButton rb_in_eligible_age;
    @BindView(R.id.rb_intro_exit)
    RadioButton rb_intro_exit;
    @BindView(R.id.rb_age_terminate)
    RadioButton rb_age_terminate;
    @BindView(R.id.rb_terminate)
    RadioButton rb_terminate;
    @BindView(R.id.rb_call_back)
    RadioButton rb_call_back;
    @BindView(R.id.rb_household_size)
    RadioButton rb_household_size;
    @BindView(R.id.rb_highest_education)
    RadioButton rb_highest_education;
    @BindView(R.id.rb_ine_mosr)
    RadioButton rb_ine_mosr;
    @BindView(R.id.rb_ine_dth)
    RadioButton rb_ine_dth;
    @BindView(R.id.rb_ine_language)
    RadioButton rb_ine_language;
    @BindView(R.id.til_name)
    TextInputLayout til_name;
    @BindView(R.id.til_address)
    TextInputLayout til_address;
    @BindView(R.id.til_comment)
    TextInputLayout til_comment;

    /*normal widgets*/
    private Context context=this;
    private String screen_type="", radio_button_id="", reason="",survey_id,
            halt_radio_button_id="", AudioSavePathInDevice=null,radioButtonText="",reasonCategory="";
    private SqliteHelper sqliteHelper;
    private SharedPrefHelper sharedPrefHelper;
    public static ArrayList<AnswerModel> answerModelList;
    public static ArrayList<ArrayList<AnswerModel>> answerModelHouseholdMemberListTotal;
    public static ArrayList<ArrayList<AnswerModel>> answerModelTVListTotal;
    MultipartBody.Part part;
    private int groupID;
    private String screen_id;
    @BindView(R.id.rb_new1)
    RadioButton rb_new1;
    @BindView(R.id.rb_new2)
    RadioButton rb_new2;
    @BindView(R.id.rb_new3)
    RadioButton rb_new3;
    @BindView(R.id.rb_new4)
    RadioButton rb_new4;
    private String surveyStartTime = "";
    private String appointment_date = "";
    private String appointment_time = "";

    private String terminateType = "";
    public String blockQuesId28 = "";
    public String blockQuesId113 = "";
    public String blockQuesId114 = "";
    public String blockQuesId116 = "";
    public String blockQuesId29 = "";
    public String blockQuesId78 = "";
    public String blockQuesId79 = "";
    public String blockQuesIdDTH = "";
    public String blockQuesId30 = "";
    public String blockQuesId32 = "";
    public String respondentName = "";
    public String respondentNumber = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terminate);
        /*getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);*/
        ButterKnife.bind(this);
        setTitle(R.string.terminate);
        initialization();
        /*get intent values here*/
        Bundle bundle=getIntent().getExtras();
        if (bundle!=null) {
            screen_type=bundle.getString("screen_type", "");
            screen_id=bundle.getString("screen_id", "");
            surveyStartTime=bundle.getString("survey_start_time", "");
            radio_button_id=bundle.getString("radio_button_id", "");
            radioButtonText=bundle.getString("radioButtonText", "");
            appointment_date=bundle.getString("appointment_date", "");
            appointment_time=bundle.getString("appointment_time", "");
            AudioSavePathInDevice=bundle.getString("AudioSavePathInDevice", "");
            groupID=bundle.getInt("groupID", 0);
            answerModelList = (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerModelList");
            ArrayList<AnswerModel> arrayListFM=new ArrayList<>();
            arrayListFM= (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerFamilyMemberModelList");
            answerModelHouseholdMemberListTotal.add(arrayListFM);
            ArrayList<AnswerModel> arrayListTV=new ArrayList<>();
            arrayListFM= (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerTVModelList");
            answerModelTVListTotal.add(arrayListTV);
            terminateType=bundle.getString("terminate_type","");

            blockQuesId28=bundle.getString("blockQuesId28","");
            blockQuesId32=bundle.getString("blockQuesId32","");
            blockQuesId113=bundle.getString("blockQuesId113","");
            blockQuesId114=bundle.getString("blockQuesId114","");
            blockQuesId116=bundle.getString("blockQuesId116","");
            blockQuesId29=bundle.getString("blockQuesId29","");
            blockQuesId78=bundle.getString("blockQuesId78","");
            blockQuesId79=bundle.getString("blockQuesId79","");
            blockQuesIdDTH=bundle.getString("blockQuesIdDTH","");
            blockQuesId30=bundle.getString("blockQuesId30","");
            respondentName=bundle.getString("respondent_name","");
            respondentNumber=bundle.getString("respondent_mobile","");

        }
        survey_id=sharedPrefHelper.getString("survey_id", "");
        if (screen_id.equals("1")||screen_id.equals("2")||screen_id.equals("3")||screen_id.equals("4") ||screen_id.equals("5")||screen_id.equals("6")||screen_id.equals("7")||screen_id.equals("8")||screen_id.equals("9")) {
            rb_in_eligible_nccs.setVisibility(View.GONE);
        } else {
            rb_in_eligible_nccs.setVisibility(View.GONE);
        }
//        Toast.makeText(context, "1", Toast.LENGTH_LONG).show();

        //date-time
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        sharedPrefHelper.setString("dateTime", dateFormat.format(cal.getTime()));
        hideShowOptions();
        setValues();
        getRadioButtonValues();
        setButtonClick();
    }

    private void getRadioButtonValues() {
        rg_terminate.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                switch (i) {
                    case R.id.rb_refused:
                        reason=getResources().getString(R.string.refused);
                        halt_radio_button_id="1";
                        reasonCategory = "Ineligible";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_door_lock:
                        reason=getResources().getString(R.string.door_locked);
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="2";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_not_available_at_home:
                        reason=getResources().getString(R.string.hh_cwe_not_available_at_home);
                        halt_radio_button_id="3";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_address_not_found:
                        reason=getResources().getString(R.string.address_not_found);
                        halt_radio_button_id="3";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_refused_to_continue:
                        reason=getResources().getString(R.string.refused_to_continue_interview_after_some_time);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="4";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_in_eligible_age:
                        reason=getResources().getString(R.string.in_eligible_age);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="5";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;

                    case R.id.rb_in_eligible_nccs:
                        reason=getResources().getString(R.string.in_eligible_nccs);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="6";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_household_size:
                        reason=getResources().getString(R.string.household_size);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="7";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_household_size.setError(null);
                        break;
                    case R.id.rb_highest_education:
                        reason=getResources().getString(R.string.highest_education);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="8";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_highest_education.setError(null);
                        break;
                    case R.id.rb_ine_mosr:
                        reason=getResources().getString(R.string.ine_mosr);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="9";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_ine_mosr.setError(null);
                        break;
                    case R.id.rb_ine_dth:
                        reason=getResources().getString(R.string.ine_dth_connection);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="10";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_ine_dth.setError(null);
                        break;
                    case R.id.rb_ine_language:
                        reason=getResources().getString(R.string.ine_langauage);
                        reasonCategory = "Eligible";
                        halt_radio_button_id="11";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_ine_language.setError(null);
                        break;

                    case R.id.rb_intro_exit:
                        reason=getResources().getString(R.string.intro_exit);
                        halt_radio_button_id="7";
                        til_name.setVisibility(View.VISIBLE);
                        til_address.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_age_terminate:
                        reason=getResources().getString(R.string.age_terminate);
                        halt_radio_button_id="8";
                        til_name.setVisibility(View.VISIBLE);
                        til_address.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_terminate:
                        reason=getResources().getString(R.string.terminate);
                        halt_radio_button_id="9";
                        til_name.setVisibility(View.VISIBLE);
                        til_address.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_call_back:
                        reason=getResources().getString(R.string.call_back);
                        halt_radio_button_id="10";
                        til_name.setVisibility(View.VISIBLE);
                        til_address.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;

                    case R.id.rb_new1:
                        reason="Existing CP Home";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="13";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_new2:
                        reason="Previously Installed CP Home";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="14";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_new3:
                        reason="Forming a Clutter";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="15";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_new4:
                        reason="Door knocked but No Reply from the Household";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="16";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;

                    //new
//                    case R.id.rb_member_not_available:
//                        reason="Member not available";
//                        reasonCategory = "Ineligible";
//                        halt_radio_button_id="17";
//                        til_name.setVisibility(View.GONE);
//                        til_address.setVisibility(View.GONE);
//                        til_comment.setVisibility(View.VISIBLE);
//                        rb_door_lock.setError(null);
//                        break;
                    case R.id.rb_ine_tv:
                        reason="Ineligible No. of TV";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="18";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_tv:
                        reason="No TV";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="19";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_electricity:
                        reason="No Electricity";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="19";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_indus_terminate:
                        reason="Industry Terminate";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="20";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_refused_consent:
                        reason="Refused to give consent and Interview";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="21";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_ine_room:
                        reason="Ineligible count of rooms in the HH";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="22";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_pc:
                        reason="No PC/Laptop/Tablet";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="23";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_microwave:
                        reason="No Microwave";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="24";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_ac:
                        reason="No AC / Air cooler";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="25";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_four_wheeler:
                        reason="No Four Wheeler";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="26";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_appointment:
                        reason="Appointment";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="27";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_appointment:
                        reason="No Appointment";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="28";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_ine_type_tv:
                        reason="Ineligible type of TV";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="29";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                    case R.id.rb_no_four_wheeler_personal_use:
                        reason="No Four wheeler for personal use";
                        reasonCategory = "Ineligible";
                        halt_radio_button_id="30";
                        til_name.setVisibility(View.GONE);
                        til_address.setVisibility(View.GONE);
                        til_comment.setVisibility(View.VISIBLE);
                        rb_door_lock.setError(null);
                        break;
                }
            }
        });
    }

    private void hideShowOptions() {
        if (!radio_button_id.equals("")) {
            cl_terminate.setVisibility(View.GONE);
            //save data in to local DB.
            Gson gson = new Gson();
            String listString = gson.toJson(
                    answerModelList,
                    new TypeToken<ArrayList<AnswerModel>>() {}.getType());
            String listStringFamily = gson.toJson(
                    answerModelHouseholdMemberListTotal,
                    new TypeToken<ArrayList<AnswerModel>>() {}.getType());
            String listStringTV = gson.toJson(
                    HouseholdSurveyActivity.answerModelTVListTotal,
                    new TypeToken<ArrayList<AnswerModel>>() {}.getType());
            try {
                try {
                    JSONArray json_array =  new JSONArray(listString);
                    JSONArray json_array_family =  new JSONArray(listStringFamily);
                    JSONArray json_array_TV =  new JSONArray(listStringTV);
                    JSONObject json_object = new JSONObject();

                    json_object.put("user_id", Encrypted_User_id);
                    json_object.put("survey_id", sharedPrefHelper.getString("survey_id", ""));
                    json_object.put("app_version", sharedPrefHelper.getString("version", "1.4"));
                    json_object.put("survey_status", "3");//for terminate
                    json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                    json_object.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                    json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                    if (AudioSavePathInDevice!=null) {
                        json_object.put("audio_recording", AudioSavePathInDevice);
                    }
                    json_object.put("GPS_latitude_start", sharedPrefHelper.getString("LAT", ""));
                    json_object.put("GPS_longitude_start", sharedPrefHelper.getString("LONG", ""));
                    if (!radio_button_id.equals("")) {
                        json_object.put("reason", radioButtonText);
                        json_object.put("description", "terminate");
                    }
                    if (groupID==25){
                        if (radio_button_id.equals("1")||radio_button_id.equals("2")||radio_button_id.equals("3")
                                ||radio_button_id.equals("4")||radio_button_id.equals("5")||radio_button_id.equals("6")
                                ||radio_button_id.equals("7")) {
                            json_object.put("termination_reason", "Industry Termination");
                        }
                    }else if(groupID==26||groupID==27){
                        if (radio_button_id.equals("2")) {
                            json_object.put("termination_reason", "Quota Termination");
                        }
                    }

                    if (groupID==17) {
                        json_object.put("termination_reason", "");
                    }

                    json_object.put("survey_data", json_array);
                    json_object.put("GPS_latitude_mid", sharedPrefHelper.getString("LAT", ""));
                    json_object.put("GPS_longitude_mid", sharedPrefHelper.getString("LONG", ""));
                    json_object.put("family_data", json_array_family);
                    json_object.put("tv_data", json_array_TV);
                    json_object.put("date_time", sharedPrefHelper.getString("dateTime", ""));
                    json_object.put("GPS_latitude_end", sharedPrefHelper.getString("LAT", ""));
                    json_object.put("GPS_longitude_end", sharedPrefHelper.getString("LONG", ""));
                    json_object.put("appointment_date", appointment_date);
                    json_object.put("appointment_time", appointment_time);
                    Log.e(TAG, "onClick: " + json_object.toString());
                    if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
                        json_object.put("application_type", "2");
                    } else {
                        json_object.put("application_type", "1");
                    }

                    if (sharedPrefHelper.getString("application_type", "").equals("bi")) {
                        json_object.put("43", blockQuesId32);
                        json_object.put("37", blockQuesId28);
                        json_object.put("39", blockQuesId30);
                        json_object.put("38", blockQuesId29);
                        json_object.put("42", blockQuesId116);
                        json_object.put("40", blockQuesId113);
                        json_object.put("41", blockQuesId114);
                        json_object.put("44", blockQuesId78);
                        json_object.put("45", blockQuesId79);

                        for (int i = 1; i <= 11; i++) {
                            JSONObject newObject = new JSONObject();
                            newObject.put("field_name", "");
                            newObject.put("option_value", "");
                            newObject.put("pre_field", "");
                            if (i==1) {
                                newObject.put("question_id", "43");
                                newObject.put("option_id", "");
                                newObject.put("option_value", blockQuesId32);
                            } else if (i==2) {
                                newObject.put("question_id", "37");
                                newObject.put("option_id", blockQuesId28);
                            } else if (i==3) {
                                newObject.put("question_id", "39");
                                newObject.put("option_id", "");
                                newObject.put("option_value", blockQuesId30);
                            } else if (i==4) {
                                newObject.put("question_id", "38");
                                newObject.put("option_id", blockQuesId29);
                            } else if (i==5) {
                                newObject.put("question_id", "42");
                                newObject.put("option_id", blockQuesId116);
                            } else if (i==6) {
                                newObject.put("question_id", "40");
                                newObject.put("option_id", blockQuesId113);
                            } else if (i==7) {
                                newObject.put("question_id", "41");
                                newObject.put("option_id", blockQuesId114);
                            } else if (i==8) {
                                newObject.put("question_id", "44");
                                newObject.put("option_id", blockQuesId78);
                            } else if (i==9) {
                                newObject.put("question_id", "45");
                                newObject.put("option_id", blockQuesId79);
                            } else if (i==10) {
                                newObject.put("question_id", "25");
                                newObject.put("option_id", "");
                                newObject.put("option_value", respondentNumber);
                            }  else if (i==11) {
                                newObject.put("question_id", "47");
                                newObject.put("option_id", "");
                                newObject.put("option_value", respondentName);
                            }  // uncomment this

                            json_array.put(newObject);
                        }
                    }

                    // survey end time
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault());
                    String survey_end_time = sdf.format(new Date());

                    String timeTaken = "";
                    try {
                        timeTaken = getTimeTaken(surveyStartTime, survey_end_time);
                        Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                        Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    if (reasonCategory.equals("")) {
                        if (radioButtonText.equals("Electricity required in durables")
                                || radioButtonText.equals("No-Does your home have a working TV")
                                || radioButtonText.equals("Ineligible NCCS")
                                || radioButtonText.equals("Ineligible No. of TV")
                                || radioButtonText.equals("Ineligible MOSR")
                                || radioButtonText.equals("Ineligible DTH Connection (Free/Paid)")
                                || radioButtonText.equals("Ineligible Highest Education")
                                || radioButtonText.equals("Ineligible Language")
                                || radioButtonText.equals("Ineligible Household Size")
                                || radioButtonText.equals("Media (Print & TV)")
                        ) {
                            reasonCategory = "Eligible";
                        }
                    }

                    //sqliteHelper.saveSurveyDataInTable(json_object, sharedPrefHelper.getString("survey_id", ""));
                    //update data in to local DB
                    sqliteHelper.updateSurveyDataInTable2("survey", "survey_id", survey_id, json_object,surveyStartTime, survey_end_time,timeTaken, reasonCategory, "");
                    //call terminate API here
                    if (CommonClass.isInternetOn(context)) {
                        String data = json_object.toString();
                        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                        RequestBody body = RequestBody.create(JSON, data);
                        //send data on server
                        sendSurveyDataOnServer(body);
                    } else {
                        cl_terminate.setVisibility(View.GONE);
                        tv_survey_terminate.setVisibility(View.VISIBLE);
                        btn_start_new_survey.setVisibility(View.VISIBLE);
                        sqliteHelper.updateLocalFlag("terminate", "survey",
                                sharedPrefHelper.getString("survey_id", ""), 0);
                        Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
                        sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"3",surveyStartTime, sharedPrefHelper.getString("state_id", "0"),sharedPrefHelper.getString("application_type", ""));
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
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


    private void sendSurveyDataOnServer(RequestBody body) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).sendSurveyData(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "survey_data-: "+jsonObject.toString());
                    String success=jsonObject.getString("success");
                    String message=jsonObject.getString("message");
                    int survey_data_monitoring_id=jsonObject.getInt("survey_data_monitoring_id");
                    if (success.equals("1")) {
                        AlertDialogClass.dismissProgressDialog();
                        cl_terminate.setVisibility(View.GONE);
                        tv_survey_terminate.setVisibility(View.VISIBLE);
                        btn_start_new_survey.setVisibility(View.VISIBLE);
                        AlertDialogClass.dismissProgressDialog();
                        //update id on the bases of survey id
                        sqliteHelper.updateServerId("survey",
                                sharedPrefHelper.getString("survey_id", ""), survey_data_monitoring_id);
                        sqliteHelper.updateLocalFlag("terminate", "survey",
                                sharedPrefHelper.getString("survey_id", ""), 1);

                        sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"3",surveyStartTime, sharedPrefHelper.getString("state_id", "0"),sharedPrefHelper.getString("application_type", ""));
                        //send audio here
                        Uri imageUri = Uri.parse(AudioSavePathInDevice);
                        File file = new File(imageUri.getPath());
                        RequestBody fileReqBody = RequestBody.create(MediaType.parse("Image/*"), file);
                        part= MultipartBody.Part.createFormData("audio_name", file.getName(), fileReqBody);
                        Log.e("audio_params-", "audio_params- "
                                +"\n"+Encrypted_User_id
                                +"\n"+survey_id+"\n"+survey_data_monitoring_id+"\n"+part);

                        ApiClient.getClient().create(BARC_API.class).sendAudio(Encrypted_User_id, survey_id, survey_data_monitoring_id, 3, part).enqueue(new Callback<JsonObject>() {
                            @Override
                            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                                try {
                                    JSONObject jsonObject = new JSONObject(response.body().toString());
                                    Log.e("audio-upload",jsonObject.toString());
                                    String success=jsonObject.optString("success");
                                    String message=jsonObject.optString("message");
                                    String name=jsonObject.optString("name");
                                    String file_status=jsonObject.optString("file_status");
                                    if (success.equalsIgnoreCase("1")) {
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    AlertDialogClass.dismissProgressDialog();
                                }
                            }

                            @Override
                            public void onFailure(Call<JsonObject> call, Throwable t) {
                                AlertDialogClass.dismissProgressDialog();
                            }
                        });
                    } else {
                        AlertDialogClass.dismissProgressDialog();
                        CommonClass.showPopupForNoInternet(context);
                    }

                } catch (Exception e) {
                    AlertDialogClass.dismissProgressDialog();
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

    private void setValues() {
        DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        Calendar cal = Calendar.getInstance();
        et_date_time.setText(dateFormat.format(cal.getTime()));
    }

    private void setButtonClick() {
        btn_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (halt_radio_button_id.equals("12")
                        || halt_radio_button_id.equals("13")
                        || halt_radio_button_id.equals("14")
                        || halt_radio_button_id.equals("15")
                        || halt_radio_button_id.equals("16")
                ) {
                    if (checkValidationHalt()) {
                        //save data in to local DB.
                        Gson gson = new Gson();
                        String listString = gson.toJson(
                                answerModelList,
                                new TypeToken<ArrayList<AnswerModel>>() {
                                }.getType());
                        String listStringFamily = gson.toJson(
                                answerModelHouseholdMemberListTotal,
                                new TypeToken<ArrayList<AnswerModel>>() {
                                }.getType());
                        String listStringTV = gson.toJson(
                                HouseholdSurveyActivity.answerModelTVListTotal,
                                new TypeToken<ArrayList<AnswerModel>>() {
                                }.getType());
                        try {
                            try {
                                JSONArray json_array = new JSONArray(listString);
                                JSONArray json_array_family = new JSONArray(listStringFamily);
                                JSONArray json_array_TV = new JSONArray(listStringTV);
                                JSONObject json_object = new JSONObject();

                                json_object.put("user_id", Encrypted_User_id);
                                json_object.put("survey_id", sharedPrefHelper.getString("survey_id", ""));
                                json_object.put("app_version", sharedPrefHelper.getString("version", "1.3"));
                                json_object.put("survey_status", "2");// for halt
                                json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                                json_object.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                                json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                                if (AudioSavePathInDevice != null) {
                                    json_object.put("audio_recording", AudioSavePathInDevice);
                                }
                                json_object.put("GPS_latitude_start", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_start", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("reason", reason);
                                json_object.put("description", et_comment.getText().toString().trim());
                                json_object.put("household_name", et_name.getText().toString().trim());
                                json_object.put("address", et_address.getText().toString().trim());
                                json_object.put("survey_data", json_array);
                                json_object.put("GPS_latitude_mid", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_mid", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("family_data", json_array_family);
                                json_object.put("tv_data", json_array_TV);
                                json_object.put("date_time", et_date_time.getText().toString().trim());
                                json_object.put("GPS_latitude_end", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_end", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("appointment_date", appointment_date);
                                json_object.put("appointment_time", appointment_time);
                                Log.e(TAG, "onClick: " + json_object.toString());

                                // survey end time
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault());
                                String survey_end_time = sdf.format(new Date());

                                String timeTaken = "";
                                try {
                                    timeTaken = getTimeTaken(surveyStartTime, survey_end_time);
                                    Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                                    Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }

                                if (reasonCategory.equals("")) {
                                    if (reason.equals("Electricity required in durables")
                                            || reason.equals("No-Does your home have a working TV")
                                            || radioButtonText.equals("Ineligible NCCS")
                                            || radioButtonText.equals("Ineligible No. of TV")
                                            || radioButtonText.equals("Ineligible MOSR")
                                            || radioButtonText.equals("Ineligible DTH Connection (Free/Paid)")
                                            || radioButtonText.equals("Ineligible Highest Education")
                                            || radioButtonText.equals("Ineligible Language")
                                            || radioButtonText.equals("Ineligible Household Size")
                                            || radioButtonText.equals("Media (Print & TV)")
                                    ) {
                                        reasonCategory = "Eligible";
                                    }
                                }

                                //sqliteHelper.saveSurveyDataInTable(json_object, sharedPrefHelper.getString("survey_id", ""));
                                //update data in to local DB
//                                sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                sqliteHelper.updateSurveyDataInTable2("survey", "survey_id", survey_id, json_object,surveyStartTime, survey_end_time,timeTaken, reasonCategory, "");
                                //call terminate API here

                                if (CommonClass.isInternetOn(context)) {
                                    String data = json_object.toString();
                                    MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                    RequestBody body = RequestBody.create(JSON, data);
                                    //send data on server
                                    sendHaltSurveyDataOnServer(body);
                                } else {
                                    cl_terminate.setVisibility(View.GONE);
                                    tv_survey_terminate.setText(getString(R.string.halt_survey));
                                    tv_survey_terminate.setVisibility(View.VISIBLE);
                                    btn_start_new_survey.setVisibility(View.VISIBLE);
                                    sqliteHelper.updateLocalFlag("halt", "survey",
                                            sharedPrefHelper.getString("survey_id", ""), 1);
                                    Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                if(halt_radio_button_id.equals("1")||halt_radio_button_id.equals("2")||halt_radio_button_id.equals("3")
                        ||halt_radio_button_id.equals("4")||halt_radio_button_id.equals("5")||halt_radio_button_id.equals("6")
                        ||halt_radio_button_id.equals("7")||halt_radio_button_id.equals("8")||halt_radio_button_id.equals("9")
                        ||halt_radio_button_id.equals("10")||halt_radio_button_id.equals("11")
                        || halt_radio_button_id.equals("17")
                        || halt_radio_button_id.equals("18")
                        || halt_radio_button_id.equals("19")
                        || halt_radio_button_id.equals("20")
                        || halt_radio_button_id.equals("21")
                        || halt_radio_button_id.equals("22")
                        || halt_radio_button_id.equals("23")
                        || halt_radio_button_id.equals("24")
                        || halt_radio_button_id.equals("25")
                        || halt_radio_button_id.equals("26")
                        || halt_radio_button_id.equals("27")
                        || halt_radio_button_id.equals("28")
                        || halt_radio_button_id.equals("29")
                        || halt_radio_button_id.equals("30")){
                    if (checkValidation()){
                        cl_terminate.setVisibility(View.GONE);
                        //save data in to local DB.
                        Gson gson = new Gson();
                        String listString = gson.toJson(
                                answerModelList,
                                new TypeToken<ArrayList<AnswerModel>>() {}.getType());
                        String listStringFamily = gson.toJson(
                                answerModelHouseholdMemberListTotal,
                                new TypeToken<ArrayList<AnswerModel>>() {}.getType());
                        String listStringTV = gson.toJson(
                                HouseholdSurveyActivity.answerModelTVListTotal,
                                new TypeToken<ArrayList<AnswerModel>>() {}.getType());
                        try {
                            try {
                                JSONArray json_array =  new JSONArray(listString);
                                JSONArray json_array_family =  new JSONArray(listStringFamily);
                                JSONArray json_array_TV =  new JSONArray(listStringTV);
                                JSONObject json_object = new JSONObject();

                                json_object.put("user_id", Encrypted_User_id);
                                json_object.put("survey_id", sharedPrefHelper.getString("survey_id", ""));
                                json_object.put("app_version", sharedPrefHelper.getString("version", "1.3"));
                                json_object.put("survey_status", "3");//for terminate
                                json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                                json_object.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                                json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                                if (AudioSavePathInDevice!=null) {
                                    json_object.put("audio_recording", AudioSavePathInDevice);
                                }
                                json_object.put("GPS_latitude_start", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_start", sharedPrefHelper.getString("LONG", ""));
                                if (!radio_button_id.equals("")) {
                                    json_object.put("reason", radioButtonText);
                                    json_object.put("description", "terminate");
                                }else{
                                    json_object.put("reason", reason);
                                    json_object.put("description", et_comment.getText().toString().trim());
                                }
                                if (halt_radio_button_id.equals("6")) {
                                    json_object.put("termination_reason", "Quota Termination");
                                }else if(halt_radio_button_id.equals("1")||halt_radio_button_id.equals("2")
                                        ||halt_radio_button_id.equals("3")||halt_radio_button_id.equals("5")
                                        ||halt_radio_button_id.equals("4")||halt_radio_button_id.equals("7")
                                        ||halt_radio_button_id.equals("8")||halt_radio_button_id.equals("9")||halt_radio_button_id.equals("10")||halt_radio_button_id.equals("11")){
                                    json_object.put("termination_reason", "Contact Termination");
                                }
                                json_object.put("survey_data", json_array);
                                json_object.put("GPS_latitude_mid", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_mid", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("family_data", json_array_family);
                                json_object.put("tv_data", json_array_TV);
                                json_object.put("date_time", et_date_time.getText().toString().trim());
                                json_object.put("GPS_latitude_end", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_end", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("appointment_date", appointment_date);
                                json_object.put("appointment_time", appointment_time);
                                Log.e(TAG, "onClick: " + json_object.toString());
                                if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                    json_object.put("application_type", "2");
                                } else {
                                    json_object.put("application_type", "1");
                                }

                                if (sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                    json_object.put("43", blockQuesId32);
                                    json_object.put("37", blockQuesId28);
                                    json_object.put("39", blockQuesId30);
                                    json_object.put("38", blockQuesId29);
                                    json_object.put("42", blockQuesId116);
                                    json_object.put("40", blockQuesId113);
                                    json_object.put("41", blockQuesId114);
                                    json_object.put("44", blockQuesId78);
                                    json_object.put("45", blockQuesId79);

                                    for (int i = 1; i <= 9; i++) {
                                        JSONObject newObject = new JSONObject();
                                        newObject.put("field_name", "");
                                        newObject.put("option_value", "");
                                        newObject.put("pre_field", "");
                                        if (i==1) {
                                            newObject.put("question_id", "43");
                                            newObject.put("option_id", "");
                                            newObject.put("option_value", blockQuesId32);
                                        } else if (i==2) {
                                            newObject.put("question_id", "37");
                                            newObject.put("option_id", blockQuesId28);
                                        } else if (i==3) {
                                            newObject.put("question_id", "39");
                                            newObject.put("option_id", "");
                                            newObject.put("option_value", blockQuesId30);
                                        } else if (i==4) {
                                            newObject.put("question_id", "38");
                                            newObject.put("option_id", blockQuesId29);
                                        } else if (i==5) {
                                            newObject.put("question_id", "42");
                                            newObject.put("option_id", blockQuesId116);
                                        } else if (i==6) {
                                            newObject.put("question_id", "40");
                                            newObject.put("option_id", blockQuesId113);
                                        } else if (i==7) {
                                            newObject.put("question_id", "41");
                                            newObject.put("option_id", blockQuesId114);
                                        } else if (i==8) {
                                            newObject.put("question_id", "44");
                                            newObject.put("option_id", blockQuesId78);
                                        } else if (i==9) {
                                            newObject.put("question_id", "45");
                                            newObject.put("option_id", blockQuesId79);
                                        }

                                        json_array.put(newObject);
                                    }
                                }

                                // survey end time
                                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault());
                                String survey_end_time = sdf.format(new Date());

                                String timeTaken = "";
                                try {
                                    timeTaken = getTimeTaken(surveyStartTime, survey_end_time);
                                    Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                                    Log.d("TimeTaken", timeTaken); // Outputs: 01:44:45
                                } catch (ParseException e) {
                                    e.printStackTrace();
                                }


                                if (reasonCategory.equals("")) {
                                    if (reason.equals("Electricity required in durables") || radioButtonText.equals("Electricity required in durables")
                                            || reason.equals("No-Does your home have a working TV") || radioButtonText.equals("No-Does your home have a working TV")
                                            || reason.equals("Ineligible NCCS") || radioButtonText.equals("Ineligible NCCS")
                                            || reason.equals("Ineligible No. of TV") || radioButtonText.equals("Ineligible No. of TV") // doubt
                                            || reason.equals("Ineligible MOSR") || radioButtonText.equals("Ineligible MOSR")
                                            || reason.equals("Ineligible DTH Connection (Free/Paid)") || radioButtonText.equals("Ineligible DTH Connection (Free/Paid)")
                                            || reason.equals("Ineligible Highest Education") || radioButtonText.equals("Ineligible Highest Education")
                                            || reason.equals("Ineligible Language") || radioButtonText.equals("Ineligible Language")
                                            || reason.equals("Ineligible Household Size") || radioButtonText.equals("Ineligible Household Size")
                                            || reason.equals("Media (Print & TV)") || radioButtonText.equals("Media (Print & TV)")
                                    ) {
                                        reasonCategory = "Eligible";
                                    }
                                }

                                //sqliteHelper.saveSurveyDataInTable(json_object, sharedPrefHelper.getString("survey_id", ""));
                                //update data in to local DB
                                if(json_array.length()>0){
                                    sqliteHelper.updateSurveyDataInTable2("survey", "survey_id", survey_id, json_object,surveyStartTime, survey_end_time,timeTaken, reasonCategory, "");
//                                sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                }else{
//                                sqliteHelper.saveSurveyDataInTable(json_object, survey_id);
                                    sqliteHelper.saveSurveyDataInTable2(json_object, survey_id,surveyStartTime, survey_end_time,timeTaken);
                                }
                                //call terminate API here
                                if (CommonClass.isInternetOn(context)) {
                                    String data = json_object.toString();
                                    MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                    RequestBody body = RequestBody.create(JSON, data);
                                    //send data on server
                                    sendSurveyDataOnServer(body);
                                } else {
                                    cl_terminate.setVisibility(View.GONE);
                                    tv_survey_terminate.setVisibility(View.VISIBLE);
                                    btn_start_new_survey.setVisibility(View.VISIBLE);
                                    sqliteHelper.updateLocalFlag("terminate", "survey",
                                            sharedPrefHelper.getString("survey_id", ""), 0);
                                    Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
                                }

                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });
        btn_start_new_survey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentSurveyList = new Intent(context, SurveyListActivity.class);
                startActivity(intentSurveyList);
            }
        });
    }

    private boolean checkValidationHalt() {
        if (rg_terminate.getCheckedRadioButtonId() == -1) {
            Toast.makeText(context, getString(R.string.reason_of_halt), Toast.LENGTH_LONG).show();
            rb_door_lock.setError("Please choose one!");
            rb_door_lock.requestFocus();
            rb_door_lock.setFocusable(true);
            return false;
        }
        /*if (et_name.getText().toString().trim().length()==0) {
            til_name.setError("Please enter name!");
            return false;
        } else {
            til_name.setError(null);
        }
        if (et_address.getText().toString().trim().length()==0) {
            til_address.setError("Please enter address!");
            return false;
        } else {
            til_address.setError(null);
        }*/
        return true;
    }
    private boolean checkValidation() {
        if (rg_terminate.getCheckedRadioButtonId() == -1) {
            Toast.makeText(context, getString(R.string.reason_of_halt), Toast.LENGTH_LONG).show();
            rb_door_lock.setError("Please choose one!");
            rb_door_lock.requestFocus();
            rb_door_lock.setFocusable(true);
            return false;
        }
        else if (halt_radio_button_id.equals("12")){
            if (et_name.getText().toString().trim().length()==0) {
                til_name.setError("Please enter name!");
                return false;
            } else {
                til_name.setError(null);
            }
            if (et_address.getText().toString().trim().length()==0) {
                til_address.setError("Please enter address!");
                return false;
            } else {
                til_address.setError(null);
            }
        }
        return true;
    }

    private void sendHaltSurveyDataOnServer(RequestBody body) {
        AlertDialogClass.showProgressDialog(context);
        ApiClient.getClient().create(BARC_API.class).sendSurveyData(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(@NonNull Call<JsonObject> call, @NonNull Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    Log.e(TAG, "survey_data-: "+jsonObject.toString());
                    String success=jsonObject.getString("success");
                    String message=jsonObject.getString("message");
                    int survey_data_monitoring_id=jsonObject.getInt("survey_data_monitoring_id");
                    if (success.equals("1")) {
                        AlertDialogClass.dismissProgressDialog();
                        cl_terminate.setVisibility(View.GONE);
                        tv_survey_terminate.setText(getString(R.string.halt_survey));
                        tv_survey_terminate.setVisibility(View.VISIBLE);
                        btn_start_new_survey.setVisibility(View.VISIBLE);
                        AlertDialogClass.dismissProgressDialog();
                        //update id on the bases of survey id
                        sqliteHelper.updateServerId("survey",
                                sharedPrefHelper.getString("survey_id", ""), survey_data_monitoring_id);
                        sqliteHelper.updateLocalFlag("halt", "survey",
                                sharedPrefHelper.getString("survey_id", ""), 1);

                        //send audio here
                        Uri imageUri = Uri.parse(AudioSavePathInDevice);
                        File file = new File(imageUri.getPath());
                        RequestBody fileReqBody = RequestBody.create(MediaType.parse("Image/*"), file);
                        part= MultipartBody.Part.createFormData("audio_name", file.getName(), fileReqBody);
                        Log.e("audio_params-", "audio_params- "
                                +"\n"+Encrypted_User_id
                                +"\n"+survey_id+"\n"+survey_data_monitoring_id+"\n"+part);

                        ApiClient.getClient().create(BARC_API.class).sendAudio(Encrypted_User_id, survey_id, survey_data_monitoring_id,3, part).enqueue(new Callback<JsonObject>() {
                            @Override
                            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                                try {
                                    JSONObject jsonObject = new JSONObject(response.body().toString());
                                    Log.e("audio-upload",jsonObject.toString());
                                    String success=jsonObject.optString("success");
                                    String message=jsonObject.optString("message");
                                    String name=jsonObject.optString("name");
                                    String file_status=jsonObject.optString("file_status");
                                    if (success.equalsIgnoreCase("1")) {
                                    }

                                } catch (JSONException e) {
                                    e.printStackTrace();
                                    AlertDialogClass.dismissProgressDialog();
                                }
                            }

                            @Override
                            public void onFailure(Call<JsonObject> call, Throwable t) {
                                AlertDialogClass.dismissProgressDialog();
                            }
                        });
                    } else {
                        AlertDialogClass.dismissProgressDialog();
                        CommonClass.showPopupForNoInternet(context);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    AlertDialogClass.dismissProgressDialog();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });
    }

    private void initialization() {
        sqliteHelper=new SqliteHelper(this);
        sharedPrefHelper=new SharedPrefHelper(this);
        answerModelList=new ArrayList<>();
        answerModelHouseholdMemberListTotal=new ArrayList<>();
        answerModelTVListTotal=new ArrayList<>();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        if (item.getItemId()==R.id.home_icon) {
            Intent intentMainMenu=new Intent(context, MainMenu.class);
            intentMainMenu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intentMainMenu);
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        /*hide and show toolbar items*/
        if (screen_type.equalsIgnoreCase("terminate")) {
            MenuItem item_stop_survey=menu.findItem(R.id.stop_survey);
            item_stop_survey.setVisible(false);
            MenuItem item_logout=menu.findItem(R.id.logout);
            item_logout.setVisible(false);
        }

        return true;
    }
    @Override
    public void onResume() {
        super.onResume();
    }
}
