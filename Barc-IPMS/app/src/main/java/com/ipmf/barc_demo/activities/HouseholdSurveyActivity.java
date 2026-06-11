/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.activities;

import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;
import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_name;
import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_supervisor_id;
import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_supervisor_name;
import static com.ipmf.barc_demo.service.RecordingService.QuestionAudioSavePathInDevice;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.location.LocationManager;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.Html;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.ActionMode;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.LinearInterpolator;
import android.webkit.WebSettings;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.fragments.GroupRelationFragment;
import com.ipmf.barc_demo.fragments.GroupTVFragment;
import com.ipmf.barc_demo.fragments.QualifyingCriteriaFragment;
import com.ipmf.barc_demo.location_gps.AppConstants;
import com.ipmf.barc_demo.location_gps.GpsUtils;
import com.ipmf.barc_demo.models.AnswerModel;
import com.ipmf.barc_demo.models.ScreenWiseQuestionModel;
import com.ipmf.barc_demo.models.SurveyModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.service.RecordingService;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.ActivityCommunicator;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.CommonClass;
import com.ipmf.barc_demo.utils.FragmentCommunicator;
import com.ipmf.barc_demo.utils.LimitTextWatcher;
import com.ipmf.barc_demo.utils.MyJSON;
import com.ipmf.barc_demo.utils.SharedPrefHelper;
import com.just.agentweb.AgentWeb;
import com.just.agentweb.WebChromeClient;
import com.just.agentweb.WebViewClient;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import androidmads.library.qrgenearator.QRGContents;
import androidmads.library.qrgenearator.QRGEncoder;
import butterknife.BindView;
import butterknife.ButterKnife;
import cn.pedant.SweetAlert.SweetAlertDialog;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HouseholdSurveyActivity extends AppCompatActivity implements ActivityCommunicator {
    private static final String TAG = "HouseholdSurvey>>";
    @BindView(R.id.btn_previous)
    MaterialButton btn_previous;
    @BindView(R.id.btn_stop)
    MaterialButton btn_stop;
    @BindView(R.id.btn_next)
    MaterialButton btn_next;
    @BindView(R.id.btn_save)
    MaterialButton btn_save;
    @BindView(R.id.btn_terminate)
    MaterialButton btn_terminate;
    @BindView(R.id.ll_parent)
    LinearLayout ll_parent;
    @BindView(R.id.iv_recording)
    ShapeableImageView iv_recording;
    @BindView(R.id.urlTextView)
    TextView urlTextView;

    /*normal widgets*/
    private Context context=this;
    private String survey_id="";
    private String screen_type="";
    private int is_household_tv=0;
    private int length=1;
    private int startPosition;
    private int startScreenPosition=0;
    private int startPositionBefore;
    private int endPosition;
    private int endScreenPosition=1;
    SharedPrefHelper sharedPrefHelper;
    int totalQuestions;
    int tvTotalGroup;
    int familyTotalGroup;
    int totalScreen;
    JSONObject jsonQuestions = null;
    JSONObject jsonQuestionsLangGroup = null;
    JSONArray jsonArrayQuestions=null;
    HashMap<Integer,String> languageHashMap=new HashMap<>();
    JSONArray jsonArrayScreen=null;
    JSONArray jsonArrayScreenbackup=null;
    public static ArrayList<AnswerModel> answerModelList;
    public static ArrayList<AnswerModel> answerModelHouseholdMemberList;
    public static ArrayList<ArrayList<AnswerModel>> answerModelHouseholdMemberListTotal;
    public static ArrayList<AnswerModel> answerModelTVList;
    public static ArrayList<ArrayList<AnswerModel>> answerModelTVListTotal;
    public FragmentCommunicator fragmentCommunicator;
    ArrayList<ScreenWiseQuestionModel> arrayScreenWiseQuestionModel= new ArrayList<>();
    String screen_id=null;
    boolean back_status=true;
    private SqliteHelper sqliteHelper;
    private String surveyObjectJSON=null;
    private String editFieldValues="";
    private String editFieldValues2="";
    private int groupQuestionID=0;
    //to start record audio
    private boolean isRecording;
    public static MediaRecorder mediaRecorder;
    public static AudioManager audioManager;
    public static final int RequestPermissionCode = 1;
    public static String AudioSavePathInDevice = null;
    MultipartBody.Part part;
    //initialization MediaPlayer
    MediaPlayer mediaPlayer=new MediaPlayer();
    private String name="";
    private String surname="";
    private int ageInYears=0;
    private String mobileNo="",reMobileNo,landlineNo;
    private String sixDigitCode="",pinCode="";
    boolean isGPS=false;
    int isGPSClicked=0;
    SurveyModel surveyModel;
    private String checkedIdForCheckBox="";
    private String checkedNameForCheckBox="";
    private int selectedLanguage=0;
    private String checkedIdForCheckBoxLanguage="";
    private String checkedIdForCheckBoxLanguageForValue="";
    boolean isBack_disable=false;
    HashMap<Integer,Integer> mapEducation=new HashMap<Integer, Integer>();
    LocationManager manager = null;
    Dialog qrDialog;
    ArrayList<AnswerModel> checkAlForQ8 = new ArrayList<>();
    ArrayList<AnswerModel> checkAlForQ8ai = new ArrayList<>();
    //    int skip_count=5;
    String q116 = "";
    String q78 = "";
    String q79 = "";
    String q80 = "";
    String HHNameTemp="";
    String CWENameTemp="";
    String flateNoTemp="";
    String buildingTemp="";
    String streetTemp="";
    String localityTemp="";
    String cityTemp="";
    String pincodeTemp="";
    private static final String DOT_REGEX = "^\\.+$";
    private String surveyStartTime = "";
    private String q6dResponse = "";
    private String q7aResponse = "";
    private String q7bResponse = "";
    private String q7cResponse = "";
    private String q7dResponse = "";
    private String q7eResponse = "";
    private String q7eiResponse = "";
    private String q7fResponse = "";
    private String q7fiResponse = "";
    private String q7g1Response = "";
    private String selectedCity = "";
    private String q7ai2Response = "";
    private String q7ai1Response = "";
    private String qAccResponse = "";
    private String q7Response = "";
    private String q7biResponse = "";
    private String checkValue = "";
    private String q2aValue = "";
    private String qAcc1Response = "";
    private String phoneNumber1 = "";
    private String landline1 = "";
    ArrayList<String> globalSpinnerAL=new ArrayList<>();
    private HashMap<Integer, ArrayAdapter<String>> spinnerAdapters = new HashMap<>();
    ArrayAdapter q71ArrayAdapter = null;
    private AgentWeb agentWeb;
    private Dialog webDialog;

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

    public boolean nextButtonClickForBlock = false;
    public boolean previousButtonClickForBlock = false;
    String panelPart = "";
    String Street = "";
    String Pincode = "";
    String LocalityArea1 = "";
    String LocalityArea2 = "";
    String LocalityArea3 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_survey);
        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        getSupportActionBar().setDisplayShowHomeEnabled(false);
        ButterKnife.bind(this);
        initialization();
        mapEducation.put(1,1);
        mapEducation.put(2,1);
        mapEducation.put(3,1);
        mapEducation.put(11,1);
        mapEducation.put(4,1);
        mapEducation.put(5,2);
        mapEducation.put(6,2);
        mapEducation.put(7,3);
        mapEducation.put(8,3);
        mapEducation.put(9,3);
        mapEducation.put(10,3);
        Log.e(TAG, "LAT_LONG>>> "+sharedPrefHelper.getString("LAT", "")+"\n"+
                sharedPrefHelper.getString("LONG", ""));
        endPosition=sharedPrefHelper.getInt("endPosition",0);
        if(endPosition==0){
            endPosition=length;
        }
        startPosition=sharedPrefHelper.getInt("startPosition",0);
        sharedPrefHelper.setString("rq1a_selected", "");
        selectedCity =  sharedPrefHelper.getString("city_name_pl", "");
        selectedCity = selectedCity.trim();
//        selectedCity = "Chennai";// remove it only for testing

//        if (sharedPrefHelper.getString("town_village_class", "").equalsIgnoreCase("Rural")){
//            skip_count=3;
//        }

        /*get intent values here*/
        Bundle bundle=getIntent().getExtras();
        if (bundle!=null) {
            survey_id=bundle.getString("survey_id", "");
            sharedPrefHelper.setString("survey_id", survey_id);
            screen_type=bundle.getString("screen_type", "");
            if (screen_type.equals("survey_list")) {
                answerModelList = (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerModelList");
                ArrayList<AnswerModel> modelArrayList=new ArrayList<>();
                answerModelHouseholdMemberList = (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerModelListFamily");
                // answerModelHouseholdMemberListTotal.add(modelArrayList);
                ArrayList<AnswerModel> modelArrayList1=new ArrayList<>();
                answerModelTVList = (ArrayList<AnswerModel>) getIntent().getSerializableExtra("answerModelListTV");
                // answerModelTVListTotal.add(modelArrayList1);
            }
        }
        setTitle(sharedPrefHelper.getString("survey_id", ""));
        /*get survey data according to survey id*/
        /*if (screen_type.equals("survey_list")) {
            surveyObjectJSON = sqliteHelper.getSurveyData(survey_id);
            try {
                jsonQuestions = new JSONObject(surveyObjectJSON);
                if (jsonQuestions.has("survey_data")) {
                    jsonArrayQuestions=jsonQuestions.getJSONArray("survey_data");
                    totalQuestions=jsonArrayQuestions.length();
                    Log.e("survey_data", "onCreate: " + jsonArrayQuestions.toString());
                    if(totalQuestions>0){
                        questionsPopulate();
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        else {*/
        try {
            //jsonQuestions = new JSONObject(MyJSON.loadJSONFromAsset(context));
            jsonQuestionsLangGroup = new JSONObject(MyJSON.loadJSONFromAsset(context));
                /*if (jsonQuestions.has("screen")) {
                    jsonArrayScreen = jsonQuestions.getJSONArray("screen");
                    totalScreen = jsonArrayScreen.length();
                    Log.e("Screen", "onCreate: " + jsonArrayScreen.toString());
                    if(totalScreen>0){
                        questionsPopulate();
                    }
                }*/
            if (jsonQuestionsLangGroup.has("language_group")) {
                    /*JSONArray jsonArrayGroup=jsonQuestions.getJSONArray("group");
                    JSONObject jsonObjectGroup=jsonArrayGroup.getJSONObject(0);*/
                jsonQuestions = jsonQuestionsLangGroup.getJSONArray("language_group").getJSONObject(sharedPrefHelper.getInt("langID",1));
                jsonArrayScreen=new JSONArray();
                jsonArrayScreen = jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                //jsonArrayScreenbackup=jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                totalScreen = jsonArrayScreen.length();
                Log.e("Screen", "onCreate: " + jsonArrayScreen.toString());
                if(totalScreen>0){
                    questionsPopulate();
                    sharedPrefHelper.setString("CWE_Yes","0");
                    sharedPrefHelper.setString("HH_Yes","0");
                    sharedPrefHelper.setString("CWE_Name","");
                    sharedPrefHelper.setString("HH_Name","");
                    sharedPrefHelper.setString("CWE_Status","");
                    sharedPrefHelper.setString("last_time_access_internet", "");
                    sharedPrefHelper.setString("rq3e_selected","");
                    sharedPrefHelper.setString("DTH_Status","");
                    sharedPrefHelper.setString("selected_q3e","");
                    sharedPrefHelper.setString("isAccompanying", "");
                    sharedPrefHelper.setInt("memberInFamily", 0);
                }
            }
            /*if (jsonQuestions.has("group")) {
             *//*JSONArray jsonArrayGroup=jsonQuestions.getJSONArray("group");
                    JSONObject jsonObjectGroup=jsonArrayGroup.getJSONObject(0);*//*
                    jsonArrayScreen=new JSONArray();
                    jsonArrayScreen = jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                    //jsonArrayScreenbackup=jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                    totalScreen = jsonArrayScreen.length();
                    Log.e("Screen", "onCreate: " + jsonArrayScreen.toString());
                    if(totalScreen>0){
                        questionsPopulate();
                        sharedPrefHelper.setString("CWE_Yes","0");
                        sharedPrefHelper.setString("HH_Yes","0");
                        sharedPrefHelper.setString("CWE_Name","");
                        sharedPrefHelper.setString("HH_Name","");
                    }
                }*/

                /*if (jsonQuestions.has("questions")) {
                    jsonArrayQuestions = jsonQuestions.getJSONArray("questions");
                    totalQuestions = jsonArrayQuestions.length();
                    Log.e("questions", "onCreate: " + jsonArrayQuestions.toString());
                    if(totalQuestions>0){
                        questionsPopulate();
                    }
                }*/
        }catch (JSONException ex){
            Log.e("questions", "onCreate: " + ex.getMessage());
        }
        /*}*/

        setButtonClick();
        saveAllData();

        if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
            urlTextView.setVisibility(View.VISIBLE);
        } else {
            urlTextView.setVisibility(View.GONE);
        }

        urlTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                showWebViewPopup("https://premium.listing.indevconsultancy.in/video/");
                showWebViewPopup("https://premium.listing.indevconsultancy.in/video/");
            }
        });
    }

    private void saveAllData() {
        btn_save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //save data in to local DB.
                /*Gson gson = new Gson();
                String listString = gson.toJson(
                        answerModelList,
                        new TypeToken<ArrayList<AnswerModel>>() {}.getType());

                try {
                    JSONArray jsonArray =  new JSONArray(listString);
                    JSONObject jsonObject=new JSONObject();
                    jsonObject.put("survey_data", jsonArray);
                    Log.e(TAG, "onClick: "+jsonObject.toString());

                    if (screen_type.equals("survey_list")) {
                        sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, jsonObject);
                    } else {
                        sqliteHelper.saveSurveyDataInTable(jsonObject, survey_id);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }*/
            }
        });
    }

    public void onAddEditField(JSONObject jsonObjectQuesType) {
        LayoutInflater inflater=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View rowView=inflater.inflate(R.layout.edit_text_layout, null);
        /*here are fields*/
        TextView tv_question=rowView.findViewById(R.id.tv_question);
        EditText et_answer=rowView.findViewById(R.id.et_answer);
        try {
            tv_question.setText(jsonObjectQuesType.getString("question_name"));
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Add the new row before the add field button.
        ll_parent.addView(rowView, ll_parent.getChildCount());
    }
    public void onAddSpinner(JSONObject jsonObjectQuesType) {
        ll_parent=findViewById(R.id.ll_parent);
        ArrayList<String> spinnerAL=new ArrayList<>();

        LayoutInflater inflater=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View rowView=inflater.inflate(R.layout.spinner_layout, null);
        /*here are fields*/
        TextView tv_question=rowView.findViewById(R.id.tv_question);
        Spinner spinner=rowView.findViewById(R.id.spinner);
        try {
            tv_question.setText(jsonObjectQuesType.getString("question_name"));
            if (jsonObjectQuesType.has("question_options")) {
                JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                spinnerAL.clear();
                for (int i = 0; i < jsonArrayOptions.length(); i++) {
                    JSONObject jsonObjectOptionValues=jsonArrayOptions.getJSONObject(i);
                    String spinnerOption=jsonObjectOptionValues.getString("option_value");
                    spinnerAL.add(spinnerOption);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        spinnerAL.add(0, getString(R.string.select_option));
        ArrayAdapter arrayAdapter=new ArrayAdapter(this, R.layout.custom_spinner_dropdown, spinnerAL);
        spinner.setAdapter(arrayAdapter);

        // Add the new row before the add field button.
        ll_parent.addView(rowView, ll_parent.getChildCount());
    }
    public void onAddRadioButton(JSONObject jsonObjectQuesType) {
        ll_parent=findViewById(R.id.ll_parent);

        LayoutInflater inflater=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView=inflater.inflate(R.layout.questions_layout, null);
        /*here are fields*/
        TextView tv_question=rowView.findViewById(R.id.tv_question);
        LinearLayout ll_child=rowView.findViewById(R.id.ll_child);
        try {
            tv_question.setText(jsonObjectQuesType.getString("question_name"));
            if (jsonObjectQuesType.has("question_options")) {
                JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                for (int i = 0; i < jsonArrayOptions.length(); i++) {
                    LayoutInflater inflaterRadio=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    View radioButtonViews=inflaterRadio.inflate(R.layout.radio_button_layout, null);
                    /*here are fields*/
                    RadioGroup radio_group=radioButtonViews.findViewById(R.id.radio_group);
                    RadioButton radio_button=radioButtonViews.findViewById(R.id.radio_button);
                    JSONObject jsonObjectOptionValues=jsonArrayOptions.getJSONObject(i);
                    radio_button.setText(jsonObjectOptionValues.getString("option_value"));

                    ll_child.addView(radioButtonViews, ll_child.getChildCount());
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Add the new row before the add field button.
        ll_parent.addView(rowView, ll_parent.getChildCount());
    }
    public void onAddCheckBox(JSONObject jsonObjectQuesType) {
        ll_parent=findViewById(R.id.ll_parent);
        LayoutInflater inflater=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        final View rowView=inflater.inflate(R.layout.questions_layout, null);
        /*here are fields*/
        TextView tv_question=rowView.findViewById(R.id.tv_question);
        LinearLayout ll_child=rowView.findViewById(R.id.ll_child);
        try {
            tv_question.setText(jsonObjectQuesType.getString("question_name"));
            if (jsonObjectQuesType.has("question_options")) {
                JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                for (int i = 0; i < jsonArrayOptions.length(); i++) {
                    LayoutInflater inflaterCheck=(LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    View checkBoxViews=inflaterCheck.inflate(R.layout.check_box_layout, null);
                    /*here are fields*/
                    CheckBox check_box=checkBoxViews.findViewById(R.id.check_box);
                    JSONObject jsonObjectOptionValues=jsonArrayOptions.getJSONObject(i);
                    check_box.setText(jsonObjectOptionValues.getString("option_value"));

                    ll_child.addView(checkBoxViews, ll_child.getChildCount());
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Add the new row before the add field button.
        ll_parent.addView(rowView, ll_parent.getChildCount());
    }
    private void initialization() {
        sharedPrefHelper=new SharedPrefHelper(this);
        sqliteHelper=new SqliteHelper(this);
        answerModelList=new ArrayList<>();
        answerModelHouseholdMemberList=new ArrayList<>();
        answerModelTVList=new ArrayList<>();
        answerModelHouseholdMemberListTotal=new ArrayList<>();
        answerModelTVListTotal=new ArrayList<>();
        surveyModel=new SurveyModel();
        manager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
    }

    private void btnNext() {


        boolean flag=true;
        JSONArray jsonArray = new JSONArray();
        final JSONObject jsonObject = new JSONObject();
        int count=0;
        int nextPosition=startPositionBefore;
        int occupation_id=0;
        for (int i = 0; i < ll_parent.getChildCount(); i++) {
            final View childView = ll_parent.getChildAt(i);
            try {
                if (childView instanceof EditText) {
                    EditText editText = (EditText) childView;
                    //EditText editTextSurname=(EditText) childView;
                    int viewID=editText.getId();
                    String questionID=jsonArrayQuestions.getJSONObject(count).getString("question_id");
                    String isec = "None";
                    if(questionID.equals("122")) {
                        String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                        if ((town_village_class.equalsIgnoreCase("Urban") && occupation_id == 1) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 3 || occupation_id == 7))) {
                            isec = "Labour";
                        } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 13 || occupation_id == 14)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 1 || occupation_id == 2 || occupation_id == 6 || occupation_id == 4 || occupation_id == 5))) {
                            isec = "Farmer";
                        } else if ((town_village_class.equalsIgnoreCase("Urban") && occupation_id == 2) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 8 || occupation_id == 10 || occupation_id == 13 || occupation_id == 14))) {
                            isec = "Worker";
                        } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 3 || occupation_id == 4 || occupation_id == 5 || occupation_id == 6)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 9 || occupation_id == 15 || occupation_id == 16 || occupation_id == 17 || occupation_id == 18))) {
                            isec = "Trader";
                        } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 9 || occupation_id == 10)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 11 || occupation_id == 13 || occupation_id == 14 || occupation_id == 21 || occupation_id == 22))) {
                            isec = "Clerical/Sales/Supervisory";
                        } else if (occupation_id == 7 || occupation_id == 8 || occupation_id == 11 || occupation_id == 12 || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 12 || occupation_id == 13 || occupation_id == 14 || occupation_id == 19 || occupation_id == 20 || occupation_id == 23 || occupation_id == 24))) {
                            isec = "Managerial/businessman/professional";
                        } else if (occupation_id == 99) {
                            isec = "Not Applicable";
                        }
                    }
                    if(questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                        editFieldValues=editText.getText().toString().trim();
                    }
                    if (questionID.equals("89")) {
                        editFieldValues2=editText.getText().toString().trim();
                    }
                    groupQuestionID=Integer.parseInt(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                    String text=editText.getText().toString().trim();

                    text = text.replace("\n", "").replace("\r", "");
                    is_household_tv=0;
                    if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                        if(questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                            if(!answerModelList.get(nextPosition).getOption_value().equals(text)){
                                showPopupForDataEraseEditText(Integer.parseInt(questionID),answerModelList.get(nextPosition).getOption_value(),editText,nextPosition);
                                flag=false;
                                break;
                            }
                        }else if(questionID.equals("57777")){
                            if(!answerModelList.get(nextPosition).getOption_value().equals(text)){
                                showPopupForDataEraseEditText(Integer.parseInt(questionID),answerModelList.get(nextPosition).getOption_value(),editText,nextPosition);
                                flag=false;
                                break;
                            }
                        }
                        if(questionID.equals("122")){
                            answerModelList.get(nextPosition).setOption_value(isec);
                        }else{
                            answerModelList.get(nextPosition).setOption_value(text);
                        }

                        answerModelList.get(nextPosition).setOption_id("");
                        answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                    }
                    else{
                        AnswerModel answerModel= new AnswerModel();
                        answerModel.setOption_id("");
                        if(questionID.equals("122")){
                            answerModel.setOption_value(isec);
                        }else{
                            answerModel.setOption_value(text);
                        }
                        //answerModel.setSurveyID(survey_id);
                        answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                        answerModelList.add(answerModel);
                    }
                    nextPosition++;
                    count++;
                }
                if (childView instanceof Button) {
                    count++;
                }
                else if (childView instanceof RadioGroup) {
                    RadioGroup radioGroup = (RadioGroup) childView;
                    int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                    RadioButton selectedRadioButton = (RadioButton) childView.findViewById(selectedRadioButtonId);
                    int radioID=0;
                    if (selectedRadioButton != null) {
                        String strTag = selectedRadioButton.getTag().toString();
                        int sepPos = strTag.indexOf("^");
                        radioID = Integer.parseInt(strTag.substring(0, sepPos));
                    }
                    if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("71111")){
                        sharedPrefHelper.setString("stayWith",""+radioID);
                    }
                    else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("89")){
                        sharedPrefHelper.setString("pp_number",""+radioID);
                    }else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("115")){
                        if(sharedPrefHelper.getString("DTH_Status","0").equals("1")){
                            radioID=0;
                        }
                    }
                    else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("28")){
                        sharedPrefHelper.setInt("heigest_cwe_education",radioID);
                        sharedPrefHelper.setInt("highest_education_of_HOUSEHOLD",radioID);
                    }
                    if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                        //if((back_status==true || screen_type.equals("survey_list")) && answerModelList.get(startPositionBefore).getQuestionID().equals(jsonArrayQuestions.getJSONObject(count).getString("question_id"))){
                        answerModelList.get(nextPosition).setOption_id(Integer.toString(radioID));
                        answerModelList.get(nextPosition).setOption_value("");
                        answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                    }else{
                        AnswerModel answerModel= new AnswerModel();
                        answerModel.setOption_id(Integer.toString(radioID));
                        answerModel.setOption_value("");
                        //answerModel.setSurveyID(survey_id);
                        answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                        answerModelList.add(answerModel);
                    }

                    if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("36") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                         panelPart = ""+radioID;
                    } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("69") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                        panelPart = ""+radioID;
                    }
                    nextPosition++;
                    count++;
                }
                else if (childView instanceof Spinner) {
                    Spinner spinner = (Spinner) childView;
                    long spinnerID=spinner.getSelectedItemId();
                    String questionID=jsonArrayQuestions.getJSONObject(count).getString("question_id");
                    if(questionID.equals("51")) {
                        occupation_id=(int)spinner.getSelectedItemId();
                    }
                    JSONArray jsonArrayOptions = jsonArrayQuestions.getJSONObject(count).getJSONArray("question_options");
                    for (int k = 0; k < jsonArrayOptions.length(); k++) {
                        JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                        String spinnerOptionOptionValue = jsonObjectOptionValues.getString("option_value");
                        if(spinnerOptionOptionValue.equals(spinner.getSelectedItem())){
                            spinnerID=Long.parseLong(jsonObjectOptionValues.getString("option_id"));
                            break;
                        }
                    }
                    if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("50")){
                        Map<Integer, String> treeMapLang = new TreeMap<>(languageHashMap);
                        int spnposP=1;
                        int position=1;
                        if(spinnerID!=0){
                            for (Map.Entry<Integer, String> entry : treeMapLang.entrySet()) {
                                            /*if (spnposP==spinnerID) {
                                                spinnerID=entry.getKey();
                                                break;
                                            }*/
                                if (entry.getValue().equals(spinner.getSelectedItem())) {
                                    spinnerID=entry.getKey();
                                    break;
                                }
                                //spnposP++;
                            }
                        }
                    }

                    if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("75")){
                        sharedPrefHelper.setString("tenement_type",""+spinnerID);
                    }/*else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("84")){
                                    sharedPrefHelper.setString("last_time_access_internet",""+spinnerID);
                                }*/
                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("50")){
                        //String currentWorkingStatus=Long.toString(spinner.getSelectedItemId());
                        String currentWorkingStatus=Long.toString(spinnerID);
                        //if currentWorkingStatus=3 or 4 or 6 or 7 then auto populate the occupation spinner option 'Not Applicable'
                        sharedPrefHelper.setString("currentWorkingStatus", currentWorkingStatus);
                    }
                    if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                        if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("100")) {
                            answerModelList.get(nextPosition).setOption_value(spinner.getSelectedItem().toString());
                        }else{
                            answerModelList.get(nextPosition).setOption_value("");
                        }
                        answerModelList.get(nextPosition).setOption_id(Long.toString(spinnerID));
                        answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                    }else{
                        AnswerModel answerModel= new AnswerModel();
                        answerModel.setOption_id(Long.toString(spinnerID));
                        if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("100")){
                            answerModel.setOption_value(spinner.getSelectedItem().toString());
                        }else{
                            answerModel.setOption_value("");
                        }

                        //answerModel.setSurveyID(survey_id);
                        answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                        answerModelList.add(answerModel);
                    }
                    nextPosition++;
                    count++;
                }
                else if(childView instanceof TableLayout){
                    TableLayout tableLayout = (TableLayout) childView;
                    String selectedOptions="";
                    for (int k = 0; k < tableLayout.getChildCount(); k++) {
                        //final View childViewTable = tableLayout.getChildAt(k);
                        final TableRow row = (TableRow) tableLayout.getChildAt(k);
                        CheckBox checkBox = (CheckBox) row.getChildAt(0);
                        if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("49")){
                            if (checkBox.isChecked()) {
                                jsonArray.put(checkBox.getText().toString().trim());
                                jsonObject.put("check_box", jsonArray);
                                if(selectedOptions.equals("")){
                                    languageHashMap.clear();
                                    selectedOptions=Integer.toString(checkBox.getId());
                                }else{
                                    selectedOptions=selectedOptions+","+Integer.toString(checkBox.getId());
                                }
                                languageHashMap.put(checkBox.getId(),checkBox.getText().toString().trim());
                            }
                        }else{
                            if (checkBox.isChecked()) {
                                jsonArray.put(checkBox.getText().toString().trim());
                                jsonObject.put("check_box", jsonArray);
                                if(selectedOptions.equals("")){
                                    selectedOptions=Integer.toString(checkBox.getId());
                                }else{
                                    selectedOptions=selectedOptions+","+Integer.toString(checkBox.getId());
                                }
                            }
                        }
                    }
                    if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                        answerModelList.get(nextPosition).setOption_id(selectedOptions);
                        answerModelList.get(nextPosition).setOption_value("");
                        answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                    }else{
                        AnswerModel answerModel= new AnswerModel();
                        answerModel.setOption_id(selectedOptions);
                        answerModel.setOption_value("");
                        //answerModel.setSurveyID(survey_id);
                        answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                        answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                        answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                        answerModelList.add(answerModel);
                    }
                    nextPosition++;
                    count++;
                }
                else{
                    childView.getRootView();
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        if (!survey_id.equals("")) {
            Gson gson = new Gson();
            String listString = gson.toJson(
                    answerModelList,
                    new TypeToken<ArrayList<AnswerModel>>() {}.getType());
            try {
                JSONArray json_array =  new JSONArray(listString);
                JSONObject json_object=new JSONObject();
                json_object.put("user_id", Encrypted_User_id);
                json_object.put("survey_id", survey_id);
                json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                json_object.put("GPS_latitude", sharedPrefHelper.getString("LAT", ""));
                json_object.put("GPS_longitude", sharedPrefHelper.getString("LONG", ""));
                json_object.put("survey_data", json_array);
                Log.e(TAG, "onClick: "+json_object.toString());

                if (sqliteHelper.getSurveyIDFromTable(survey_id).equals(survey_id)){
                    //update data in to local DB
                    sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                    sqliteHelper.updateLocalFlag("partial", "survey",
                            sharedPrefHelper.getString("survey_id", ""), 1);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void setButtonClick() {
        btn_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                nextButtonClickForBlock = true;
                previousButtonClickForBlock = false;
                boolean flag=true;
                Button b = (Button)view;
                String buttonText = b.getText().toString();
                JSONArray jsonArray = new JSONArray();
                final JSONObject jsonObject = new JSONObject();
                int count=0;
                int nextPosition=startPositionBefore;
                int occupation_id=0;
                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                    final View childView = ll_parent.getChildAt(i);
                    try {
                        if (childView instanceof EditText) {
                            EditText editText = (EditText) childView;
                            //EditText editTextSurname=(EditText) childView;
                            int viewID=editText.getId();
                            String questionID=jsonArrayQuestions.getJSONObject(count).getString("question_id");
                            String isec = "None";
                            if(questionID.equals("122")) {
                                String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                                if ((town_village_class.equalsIgnoreCase("Urban") && occupation_id == 1) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 3 || occupation_id == 7))) {
                                    isec = "Labour";
                                } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 13 || occupation_id == 14)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 1 || occupation_id == 2 || occupation_id == 6 || occupation_id == 4 || occupation_id == 5))) {
                                    isec = "Farmer";
                                } else if ((town_village_class.equalsIgnoreCase("Urban") && occupation_id == 2) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 8 || occupation_id == 10 || occupation_id == 13 || occupation_id == 14))) {
                                    isec = "Worker";
                                } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 3 || occupation_id == 4 || occupation_id == 5 || occupation_id == 6)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 9 || occupation_id == 15 || occupation_id == 16 || occupation_id == 17 || occupation_id == 18))) {
                                    isec = "Trader";
                                } else if ((town_village_class.equalsIgnoreCase("Urban") && (occupation_id == 9 || occupation_id == 10)) || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 11 || occupation_id == 13 || occupation_id == 14 || occupation_id == 21 || occupation_id == 22))) {
                                    isec = "Clerical/Sales/Supervisory";
                                } else if (occupation_id == 7 || occupation_id == 8 || occupation_id == 11 || occupation_id == 12 || (town_village_class.equalsIgnoreCase("Rural") && (occupation_id == 12 || occupation_id == 13 || occupation_id == 14 || occupation_id == 19 || occupation_id == 20 || occupation_id == 23 || occupation_id == 24))) {
                                    isec = "Managerial/businessman/professional";
                                } else if (occupation_id == 99) {
                                    isec = "Not Applicable";
                                }
                            }
                            if (questionID.equals("91")) {
                                flateNoTemp = editText.getText().toString().trim();
                            }
                            if (questionID.equals("92")) {
                                buildingTemp = editText.getText().toString().trim();
                            }
                            if (questionID.equals("93")) {
                                streetTemp = editText.getText().toString().trim();
                            }
                            if (questionID.equals("95")) {
                                localityTemp = editText.getText().toString().trim();
                            }
                            if (questionID.equals("98")) {
                                cityTemp = editText.getText().toString().trim();
                            }
                            if (questionID.equals("35")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                pincodeTemp = editText.getText().toString().trim();
                            }

                            if(questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                                is_household_tv=0;
                                editFieldValues=editText.getText().toString().trim();
                            }
                            groupQuestionID=Integer.parseInt(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                            String text=editText.getText().toString().trim();

                            text = text.replace("\n", "").replace("\r", "");
                            if(questionID.equals("123")){
                                sharedPrefHelper.setString("isAccompanyingName",editText.getText().toString().trim());
                                sharedPrefHelper.setString("isClusterSame", sharedPrefHelper.getString("cluster_no", ""));
                            }
                            else if(questionID.equals("124")){
                                sharedPrefHelper.setString("isAccompanyingSurName",editText.getText().toString().trim());
                                sharedPrefHelper.setString("isClusterSame", sharedPrefHelper.getString("cluster_no", ""));
                            }

                            if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                                if(questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                                    if(!answerModelList.get(nextPosition).getOption_value().equals(text)){
                                        showPopupForDataEraseEditText(Integer.parseInt(questionID),answerModelList.get(nextPosition).getOption_value(),editText,nextPosition);
                                        flag=false;
                                        break;
                                    }
                                }else if(questionID.equals("57777")){
                                    if(!answerModelList.get(nextPosition).getOption_value().equals(text)){
                                        showPopupForDataEraseEditText(Integer.parseInt(questionID),answerModelList.get(nextPosition).getOption_value(),editText,nextPosition);
                                        flag=false;
                                        break;
                                    }
                                }
                                if(questionID.equals("122")){
                                    answerModelList.get(nextPosition).setOption_value(isec);
                                }else{
                                    if ((questionID.equals("125")||questionID.equals("126")||questionID.equals("127")||questionID.equals("128")) && text.equals("")){
                                        answerModelList.get(nextPosition).setOption_value("");
                                    }else {
                                        answerModelList.get(nextPosition).setOption_value(text);
                                    }
                                }

                                answerModelList.get(nextPosition).setOption_id("");
                                answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                            }
                            else{
                                AnswerModel answerModel= new AnswerModel();
                                answerModel.setOption_id("");
                                if(questionID.equals("122")){
                                    answerModel.setOption_value(isec);
                                }else{
                                    if (text.equals("no value")) {
                                        answerModel.setOption_value("");
                                    } else {
                                        answerModel.setOption_value(text);
                                    }
                                }
                                //answerModel.setSurveyID(survey_id);
                                answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                                answerModelList.add(answerModel);
                            }
                            if ((questionID.equals("31") || questionID.equals("19") || questionID.equals("78")) && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                if (editText.getText().toString().trim().length() <3) {
                                    if(editText.getVisibility()==View.VISIBLE) {
                                        editText.setError("Enter min. 3 Characters");
                                        editText.setFocusable(true);
                                        flag = false;
                                        return;
                                    } else{
                                        if (!questionID.equals("78")) {
                                            Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                            Matcher ms = ps.matcher(editText.getText().toString().trim());
                                            boolean bs = ms.matches();
                                            if (!bs) {
                                                flag = false;
                                                editText.setError("Only alphabets are allowed in name");
                                                break;
                                            }
                                        }
                                    }
                                } else {
                                    if (!questionID.equals("78")) {
                                        Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                        Matcher ms = ps.matcher(editText.getText().toString().trim());
                                        boolean bs = ms.matches();
                                        if (!bs) {
                                            flag = false;
                                            editText.setError("Only alphabets are allowed in name");
                                            break;
                                        }
                                    }
                                }
                            }
                            if (questionID.equals("46")) {
                                String etValue = editText.getText().toString().trim();
                                int billValue = 0;
                                if (!etValue.equals("")) {
                                    billValue = Integer.parseInt(etValue);
                                }
                                if (billValue <= 99) {
                                    showConfirmationPopupForError("", "Please enter a valid bill amount with at least 3 digits");
                                    flag = false;
                                    return;
                                }
                            }
                            if (questionID.equals("21")) {
                                if (!editText.getText().toString().trim().equals("")) {
                                    int age = Integer.parseInt(editText.getText().toString().trim());
                                    if (age < 15) {
                                        showPopupForError("Age should be >= 15 years");
                                        flag = false;
                                        break;
                                    }
                                }
                            }

                            if (questionID.equals("29")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                Street = editText.getText().toString().trim();
                            } else if (questionID.equals("63")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                Street = editText.getText().toString().trim();
                            }
                            if (questionID.equals("35")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                Pincode = editText.getText().toString().trim();
                            } else if (questionID.equals("68")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                Pincode = editText.getText().toString().trim();
                            }

                            if (questionID.equals("31")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                LocalityArea1 = editText.getText().toString().trim();
                            } else if (questionID.equals("64")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                LocalityArea1 = editText.getText().toString().trim();
                            }
                            if (questionID.equals("32")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                LocalityArea2 = editText.getText().toString().trim();
                            } else if (questionID.equals("65")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                LocalityArea2 = editText.getText().toString().trim();
                            }
                            if (questionID.equals("33")&& sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                LocalityArea3 = editText.getText().toString().trim();
                            } else if (questionID.equals("66")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                LocalityArea3 = editText.getText().toString().trim();
                            }

                            if (questionID.equals("89")) {
                                editFieldValues2=editText.getText().toString().trim();
                            } else if (questionID.equals("34")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                if (!editText.getText().toString().trim().equals("A1")) {
                                    showPopupForTerminateNCCS("5", "Ineligible NCCS", "Ineligible NCCS");
                                    flag = false;
                                    break;
                                }
                            }
                            if (jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1")
                                    && (questionID.equals("94")||questionID.equals("90")||questionID.equals("86")
                                    ||questionID.equals("109")||questionID.equals("93")||questionID.equals("95")
                                    ||questionID.equals("117")||questionID.equals("119"))
                                    && editText.getText().toString().trim().equals("")){
                                String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                                if (questionID.equals("94")) {
                                    if (!town_village_class.equalsIgnoreCase("Rural")) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                                }
                                else if (questionID.equals("90")) {
                                    String ppNumber=sharedPrefHelper.getString("pp_number","0");
                                    if (!ppNumber.equalsIgnoreCase("1")) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                                }
                                else if (questionID.equals("93")) {
                                    if (!town_village_class.equalsIgnoreCase("Urban")) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                                }
                                else if (questionID.equals("95")) {
                                    if (!town_village_class.equalsIgnoreCase("Urban")) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                                }
                                else if (questionID.equals("117")||questionID.equals("119")) {
                                    if (!sharedPrefHelper.getString("selectedAsRented", "").equalsIgnoreCase("2")) {
                                        flag = true;
                                    } else {
                                        flag = false;
                                        break;
                                    }
                                }
                                else{
                                    flag=true;
                                }
                            } else if (questionID.equals("47") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                String firstName=editText.getText().toString().trim();
                                if (firstName.length()==1){
                                    flag=false;
                                    editText.setError("Name can't be blank or only one character");
                                    break;
                                }
                                else{
                                    Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                    Matcher ms = ps.matcher(firstName);
                                    boolean bs = ms.matches();
                                    if (!bs) {
                                        flag=false;
                                        editText.setError("Only alphabets are allowed in name");
                                        break;
                                    }
                                }
                            } else if(sharedPrefHelper.getString("selectedAsRented", "").equals("2")&&questionID.equals("117")){
                                String firstName=editText.getText().toString().trim();
                                if (firstName.length()==1){
                                    flag=false;
                                    editText.setError("Name can't be blank or only one character");
                                    break;
                                }
                                else{
                                    Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                    Matcher ms = ps.matcher(firstName);
                                    boolean bs = ms.matches();
                                    if (!bs) {
                                        flag=false;
                                        editText.setError("Only alphabets are allowed in name");
                                        break;
                                    }
                                }
                            }
                            else if(sharedPrefHelper.getString("selectedAsRented", "").equals("2")&&questionID.equals("119")){
                                String surnameName=editText.getText().toString().trim();
                                if (surnameName.length()==1){
                                    flag=false;
                                    editText.setError("Surname can't be blank or only one character");
                                    break;
                                }
                                else{
                                    Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                    Matcher ms = ps.matcher(surnameName);
                                    boolean bs = ms.matches();
                                    if (!bs) {
                                        flag=false;
                                        editText.setError("Only alphabets are allowed in surname");
                                        break;
                                    }
                                }
                            }
                            else if (jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1")
                                    && (questionID.equals("123")||questionID.equals("124"))
                                    && editText.getText().toString().trim().equals("")){
                                String isAccompanying = sharedPrefHelper.getString("isAccompanying", "");
                                if ((questionID.equals("123") || questionID.equals("124")) && isAccompanying.equals("1")) {
                                    flag = false;
                                    break;
                                }
                            }
                            else if(sharedPrefHelper.getString("isAccompanying", "").equals("1")&&questionID.equals("123")){
                                String firstName=editText.getText().toString().trim();
                                if (firstName.length()==1){
                                    flag=false;
                                    editText.setError("Name can't be blank or only one character");
                                    break;
                                }
                                else{
                                    Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                    Matcher ms = ps.matcher(firstName);
                                    boolean bs = ms.matches();
                                    if (!bs) {
                                        flag=false;
                                        editText.setError("Only alphabets are allowed in name");
                                        break;
                                    }
                                }
                            }
                            else if(sharedPrefHelper.getString("isAccompanying", "").equals("1")&&questionID.equals("124")){
                                String surnameName=editText.getText().toString().trim();
                                if (surnameName.length()==1){
                                    flag=false;
                                    editText.setError("Surname can't be blank or only one character");
                                    break;
                                }
                                else{
                                    Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                    Matcher ms = ps.matcher(surnameName);
                                    boolean bs = ms.matches();
                                    if (!bs) {
                                        flag=false;
                                        editText.setError("Only alphabets are allowed in surname");
                                        break;
                                    }
                                }
                            }
                            else {
                                if(jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1") && editText.getText().toString().trim().equals("")){
                                    if (questionID.equals("125") || questionID.equals("126") || questionID.equals("128") || questionID.equals("127")) {
                                        flag = true;
//                                        break;
                                    }else {


                                        if(questionID.equals("79") || questionID.equals("80") || questionID.equals("81") || questionID.equals("82") || questionID.equals("83")
                                                || questionID.equals("84") || questionID.equals("85") || questionID.equals("86") || questionID.equals("87") || questionID.equals("88")
                                                || questionID.equals("76") || questionID.equals("77") || questionID.equals("78")) {
                                            if (editText.getVisibility() == View.VISIBLE) {
                                                flag = false;
                                                break;
                                            }
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                } else if (jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1") && (editText.getText().toString().trim().equalsIgnoreCase("null") || containsOnlyDots(editText.getText().toString().trim()))) {
                                    editText.setError("This field can't be .. or null");
                                    flag = false;
                                    break;
                                } else if (questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                    is_household_tv=1;
                                    sharedPrefHelper.setString("totalFamilyMembers",editText.getText().toString().trim());
                                } else if (questionID.equals("77") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                    Pattern ps = Pattern.compile("^[a-zA-Z0-9 ]+$");
                                    Matcher ms = ps.matcher(name);
                                    boolean bs = ms.matches();

                                    if (!bs) {
                                        flag = false;
                                        editText.setError("Only Alphanumeric are allowed");
                                    }
                                }
                                else if (questionID.equals("46666")) {
                                    name=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("name", name);
                                    if (name.length()==1){
                                        flag=false;
                                        editText.setError("Name can't be blank or only one character");
                                        break;
                                    }
                                    else{
                                        Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                        Matcher ms = ps.matcher(name);
                                        boolean bs = ms.matches();
                                        if (!bs) {
                                            flag=false;
                                            editText.setError("Only alphabets are allowed in name");
                                            break;
                                        }
                                    }
                                }
                                else if (questionID.equals("118")) {
                                    surname=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("surname", surname);
                                    if (surname.length()==1){
                                        flag=false;
                                        editText.setError("Surname can't be blank or only one character");
                                        break;
                                    }
                                    else{
                                        Pattern ps = Pattern.compile("^[a-zA-Z ]+$");
                                        Matcher ms = ps.matcher(surname);
                                        boolean bs = ms.matches();
                                        if (!bs) {
                                            flag=false;
                                            editText.setError("Only alphabets are allowed in surname");
                                            break;
                                        }
                                    }
                                    sharedPrefHelper.setString("CWE_Name", ""+sharedPrefHelper.getString("name", "")+" "+surname);
                                }
                                else if(questionID.equals("866")){
                                    sixDigitCode=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("sixDigitCode", sixDigitCode);
                                    if (!sharedPrefHelper.setString("sixDigitCode", sixDigitCode).equals("")) {
                                        if (sharedPrefHelper.getString("sixDigitCode", "").length() < 6) {
                                            editText.setError("Code can't be less than 6 digit");
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                                else if (questionID.equals("99")&& sharedPrefHelper.getString("application_type", "").equals("bi")){
                                    pinCode=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("pinCode", pinCode);
                                    if (sharedPrefHelper.getString("pinCode","").length()<6
                                            ||sharedPrefHelper.getString("pinCode","").equals("000000")){
                                        editText.setError("Pincode can't be less then 6 digit or start from 0");
                                        flag=false;
                                        break;
                                    }
                                }
                                else if(questionID.equals("888")){
                                    mobileNo=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("mobile_no", mobileNo);
                                    Pattern ps = Pattern.compile("^[6-9][0-9]{9}+$");
                                    Matcher ms = ps.matcher(mobileNo);
                                    boolean bs = ms.matches();
                                    if (sharedPrefHelper.getString("mobile_no", "").length()<10){
                                        flag=false;
                                        editText.setError("Mobile can't be less than 10 digit");
                                        break;
                                    }else if (!bs) {
                                        flag=false;
                                        editText.setError("Mobile no. should be start from 6-9 and maximum length should be 10");
                                        break;
                                    }
                                }
                                else if(questionID.equals("90")){
                                    String confirmMobileNo=editText.getText().toString().trim();
                                    Pattern ps = Pattern.compile("^[6-9][0-9]{9}+$");
                                    Matcher ms = ps.matcher(confirmMobileNo);
                                    boolean bs = ms.matches();
                                    if (confirmMobileNo.length()<10){
                                        flag=false;
                                        editText.setError("Mobile can't be less than 10 digit");
                                        break;
                                    }else if (!bs) {
                                        flag=false;
                                        editText.setError("Mobile no. should be start from 6-9 and maximum length should be 10");
                                        break;
                                    }
                                }
                                else if(questionID.equals("108")){
                                    reMobileNo=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("confirm_mobile_no", reMobileNo);
                                    Pattern ps = Pattern.compile("^[6-9][0-9]{9}+$");
                                    Matcher ms = ps.matcher(reMobileNo);
                                    boolean bs = ms.matches();
                                    if (sharedPrefHelper.getString("confirm_mobile_no", "").length()<10){
                                        editText.setError("Confirm mobile can't be less than 10 digit");
                                        flag=false;
                                        break;
                                    }
                                    else if (!sharedPrefHelper.getString("confirm_mobile_no", "").equals(mobileNo)){
                                        editText.setError("Confirm mobile no. not matching with mobile no.");
                                        flag=false;
                                        break;
                                    }
                                    else if (!bs) {
                                        editText.setError("Confirm mobile no. should be start from 6-9 and maximum length should be 10");
                                        flag=false;
                                        break;
                                    }
                                }
                                else if(questionID.equals("25") && sharedPrefHelper.getString("application_type", "").equals("bi")){
                                    mobileNo=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("mobile_no", mobileNo);
                                    Pattern ps = Pattern.compile("^[6-9][0-9]{9}+$");
                                    Matcher ms = ps.matcher(mobileNo);
                                    boolean bs = ms.matches();
                                    if (sharedPrefHelper.getString("mobile_no", "").length()<10){
                                        flag=false;
                                        editText.setError("Mobile can't be less than 10 digit");
                                        break;
                                    }else if (!bs) {
                                        flag=false;
                                        editText.setError("Mobile no. should be start from 6-9 and maximum length should be 10");
                                        break;
                                    }
                                }
                                else if(questionID.equals("26") && sharedPrefHelper.getString("application_type", "").equals("bi")){
                                    mobileNo=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("secondary_mobile_no", mobileNo);
                                    Pattern ps = Pattern.compile("^[6-9][0-9]{9}+$");
                                    Matcher ms = ps.matcher(mobileNo);
                                    boolean bs = ms.matches();
                                    if (sharedPrefHelper.getString("secondary_mobile_no", "").length()<10){
                                        flag=false;
                                        editText.setError("Mobile can't be less than 10 digit");
                                        break;
                                    }else if (!bs) {
                                        flag=false;
                                        editText.setError("Mobile no. should be start from 6-9 and maximum length should be 10");
                                        break;
                                    }

                                    if (sharedPrefHelper.getString("mobile_no","").equals(sharedPrefHelper.getString("secondary_mobile_no",""))) {
                                        flag=false;
                                        editText.setError("Primary and Secondary Mobile no. should be different");
                                        break;
                                    }
                                }
                                else if(questionID.equals("109")){
                                    landlineNo=editText.getText().toString().trim();
                                    if (!landlineNo.equals("")) {
                                        if (landlineNo.length()<11) {
                                            editText.setError("Landline no. can't be less than 11 digit");
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                                else if (questionID.equals("89")){
                                    String TvWorkingCondition=editText.getText().toString().trim();
//                                    if(Integer.parseInt(TvWorkingCondition)>10 || Integer.parseInt(TvWorkingCondition)==0){
//                                        editText.setError("TV should be between 1-10 and can't be greater than 10");
//                                        flag=false;
//                                        break;
//                                    }else{
//                                        is_household_tv=2;
//                                        sharedPrefHelper.setString("TvWorkingCondition", TvWorkingCondition);
//                                    }
                                    is_household_tv=2;
                                    editFieldValues2=editText.getText().toString().trim();
                                    sharedPrefHelper.setString("TvWorkingCondition", TvWorkingCondition);
                                }
                                else if (questionID.equals("56")) {
                                    is_household_tv=2;
                                    String reMobileNo = editText.getText().toString().trim();
                                    phoneNumber1 = reMobileNo;
                                    sharedPrefHelper.setString("confirm_mobile_no", reMobileNo);
                                    // Correct regex pattern: 10-digit number starting with 6-9
                                    Pattern pattern = Pattern.compile("^[6-9]\\d{9}$");
                                    Matcher matcher = pattern.matcher(reMobileNo);

                                    if (reMobileNo.length() != 10) {
                                        editText.setError("Mobile number must be exactly 10 digits long");
                                        flag = false;
                                    } else if (!matcher.matches()) {
                                        editText.setError("Mobile number must start with 6-9 and be exactly 10 digits long");
                                        flag = false;
                                    }

                                }
                                else if (questionID.equals("57")) {
                                    String reMobileNo = editText.getText().toString().trim();
                                    sharedPrefHelper.setString("confirm_mobile_no", reMobileNo);
                                    // Correct regex pattern: 10-digit number starting with 6-9
                                    Pattern pattern = Pattern.compile("^[6-9]\\d{9}$");
                                    Matcher matcher = pattern.matcher(reMobileNo);

                                    if (reMobileNo.length()>0) {
                                        if (reMobileNo.length() != 10) {
                                            editText.setError("Mobile number must be exactly 10 digits long");
                                            flag = false;
                                        } else if (!matcher.matches()) {
                                            editText.setError("Mobile number must start with 6-9 and be exactly 10 digits long");
                                            flag = false;
                                        } else if (phoneNumber1.equals(reMobileNo)) {
                                            editText.setError("2nd mobile number can not be same");
                                            flag = false;
                                        }
                                    }

                                }
                                else if (questionID.equals("58")) {
                                    String landlineNo = editText.getText().toString().trim();

                                    Pattern pattern = Pattern.compile("^(0[1-9]\\d{9}|[2-5]\\d{9})$");
                                    Matcher matcher = pattern.matcher(landlineNo);
                                    landline1 = landlineNo;
                                    if (landlineNo.length()>0) {
                                        if (landlineNo.length() < 10 || landlineNo.length() > 11) {
                                            editText.setError("Landline number must be 10 or 11 digits long");
                                            flag = false;
                                        } else if (!matcher.matches()) {
                                            editText.setError("Invalid landline number. It should start with 2-5 (for 10-digit) or 0 (for 11-digit)");
                                            flag = false;
                                        }
                                    }

                                }
                                else if (questionID.equals("59")) {
                                    String landlineNo = editText.getText().toString().trim();

                                    Pattern pattern = Pattern.compile("^(0[1-9]\\d{9}|[2-5]\\d{9})$");
                                    Matcher matcher = pattern.matcher(landlineNo);

                                    if (landlineNo.length()>0) {
                                        if (landlineNo.length() < 10 || landlineNo.length() > 11) {
                                            editText.setError("Landline number must be 10 or 11 digits long");
                                            flag = false;
                                        } else if (!matcher.matches()) {
                                            editText.setError("Invalid landline number. It should start with 2-5 (for 10-digit) or 0 (for 11-digit)");
                                            flag = false;
                                        } else if (landline1.equals(landlineNo)) {
                                            editText.setError("Landline number can not be same");
                                            flag = false;
                                        }
                                    }

                                }
                                else if (questionID.equals("60")) {
                                    String email = editText.getText().toString().trim();

                                    Pattern pattern = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$");
                                    Matcher matcher = pattern.matcher(email);

                                    if (email.length()>0) {
                                        if (email.isEmpty()) {
                                            editText.setError("Email ID cannot be empty");
                                            flag = false;
                                        } else if (!matcher.matches()) {
                                            editText.setError("Invalid email format. Example: example@domain.com");
                                            flag = false;
                                        }
                                    }


                                }
                                else if (questionID.equals("68")) {
                                    String pinCode = editText.getText().toString().trim();
                                    Pattern pattern = Pattern.compile("^[1-9][0-9]{5}$");
                                    Matcher matcher = pattern.matcher(pinCode);

                                    if (pinCode.length() != 6) {
                                        editText.setError("PIN code must be exactly 6 digits long");
                                        flag = false;
                                    } else if (!matcher.matches()) {
                                        editText.setError("Invalid PIN code. It must be a 6-digit number starting from 1-9");
                                        flag = false;
                                    }

                                }


                                else if (questionID.equals("46")){
                                    sharedPrefHelper.setString("CWE_Name",editText.getText().toString().trim());
                                }
                                else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp") ){
                                    if(Integer.parseInt(editText.getText().toString().trim())>12 || Integer.parseInt(editText.getText().toString().trim())==0){
                                        editText.setError("Member should be between 1-12 and can't be greater than 12");
                                        flag=false;
                                        break;
                                    }
                                }
                                else if (questionID.equals("93")) {
                                    String valueText =editText.getText().toString().trim();
                                    if (valueText.length()>1){
                                        Pattern ps = Pattern.compile("^[a-zA-Z0-9 ./]+$");
                                        Matcher ms = ps.matcher(valueText);
                                        boolean bs = ms.matches();
                                        if (!bs) {
                                            flag=false;
                                            editText.setError("Special characters are not allowed in "+jsonArrayQuestions.getJSONObject(count).getString("question_name"));
                                            break;
                                        }
                                    }
                                }
                                else if (questionID.equals("94")) {
                                    String valueText =editText.getText().toString().trim();
                                    if (valueText.length()>1){
                                        Pattern ps = Pattern.compile("^[a-zA-Z0-9 ./]+$");
                                        Matcher ms = ps.matcher(valueText);
                                        boolean bs = ms.matches();
                                        if (!bs) {
                                            flag=false;
                                            editText.setError("Special characters are not allowed in "+jsonArrayQuestions.getJSONObject(count).getString("question_name"));
                                            break;
                                        }
                                    }
                                }


                                if(editText.getVisibility()==View.GONE){
                                    flag=true;
                                    editText.setText("");
                                }
//                                if(questionID.equals("89")){
//                                    if(q2aValue.equals("5")){
//                                        editFieldValues2=editText.getText().toString().trim();
//                                    }
//                                }
                            }
                            nextPosition++;
                            count++;
                        }
                        if (childView instanceof Button) {
                            count++;
                        }
                        else if (childView instanceof RadioGroup) {
                            RadioGroup radioGroup = (RadioGroup) childView;
                            int selectedRadioButtonId = radioGroup.getCheckedRadioButtonId();
                            RadioButton selectedRadioButton = (RadioButton) childView.findViewById(selectedRadioButtonId);
                            int radioID=0;
                            if (selectedRadioButton != null) {
                                String strTag = selectedRadioButton.getTag().toString();
                                int sepPos = strTag.indexOf("^");
                                radioID = Integer.parseInt(strTag.substring(0, sepPos));
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("711111")){
                                sharedPrefHelper.setString("stayWith",""+radioID);
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("89")){
                                sharedPrefHelper.setString("pp_number",""+radioID);
                            }else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("115")){
                                if(sharedPrefHelper.getString("DTH_Status","0").equals("1")){
                                    radioID=0;
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("28")){
                                sharedPrefHelper.setInt("heigest_cwe_education",radioID);
                                sharedPrefHelper.setString("highest_education_of_HOUSEHOLD", String.valueOf(radioID));
                            }
                            if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                                //if((back_status==true || screen_type.equals("survey_list")) && answerModelList.get(startPositionBefore).getQuestionID().equals(jsonArrayQuestions.getJSONObject(count).getString("question_id"))){
                                answerModelList.get(nextPosition).setOption_id(Integer.toString(radioID));
                                answerModelList.get(nextPosition).setOption_value("");
                                answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                            }else{
                                AnswerModel answerModel= new AnswerModel();
                                answerModel.setOption_id(Integer.toString(radioID));
                                answerModel.setOption_value("");
                                //answerModel.setSurveyID(survey_id);
                                answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                                answerModelList.add(answerModel);
                            }
                            if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("37")) {
                                q6dResponse = String.valueOf(radioID);
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("39")){
                                q7aResponse = String.valueOf(radioID);
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("41")){
                                q7biResponse = String.valueOf(radioID);
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("42")){
                                q7cResponse = String.valueOf(radioID);
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("43")){
                                q7dResponse = String.valueOf(radioID);
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("44")){
                                q7eiResponse = String.valueOf(radioID);
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("45")){
                                q7fiResponse = String.valueOf(radioID);
                            } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("48")) {
                                if (radioID == 2) {
                                    showPopupForTerminateDynamic("0", radioGroup, "Household not eligible for premium listings", "Non eligible premium listing");
                                    flag = false;
                                    return;
                                }
                            }
//                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("26")){
//                               editFieldValues2=String.valueOf(radioID);
//                            }


                            if(radioGroup.getVisibility()==View.VISIBLE) {
                                if (jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1") && radioID == 0) {
                                    /*if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("53")) {
                                        String selectedOptionsSpinner = sharedPrefHelper.getString("CWE_Status", "");
                                        if (selectedOptionsSpinner.equals("1")) {
                                            flag=true;
                                        }else{
                                            flag=false;
                                            break;
                                        }
                                    }else */
                                    if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("82")) {
                                        String selectedOptions = sharedPrefHelper.getString("type_of_mobile", "");
                                        if (selectedOptions.contains("1") || selectedOptions.contains("3")) {
                                            flag = false;
                                            break;
                                        }
                                    } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("83")) {
                                        String type_of_mobile = sharedPrefHelper.getString("type_of_mobile", "");
                                        if (type_of_mobile.equals("4")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("114") && !sharedPrefHelper.getString("rq3e_selected", "").contains("1")) {
                                        flag = true;
                                    } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("115") && !sharedPrefHelper.getString("DTH_Status", "0").equals("2")) {
                                        flag = true;
                                    } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("130") && !sharedPrefHelper.getString("rq1a_selected", "0").equals("2")) {
                                        flag = true;
                                    } else {
                                        if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("15")) {
                                            if (radioGroup.getVisibility() == View.VISIBLE) {
                                                flag = false;
                                                break;
                                            }
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("116")) {
                                    int educationValue = mapEducation.get(sharedPrefHelper.getInt("heigest_cwe_education", 0));
                                    if (educationValue > radioID) {
                                        flag = false;
                                        showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                                        break;
                                    }
                                    q116 = String.valueOf(radioID);
                                }
                            }
                            if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("36") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                panelPart = ""+radioID;
                            } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("69") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                panelPart = ""+radioID;
                            }
                            nextPosition++;
                            count++;
                        }
                        else if (childView instanceof Spinner) {
                            Spinner spinner = (Spinner) childView;

                                /*JSONArray jsonArrayOptions=jsonArrayQuestions.getJSONObject(count).getJSONArray("question_options");
                                for (int j = 0; j <jsonArrayOptions.length(); j++) {

                                }*/
                            //String spinnerID=Long.toString(spinner.getSelectedItemId());
                            long spinnerID=spinner.getSelectedItemId();
                            String questionID=jsonArrayQuestions.getJSONObject(count).getString("question_id");
                            if(questionID.equals("51")) {
                                occupation_id=(int)spinner.getSelectedItemId();
                            }
                            JSONArray jsonArrayOptions = jsonArrayQuestions.getJSONObject(count).getJSONArray("question_options");

                            for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                String spinnerOptionOptionValue = jsonObjectOptionValues.getString("option_value");
                                if(spinnerOptionOptionValue.equals(spinner.getSelectedItem())){
                                    spinnerID=Long.parseLong(jsonObjectOptionValues.getString("option_id"));
                                    break;
                                }
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("50")){
                                Map<Integer, String> treeMapLang = new TreeMap<>(languageHashMap);
                                int spnposP=1;
                                int position=1;
                                if(spinnerID!=0){
                                    for (Map.Entry<Integer, String> entry : treeMapLang.entrySet()) {
                                            /*if (spnposP==spinnerID) {
                                                spinnerID=entry.getKey();
                                                break;
                                            }*/
                                        if (entry.getValue().equals(spinner.getSelectedItem())) {
                                            spinnerID=entry.getKey();
                                            break;
                                        }
                                        //spnposP++;
                                    }
                                }
                                q79 = String.valueOf(spinnerID);
                            }
                            if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("80")) {
                                q80 = String.valueOf(spinnerID);
                            }

                            if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("71")) {
                                q7ai2Response = String.valueOf(spinnerID);
                            }

                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("75")){
                                sharedPrefHelper.setString("tenement_type",""+spinnerID);
                            }/*else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("84")){
                                    sharedPrefHelper.setString("last_time_access_internet",""+spinnerID);
                                }*/
                            else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("50")){
                                //String currentWorkingStatus=Long.toString(spinner.getSelectedItemId());
                                String currentWorkingStatus=Long.toString(spinnerID);
                                //if currentWorkingStatus=3 or 4 or 6 or 7 then auto populate the occupation spinner option 'Not Applicable'
                                sharedPrefHelper.setString("currentWorkingStatus", currentWorkingStatus);
                            }
                            if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                                if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("100")) {
                                    answerModelList.get(nextPosition).setOption_value(spinner.getSelectedItem().toString());
                                } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("71")) {
                                    Object selectedItem = spinner.getSelectedItem();
                                    if (selectedItem != null) {
                                        if (selectedItem.toString().trim().equals("Select Option")) {
                                            answerModelList.get(nextPosition).setOption_value("");
                                        } else {
                                            answerModelList.get(nextPosition).setOption_value(selectedItem.toString().trim());
                                        }
                                    }
                                } else{
                                    answerModelList.get(nextPosition).setOption_value("");
                                }
                                answerModelList.get(nextPosition).setOption_id(Long.toString(spinnerID));
                                answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                            }else{
                                AnswerModel answerModel= new AnswerModel();
                                answerModel.setOption_id(Long.toString(spinnerID));
                                if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("100")){
                                    answerModel.setOption_value(spinner.getSelectedItem().toString());
                                } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("71")) {
                                    Object selectedItem = spinner.getSelectedItem();
                                    if (selectedItem != null) {
                                        if (spinner.getSelectedItem().toString().trim().equals("Select Option")) {
                                            answerModel.setOption_value("");
                                        } else {
                                            answerModel.setOption_value(spinner.getSelectedItem().toString().trim());
                                        }
//                                        answerModelList.get(count).setOption_value(selectedItem.toString().trim());
                                    }
                                }
                                else{
                                    answerModel.setOption_value("");
                                }

                                //answerModel.setSurveyID(survey_id);
                                answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                                answerModelList.add(answerModel);
                            }

                            if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("49")) {
                                String selectedOptionsSpinner = sharedPrefHelper.getString("CWE_Status", "");
                                if (selectedOptionsSpinner.equals("1")) {

                                } else {
                                    String highest_education_of_HOUSEHOLD = sharedPrefHelper.getString("highest_education_of_HOUSEHOLD", "");
                                    String highest_education_of_MEMBER = Long.toString(spinnerID);
                                    if (!highest_education_of_HOUSEHOLD.equals(highest_education_of_MEMBER)) {
                                        showPopupForCWEEducationNotMatched2("CWE member education not matched with NCCS highest eduction of CWE.");
                                        flag = false;
                                        break;
                                    }
                                }
                            }
                            //Amit

                            if(jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1")
                                    && spinner.getSelectedItemId()==0){
                                if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("87")) {
                                    //if (!sharedPrefHelper.getString("sixDigitCode","").equals("")) {
                                    flag = true;
                                        /*}else {
                                            flag = false;
                                            break;
                                        }*/
                                }
                                else {
                                    if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("49")
                                            || jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("50")
                                            || jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("51")
                                            || jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("52")) {
                                        String selectedOptionsSpinner = sharedPrefHelper.getString("CWE_Status", "");
                                        if (selectedOptionsSpinner.equals("1")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("72")) {
                                        String stayWith = sharedPrefHelper.getString("stayWith", "");
                                        if (!stayWith.equals("1")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("73")) {
                                        String stayWith = sharedPrefHelper.getString("stayWith", "");
                                        if (!stayWith.equals("2")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("75")) {
                                        String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                                        if (!town_village_class.equalsIgnoreCase("Urban")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("84")) {
                                        int internetUse=0;
                                        Gson gson = new Gson();
                                        java.lang.reflect.Type type = new TypeToken<HashMap<String, String>>(){}.getType();
                                        HashMap<Integer, String> testHashMap2 = gson.fromJson(sharedPrefHelper.getString("internetUse",""), type);
                                        ///JSONObject obj=new JSONObject(sharedPrefHelper.setString("householdMember","objMember.toString()"););
                                        if (testHashMap2!=null) {
                                            Map<Integer, String> treeMapName = new TreeMap<>(testHashMap2);

                                            for (Map.Entry<Integer, String> entry : treeMapName.entrySet()) {
                                                if (entry.getValue().equals("1")) {
                                                    internetUse = 1;
                                                    break;
                                                }else if(entry.getValue().equals("2")){
                                                    internetUse = 2;
                                                }//
                                            }
                                        }
                                        if (internetUse==2) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                        /*else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("84")) {
                                            String accessInternetOnMobile = sharedPrefHelper.getString("2100f_radio_ids", "");
                                            if (accessInternetOnMobile.equals("2")||accessInternetOnMobile.equals("9")) {
                                                flag = true;
                                            } else {
                                                flag = false;
                                                break;
                                            }
                                        }*/
                                    else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("85")) {
                                        String lastTimeAccessInternet = sharedPrefHelper.getString("last_time_access_internet", "");
                                        if (lastTimeAccessInternet.equals("9") || lastTimeAccessInternet.equals("8")) {
                                            flag = true;
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                    else {
                                        if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("71")) {
                                            int a = spinner.getVisibility();
                                            if (spinner.getVisibility()==View.VISIBLE) {
                                                flag = false;
                                                break;
                                            }
                                        } else {
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("77")){
                                int TvWorkingCondition=Integer.parseInt(sharedPrefHelper.getString("TvWorkingCondition", ""));
                                String spinnerIds=Long.toString(spinner.getSelectedItemId());
                                if (spinner.getSelectedItemId()<TvWorkingCondition && spinner.getSelectedItemId()<5){
                                    flag=false;
                                    showPopupForError("No of rooms can't be less then no. of TV");
                                    break;
                                }else{
                                    flag=true;
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("455")){
                                sharedPrefHelper.setString("CWE_Living_status", ""+spinnerID);
                            }
                            nextPosition++;
                            count++;
                        }
                        else if(childView instanceof TableLayout){
                            TableLayout tableLayout = (TableLayout) childView;
                            String selectedOptions="";
                            for (int k = 0; k < tableLayout.getChildCount(); k++) {
                                //final View childViewTable = tableLayout.getChildAt(k);
                                final TableRow row = (TableRow) tableLayout.getChildAt(k);
                                CheckBox checkBox = (CheckBox) row.getChildAt(0);
                                if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("49")){
                                    if (checkBox.isChecked()) {
                                        jsonArray.put(checkBox.getText().toString().trim());
                                        jsonObject.put("check_box", jsonArray);
                                        if(selectedOptions.equals("")){
                                            languageHashMap.clear();
                                            selectedOptions=Integer.toString(checkBox.getId());
                                        }else{
                                            selectedOptions=selectedOptions+","+Integer.toString(checkBox.getId());
                                        }
                                        languageHashMap.put(checkBox.getId(),checkBox.getText().toString().trim());
                                    }
                                }else{
                                    if (checkBox.isChecked()) {
                                        jsonArray.put(checkBox.getText().toString().trim());
                                        jsonObject.put("check_box", jsonArray);
                                        if(selectedOptions.equals("")){
                                            selectedOptions=Integer.toString(checkBox.getId());
                                        }else{
                                            selectedOptions=selectedOptions+","+Integer.toString(checkBox.getId());
                                        }
                                    }
                                }
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("33")){
//                                if(selectedOptions.contains("6"))
                                if(selectedOptions.contains("10") && selectedOptions.contains("6"))
                                    if (!selectedOptions.contains("4")) {
                                        if (!sharedPrefHelper.getString("colorTvConfirmation", "").equals("ok")) {
                                            showPopupForError2(selectedOptions);
                                            flag = false;
                                            break;
                                        } else {
                                            sharedPrefHelper.setString("colorTvConfirmation", "");
                                        }
                                    } else if (!selectedOptions.contains("7")) {
                                        showPopupForError3("Are you sure this house does not have the Ceiling Fan?");
                                        flag = false;
                                        break;
                                    } else if (!selectedOptions.contains("8")) {
                                        showPopupForError3("Are you sure this house does not have the Gas Stove/PNG Stove?");
                                        flag = false;
                                        break;
                                    } else {
                                        sharedPrefHelper.setString("selectedDurables",selectedOptions);
                                    }
                                else {
                                    if (selectedOptions.contains("10")) {
                                        showPopupForTerminateForTV("Durables", "No Electricity ", "Electricity ");
                                    } else {
//                                        showPopupForTerminateForTV("Durables", "No Four Wheeler", "Four Wheeler");
                                        showPopupForTerminateForTV2("Durables", "No Four Wheeler", "Kindly confirm the availability of four wheeler");
                                    }
                                    flag = false;
                                    break;
                                }
                                //setTerminattion("Durables");
                            } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("37")) {
                                q6dResponse = selectedOptions;
                            } else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("35")) {
                                String selectedDurables = sharedPrefHelper.getString("selectedDurables","");
                                boolean containsValidOne = selectedOptions.matches(".*\\b1\\b.*") || selectedDurables.matches(".*\\b1\\b.*");
//                                if (!selectedOptions.contains("1") && !selectedDurables.contains("1")) {
                                if (!containsValidOne && !selectedCity.equalsIgnoreCase("BANGALORE") ) {
//                                if (!containsValidOne) {
                                    showPopupForTerminateForTV("Durables", "No AC / Air cooler", "AC / Air cooler");
                                    flag = false;
                                    break;
                                } else if (!selectedOptions.contains("2") && !selectedDurables.contains("5")) {
                                    showPopupForTerminateForTV("Durables", "No PC/Laptop/Tablet", "PC/Laptop/Tablet");
                                    flag = false;
                                    break;
                                } else if (!selectedOptions.contains("3")) {
                                    showPopupForTerminateForTV("Durables", "No Microwave","Microwave");
                                    flag = false;
                                    break;
                                }
                            } else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("44")) {
                                if ((selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3")) && (selectedOptions.contains("6"))){
                                    showPopupForError("You can't choose no use internet with other options");
                                    flag = false;
                                    break;
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("69")){//30-01-2021
                                String[] arrOfStr = selectedOptions.split("," );
                                for (String element : arrOfStr) {
                                    if (element.equals("99")) {
                                        if(arrOfStr.length>1){
                                            showPopupForError("If you choose 'None' option then you are not allow to choose any other options.");
                                            flag = false;
                                            break;
                                        }
                                    }
                                }
                                    /*if (selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3") || selectedOptions.contains("4") || selectedOptions.contains("5") || selectedOptions.contains("6") || selectedOptions.contains("7") || selectedOptions.contains("8") || selectedOptions.contains("9") || selectedOptions.contains("10") || selectedOptions.contains("11")){
                                        if (selectedOptions.contains("99")){
                                            showPopupForError("if you choose 'None' option then you are not allow to choose any other options.");
                                            flag = false;
                                        }
                                    }else if(selectedOptions.contains("99")){
                                        if(selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3") || selectedOptions.contains("4") || selectedOptions.contains("5") || selectedOptions.contains("6") || selectedOptions.contains("7") || selectedOptions.contains("8") || selectedOptions.contains("9") || selectedOptions.contains("10") || selectedOptions.contains("11")){
                                            showPopupForError("if you choose 'None' option then you are not allow to choose any other options.");
                                            flag = false;
                                        }
                                    }*/
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("70")){//30-01-2021
                                if (selectedOptions.contains("1") || selectedOptions.contains("2")){
                                    if (selectedOptions.contains("3")){
                                        showPopupForError("if you choose 'None' option then you are not allow to choose any other options.");
                                        flag = false;
                                        break;
                                    }
                                }else if(selectedOptions.contains("3")){
                                    if(selectedOptions.contains("1") || selectedOptions.contains("2")){
                                        showPopupForError("if you choose 'None' option then you are not allow to choose any other options.");
                                        flag = false;
                                        break;
                                    }
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("49")){
                                sharedPrefHelper.setString("family_language",""+selectedOptions);
                                q78 = selectedOptions;
                            }
                            else if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("81")){
                                sharedPrefHelper.setString("type_of_mobile",""+selectedOptions);
                                if (selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3") || selectedOptions.contains("99")){//01-02-2021
                                    if (selectedOptions.contains("4")){
                                        showPopupForError("if you choose 'Do not have a mobile phone' option then you are not allow to choose any other options.");
                                        flag = false;
                                        break;
                                    }
                                }else if(selectedOptions.contains("4")){
                                    if(selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3") || selectedOptions.contains("99")){
                                        showPopupForError("if you choose 'Do not have a mobile phone' option then you are not allow to choose any other options.");
                                        flag = false;
                                        break;
                                    }
                                }
                            }
                            else if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("113")) {
                                if (selectedOptions.contains("4")){
                                    showPopupForError("You can't continue the survey if selected none");
                                    flag = false;
//                                    break;
                                }
                                else if ((selectedOptions.contains("1") || selectedOptions.contains("2") || selectedOptions.contains("3")) && (selectedOptions.contains("4"))){
                                    showPopupForError("You can't choose none with other options");
                                    flag = false;
                                    break;
                                }else{
                                    sharedPrefHelper.setString("rq3e_selected",""+selectedOptions);
                                }
                            }
                            if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>nextPosition){
                                if (jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("15")) {
                                    if (qAccResponse.equals("1")) {
                                        answerModelList.get(nextPosition).setOption_id(selectedOptions);
                                    }else {
                                        answerModelList.get(nextPosition).setOption_id("");
                                    }
                                } else {
                                    answerModelList.get(nextPosition).setOption_id(selectedOptions);
                                }
                                answerModelList.get(nextPosition).setOption_value("");
                                answerModelList.get(nextPosition).setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModelList.get(nextPosition).setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModelList.get(nextPosition).setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                            }else{
                                AnswerModel answerModel= new AnswerModel();
                                answerModel.setOption_id(selectedOptions);
                                answerModel.setOption_value("");
                                //answerModel.setSurveyID(survey_id);
                                answerModel.setQuestionID(jsonArrayQuestions.getJSONObject(count).getString("question_id"));
                                answerModel.setPre_field(jsonArrayQuestions.getJSONObject(count).getString("pre_field"));
                                answerModel.setField_name(jsonArrayQuestions.getJSONObject(count).getString("field_name"));
                                answerModelList.add(answerModel);
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("validation_id").equals("1") && selectedOptions.equals("") && !jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("70")){
                                if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("55")) {
                                    String selectedOptionss=sharedPrefHelper.getString("selectedDurables","");
                                    String[] arraySelectedOptions = selectedOptionss.split(",");
                                    boolean contains = Arrays.asList(arraySelectedOptions).contains("8");
                                    if(contains){
                                        flag=true;
                                    } else{
                                        flag=false;
                                        break;
                                    }
                                }
                                else{
                                    String qid = jsonArrayQuestions.getJSONObject(count).getString("question_id");
                                    if (qid.equals("15")) {
                                        if (tableLayout.getVisibility()==View.VISIBLE) {
                                            flag=false;
                                            break;
                                        }
                                    } else {
                                        flag=false;
                                        break;
                                    }
                                }
                            }
                            if(jsonArrayQuestions.getJSONObject(count).getString("question_id").equals("70") && selectedOptions.equals("") && tableLayout.getVisibility()==View.VISIBLE) {
                                String town_village_class=sharedPrefHelper.getString("town_village_class","");
                                if(!town_village_class.equalsIgnoreCase("Rural")){
                                    flag=true;
                                }else{
                                    flag=false;
                                    break;
                                }
                            }
                            nextPosition++;
                            count++;
                        }
                        else{
                            childView.getRootView();
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                if(buttonText.equals("Submit")){
                    //Toast.makeText(getApplicationContext(),"Thank you participation",Toast.LENGTH_LONG).show();
                    stopRecording2();
                    if (isServiceRunning(RecordingService.class)) {
//                        sharedPrefHelper.setString("FieldName",fieldName);
//                        sharedPrefHelper.setString("SurveyIdRecording",survey_id);
                        // Service is still running
                        sharedPrefHelper.setString("AudioSavePathInDevice", QuestionAudioSavePathInDevice);
//                        sqliteHelper.updateAudioFileInTable("survey", survey_id, QuestionAudioSavePathInDevice);
                        sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"1",surveyStartTime, sharedPrefHelper.getString("state_id", "0"), sharedPrefHelper.getString("application_type", ""));
                        Intent serviceIntent = new Intent(HouseholdSurveyActivity.this, RecordingService.class);
                        stopService(serviceIntent);

                    }
                    if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || sharedPrefHelper.getString("LAT", "").equals("") || isGPS!=true){
                        buildAlertMessageNoGps();
                        //checkGPSEnable();
                    }
                    else{
                        if(flag==true)
                        {
                            btn_next.setEnabled(false);
                            stopRecording();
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
                                    answerModelTVListTotal,
                                    new TypeToken<ArrayList<AnswerModel>>() {
                                    }.getType());
                            try {
                                JSONArray json_array = new JSONArray(listString);
                                JSONArray json_array_family = new JSONArray(listStringFamily);
                                JSONArray json_array_TV = new JSONArray(listStringTV);
                                JSONObject json_object = new JSONObject();
                                json_object.put("user_id", Encrypted_User_id);
                                json_object.put("survey_id", survey_id);
                                json_object.put("detailed_tc", sharedPrefHelper.getString("block_detailed_tc",""));
                                json_object.put("unique_quota_key", sharedPrefHelper.getString("unique_key",""));
                                json_object.put("app_version", sharedPrefHelper.getString("version", "1.5"));
                                json_object.put("build_version", sharedPrefHelper.getString("build_version", ""));
                                json_object.put("survey_status", "1");//for completed
                                json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                                json_object.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                                json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                                if (AudioSavePathInDevice != null) {
                                    json_object.put("audio_recording", AudioSavePathInDevice);
                                }
                                json_object.put("GPS_latitude_start", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_start", sharedPrefHelper.getString("LONG", ""));
                                if (!q116.equals("")) {
                                    json_object.put("q116", q116);
                                }
                                if (!q78.equals("")) {
                                    json_object.put("q78", q78);
                                }
                                if (!q79.equals("")) {
                                    json_object.put("q79", q79);
                                }
                                if (!q80.equals("")) {
                                    json_object.put("q80", q80);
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


                                json_object.put("survey_data", json_array);
                                json_object.put("GPS_latitude_mid", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_mid", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("family_data", json_array_family);
                                json_object.put("tv_data", json_array_TV);
                                DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                                Calendar cal = Calendar.getInstance();
                                sharedPrefHelper.setString("dateTime", dateFormat.format(cal.getTime()));
                                json_object.put("group_relation_date_time", sharedPrefHelper.getString("family_start_time", ""));
                                json_object.put("date_time", sharedPrefHelper.getString("dateTime", ""));
                                json_object.put("GPS_latitude_end", sharedPrefHelper.getString("LAT", ""));
                                json_object.put("GPS_longitude_end", sharedPrefHelper.getString("LONG", ""));
                                json_object.put("device_name", sharedPrefHelper.getString("deviceName", ""));
                                json_object.put("os_version", sharedPrefHelper.getString("deviceOSVersion",""));
                                json_object.put("phase_name", sharedPrefHelper.getString("phase_name",""));
                                if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                    json_object.put("application_type", "2");
                                } else {
                                    json_object.put("application_type", "1");
                                }
                                HHNameTemp = sharedPrefHelper.getString("HH_Name","");
                                if (!sharedPrefHelper.getString("CWE_Name", "").equals("")) {
                                    CWENameTemp = sharedPrefHelper.getString("CWE_Name", "");
                                }else{
                                    CWENameTemp = sharedPrefHelper.getString("name", "");
                                }
                                String address = CWENameTemp+"//n"+HHNameTemp+"//n"+flateNoTemp+","+buildingTemp+"//n"+streetTemp+" "+localityTemp+" "+cityTemp+", "+pincodeTemp;
                                json_object.put("address", address);
                                json_object.put("phase_name", sharedPrefHelper.getString("phase_name",""));
                                Log.e(TAG, "onClick: " + json_object.toString());


                                // for LMOS blank condition
                                /*ArrayList tempArray = new ArrayList();
                                AlertDialogClass.showProgressDialog(context);
                                for (int a=0; a<json_array.length(); a++) {
                                    try {
                                        JSONObject jsonObjecttemp = new JSONObject(json_array.get(a).toString());
                                        if (jsonObjecttemp.optString("question_id").equals("116")) {
                                            tempArray.add("116");
                                        } else if (jsonObjecttemp.optString("question_id").equals("78")) {
                                            tempArray.add("78");
                                        } else if (jsonObjecttemp.optString("question_id").equals("79")) {
                                            tempArray.add("79");
                                        } else if (jsonObjecttemp.optString("question_id").equals("80")) {
                                            tempArray.add("80");
                                        }
                                    } catch (Exception e) {

                                    }
                                }*/
//                                AlertDialogClass.dismissProgressDialog();
                                /*if (tempArray.size()<4) {
                                    Toast.makeText(getApplicationContext(), "Something wrong, Please resubmit survey", Toast.LENGTH_SHORT).show();
                                    return;
                                }*/

                                // time taken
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


                                if (screen_type.equals("survey_list")) {
                                    sqliteHelper.updateSurveyDataInTable2("survey", "survey_id", survey_id, json_object,surveyStartTime,survey_end_time,timeTaken, "", address);
                                    sqliteHelper.updateSkipCount2("cluster", 0, "cluster_no", sharedPrefHelper.getString("cluster_no",""), "Submitted");
                                    if (CommonClass.isInternetOn(context)) {
                                        //get all data from survey table
                                        //sqliteHelper.getAllSurveyDataFromTable(survey_id);
                                /*Gson gson = new Gson();
                                String data = gson.toJson(clusterModel);*/
                                        String data = json_object.toString();
                                        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                        RequestBody body = RequestBody.create(JSON, data);
                                        //send data on server
                                        // Example RequestBody
                                        JSONObject reqJson = new JSONObject();
                                        try {
                                            reqJson.put("SurveyId", survey_id);
                                            reqJson.put("TechId", sharedPrefHelper.getString("interviewer_id", ""));
//                                            reqJson.put("TechId", "F31637");
                                            reqJson.put("Agency", sharedPrefHelper.getString("agency_name",""));
                                            reqJson.put("phase_name", sharedPrefHelper.getString("phase_name",""));

                                            JSONObject addresss = new JSONObject();
                                            addresss.put("Street", Street);
                                            addresss.put("TownCode", sharedPrefHelper.getString("barc_town_code", ""));
                                            addresss.put("TownVillageCode", sharedPrefHelper.getString("Original_Town_Village_Code", ""));
                                            addresss.put("TownClass", sharedPrefHelper.getString("barc_town_code", ""));
                                            addresss.put("SubDistrict", sharedPrefHelper.getString("census_district_name",""));
                                            addresss.put("LocalityArea1", LocalityArea1);
                                            addresss.put("LocalityArea2", LocalityArea2);
                                            addresss.put("LocalityArea3", LocalityArea3);
                                            addresss.put("Pincode", Pincode);
                                            addresss.put("Sub_District", sharedPrefHelper.getString("census_district_name",""));
                                            addresss.put("District", sharedPrefHelper.getString("census_district_name",""));

                                            reqJson.put("Address", addresss);
                                            reqJson.put("SurveyData", json_object);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                        MediaType JSONs = MediaType.parse("application/json; charset=utf-8");
                                        String datas = reqJson.toString();
                                        RequestBody requestBodys = RequestBody.create(
                                                JSONs,
                                                datas
                                        );

                                        if (panelPart.equals("1")) {
                                            callApis(requestBodys, body);
                                        } else {
                                            sendSurveyDataOnServer(body, 0);
                                        }
                                    } else {
//                                        Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                                        sqliteHelper.updateLocalFlag("household_survey", "survey", survey_id, 0);
                                        sqliteHelper.updateClusterTable(sharedPrefHelper.getString("cluster_no", ""));
                                        Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
//                                        startActivity(intentSurveyActivity1);
//                                        finish();
//                                        showQRCode();
                                    }
                                } else {
                                    //sqliteHelper.saveSurveyDataInTable(json_object, survey_id);
                                    //update data in to local DB
                                    sqliteHelper.updateSurveyDataInTable2("survey", "survey_id", survey_id, json_object,surveyStartTime,survey_end_time,timeTaken, "",address);
                                    sqliteHelper.updateSkipCount2("cluster", 0, "cluster_no", sharedPrefHelper.getString("cluster_no",""), "Submitted");
                                    if (CommonClass.isInternetOn(context)) {
                                        //get all data from survey table
                                        //sqliteHelper.getAllSurveyDataFromTable(survey_id);
                                    /*Gson gson = new Gson();
                                    String data = gson.toJson(clusterModel);*/
                                        String data = json_object.toString();
                                        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
                                        RequestBody body = RequestBody.create(JSON, data);
                                        //send data on server


                                        JSONObject reqJson = new JSONObject();
                                        try {
                                            reqJson.put("SurveyId", survey_id);
                                            reqJson.put("TechId", sharedPrefHelper.getString("interviewer_id", ""));
//                                            reqJson.put("TechId", "F31637");
                                            reqJson.put("Agency", sharedPrefHelper.getString("agency_name",""));
                                            reqJson.put("phase_name", sharedPrefHelper.getString("phase_name",""));

                                            JSONObject addresss = new JSONObject();
                                            addresss.put("Street", Street);
                                            addresss.put("TownCode", sharedPrefHelper.getString("barc_town_code", ""));
                                            addresss.put("TownVillageCode", sharedPrefHelper.getString("Original_Town_Village_Code", ""));
                                            addresss.put("TownClass", sharedPrefHelper.getString("barc_town_code", ""));
                                            addresss.put("SubDistrict", sharedPrefHelper.getString("census_district_name",""));
                                            addresss.put("LocalityArea1", LocalityArea1);
                                            addresss.put("LocalityArea2", LocalityArea2);
                                            addresss.put("LocalityArea3", LocalityArea3);
                                            addresss.put("Pincode", Pincode);
                                            addresss.put("Sub_District", sharedPrefHelper.getString("census_district_name",""));
                                            addresss.put("District", sharedPrefHelper.getString("census_district_name",""));

                                            reqJson.put("Address", addresss);
                                            reqJson.put("SurveyData", json_object);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }

                                        MediaType JSONs = MediaType.parse("application/json; charset=utf-8");
                                        String datas = reqJson.toString();
                                        RequestBody requestBodys = RequestBody.create(
                                                JSONs,
                                                datas
                                        );

                                        if (panelPart.equals("1")) {
                                            callApis(requestBodys, body);
                                        } else {
                                            sendSurveyDataOnServer(body, 0);
                                        }
                                    } else {
//                                        Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                                        sqliteHelper.updateLocalFlag("household_survey", "survey", survey_id, 0);
                                        sqliteHelper.updateClusterTable(sharedPrefHelper.getString("cluster_no", ""));
                                        Toast.makeText(context, getResources().getString(R.string.no_internet_data_saved_locally), Toast.LENGTH_SHORT).show();
//                                        startActivity(intentSurveyActivity1);
//                                        finish();
//                                        showQRCode();
                                    }
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                                btn_next.setEnabled(true);
                            }
                        }
                        else {
                            Toast.makeText(context, "Please fill all required correct fields/values", Toast.LENGTH_LONG).show();
                        }
                    }
                }
                else {
                    //back_status=false;
                    checkGPSEnable();
                    if(flag==true && isGPS==true && isGPSClicked!=1){
                        int valueYesCheck=0;
                        if(!checkValue.equals("")){
                            for(int dd=0;dd<answerModelList.size();dd++){
                                if(answerModelList.get(dd).getQuestionID().equals("39")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                                if(answerModelList.get(dd).getQuestionID().equals("72")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                                if(answerModelList.get(dd).getQuestionID().equals("42")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                                if(answerModelList.get(dd).getQuestionID().equals("43")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                                if(answerModelList.get(dd).getQuestionID().equals("73")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                                if(answerModelList.get(dd).getQuestionID().equals("74")){
                                    if(answerModelList.get(dd).getOption_id().equals("1")) {
                                        valueYesCheck++;
                                    }
                                }
                            }
                        }

                        if(!checkValue.equals("")){
//                         if (valueYesCheck >= 4) {
                            sharedPrefHelper.setInt("startPosition", startPosition);
                            endPosition = endPosition + length;
                            if (endScreenPosition < totalScreen - 1) {
                                btn_next.setText("Next");
                                btn_previous.setText("Previous");
                                sharedPrefHelper.setInt("endPosition", endPosition);
                                //save survey data JSON on every next click in DB
                                if (!survey_id.equals("")) {
                                    Gson gson = new Gson();
                                    String listString = gson.toJson(
                                            answerModelList,
                                            new TypeToken<ArrayList<AnswerModel>>() {
                                            }.getType());
                                    try {
                                        JSONArray json_array = new JSONArray(listString);
                                        JSONObject json_object = new JSONObject();
                                        json_object.put("user_id", Encrypted_User_id);
                                        json_object.put("survey_id", survey_id);
                                        json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                                        json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                                        json_object.put("GPS_latitude", sharedPrefHelper.getString("LAT", ""));
                                        json_object.put("GPS_longitude", sharedPrefHelper.getString("LONG", ""));
                                        if (!q116.equals("")) {
                                            json_object.put("q116", q116);
                                        }
                                        if (!q78.equals("")) {
                                            json_object.put("q78", q78);
                                        }
                                        if (!q79.equals("")) {
                                            json_object.put("q79", q79);
                                        }
                                        if (!q80.equals("")) {
                                            json_object.put("q80", q80);
                                        }
                                        json_object.put("survey_data", json_array);
                                        Log.e(TAG, "onClick: " + json_object.toString());

                                        if (screen_type.equals("survey_list")) {
                                            //update data in to local DB
                                            sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                            sqliteHelper.updateLocalFlag("partial", "survey",
                                                    sharedPrefHelper.getString("survey_id", ""), 1);
                                        } else {
                                            if (endScreenPosition == 1) {
                                                if (sqliteHelper.getSurveyIDFromTable(survey_id).equals(survey_id)) {
                                                    //update data in to local DB
                                                    sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                                    sqliteHelper.updateLocalFlag("partial", "survey",
                                                            sharedPrefHelper.getString("survey_id", ""), 1);
                                                } else {
                                                    //save data in to local DB.
                                                    //date-time
                                                    sqliteHelper.saveSurveyDataInTable(json_object, survey_id);
                                                    sqliteHelper.updateLocalFlag("partial", "survey",
                                                            sharedPrefHelper.getString("survey_id", ""), 1);
                                                }
                                            } else {
                                                //update data in to local DB
                                                sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                                sqliteHelper.updateLocalFlag("partial", "survey",
                                                        sharedPrefHelper.getString("survey_id", ""), 1);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            } else {
                                //endPosition = totalQuestions;
                                btn_next.setText("Submit");
                                back_status = false;
                                sharedPrefHelper.setInt("endPosition", totalQuestions);
                            }
                            Log.e(TAG, "Position >>> endPosition >>>" + endPosition + "startPosition >>>" + startPosition + "startPositionBefore >>>" + startPositionBefore);
                            if (endPosition != 0)
                                endPosition = endPosition - 1;
                            if (back_status == true && startScreenPosition < arrayScreenWiseQuestionModel.size()) {
                                arrayScreenWiseQuestionModel.get(startScreenPosition).setscreen_id(screen_id);
                                arrayScreenWiseQuestionModel.get(startScreenPosition).setquestions("" + endPosition);
                            } else {
                                ScreenWiseQuestionModel screenWiseQuestionModel = new ScreenWiseQuestionModel();
                                screenWiseQuestionModel.setscreen_id(screen_id);
                                screenWiseQuestionModel.setquestions("" + endPosition);
                                arrayScreenWiseQuestionModel.add(screenWiseQuestionModel);
                            }
                            startScreenPosition++;
                            endScreenPosition++;
                            //condition for open group-fragment
                            String groupRelationId = null;
                            try {
                                //for(int m=0;m<jsonArrayQuestions.length();m++){
                                //String object=jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-2).toString();
                                if (is_household_tv == 1) {
                                    groupRelationId = jsonArrayQuestions.getJSONObject(0).getString("group_relation_id");
                                } else {
                                    //groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-5).getString("group_relation_id");
                                    groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length() - 1).getString("group_relation_id");
//                                groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-6).getString("group_relation_id");
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            if (groupRelationId != null && !groupRelationId.equalsIgnoreCase("0")) {
                                if (groupRelationId.equalsIgnoreCase("1")) {
                                    btn_next.setEnabled(false);
                                    isBack_disable = true;
                                    familyTotalGroup = Integer.parseInt(editFieldValues);
                                    DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                                    Calendar cal = Calendar.getInstance();
                                    sharedPrefHelper.setString("family_start_time", dateFormat.format(cal.getTime()));
                                    Bundle bundle = new Bundle();
                                    bundle.putInt("editFieldValues", Integer.parseInt(editFieldValues));
                                    bundle.putInt("startScreenPosition", startScreenPosition);
                                    bundle.putInt("endScreenPosition", endScreenPosition);
                                    bundle.putInt("groupRelationId", Integer.parseInt(groupRelationId));
                                    bundle.putInt("questionID", groupQuestionID);
                                    bundle.putString("screen_type", screen_type);
                                    Fragment fragment = new GroupRelationFragment();
                                    fragment.setArguments(bundle);
                                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                                    transaction.replace(R.id.group_relation_fragment, fragment); // fragment container id in first parameter is the  container(Main layout id) of Activity
                                    transaction.addToBackStack(null);  // this will manage backstack
                                    transaction.commit();
                                }
                                if (groupRelationId.equalsIgnoreCase("2")) {
                                    btn_next.setEnabled(false);
                                    Bundle bundle = new Bundle();
                                    tvTotalGroup = Integer.parseInt(editFieldValues2);
                                    bundle.putInt("editFieldValues", Integer.parseInt(editFieldValues2));
                                    bundle.putInt("startScreenPosition", startScreenPosition);
                                    bundle.putInt("endScreenPosition", endScreenPosition);
                                    bundle.putInt("groupRelationId", Integer.parseInt(groupRelationId));
                                    bundle.putInt("questionID", groupQuestionID);
                                    bundle.putString("screen_type", screen_type);
                                    Fragment fragment = new GroupTVFragment();
                                    fragment.setArguments(bundle);
                                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                                    transaction.replace(R.id.group_relation_fragment, fragment); // fragment container id in first parameter is the  container(Main layout id) of Activity
                                    transaction.addToBackStack(null);  // this will manage backstack
                                    transaction.commit();
                                }
                            } else {
                                invalidateOptionsMenu();
                                questionsPopulate();
                            }

                            Log.e(TAG, "onNextClick- " + jsonObject.toString());
//                         }else {
//                             RadioGroup radioGroup=new RadioGroup(context);
//                             showPopupForTerminateDynamic("0", radioGroup, "Fewer than four non-eligible premium listings", "Non eligible premium listing");
//                         }
                        }else {


                            sharedPrefHelper.setInt("startPosition", startPosition);
                            endPosition = endPosition + length;
                            if (endScreenPosition < totalScreen - 1) {
                                btn_next.setText("Next");
                                btn_previous.setText("Previous");
                                sharedPrefHelper.setInt("endPosition", endPosition);
                                //save survey data JSON on every next click in DB
                                if (!survey_id.equals("")) {
                                    Gson gson = new Gson();
                                    String listString = gson.toJson(
                                            answerModelList,
                                            new TypeToken<ArrayList<AnswerModel>>() {
                                            }.getType());
                                    try {
                                        JSONArray json_array = new JSONArray(listString);
                                        JSONObject json_object = new JSONObject();
                                        json_object.put("user_id", Encrypted_User_id);
                                        json_object.put("survey_id", survey_id);
                                        json_object.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                                        json_object.put("census_district_code", sharedPrefHelper.getString("census_district_code", ""));
                                        json_object.put("GPS_latitude", sharedPrefHelper.getString("LAT", ""));
                                        json_object.put("GPS_longitude", sharedPrefHelper.getString("LONG", ""));
                                        if (!q116.equals("")) {
                                            json_object.put("q116", q116);
                                        }
                                        if (!q78.equals("")) {
                                            json_object.put("q78", q78);
                                        }
                                        if (!q79.equals("")) {
                                            json_object.put("q79", q79);
                                        }
                                        if (!q80.equals("")) {
                                            json_object.put("q80", q80);
                                        }
                                        json_object.put("survey_data", json_array);
                                        Log.e(TAG, "onClick: " + json_object.toString());

                                        if (screen_type.equals("survey_list")) {
                                            //update data in to local DB
                                            sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                            sqliteHelper.updateLocalFlag("partial", "survey",
                                                    sharedPrefHelper.getString("survey_id", ""), 1);
                                        } else {
                                            if (endScreenPosition == 1) {
                                                if (sqliteHelper.getSurveyIDFromTable(survey_id).equals(survey_id)) {
                                                    //update data in to local DB
                                                    sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                                    sqliteHelper.updateLocalFlag("partial", "survey",
                                                            sharedPrefHelper.getString("survey_id", ""), 1);
                                                } else {
                                                    //save data in to local DB.
                                                    //date-time
                                                    sqliteHelper.saveSurveyDataInTable(json_object, survey_id);
                                                    sqliteHelper.updateLocalFlag("partial", "survey",
                                                            sharedPrefHelper.getString("survey_id", ""), 1);
                                                }
                                            } else {
                                                //update data in to local DB
                                                sqliteHelper.updateSurveyDataInTable("survey", "survey_id", survey_id, json_object);
                                                sqliteHelper.updateLocalFlag("partial", "survey",
                                                        sharedPrefHelper.getString("survey_id", ""), 1);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            } else {
                                //endPosition = totalQuestions;
                                btn_next.setText("Submit");
                                back_status = false;
                                sharedPrefHelper.setInt("endPosition", totalQuestions);
                            }
                            Log.e(TAG, "Position >>> endPosition >>>" + endPosition + "startPosition >>>" + startPosition + "startPositionBefore >>>" + startPositionBefore);
                            if (endPosition != 0)
                                endPosition = endPosition - 1;
                            if (back_status == true && startScreenPosition < arrayScreenWiseQuestionModel.size()) {
                                arrayScreenWiseQuestionModel.get(startScreenPosition).setscreen_id(screen_id);
                                arrayScreenWiseQuestionModel.get(startScreenPosition).setquestions("" + endPosition);
                            } else {
                                ScreenWiseQuestionModel screenWiseQuestionModel = new ScreenWiseQuestionModel();
                                screenWiseQuestionModel.setscreen_id(screen_id);
                                screenWiseQuestionModel.setquestions("" + endPosition);
                                arrayScreenWiseQuestionModel.add(screenWiseQuestionModel);
                            }
                            startScreenPosition++;
                            endScreenPosition++;
                            //condition for open group-fragment
                            String groupRelationId = null;
                            try {
                                //for(int m=0;m<jsonArrayQuestions.length();m++){
                                //String object=jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-2).toString();
                                if (is_household_tv == 1) {
                                    groupRelationId = jsonArrayQuestions.getJSONObject(0).getString("group_relation_id");
                                } else {
                                    //groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-5).getString("group_relation_id");
                                    groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length() - 1).getString("group_relation_id");
//                                groupRelationId = jsonArrayQuestions.getJSONObject(jsonArrayQuestions.length()-6).getString("group_relation_id");
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            if (groupRelationId != null && !groupRelationId.equalsIgnoreCase("0")) {
                                if (groupRelationId.equalsIgnoreCase("1")) {
                                    btn_next.setEnabled(false);
                                    isBack_disable = true;
                                    familyTotalGroup = Integer.parseInt(editFieldValues);
                                    DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                                    Calendar cal = Calendar.getInstance();
                                    sharedPrefHelper.setString("family_start_time", dateFormat.format(cal.getTime()));
                                    Bundle bundle = new Bundle();
                                    bundle.putInt("editFieldValues", Integer.parseInt(editFieldValues));
                                    bundle.putInt("startScreenPosition", startScreenPosition);
                                    bundle.putInt("endScreenPosition", endScreenPosition);
                                    bundle.putInt("groupRelationId", Integer.parseInt(groupRelationId));
                                    bundle.putInt("questionID", groupQuestionID);
                                    bundle.putString("screen_type", screen_type);
                                    Fragment fragment = new GroupRelationFragment();
                                    fragment.setArguments(bundle);
                                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                                    transaction.replace(R.id.group_relation_fragment, fragment); // fragment container id in first parameter is the  container(Main layout id) of Activity
                                    transaction.addToBackStack(null);  // this will manage backstack
                                    transaction.commit();
                                }
                                if (groupRelationId.equalsIgnoreCase("2")) {
                                    btn_next.setEnabled(false);
                                    Bundle bundle = new Bundle();
                                    tvTotalGroup = Integer.parseInt(editFieldValues2);
                                    bundle.putInt("editFieldValues", Integer.parseInt(editFieldValues2));
                                    bundle.putInt("startScreenPosition", startScreenPosition);
                                    bundle.putInt("endScreenPosition", endScreenPosition);
                                    bundle.putInt("groupRelationId", Integer.parseInt(groupRelationId));
                                    bundle.putInt("questionID", groupQuestionID);
                                    bundle.putString("screen_type", screen_type);
                                    Fragment fragment = new GroupTVFragment();
                                    fragment.setArguments(bundle);
                                    FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                                    transaction.replace(R.id.group_relation_fragment, fragment); // fragment container id in first parameter is the  container(Main layout id) of Activity
                                    transaction.addToBackStack(null);  // this will manage backstack
                                    transaction.commit();
                                }
                            } else {
                                invalidateOptionsMenu();
                                questionsPopulate();
                            }

                            Log.e(TAG, "onNextClick- " + jsonObject.toString());

                        }


                    }
                    else{
                        if(isGPSClicked==1)
                            Toast.makeText(context,"Please click on GPS location button",Toast.LENGTH_LONG).show();
                        else if(isGPS==true)
                            Toast.makeText(context,"Please fill all required correct fields/values",Toast.LENGTH_LONG).show();
                        /*else if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER))
                            buildAlertMessageNoGps();*/
                    }
                }
            }
        });
        btn_previous.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.N)
            @Override
            public void onClick(View view) {
                btn_next.setEnabled(true);
                //String previousButtonText=btn_previous.getText().toString().trim();
                nextButtonClickForBlock = false;
                previousButtonClickForBlock = true;
                btnPrevious();
            }
        });
        btn_stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CommonClass.setPopupForStopSurvey(context);
            }
        });
        /*btn_terminate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });*/
    }

    private void buildAlertMessageNoGps() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Either your GPS disabled or GPS not available, So please enable and wait for some time")
                .setCancelable(false)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(@SuppressWarnings("unused") final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                        //startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                        checkGPSEnable();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                        dialog.cancel();
                       /* //exit form app while choosing 'No'
                        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                        homeIntent.addCategory( Intent.CATEGORY_HOME );
                        homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(homeIntent);
                        finish();*/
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


    private void btnPreviousFragment(){
        startScreenPosition=startScreenPosition-1;
        endScreenPosition=endScreenPosition-1;
        back_status=true;
        if(endScreenPosition<=0){
            Intent intentHom= new Intent(HouseholdSurveyActivity.this, ClusterDetails.class);
            startActivity(intentHom);
            finish();
        }else{
            isGPSClicked=0;
            btn_next.setText("Next");
            startPosition=startPosition-Integer.parseInt(arrayScreenWiseQuestionModel.get(startScreenPosition).getquestions());
            questionsPopulate();
        }
    }
    private void btnPrevious(){
        //if (previousButtonText.equals("Previous")) {
        startScreenPosition = startScreenPosition - 1;
        endScreenPosition = endScreenPosition - 1;
        back_status = true;
        if (endScreenPosition <= 0) {
            Intent intentHom = new Intent(HouseholdSurveyActivity.this, ClusterDetails.class);
            startActivity(intentHom);
            finish();
        } else {
            isGPSClicked = 0;
            btn_next.setText("Next");
            startPosition = startPosition - (endPosition + Integer.parseInt(arrayScreenWiseQuestionModel.get(startScreenPosition).getquestions()));
            invalidateOptionsMenu();
            questionsPopulate();
        }
        /*}else{
            showPopupForTerminateSurvey();
        }*/
    }

    private void callApis(RequestBody surveyBody, RequestBody body) {
        AlertDialogClass.showProgressDialog(context);

        BARC_API api = ApiClient.getClient3().create(BARC_API.class);
        BARC_API api2 = ApiClient.getClient4().create(BARC_API.class);

        // Step 1: Get Token
        api2.getToken().enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        String token = response.body().get("access_token").getAsString();

                        // Step 2: Send survey data
                        api.sendSurveyData("Bearer " + token, surveyBody).enqueue(new Callback<ResponseBody>() {
                            @Override
                            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                AlertDialogClass.dismissProgressDialog();
                                if (response.isSuccessful() && response.body() != null) {
                                    try {
                                        String raw = response.body().string(); // raw string response
                                        Log.e("API", "survey_data raw: " + raw);

                                        JSONObject jsonObject = new JSONObject(raw); // if it's valid JSON object
                                        String success = jsonObject.optString("status");
                                        String message = jsonObject.optString("message");

                                        if ("success".equalsIgnoreCase(success)) {
                                            sendSurveyDataOnServer(body, 1);
                                        } else {
                                            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
                                        }

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            }

                            @Override
                            public void onFailure(Call<ResponseBody> call, Throwable t) {
                                AlertDialogClass.dismissProgressDialog();
                                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });


                    } catch (Exception e) {
                        AlertDialogClass.dismissProgressDialog();
                        e.printStackTrace();
                    }
                } else {
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(context, "Token API failed", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                AlertDialogClass.dismissProgressDialog();
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    private void sendSurveyDataOnServer(RequestBody body, int type) {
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
                        //update id on the bases of survey id
                        sqliteHelper.updateServerId("survey", survey_id, survey_data_monitoring_id);
                        sqliteHelper.updateLocalFlag("household_survey","survey", survey_id, 1);
                        sqliteHelper.updateClusterTable(sharedPrefHelper.getString("cluster_no", ""));

                        /**
                         * this intent commented by nabeel apr 2023
                         */
                        if (type == 1) {
                            new AlertDialog.Builder(context)
                                    .setTitle("Success")
                                    .setMessage("Your Data submitted to IPMS")
                                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                        @Override
                                        public void onClick(DialogInterface dialog, int which) {
                                            Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                                            startActivity(intentSurveyActivity1);
                                            finish();
                                            AlertDialogClass.dismissProgressDialog();
                                        }
                                    })
                                    .show();
                        } else {
                            Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                            startActivity(intentSurveyActivity1);
                            finish();
                            AlertDialogClass.dismissProgressDialog();
                        }
//                        showQRCode();

                        //send audio here
                        /*if(sharedPrefHelper.getBoolean("isRecording", false)==true) {
                            Uri imageUri = Uri.parse(AudioSavePathInDevice);
                            File file = new File(imageUri.getPath());
                            RequestBody fileReqBody = RequestBody.create(MediaType.parse("Image/*"), file);
                            part = MultipartBody.Part.createFormData("audio_name", file.getName(), fileReqBody);
                            Log.e("audio_params-", "audio_params- "
                                    + "\n" + sharedPrefHelper.getString("user_id", "")
                                    + "\n" + survey_id + "\n" + survey_data_monitoring_id + "\n" + part);

                            ApiClient.getClient().create(BARC_API.class).sendAudio(sharedPrefHelper.getString("user_id", ""), survey_id, survey_data_monitoring_id, part).enqueue(new Callback<JsonObject>() {
                                @Override
                                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                                    try {
                                        AlertDialogClass.dismissProgressDialog();
                                        JSONObject jsonObject = new JSONObject(response.body().toString());
                                        Log.e("audio-upload", jsonObject.toString());
                                        String success = jsonObject.optString("success");
                                        String message = jsonObject.optString("message");
                                        String name = jsonObject.optString("name");
                                        String file_status = jsonObject.optString("file_status");
                                        if (success.equalsIgnoreCase("1")) {
                                            Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                                            startActivity(intentSurveyActivity1);
                                            finish();
                                        }

                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                        AlertDialogClass.dismissProgressDialog();
                                        btn_next.setEnabled(true);
                                    }
                                }

                                @Override
                                public void onFailure(Call<JsonObject> call, Throwable t) {
                                    AlertDialogClass.dismissProgressDialog();
                                    btn_next.setEnabled(true);
                                }
                            });
                        }else{
                            AlertDialogClass.dismissProgressDialog();
                            Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                            startActivity(intentSurveyActivity1);
                            finish();
                        }*/
                    } else {
                        AlertDialogClass.dismissProgressDialog();
                        CommonClass.showPopupForNoInternet(context);
                        btn_next.setEnabled(true);
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                //Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
                btn_next.setEnabled(true);
            }
        });
    }

    public String loadJSONFromAsset() {
        String json = null;
        try {
            InputStream is = context.getAssets().open("barc_question_json.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    @SuppressLint({"ResourceAsColor", "ResourceType"})
    public void questionsPopulate(){
        try{
            checkValue="";
            ll_parent.removeAllViews();
            startPositionBefore=startPosition;
            endPosition=0;
            String name="";
            for(int l=startScreenPosition;l<endScreenPosition;l++){
                JSONObject jsonObjectScreen=jsonArrayScreen.getJSONObject(l);
                screen_id=jsonObjectScreen.getString("screen_no");
                sharedPrefHelper.setString("screen_id",screen_id);
                if (screen_id.equals("3")) {
                    if (sharedPrefHelper.getString("application_type", "").equals("pp")) {
                        urlTextView.setVisibility(View.VISIBLE);
                    } else {
                        urlTextView.setVisibility(View.GONE);
                    }
                } else {
                    urlTextView.setVisibility(View.GONE);
                }
                Log.e(TAG, "questionsPopulate>>> "+screen_id);
                jsonArrayQuestions = jsonObjectScreen.getJSONArray("questions");
                for (int i = 0; i < jsonArrayQuestions.length(); i++) {
                    JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(i);
                    String questionID=jsonObjectQuesType.getString("question_id");
                    //if question_type->1 then its Edit Text
                    if (jsonObjectQuesType.getString("question_type").equals("1")) {
                        TextView txtLabel = new TextView(this);
                        txtLabel.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        EditText editText=new EditText(this);
                        editText.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        editText.setTextSize(12);
                        //add edit text for sur-name
                       /*EditText editTextSurname=new EditText(this);
                       editText.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                       editTextSurname.setTextSize(12);
                       editTextSurname.setHint("Please enter surname");
                       editTextSurname.setVisibility(View.GONE);*/
                        //add terminate button below edit text
                        LinearLayout layout2 = new LinearLayout(context);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.gravity = Gravity.RIGHT;
                        params.weight = 1.0f;
                        layout2.setLayoutParams(params);
                        layout2.setOrientation(LinearLayout.HORIZONTAL);
                        //add terminate button below edit text
                        Button buttonTerminate=new Button(this);
                        buttonTerminate.setLayoutParams(params);
                        buttonTerminate.setText("Terminate");
                        buttonTerminate.setTextColor(Color.parseColor("#FFFFFF"));
                        buttonTerminate.setBackgroundResource(R.drawable.btn_terminate_background);
                        buttonTerminate.setAllCaps(false);
                        buttonTerminate.setVisibility(View.GONE);

                        //pre field for screen 1
                        if (jsonObjectQuesType.getString("field_name").equals("mdl_id")) {
                            editText.setText(sharedPrefHelper.getString("mdl_id", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("supervisor_id")) {
                            editText.setText(Encrypted_supervisor_id);
//                            editText.setText(sharedPrefHelper.getString("supervisor_id", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("supervisor_name")) {
                            editText.setText(Encrypted_supervisor_name);
//                            editText.setText(sharedPrefHelper.getString("supervisor_name", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("interviewer_id")) {
                            editText.setText(sharedPrefHelper.getString("interviewer_id", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("interviewer_name")) {
                            sharedPrefHelper.setString("name", sharedPrefHelper.getString("interviewer_name", ""));
                            editText.setText(sharedPrefHelper.getString("interviewer_name", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("current_date")) {
                            editText.setText(sharedPrefHelper.getString("current_date", ""));
                            surveyStartTime = sharedPrefHelper.getString("current_date", "");
//                            if (surveyStartTime.length() >= 8) {
//                                surveyStartTime = surveyStartTime.substring(surveyStartTime.length() - 8);
//                            }
                            Log.d("dfdsfd", surveyStartTime);
                        } else if (jsonObjectQuesType.getString("field_name").equals("current_day")) {
                            editText.setText(sharedPrefHelper.getString("survey_day", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("start_time_of_interview")) {
                            editText.setText(sharedPrefHelper.getString("survey_time", ""));
                        }

                        //pre field for screen 2
                        else if (jsonObjectQuesType.getString("field_name").equals("Census_Village_Town_Name")) {
                            editText.setText(sharedPrefHelper.getString("census_village_town_name", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("State_Name")) {
                            editText.setText(sharedPrefHelper.getString("state_name", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("Census_District_Name")) {
                            editText.setText(sharedPrefHelper.getString("census_district_name", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("Town_Village_Class") || jsonObjectQuesType.getString("field_name").equals("BI_Weighting_town_class")) {
                            editText.setText(sharedPrefHelper.getString("town_village_class", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("BARC_Town_Code")) {
                            editText.setText(sharedPrefHelper.getString("barc_town_code", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("spl_btc")) {
                            editText.setText(sharedPrefHelper.getString("Original_Town_Village_Code", ""));
                            if (sharedPrefHelper.getString("Status_Type", "0").equalsIgnoreCase("Original")) {
                                editText.setText("no value");
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        } else if (jsonObjectQuesType.getString("field_name").equalsIgnoreCase("spl_ctc")) {
                            editText.setText(sharedPrefHelper.getString("census_village_town_code", ""));
                            if (sharedPrefHelper.getString("Status_Type", "0").equalsIgnoreCase("Original")) {
                                editText.setText("no value");
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        } else if (jsonObjectQuesType.getString("field_name").equalsIgnoreCase("spl_priority")) {
                            editText.setText(sharedPrefHelper.getString("SPL_priority", ""));
                            if (sharedPrefHelper.getString("Status_Type", "0").equalsIgnoreCase("Original")) {
                                editText.setText("no value");
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        } else if (jsonObjectQuesType.getString("field_name").equalsIgnoreCase("spl_reason")) {
                            editText.setText(sharedPrefHelper.getString("SPL_reason", ""));
                            if (sharedPrefHelper.getString("Status_Type", "0").equalsIgnoreCase("Original")) {
                                editText.setText("no value");
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        }

                        //pre field for screen 3
                        else if (jsonObjectQuesType.getString("field_name").equals("UA_Component")) {
                            editText.setText(sharedPrefHelper.getString("ua_component", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("UA_Component_code")) {
                            editText.setText(sharedPrefHelper.getString("ua_component_code", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("Census_Village_Town_Code")) {
                            editText.setText(sharedPrefHelper.getString("census_village_town_code", ""));
                        } else if (jsonObjectQuesType.getString("field_name").equals("cluster_no")) {
                            editText.setText(sharedPrefHelper.getString("cluster_no", ""));
                        }//pre field for screen 15
                        if (jsonObjectQuesType.getString("field_name").equals("BI_Weighting_town_class")){
                            editText.setText(sharedPrefHelper.getString("BI_Weighting_town_class", ""));
                        }
                        else if (jsonObjectQuesType.getString("field_name").equals("interview_number")) {
                            editText.setText(survey_id);
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("101")) {
                            editText.setText(sharedPrefHelper.getString("HH_Name",""));
                            editText.setEnabled(false);
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("102")) {
                            editText.setEnabled(false);
                            if (!sharedPrefHelper.getString("CWE_Name", "").equals("")) {
                                editText.setText(sharedPrefHelper.getString("CWE_Name", ""));
                            }else{
                                editText.setText(sharedPrefHelper.getString("name", ""));
                            }
                        }
                        else if(jsonObjectQuesType.getString("question_id").equals("108")){
                            if (editText.getText().toString().trim().equals(""))
                                editText.setEnabled(false);
                            else
                                editText.setEnabled(true);
                        }
                        //pre field if entered first for accompanying
                        else if (questionID.equals("123") && !sharedPrefHelper.getString("isAccompanyingName", "").equals("")){
                            if (sharedPrefHelper.getString("isClusterSame", "").equals(sharedPrefHelper.getString("cluster_no", ""))) {
                                editText.setText(sharedPrefHelper.getString("isAccompanyingName", ""));
                            }
                        }
                        else if (questionID.equals("124") && !sharedPrefHelper.getString("isAccompanyingSurName", "").equals("")){
                            if (sharedPrefHelper.getString("isClusterSame", "").equals(sharedPrefHelper.getString("cluster_no", ""))) {
                                editText.setText(sharedPrefHelper.getString("isAccompanyingSurName", ""));
                            }
                        }
                        if(jsonObjectQuesType.getString("question_input_type").equals("2")){
                            editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
                        }else{
                            editText.setInputType(InputType.TYPE_CLASS_TEXT);
                        }

                        if (jsonObjectQuesType.getString("question_id").equals("30")&& sharedPrefHelper.getString("application_type", "").equals("pp")) {

                        }

                        if (jsonObjectQuesType.getString("question_id").equals("30")&& sharedPrefHelper.getString("application_type", "").equals("pp")){
                            //btn_previous.setEnabled(false);
                            buttonTerminate.setVisibility(View.GONE);
                            buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    showPopupForTerminateSurveyQuestionWise("6", "Ineligible NCCS");
                                }
                            });
                        }else {
                            //  btn_previous.setEnabled(true);
                        }

                        // pre field for some case
                        if (jsonObjectQuesType.getString("question_id").equals("31")){
                            String preFieldValue = sharedPrefHelper.getString("qname", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("19") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                            String preFieldValue = sharedPrefHelper.getString("qname", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("21")) {
                            String preFieldValue = sharedPrefHelper.getString("qage", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("60")) {
                            String preFieldValue = sharedPrefHelper.getString("qemail", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("68")) {
                            String preFieldValue = sharedPrefHelper.getString("qpincode2", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("56")) {
                            String preFieldValue = sharedPrefHelper.getString("qphone_number", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("89")) {
                            String preFieldValue = sharedPrefHelper.getString("qhow_many_tv_set", "");
                            if (!preFieldValue.isEmpty()) {
                                editText.setText(preFieldValue);
//                                editText.setEnabled(false);
                            }
                        }


                        if(jsonObjectQuesType.getString("question_id").equals("79") || jsonObjectQuesType.getString("question_id").equals("80") ||
                                jsonObjectQuesType.getString("question_id").equals("81") || jsonObjectQuesType.getString("question_id").equals("82") ||
                                jsonObjectQuesType.getString("question_id").equals("83") || jsonObjectQuesType.getString("question_id").equals("84") ||
                                jsonObjectQuesType.getString("question_id").equals("85") || jsonObjectQuesType.getString("question_id").equals("86") ||
                                jsonObjectQuesType.getString("question_id").equals("87") || jsonObjectQuesType.getString("question_id").equals("88")){
//                            if (!qAccResponse.equals("1")) {
                            txtLabel.setVisibility(View.GONE);
                            editText.setVisibility(View.GONE);
                            if (qAcc1Response.contains("1") && (jsonObjectQuesType.getString("question_id").equals("79") || jsonObjectQuesType.getString("question_id").equals("80"))) {
                                if (qAccResponse.equals("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    editText.setVisibility(View.VISIBLE);
                                }
                            } else if (qAcc1Response.contains("2") && (jsonObjectQuesType.getString("question_id").equals("81") || jsonObjectQuesType.getString("question_id").equals("82"))) {
                                if (qAccResponse.equals("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    editText.setVisibility(View.VISIBLE);
                                }
                            } else if (qAcc1Response.contains("3") && (jsonObjectQuesType.getString("question_id").equals("83") || jsonObjectQuesType.getString("question_id").equals("84"))) {
                                if (qAccResponse.equals("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    editText.setVisibility(View.VISIBLE);
                                }
                            } else if (qAcc1Response.contains("4") && (jsonObjectQuesType.getString("question_id").equals("85") || jsonObjectQuesType.getString("question_id").equals("86"))) {
                                if (qAccResponse.equals("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    editText.setVisibility(View.VISIBLE);
                                }
                            } else if (qAcc1Response.contains("5") && (jsonObjectQuesType.getString("question_id").equals("87") || jsonObjectQuesType.getString("question_id").equals("88"))) {
                                if (qAccResponse.equals("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    editText.setVisibility(View.VISIBLE);
                                }
                            }
//                            }
                        }
                        if(jsonObjectQuesType.getString("question_id").equals("89")){
                            if(!q2aValue.equals("5")){
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        }
                        if(jsonObjectQuesType.getString("question_id").equals("76")){
                            if (!selectedCity.equals("Other")) {
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("77")) {
                            editText.setVisibility(View.GONE);
                            txtLabel.setVisibility(View.GONE);
                        } else if (jsonObjectQuesType.getString("question_id").equals("78")) {
                            if (!q7fiResponse.equals("3")) {
                                editText.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        }


                        if (jsonObjectQuesType.getString("question_id").equals("24")) {
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void afterTextChanged(Editable editable) {
                                    String editTextValue = editText.getText().toString();
                                    if (!editTextValue.equals("")) {
                                        int textValue = Integer.parseInt(editTextValue);
                                        if(textValue==0){
                                            showConfirmationPopupForError("", "Please enter a value greater than 0.");
                                            editText.setText("");
                                        }else {
                                            if (textValue > 20) {
                                                showConfirmationPopupForError("", "Are you sure household members is greater than 20?");
                                            }
                                            sharedPrefHelper.setInt("total_hh_members", textValue);

                                        }
                                    }
                                }
                            });
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("25") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void afterTextChanged(Editable editable) {
                                    String editTextValue = editText.getText().toString();
                                    if (!editTextValue.equals("")) {
                                        int textValue = Integer.parseInt(editTextValue);
                                        if(textValue==0){
                                            showConfirmationPopupForError("", "Please enter a value greater than 0.");
                                            editText.setText("");
                                        }else {
                                            int Q23Val = sharedPrefHelper.getInt("total_hh_members", 0);
                                            if (textValue > Q23Val) {
                                                showConfirmationPopupForError("", "You can not enter more than Total Household members");
                                                editText.setText("");
                                            }
                                        }
                                    }
                                }
                            });
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("89")) {
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void afterTextChanged(Editable editable) {
                                    String editTextValue = editText.getText().toString();
                                    if (!editTextValue.equals("")) {
                                        int textValue = Integer.parseInt(editTextValue);
                                        if (textValue == 0) {
                                            showPopupForTerminateSurveyQuestionWise("8", "No TV");
                                        } else if (textValue > 20) {
                                            Toast.makeText(context, "max tv value is 20", Toast.LENGTH_SHORT).show();
                                            editText.setText(null);
                                        }
                                    }
                                }
                            });
                        }


                        if (jsonObjectQuesType.getString("question_id").equals("46")) {
//                            editText.setHint("Please enter first name");
                            //editTextSurname.setVisibility(View.VISIBLE);
                            int maxLength=50;
                            editText.addTextChangedListener(new LimitTextWatcher(editText, maxLength, new LimitTextWatcher.IF_callback() {
                                @Override
                                public void callback(int left) {
                                    if(left <= 0) {
                                        Toast.makeText(context, "Please enter correct value", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }));
                        }
                        if ((questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")) || questionID.equals("5777") || questionID.equals("36")) {
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                                    int limit=0;
                                    if(editText.getText().toString().trim().length()>0) {
                                        int value = Integer.parseInt(editText.getText().toString().trim());
                                        if (questionID.equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")) {
                                            limit = 12;
                                            if (!editText.getText().toString().trim().equals("")) {
                                                int memberInFamily= Integer.parseInt(editText.getText().toString().trim());
                                                sharedPrefHelper.setInt("memberInFamily", memberInFamily);
                                                if (value > limit) {
                                                    //if family member greater than 12 terminate popup
                                                    Toast.makeText(context, "Household member can't be greater than 12", Toast.LENGTH_SHORT).show();
                                                    showPopupForTerminateSurveyQuestionWise("7", "Ineligible Household Size");
                                                    editText.setText(null);
                                                } else if (value == 0) {
                                                    Toast.makeText(context, "Household member can't be 0", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        } else if (questionID.equals("36")) {
                                            if (!editText.getText().toString().trim().equals("")) {
                                                if (value == 0) {
                                                    showPopupForTerminateSurveyQuestionWise("36", "No Four wheeler for personal use");
                                                    editText.setText(null);
//                                                    Toast.makeText(context, "No. of TV can't be greater then 4", Toast.LENGTH_SHORT).show();
                                                }
                                            }
                                        } else {
                                            limit = 4;
//                                            if (!editText.getText().toString().trim().equals("")) {
//                                                if (value > limit) {
//                                                    showPopupForTerminateSurveyQuestionWise("12", "Ineligible No. of TV");
////                                                    Toast.makeText(context, "No. of TV can't be greater then 4", Toast.LENGTH_SHORT).show();
//                                                }
//                                                else if (value > 4) {
//                                                    openDialogForAgeConfirmation(editText, "Are you sure TV more than 4");
//                                                } else if (value == 0) {
//                                                    Toast.makeText(context, "No. of TV can't be 0", Toast.LENGTH_SHORT).show();
//                                                }
//                                            }
                                        }
                                    }
                                }

                                @Override
                                public void afterTextChanged(Editable editable) {

                                }
                            });
                        }

                        if (jsonObjectQuesType.getString("question_id").equals("888")){
                            //make password as strik
                            editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                            editText.setSingleLine(true);
                            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                            editText.setCustomSelectionActionModeCallback(new ActionMode.Callback() {

                                public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
                                    return false;
                                }

                                public void onDestroyActionMode(ActionMode actionMode) {

                                }
                            });

                            editText.setLongClickable(false);
                            editText.setTextIsSelectable(false);
                            int maxLength=10;
                            editText.addTextChangedListener(new LimitTextWatcher(editText, maxLength, new LimitTextWatcher.IF_callback() {
                                @Override
                                public void callback(int left) {
                                    if(left <= 0) {
                                        Toast.makeText(context, "Please enter correct value", Toast.LENGTH_SHORT).show();
                                    }
                                    if(left==0){
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (childView instanceof TextView) {
                                                TextView textView1 = (TextView) childView;
                                                if (String.valueOf(textView1.getId()).equals("108")) {
                                                    textView1.setEnabled(true);
                                                }
                                            }
                                            else if (childView instanceof EditText) {
                                                EditText editText1 = (EditText) childView;
                                                if (String.valueOf(editText1.getId()).equals("108")) {
                                                    editText1.setEnabled(true);
                                                }
                                            }
                                        }
                                    }
                                }
                            }));

                        }
                        if (jsonObjectQuesType.getString("question_id").equals("108")){
                            int maxLength=10;
                            editText.setCustomSelectionActionModeCallback(new ActionMode.Callback() {

                                public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
                                    return false;
                                }

                                public void onDestroyActionMode(ActionMode actionMode) {
                                }
                            });

                            editText.setLongClickable(false);
                            editText.setTextIsSelectable(false);
                            editText.addTextChangedListener(new LimitTextWatcher(editText, maxLength, new LimitTextWatcher.IF_callback() {
                                @Override
                                public void callback(int left) {
                                    if(left <= 0) {
                                        Toast.makeText(context, "Please enter correct value", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }));
                        }
                        if (jsonObjectQuesType.getString("question_id").equals("90")){
                            int maxLength=10;
                            editText.setCustomSelectionActionModeCallback(new ActionMode.Callback() {

                                public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                                    return false;
                                }

                                public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
                                    return false;
                                }

                                public void onDestroyActionMode(ActionMode actionMode) {
                                }
                            });

                            editText.setLongClickable(false);
                            editText.setTextIsSelectable(false);
                            editText.addTextChangedListener(new LimitTextWatcher(editText, maxLength, new LimitTextWatcher.IF_callback() {
                                @Override
                                public void callback(int left) {
                                    if(left <= 0) {
                                        Toast.makeText(context, "Please enter correct value", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }));
                        }
                        if (jsonObjectQuesType.getString("question_id").equals("32") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                            buttonTerminate.setVisibility(View.GONE);
                            buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    int familyMember=sharedPrefHelper.getInt("memberInFamily", 0);
                                    if(familyMember>0) {
                                        showPopupForTerminateSurveyQuestionWise("7", "Ineligible Household Size");
                                    }else{
                                        Toast.makeText(context,"Please enter family member",Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                        }
                        if (jsonObjectQuesType.getString("question_id").equals("94")){
                            String town_village_class=sharedPrefHelper.getString("town_village_class","");
                            if(!town_village_class.equalsIgnoreCase("Rural")){
                                txtLabel.setVisibility(View.GONE);
                                editText.setVisibility(View.GONE);
                            }
                        }
                        if (jsonObjectQuesType.getString("question_id").equals("93") || jsonObjectQuesType.getString("question_id").equals("95") ){
                            String town_village_class=sharedPrefHelper.getString("town_village_class","");
                            if(!town_village_class.equalsIgnoreCase("Urban")){
                                txtLabel.setVisibility(View.GONE);
                                editText.setVisibility(View.GONE);
                            }
                        }
                        if (questionID.equals("46")) {
//                            txtLabel.setVisibility(View.GONE);
//                            editText.setVisibility(View.GONE);
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void afterTextChanged(Editable editable) {
                                    String etValue = editText.getText().toString().trim();
                                    int billValue = 0;
                                    if (!etValue.equals("")) {
                                        billValue = Integer.parseInt(etValue);
                                    }
                                    selectedCity = selectedCity.trim();
                                    if (selectedCity.equals("Bangalore")) {
                                        if (billValue >= 3500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Chennai")) {
                                        if (billValue >= 3500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Delhi(Faridabad, Noida, Ghaziabad, Gurgaon)")) {
                                        if (billValue >= 3500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Hyderabad")) {
                                        if (billValue >= 3500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Kolkata")) {
                                        if (billValue >= 3500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Mumbai(Thane, Navi Mumbai, Vasai - Virar)")) {
                                        if (billValue >= 4500) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("Yes")) { // Check if text is "Yes"
                                                                    q7g1Response = "1";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                        for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                            View radioButtonView = radioGroup1.getChildAt(j);
                                                            if (radioButtonView instanceof RadioButton) {
                                                                RadioButton radioButton = (RadioButton) radioButtonView;
                                                                if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                    q7g1Response = "2";
                                                                    radioButton.setChecked(true); // Select "Yes"
                                                                    break; // Stop checking further once found
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else if (selectedCity.equals("Other")) {
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (childView instanceof RadioGroup) {
                                                RadioGroup radioGroup1 = (RadioGroup) childView;
                                                if (String.valueOf(radioGroup1.getId()).equals("47")) { // Ensure the correct RadioGroup ID
                                                    for (int j = 0; j < radioGroup1.getChildCount(); j++) {
                                                        View radioButtonView = radioGroup1.getChildAt(j);
                                                        if (radioButtonView instanceof RadioButton) {
                                                            RadioButton radioButton = (RadioButton) radioButtonView;
                                                            if (radioButton.getText().toString().equalsIgnoreCase("No")) { // Check if text is "Yes"
                                                                q7g1Response = "2";
                                                                radioButton.setChecked(true); // Select "Yes"
                                                                break; // Stop checking further once found
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            });
                        }
                        if (questionID.equals("35") && sharedPrefHelper.getString("application_type", "").equals("pp")){
                            editText.addTextChangedListener(new TextWatcher() {
                                @Override
                                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                                }

                                @Override
                                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                                    int limit=6;
                                    if(editText.getText().toString().trim().length()>0) {
                                        int value = Integer.parseInt(editText.getText().toString().trim());
                                        if (!editText.getText().toString().trim().equals("")) {
                                            if (String.valueOf(value).length() > limit) {
                                                Toast.makeText(context, "Pincode can't be greater than 6", Toast.LENGTH_SHORT).show();
                                            } else if (value == 0) {
                                                Toast.makeText(context, "Pincode can't start from 0", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                        //}
                                    }
                                }

                                @Override
                                public void afterTextChanged(Editable editable) {

                                }
                            });
                        }
                       /*if (questionID.equals("109")){
                           int maxLength=10;
                           editText.addTextChangedListener(new LimitTextWatcher(editText, maxLength, new LimitTextWatcher.IF_callback() {
                               @Override
                               public void callback(int left) {
                                   if(left <= 0) {
                                       Toast.makeText(context, "Please enter correct value of Landline no.", Toast.LENGTH_SHORT).show();
                                   }
                               }
                           }));
                       }*/
                        if (questionID.equals("90")){
                            String pp_number=sharedPrefHelper.getString("pp_number", "");
                            if (pp_number.equals("2")){
                                txtLabel.setVisibility(View.GONE);
                                editText.setVisibility(View.GONE);
                            }
                        }
                        else if (questionID.equals("123") || questionID.equals("124")){
                            String isAccompanying=sharedPrefHelper.getString("isAccompanying", "");
                            if (!isAccompanying.equals("1")){
                                txtLabel.setVisibility(View.GONE);
                                editText.setVisibility(View.GONE);
                            }
                        }
                        editText.setFilters(new InputFilter[] {new InputFilter.LengthFilter(Integer.parseInt(jsonObjectQuesType.getString("max_limit")))});
                        if(jsonObjectQuesType.getString("pre_field").equals("1")){
                            if(jsonObjectQuesType.getString("question_id").equals("13") && sharedPrefHelper.getString("isReplacementTown","0").equals("1")){
                                editText.setEnabled(true);
                            }else
                                editText.setEnabled(false);
                        }
                        if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>startPosition){
                            editText.setText(answerModelList.get(startPosition).getOption_value());
                        }
                        if (jsonObjectQuesType.getString("field_name").equals("nccs_hh")) {
                            editText.setText(sharedPrefHelper.getString("status_nccs_hh", ""));
                        }
                        else if (jsonObjectQuesType.getString("field_name").equals("nccs_matrix")) {
                            //editText.setText(sharedPrefHelper.getString("nccs_matrix", ""));
                            //String status=sqliteHelper.getNCCMatrix2(answerModelList.get(startPosition-2).getOption_id(),answerModelList.get(startPosition-1).getOption_id(),sharedPrefHelper.getString("nccs_matrix", ""));
                            String status="";
                            try {
                                status=sqliteHelper.getNCCMatrix2(answerModelList.get(startPosition-2).getOption_id(),answerModelList.get(startPosition-1).getOption_id());
                            }catch(Exception e){
                                Log.d("status crash", ""+e);
                            }
//                            String status=sqliteHelper.getNCCMatrix2(answerModelList.get(startPosition-2).getOption_id(),answerModelList.get(startPosition-1).getOption_id());
                            //sharedPrefHelper.setString("nccs_matrix", "A");
                            //String status=sharedPrefHelper.getString("nccs_matrix", "");
                            if(!status.equals(""))
                                editText.setText(status);
                            sharedPrefHelper.setString("status_nccs_hh", status);
                           /*else
                               setTerminattion("NCCS Calculator");*/
                        }
                        String description=jsonObjectQuesType.getString("question_name");
                        //description=description.replaceAll("$name",sharedPrefHelper.getString("name","Ram"));
                        description=description.replaceAll("\\$name",sharedPrefHelper.getString("name","")+" "+sharedPrefHelper.getString("surname", ""));
                        txtLabel.setText(description);
                        txtLabel.setTypeface(null, Typeface.BOLD);
                        txtLabel.setTextSize(14);
                        if(questionID.equals("122")){
                            editText.setFilters(new InputFilter[] {new InputFilter.LengthFilter(50)});
                            txtLabel.setVisibility(View.GONE);
                            editText.setVisibility(View.GONE);
                            editText.setText("ISEC CWE");
                        }

                        startPosition++;
                        endPosition++;
                        ll_parent.addView(txtLabel);
                        ll_parent.addView(editText);
                        layout2.addView(buttonTerminate);
                        ll_parent.addView(layout2);
                        //ll_parent.addView(buttonTerminate);
                        //onAddEditField(jsonObjectQuesType);
                        if (jsonObjectQuesType.getString("question_id").equals("26") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                            if (nextButtonClickForBlock) {
                                Fragment fragment = new QualifyingCriteriaFragment();
                                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
                                transaction.replace(R.id.group_relation_fragment, fragment); // fragment container id in first parameter is the  container(Main layout id) of Activity
                                transaction.addToBackStack(null);  // this will manage backstack
//                                AlertDialogClass.dismissProgressDialog();
                                transaction.commit();
                            }
                        }
                    }
                    //if question_type->2 then its Radio Button
                    else if (jsonObjectQuesType.getString("question_type").equals("2")) {
                        TextView txtLabel = new TextView(this);
                        txtLabel.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        String description=jsonObjectQuesType.getString("question_name");
                        String nn = sharedPrefHelper.getString("name","Ram");
//                        description=description.replaceAll("$name",sharedPrefHelper.getString("name","Ram")+" "+sharedPrefHelper.getString("surname", ""));
                        description = description.replace(
                                "$name",
                                sharedPrefHelper.getString("name", "Ram") + " " +
                                        sharedPrefHelper.getString("surname", "")
                        );
                        description = description.replace(
                                "$agency",
                                sharedPrefHelper.getString("agency_name","")
                        );

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            txtLabel.setText(Html.fromHtml(description, Html.FROM_HTML_MODE_COMPACT));
                        } else {
                            txtLabel.setText(Html.fromHtml(description));
                        }

                        if ((jsonObjectQuesType.getString("question_id").equals("39") || jsonObjectQuesType.getString("question_id").equals("42")) && sharedPrefHelper.getString("application_type", "").equals("pp")) {
//                            description = description.replace("\\n\\n", "\n\n");
                            txtLabel.setText(description);
                        }
//                        txtLabel.setText(description);
                        txtLabel.setTextSize(14);
                        //add terminate button below edit text
                        LinearLayout layout2 = new LinearLayout(context);
                        layout2.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.gravity = Gravity.RIGHT;
                        params.weight = 1.0f;
                        layout2.setLayoutParams(params);
                        layout2.setOrientation(LinearLayout.HORIZONTAL);
                        //add terminate button below edit text
                        Button buttonTerminate=new Button(this);
                        buttonTerminate.setLayoutParams(params);
                        buttonTerminate.setText("Terminate");
                        buttonTerminate.setTextColor(Color.parseColor("#FFFFFF"));
                        buttonTerminate.setBackgroundResource(R.drawable.btn_terminate_background);
                        buttonTerminate.setAllCaps(false);
                        buttonTerminate.setVisibility(View.GONE);
                        buttonTerminate.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));

                        txtLabel.setTypeface(null, Typeface.BOLD);
                        ll_parent.addView(txtLabel);
                        layout2.addView(buttonTerminate);
                        JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                        RadioGroup radioGroup=new RadioGroup(this);
                        radioGroup.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));

                        if(jsonObjectQuesType.getString("question_id").equals("39")){
                            checkValue="Yes";
                        }
                        //New Code
                        if(answerModelList.size()>startPosition) {
                            if (jsonObjectQuesType.getString("question_id").equals("14")) {
                                qAccResponse = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("38")) {
                                q7Response = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("39")) {
                                q7aResponse = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("40")) {
                                q7ai1Response = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("72")) {
                                q7bResponse = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("73")) {
                                q7eResponse = answerModelList.get(startPosition).getOption_id();
                            } else if (jsonObjectQuesType.getString("question_id").equals("74")) {
                                q7fResponse = answerModelList.get(startPosition).getOption_id();
                            }
//                            else if (jsonObjectQuesType.getString("question_id").equals("26")) {
//                                q2aValue = answerModelList.get(startPosition).getOption_id();
//                            }
                        }



                        if(jsonObjectQuesType.getString("question_id").equals("15")){
                            if (!qAccResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                radioGroup.setVisibility(View.GONE);
                                layout2.setVisibility(View.GONE);
                            }
                        }
                        if(jsonObjectQuesType.getString("question_id").equals("47")){
                            txtLabel.setVisibility(View.GONE);
                            radioGroup.setVisibility(View.GONE);
                            layout2.setVisibility(View.GONE);
                        }


                        if(jsonObjectQuesType.getString("question_id").equals("114") && !sharedPrefHelper.getString("rq3e_selected","").contains("1")){
                            txtLabel.setVisibility(View.GONE);
                            radioGroup.setVisibility(View.GONE);
                            layout2.setVisibility(View.GONE);
                        }
                        else if(jsonObjectQuesType.getString("question_id").equals("115") && !sharedPrefHelper.getString("rq3e_selected","").contains("1")){
                            txtLabel.setVisibility(View.GONE);
                            radioGroup.setVisibility(View.GONE);
                            layout2.setVisibility(View.GONE);
                        }

                        if(jsonObjectQuesType.getString("question_id").equals("130") && !sharedPrefHelper.getString("rq1a_selected","").contains("2")){
                            txtLabel.setVisibility(View.GONE);
                            radioGroup.setVisibility(View.GONE);
                            layout2.setVisibility(View.GONE);
                        }

                        if (jsonObjectQuesType.getString("question_id").equals("40")) {
                            if (!q7aResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                radioGroup.setVisibility(View.GONE);
                                layout2.setVisibility(View.GONE);
                            }
                        }
//                        else if (jsonObjectQuesType.getString("question_id").equals("39") || jsonObjectQuesType.getString("question_id").equals("41") || jsonObjectQuesType.getString("question_id").equals("42") || jsonObjectQuesType.getString("question_id").equals("43") || jsonObjectQuesType.getString("question_id").equals("44")
//                           || jsonObjectQuesType.getString("question_id").equals("45") || jsonObjectQuesType.getString("question_id").equals("47")) {
//                            if (!q7Response.equals("1")) {
////                                txtLabel.setVisibility(View.GONE);
////                                radioGroup.setVisibility(View.GONE);
////                                layout2.setVisibility(View.GONE);
//                            }
//                            if (jsonObjectQuesType.getString("question_id").equals("47")) {
//                                radioGroup.setEnabled(false);
//                                layout2.setEnabled(false);
//                            }
//                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("41")){
                            if (!q7bResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                radioGroup.setVisibility(View.GONE);
                                layout2.setVisibility(View.GONE);
                            }
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("44")){
                            if (!q7eResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                radioGroup.setVisibility(View.GONE);
                                layout2.setVisibility(View.GONE);
                            }
                        }
                        else if (jsonObjectQuesType.getString("question_id").equals("45")){
                            if (!q7fResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                radioGroup.setVisibility(View.GONE);
                                layout2.setVisibility(View.GONE);
                            }
                        }
                        for (int j = 0; j < jsonArrayOptions.length(); j++) {
                            RadioButton radioButton = new RadioButton(this);
                            radioButton.setLayoutParams(new LinearLayout.LayoutParams
                                    (ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                            JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(j);
                            radioButton.setText(jsonObjectOptionValues.getString("option_value"));
                            radioButton.setTextSize(12);
                            String str_id = i + "" + j + "" + jsonObjectOptionValues.getString("option_id");
                            int idd = Integer.parseInt(str_id);
                            radioButton.setId(idd);
                            radioButton.setTag(Integer.parseInt(jsonObjectOptionValues.getString("option_id")) + "^" + Integer.parseInt(jsonObjectOptionValues.getString("is_terminate")));
                            if(jsonObjectQuesType.getString("question_id").equals("21") && jsonObjectOptionValues.getString("option_id").equals(sharedPrefHelper.getString("address_type", "0"))){
                                radioButton.setChecked(true);
                            }

                            if (jsonObjectQuesType.getString("question_id").equals("22")){
                                String preFieldValue = sharedPrefHelper.getString("qgender", "");
                                if (!preFieldValue.isEmpty()) {
                                    if(jsonObjectOptionValues.getString("option_id").equals(preFieldValue)) {
                                        radioButton.setChecked(true);
                                    }
//                                    radioButton.setEnabled(false);
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("30")){
                                String preFieldValue = sharedPrefHelper.getString("qhow_many_bedroom_h", "");
                                if (!preFieldValue.isEmpty()) {
                                    if(jsonObjectOptionValues.getString("option_id").equals(preFieldValue)) {
                                        radioButton.setChecked(true);
                                    }
//                                    radioButton.setEnabled(false);
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("37")){
                                String preFieldValue = sharedPrefHelper.getString("qpurchase_price_car", "");
                                if (!preFieldValue.isEmpty()) {
                                    if(jsonObjectOptionValues.getString("option_id").equals(preFieldValue)) {
                                        radioButton.setChecked(true);
                                    }
//                                    radioButton.setEnabled(false);
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("26")){
                                String preFieldValue = sharedPrefHelper.getString("qhow_many_tv_set", "");
                                if (!preFieldValue.isEmpty()) {
                                    if(jsonObjectOptionValues.getString("option_id").equals(preFieldValue)) {
                                        radioButton.setChecked(true);
                                    }
//                                    radioButton.setEnabled(false);
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("17")){
                                String preFieldValue = sharedPrefHelper.getString("qhousehold_is_located", "");
                                if (!preFieldValue.isEmpty()) {
                                    if(jsonObjectOptionValues.getString("option_id").equals(preFieldValue)) {
                                        radioButton.setChecked(true);
                                    }
//                                    radioButton.setEnabled(false);
                                }
                            }

                            if(jsonObjectQuesType.getString("question_id").equals("38")) {
                                radioButton.setVisibility(View.GONE);
                                if(jsonObjectOptionValues.getString("option_id").equals("2")) {
                                    radioButton.setChecked(true);
                                }
                            }
                            if (jsonObjectQuesType.getString("question_id").equals("40")) {
                                radioButton.setEnabled(false);
                                String city = radioButton.getText().toString().trim();
                                if (city.equals(selectedCity)) {
                                    radioButton.setChecked(true);
                                }
                            }

                            if (jsonObjectQuesType.getString("question_id").equals("47")) {
                                radioButton.setEnabled(false);
                            }
                            if (jsonObjectQuesType.getString("question_id").equals("24")) {
//                                if (jsonObjectOptionValues.getString("option_id").equals("2")) {
//                                    radioButton.setChecked(true);
//                                } else {
//                                    radioButton.setEnabled(false);
//                                }
                            }
                            if (jsonObjectQuesType.getString("question_id").equals("70")) {
                                radioButton.setEnabled(false);
                                if (jsonObjectOptionValues.getString("option_id").equals("1")) {
                                    radioButton.setChecked(true);
                                }
                            }
                            if ((back_status == true || screen_type.equals("survey_list")) && answerModelList.size() > startPosition) {
                                if (answerModelList.get(startPosition).getOption_id().equals(jsonObjectOptionValues.getString("option_id"))) {
                                    if (!jsonObjectQuesType.getString("question_id").equals("48")) {
                                        radioButton.setChecked(true);
                                    }
                                    if (jsonObjectQuesType.getString("question_id").equals("13") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                        sharedPrefHelper.setString("isReplacementTown", jsonObjectOptionValues.getString("option_id"));
                                    } else if (jsonObjectQuesType.getString("question_id").equals("114")) {
                                        sharedPrefHelper.setString("DTH_Status", jsonObjectOptionValues.getString("option_id"));
                                    } else if (jsonObjectQuesType.getString("question_id").equals("104")) {
                                        sharedPrefHelper.setString("isAccompanying", jsonObjectOptionValues.getString("option_id"));
                                    }

//                                    if (jsonObjectQuesType.getString("question_id").equals("26")) {
//                                        if (answerModelList.get(startPosition).getOption_id().equals("2")) {
//                                            sharedPrefHelper.setString("rq1a_selected", "2");
//                                        } else {
//                                            sharedPrefHelper.setString("rq1a_selected", "1");
//                                        }
//                                    }

                                    if (jsonObjectQuesType.getString("question_id").equals("14")) {
                                        qAccResponse = answerModelList.get(startPosition).getOption_id();
                                    } else if (jsonObjectQuesType.getString("question_id").equals("38")) {
                                        q7Response = answerModelList.get(startPosition).getOption_id();
                                    } else if (jsonObjectQuesType.getString("question_id").equals("39")) {
                                        q7aResponse = answerModelList.get(startPosition).getOption_id();
                                    } else if (jsonObjectQuesType.getString("question_id").equals("40")) {
                                        q7ai1Response = answerModelList.get(startPosition).getOption_id();
                                        selectedCity = radioButton.getText().toString();
                                        selectedCity = selectedCity.trim();
                                    }
                                    else if(jsonObjectQuesType.getString("question_id").equals("72")){
                                        q7bResponse=answerModelList.get(startPosition).getOption_id();
                                    }
                                    else if(jsonObjectQuesType.getString("question_id").equals("41")){
                                        q7biResponse=answerModelList.get(startPosition).getOption_id();
                                    }
                                    else if(jsonObjectQuesType.getString("question_id").equals("41")){
                                        q7biResponse=answerModelList.get(startPosition).getOption_id();
                                    }
                                    else if(jsonObjectQuesType.getString("question_id").equals("44")){
                                        q7eiResponse=answerModelList.get(startPosition).getOption_id();
                                    }
                                    else if(jsonObjectQuesType.getString("question_id").equals("45")){
                                        q7fiResponse=answerModelList.get(startPosition).getOption_id();
                                    }
                                }
                                if (jsonObjectQuesType.getString("question_id").equals("23")) {
                                    if (answerModelList.get(startPosition).getOption_id().equals(jsonObjectOptionValues.getString("option_id"))) {
                                        sharedPrefHelper.setString("CWE_Status", jsonObjectOptionValues.getString("option_id"));
                                        if (jsonObjectOptionValues.getString("option_id").equals("1")) {
                                            try {
                                                jsonArrayScreen = jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                                                JSONArray list = new JSONArray();
                                                int len = jsonArrayScreen.length();
                                                if (jsonArrayScreen != null) {
                                                    for (int ii = 0; ii < len; ii++) {
                                                        if (ii != 11 && ii != 12) {
                                                            list.put(jsonArrayScreen.get(ii));
                                                        }
                                                    }
                                                }
                                                if (list.length() >= 23) {
                                                    jsonArrayScreen = list;
                                                }
                                                totalScreen = jsonArrayScreen.length();
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        } else {
                                            try {
                                                //jsonArrayScreen=new JSONArray();
                                                jsonArrayScreen = jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                            totalScreen = jsonArrayScreen.length();
                                        }
                                    }
                                } else if (jsonObjectQuesType.getString("question_id").equals("24")) {
                                    //start recording here
                                    if (answerModelList.get(startPosition).getOption_id().equals(jsonObjectOptionValues.getString("option_id"))) {
//                                        if (jsonObjectOptionValues.getString("option_id").equals("1")) {
//                                            sharedPrefHelper.setBoolean("isRecording", true);
//                                            iv_recording.setVisibility(View.VISIBLE);
//                                            startRecordingAnimation(1);
////                                            startRecording();
//                                        } else {
//                                            iv_recording.setVisibility(View.GONE);
//                                            startRecordingAnimation(2);
//                                            //iv_recording.startAnimation(null);
//                                            sharedPrefHelper.setBoolean("isRecording", false);
//                                            stopRecording();
//                                        }
                                    }
                                } else if (jsonObjectQuesType.getString("question_id").equals("83")) {
                                    String type_of_mobile = sharedPrefHelper.getString("type_of_mobile", "");//01-02-2021
                                    if (answerModelList.get(startPosition).getOption_id().equals(jsonObjectOptionValues.getString("option_id"))) {
                                        //sharedPrefHelper.setString("2100f_radio_ids",jsonObjectOptionValues.getString("option_id"));
                                    }
                                    if (type_of_mobile.equals("4")) {
                                        txtLabel.setVisibility(View.GONE);
                                        radioButton.setVisibility(View.GONE);
                                    }
                                   /*else if(type_of_mobile.equals("4")&&jsonObjectOptionValues.getString("option_id").equals("1")){//01-02-2021
                                       radioButton.setEnabled(false);
                                   }
                                   else if(type_of_mobile.equals("4")&&jsonObjectOptionValues.getString("option_id").equals("2")){
                                       radioButton.setChecked(true);
                                       radioButton.setEnabled(false);
                                   }
                                   else if(type_of_mobile.equals("4")&&jsonObjectOptionValues.getString("option_id").equals("9")){
                                       radioButton.setEnabled(false);
                                   }*/
                                } else if (jsonObjectQuesType.getString("question_id").equals("115")) {
                                    if (!sharedPrefHelper.getString("DTH_Status", "0").equals("2")) {
                                        txtLabel.setVisibility(View.GONE);
                                        radioGroup.setVisibility(View.GONE);
                                        layout2.setVisibility(View.GONE);
                                    }
                                }
                            }
                            if (jsonObjectQuesType.getString("question_id").equals("48")) {
                                boolean con1 = false;
                                boolean con2 = false;
                                boolean con3 = false;
                                boolean con4 = false;
                                boolean con5 = false;
                                boolean con6 = false;
                                boolean con7 = false;
                                boolean con8 = false;
                                if (q7biResponse.equals("3") || q7biResponse.equals("4")) {
                                    con1 = true;
                                }
                                if (q7cResponse.equals("1")) {
                                    con2 = true;
                                }
                                if (q7dResponse.equals("1")) {
                                    con3 = true;
                                }
                                if (q7eiResponse.equals("1") || q7eiResponse.equals("2")) {
                                    con4 = true;
                                }
                                if (q7fiResponse.equals("1") || q7fiResponse.equals("2") || q7fiResponse.equals("4")) {
                                    con5 = true;
                                }
                                if (q7g1Response.equals("1")) {
                                    con6 = true;
                                }
                                if (q6dResponse.contains("2") || q6dResponse.contains("3") || q6dResponse.contains("4") || q6dResponse.contains("5") || q6dResponse.contains("6") || q6dResponse.contains("7") || q6dResponse.contains("8")) {
//                                if (q6dResponse.contains("4") || q6dResponse.contains("5") || q6dResponse.contains("6") || q6dResponse.contains("7") || q6dResponse.contains("8")) {
                                    con7 = true;
                                }
                                if (q7aResponse.equals("1") && (!q7ai2Response.equals("0") && !q7ai2Response.equals("-1"))) {
                                    con8 = true;
                                }
                                int trueCount = 0;
                                if (con1) trueCount++;
                                if (con2) trueCount++;
                                if (con3) trueCount++;
                                if (con4) trueCount++;
                                if (con5) trueCount++;
                                if (con6) trueCount++;
                                if (con7) trueCount++;
                                if (con8) trueCount++;
                                radioButton.setEnabled(false);
                                if (jsonObjectOptionValues.getString("option_id").equals("1")) {
                                    if (trueCount >= 4) {
                                        radioButton.setChecked(true);
                                    }
                                } else {
                                    if (trueCount < 4) {
                                        radioButton.setChecked(true);
                                        showPopupForTerminateDynamic("0", radioGroup, "Household not eligible for premium listings", "Non eligible premium listing");
                                    }
                                }
                            }
                            if (jsonObjectQuesType.getString("question_id").equals("83")) {
                                String type_of_mobile = sharedPrefHelper.getString("type_of_mobile", "");
                                if (type_of_mobile.equals("4")) {
                                    txtLabel.setVisibility(View.GONE);
                                    radioButton.setVisibility(View.GONE);
                                }
                            }
                            if (jsonObjectQuesType.getString("pre_field").equals("1")) {
                                radioButton.setEnabled(false);
                            } else if (jsonObjectQuesType.getString("question_id").equals("76")) {
                                String tenement_type = sharedPrefHelper.getString("tenement_type", "");
                                if (tenement_type.equals("1") && jsonObjectOptionValues.getString("option_id").equals("1")) {
                                    radioButton.setChecked(true);
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("13") && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                String replacementTown = sharedPrefHelper.getString("replacementTown", "");
//                                if (jsonObjectOptionValues.getString("option_id").equals("2")) {
//                                    radioButton.setChecked(true);
//                                }
//                                radioButton.setEnabled(false);
                                if (replacementTown.equals("2")) {
                                    if (sharedPrefHelper.getString("Status_Type", "Original").equalsIgnoreCase("Supplementary")
                                            && jsonObjectOptionValues.getString("option_id").equals("1")) {
                                        radioButton.setChecked(true);
                                    } else if (sharedPrefHelper.getString("Status_Type", "Original").equalsIgnoreCase("Original")
                                            && jsonObjectOptionValues.getString("option_id").equals("2")) {
                                        radioButton.setChecked(true);
                                    } else {
                                        radioButton.setEnabled(false);
                                    }
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("82")) {
                                String type_of_mobile = sharedPrefHelper.getString("type_of_mobile", "");
                                if (type_of_mobile.contains("3") || type_of_mobile.contains("1")) {
                                    txtLabel.setVisibility(View.VISIBLE);
                                    radioButton.setVisibility(View.VISIBLE);
                                } else {
                                    txtLabel.setVisibility(View.GONE);
                                    radioButton.setVisibility(View.GONE);
                                }
                            }
                            /**
                             *
                             //coded for question RQ3f and RQ3g default should be hide
                             //but if we choose option 1 in RQ3e than they should be visible
                             *
                             **/
                            else if (questionID.equals("114")) {
                               /*txtLabel.setVisibility(View.GONE);
                               radioButton.setVisibility(View.GONE);*/
                                buttonTerminate.setVisibility(View.GONE);
                                buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (radioGroup.getCheckedRadioButtonId() == -1) {
                                            Toast.makeText(context, "Please select DTH Connection (Free/Paid)", Toast.LENGTH_LONG).show();
                                        } else {
                                            showPopupForTerminateSurveyQuestionWise("10", "Ineligible DTH Connection (Free/Paid)");
                                        }
                                    }
                                });
                            } else if (questionID.equals("115")) {
                               /*txtLabel.setVisibility(View.GONE);
                               radioButton.setVisibility(View.GONE);*/
                                buttonTerminate.setVisibility(View.GONE);
                                buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (radioGroup.getCheckedRadioButtonId() == -1) {
                                            Toast.makeText(context, "Please select DTH Connection pay per month", Toast.LENGTH_LONG).show();
                                        } else {
                                            showPopupForTerminateSurveyQuestionWise("10", "Ineligible DTH Connection (Free/Paid)");
                                        }
                                    }
                                });
                            } else if (jsonObjectQuesType.get("question_id").equals("116")) {
                                buttonTerminate.setVisibility(View.GONE);
                                buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        if (radioGroup.getCheckedRadioButtonId() == -1) {
                                            Toast.makeText(context, "Please select Highest Education", Toast.LENGTH_LONG).show();
                                        } else {
                                            showPopupForTerminateSurveyQuestionWise("8", "Ineligible Highest Education");
                                        }
                                    }
                                });
                            }
                            if (radioGroup != null) {
                                if (questionID.equals("53")) {
                                    String selectedOptionsSpinner = sharedPrefHelper.getString("CWE_Status", "");
                                    if (selectedOptionsSpinner.equals("2")) {
                                        String CWE_Living_status = sharedPrefHelper.getString("CWE_Living_status", "");
                                        if (CWE_Living_status.equals("4")) {
                                            if (jsonObjectOptionValues.getString("option_id").equals("3")) {
                                                radioGroup.addView(radioButton);
                                                radioButton.setChecked(true);
                                            }
                                        } else {
                                            if (jsonObjectOptionValues.getString("option_id").equals("2")) {
                                                radioGroup.addView(radioButton);
                                                radioButton.setChecked(true);
                                            }
                                        }
                                    } else if (selectedOptionsSpinner.equals("1")) {
                                        if (jsonObjectOptionValues.getString("option_id").equals("1")) {
                                            radioGroup.addView(radioButton);
                                            radioButton.setChecked(true);
                                        }
                                    }
                                    txtLabel.setVisibility(View.GONE);
                                    radioButton.setVisibility(View.GONE);
                                } else {
                                    radioGroup.addView(radioButton);
                                }
                            }
                        }



                        startPosition++;
                        endPosition++;
                        ll_parent.addView(radioGroup);
                        ll_parent.addView(layout2);
                        //ll_parent.addView(buttonTerminate);
                        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener()
                        {
                            @Override
                            public void onCheckedChanged(RadioGroup group, int checkedId) {
                                if (checkedId == -1) {

                                    return;
                                }
//                                if (!questionID.equals("1")) {
                                RadioButton rb=(RadioButton)findViewById(checkedId);
                                String radioButtonText=rb.getText().toString().trim();
                                String rbTag=rb.getTag().toString();
                                int sepPos = rbTag.indexOf("^");
                                String id=rbTag.substring(sepPos+1);
                                int sepPosID = rbTag.indexOf("^");
                                String radioID = rbTag.substring(0, sepPosID);
                                String iddd=String.valueOf(rb.getId());

//                                    if(radioID.equals("11111111")){
//                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
//                                            final View childView = ll_parent.getChildAt(i);
//
//                                            if (childView instanceof RadioGroup) {
//                                                RadioGroup radioGroup1 = (RadioGroup) childView;
//
//                                                    for (int j = 0; j < radioGroup1.getChildCount(); j++) {
//                                                        View radioButtonView = radioGroup1.getChildAt(j);
//
//                                                        if (radioButtonView instanceof RadioButton) {
//                                                            RadioButton radioButton = (RadioButton) radioButtonView;
//                                                            String rbTag1=radioButton.getTag().toString();
//                                                            int sepPos1 = rbTag1.indexOf("^");
//                                                            String id1=rbTag1.substring(sepPos1+1);
//                                                            int sepPosID1 = rbTag1.indexOf("^");
//                                                            String radioID1 = rbTag1.substring(0, sepPosID1);
//
//                                                            if (radioID1.equals("0")) {
//                                                                radioButton.setVisibility(View.VISIBLE);
//                                                            }else if(radioID1.equals("1")){
//                                                                radioButton.setVisibility(View.VISIBLE);
//
//                                                            }
//                                                            else if(radioID1.equals("2")){
//                                                                radioButton.setVisibility(View.VISIBLE);
//
//                                                            }
//                                                            else if(radioID1.equals("3")){
//                                                                radioButton.setVisibility(View.VISIBLE);
//
//                                                            }
//                                                            else if(radioID1.equals("4")){
//                                                                radioButton.setVisibility(View.VISIBLE);
//
//                                                            }
//                                                        }
//                                                    }
//
//                                            }
//                                        }
//
//
//                                    }

                                int groupID=group.getId();
                                if (groupID==14) {
                                    if (rb.isChecked()){
                                        if (radioID.equals("1")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("15")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                    if (qAcc1Response.contains("1") && (String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("2") && (String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("3") && (String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("4") && (String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("5") && (String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("15")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof TableLayout) {
                                                    TableLayout radioGroup1 = (TableLayout) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("15")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView1 = (EditText) childView;
                                                    if (qAcc1Response.contains("1") && (String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("2") && (String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("3") && (String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("4") && (String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (qAcc1Response.contains("5") && (String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88"))) {
                                                        txtLabel.setVisibility(View.VISIBLE);
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    int ll = textView1.getId();
                                                    if (String.valueOf(textView1.getId()).equals("15")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                    if(String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80") ||
                                                            String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82") ||
                                                            String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84") ||
                                                            String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86") ||
                                                            String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88")){
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView1 = (EditText) childView;
                                                    if(String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80") ||
                                                            String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82") ||
                                                            String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84") ||
                                                            String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86") ||
                                                            String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88")){
                                                        textView1.setVisibility(View.GONE);
                                                        if(!String.valueOf(textView1.getId()).equals("79") && !String.valueOf(textView1.getId()).equals("80")) {
                                                            textView1.setText("");
                                                        }
                                                    }
                                                }
                                                if (childView instanceof CheckBox) {
                                                    CheckBox radioGroup1 = (CheckBox) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("15")) {
                                                        radioGroup1.setChecked(false);
                                                    }
                                                }
                                                if (childView instanceof TableLayout) {
                                                    TableLayout radioGroup1 = (TableLayout) childView;
                                                    int ll = radioGroup1.getId();
                                                    if (String.valueOf(radioGroup1.getId()).equals("15")) {
                                                        radioGroup1.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else if (groupID == 17) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("5")||radioID.equals("6")) {
                                            radioButtonText = rb.getText().toString();
                                            showPopupForTerminateSurveyOnRadio(radioID,radioButtonText,radioGroup,groupID);
                                        }
                                    }
                                }

                                else if (group.getId()==18 && sharedPrefHelper.getString("application_type", "").equals("pp") ) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("2")) {
//                                            showPopupForTerminateDynamic(radioID, radioGroup, "Consent is required", "Refused to give consent");
                                            showPopupForTerminateDynamic(radioID, radioGroup, "Consent is required", "Refused to start Interview");
                                        } else {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                                                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 100);
                                                    Toast.makeText(context, "Please allow recording permission", Toast.LENGTH_SHORT).show();
                                                    radioGroup.clearCheck();
                                                } else {
                                                    sharedPrefHelper.setBoolean("isRecording", true);
                                                    iv_recording.setVisibility(View.VISIBLE);
                                                    startRecordingAnimation(1);
                                                    startRecordingQuestionAudio();
                                                    startRecording();
                                                }
                                            } else {
                                                sharedPrefHelper.setBoolean("isRecording", true);
                                                iv_recording.setVisibility(View.VISIBLE);
                                                startRecordingAnimation(1);
                                                startRecordingQuestionAudio();
                                                startRecording();
                                            }
                                        }

                                    }
                                }

                                else if (group.getId()==23 && sharedPrefHelper.getString("application_type", "").equals("bi")) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("2")) {
//                                            showPopupForTerminateDynamic(radioID, radioGroup, "Consent is required", "Refused to give consent");
                                            showPopupForTerminateDynamic(radioID, radioGroup, "Consent is required", "Refused to start Interview");
                                        } else {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                                                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 100);
                                                    Toast.makeText(context, "Please allow recording permission", Toast.LENGTH_SHORT).show();
                                                    radioGroup.clearCheck();
                                                } else {
                                                    sharedPrefHelper.setBoolean("isRecording", true);
                                                    iv_recording.setVisibility(View.GONE);
                                                    startRecordingAnimation(1);
                                                    startRecordingQuestionAudio();
                                                  startRecording();
                                                }
                                            } else {
                                                sharedPrefHelper.setBoolean("isRecording", true);
                                                iv_recording.setVisibility(View.GONE);
                                                startRecordingAnimation(1);
                                                startRecordingQuestionAudio();
                                                  startRecording();
                                            }
                                        }

                                    }
                                } else if (group.getId()==23 && sharedPrefHelper.getString("application_type", "").equals("pp")){
                                    if (rb.isChecked()){
                                        //if(id.equals("1")){
                                        //setTerminattion(id);
                                        if (radioID.equals("1")||radioID.equals("2")||radioID.equals("3")
                                                ||radioID.equals("4")||radioID.equals("5")||radioID.equals("6")
                                                ||radioID.equals("7")||radioID.equals("8")) {
                                            if(radioID.equals("1")){
                                                radioButtonText="Marketing/Market Research";
                                            }else if(radioID.equals("2")){
                                                radioButtonText="Broadcasting Agency";
                                            }else if(radioID.equals("3")){
                                                radioButtonText="Working with DTH/IPTV/Cable Operator";
                                            }else if(radioID.equals("4")){
                                                radioButtonText="Advertising/Public Relations/Media Planning Agency";
                                            }else if(radioID.equals("5")){
                                                radioButtonText="Media (Print & TV)";
                                            }else if(radioID.equals("6")){
                                                radioButtonText="TV Channel Network";
                                            }else if(radioID.equals("7")){
                                                radioButtonText="Journalist/Anchor (Full time or Part time)";
                                            }else if(radioID.equals("8")){
                                                radioButtonText="Are you part of any TV/Media panel";
                                            }
                                            showPopupForTerminateDynamic("23", radioGroup, "Are you sure?", "Industry Termination");
                                        }
                                        //Toast.makeText(context,"Termination true"+rb.getText()+"group.getId()"+group.getId(),Toast.LENGTH_LONG).show();
                                        //}
                                    }
                                } else if (groupID == 30) {
                                    if (rb.isChecked()){
                                        if(radioID.equals("1")){
                                            showPopupForTerminateDynamic(radioID, radioGroup, "Ineligible count of rooms in the HH", "Ineligible count of rooms in the HH");
                                        }
                                    }
                                } else if (groupID == 20) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("3")) {
                                            showPopupForTerminateDynamic2(radioID, radioGroup, "", "Appointment");
                                        }
                                    }
                                }
//                                    else if (groupID == 38) {
//                                        if (rb.isChecked()){
//                                            if (radioID.equals("1")) {
//                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
//                                                    final View childView = ll_parent.getChildAt(i);
//                                                    if (childView instanceof TextView) {
//                                                        TextView textView1 = (TextView) childView;
//                                                        if (String.valueOf(textView1.getId()).equals("39") || String.valueOf(textView1.getId()).equals("41") || String.valueOf(textView1.getId()).equals("42") || String.valueOf(textView1.getId()).equals("43") || String.valueOf(textView1.getId()).equals("44") || String.valueOf(textView1.getId()).equals("45") || String.valueOf(textView1.getId()).equals("46") || String.valueOf(textView1.getId()).equals("47")) {
//                                                            textView1.setVisibility(View.VISIBLE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof RadioGroup) {
//                                                        RadioGroup radioGroup1 = (RadioGroup) childView;
//                                                        if (String.valueOf(radioGroup1.getId()).equals("39") || String.valueOf(radioGroup1.getId()).equals("41") || String.valueOf(radioGroup1.getId()).equals("42") || String.valueOf(radioGroup1.getId()).equals("43") || String.valueOf(radioGroup1.getId()).equals("44") || String.valueOf(radioGroup1.getId()).equals("45") || String.valueOf(radioGroup1.getId()).equals("47")) {
//                                                            radioGroup1.setVisibility(View.VISIBLE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof EditText) {
//                                                        EditText editView1 = (EditText) childView;
//                                                        if (String.valueOf(editView1.getId()).equals("46")) {
//                                                            editView1.setVisibility(View.VISIBLE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof Spinner) {
//                                                        Spinner editView1 = (Spinner) childView;
////                                                        if (String.valueOf(editView1.getId()).equals("71")) {
////                                                            editView1.setVisibility(View.VISIBLE);
////                                                        }
//                                                    }
//                                                }
//                                            }
//                                            else if (radioID.equals("2")) {
//                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
//                                                    final View childView = ll_parent.getChildAt(i);
//                                                    if (childView instanceof TextView) {
//                                                        TextView textView1 = (TextView) childView;
//                                                        if (String.valueOf(textView1.getId()).equals("39") || String.valueOf(textView1.getId()).equals("41") || String.valueOf(textView1.getId()).equals("42") || String.valueOf(textView1.getId()).equals("43") || String.valueOf(textView1.getId()).equals("44") || String.valueOf(textView1.getId()).equals("45") || String.valueOf(textView1.getId()).equals("46") || String.valueOf(textView1.getId()).equals("47")) {
//                                                            textView1.setVisibility(View.GONE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof RadioGroup) {
//                                                        RadioGroup radioGroup1 = (RadioGroup) childView;
//                                                        if (String.valueOf(radioGroup1.getId()).equals("39") || String.valueOf(radioGroup1.getId()).equals("41") || String.valueOf(radioGroup1.getId()).equals("42") || String.valueOf(radioGroup1.getId()).equals("43") || String.valueOf(radioGroup1.getId()).equals("44") || String.valueOf(radioGroup1.getId()).equals("45") || String.valueOf(radioGroup1.getId()).equals("47")) {
//                                                            radioGroup1.setVisibility(View.GONE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof EditText) {
//                                                        EditText editView1 = (EditText) childView;
//                                                        if (String.valueOf(editView1.getId()).equals("46")) {
//                                                            editView1.setVisibility(View.GONE);
//                                                        }
//                                                    }
//                                                    if (childView instanceof Spinner) {
//                                                        Spinner editView1 = (Spinner) childView;
////                                                        if (String.valueOf(editView1.getId()).equals("71")) {
////                                                            editView1.setVisibility(View.GONE);
////                                                        }
//                                                    }
//                                                }
//                                            }
//                                        }
//                                    }


                                else if (groupID == 72) {
                                    if (rb.isChecked()){
                                        if (radioID.equals("1")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("41")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("41")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        }
                                        else if (radioID.equals("2")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("41")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("41")) {
                                                        radioGroup1.setVisibility(View.GONE);
                                                        radioGroup1.clearCheck();
                                                        q7biResponse = "";
                                                    }
                                                }

                                            }
                                        }
                                    }
                                }
                                else if (groupID == 73) {
                                    if (rb.isChecked()){
                                        if (radioID.equals("1")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("44")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("44")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        }
                                        else if (radioID.equals("2")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("44")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("44")) {
                                                        radioGroup1.setVisibility(View.GONE);
                                                        radioGroup1.clearCheck();
                                                        q7eiResponse = "";
                                                    }
                                                }

                                            }
                                        }
                                    }
                                }
                                else if (groupID == 74) {
                                    if (rb.isChecked()){
                                        if (radioID.equals("1")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("45")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("45")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        }
                                        else if (radioID.equals("2")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("45")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup radioGroup1 = (RadioGroup) childView;
                                                    if (String.valueOf(radioGroup1.getId()).equals("45")) {
                                                        radioGroup1.setVisibility(View.GONE);
                                                        radioGroup1.clearCheck();
                                                        q7fiResponse = "";
                                                    }
                                                }

                                            }
                                        }
                                    }
                                }

                                else if (groupID == 39) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("1")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof Spinner) {
                                                    Spinner editView1 = (Spinner) childView;
                                                    if (String.valueOf(editView1.getId()).equals("71")) {
                                                        editView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("71") || String.valueOf(textView1.getId()).equals("40")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup textView1 = (RadioGroup) childView;
                                                    if (String.valueOf(textView1.getId()).equals("40")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        } else if (radioID.equals("2")) {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof Spinner) {
                                                    Spinner editView1 = (Spinner) childView;
                                                    if (String.valueOf(editView1.getId()).equals("71")) {
                                                        editView1.setVisibility(View.GONE);
                                                        editView1.setSelection(0);
                                                    }
                                                }
                                                if (childView instanceof TextView) {
                                                    TextView textView1 = (TextView) childView;
                                                    if (String.valueOf(textView1.getId()).equals("71") || String.valueOf(textView1.getId()).equals("40")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof RadioGroup) {
                                                    RadioGroup textView1 = (RadioGroup) childView;
                                                    if (String.valueOf(textView1.getId()).equals("40")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else if (groupID == 40) {
                                    if (rb.isChecked()) {
                                        selectedCity = rb.getText().toString();
                                        selectedCity = selectedCity.trim();
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (childView instanceof Spinner) {
                                                Spinner editView1 = (Spinner) childView;
                                                if (String.valueOf(editView1.getId()).equals("71")) {
                                                    editView1.setEnabled(true);
                                                    if (selectedCity.equals("Bangalore")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 0; k < 27; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Chennai")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 27; k < 48; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Delhi(Faridabad, Noida, Ghaziabad, Gurgaon)")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 48; k < 72; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Hyderabad")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 72; k < 91; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Kolkata")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 91; k < 115; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Mumbai(Thane, Navi Mumbai, Vasai - Virar)")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
                                                        filteredOptions.clear();
                                                        for (int k = 115; k < 164; k++) {
                                                            try {
                                                                String aa = String.valueOf(jsonArrayQuestions);
                                                                JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                                JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                                JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(k);
                                                                String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                                filteredOptions.add(spinnerOption);
                                                            } catch (Exception e) {
                                                                Log.d("fsdf", "Fail");
                                                            }
                                                        }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                    else if (selectedCity.equals("Other")) {
                                                        ArrayList<String> filteredOptions = new ArrayList<>();
//                                                            for (int k = 2; k < 7; k++) {
                                                        filteredOptions.clear();
                                                        try {
                                                            String aa = String.valueOf(jsonArrayQuestions);
                                                            JSONObject jsonObjectQuesType=jsonArrayQuestions.getJSONObject(4);
                                                            JSONArray questionOptionsArray = jsonObjectQuesType.getJSONArray("question_options");
                                                            JSONObject jsonObjectOptionValues = questionOptionsArray.getJSONObject(questionOptionsArray.length()-1);
                                                            String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                                            filteredOptions.add(spinnerOption);
                                                        } catch (Exception e) {
                                                            Log.d("fsdf", "Fail");
                                                        }
//                                                            }

                                                        filteredOptions.add(0,"Select Option");

                                                        // Update Spinner with the filtered options
                                                        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                                                context, android.R.layout.simple_spinner_dropdown_item, filteredOptions);
                                                        editView1.setAdapter(arrayAdapter);
                                                    }
                                                }

                                            }
                                            if (radioID.equals("7")) {
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("76")) {
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText editText = (EditText) childView;
                                                    if (String.valueOf(editText.getId()).equals("76")) {
                                                        editText.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            } else {
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("76")) {
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText editText = (EditText) childView;
                                                    if (String.valueOf(editText.getId()).equals("76")) {
                                                        editText.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else if (groupID == 45) {
                                    if (rb.isChecked()) {
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (radioID.equals("3")) {
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("78")) {
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText editText = (EditText) childView;
                                                    if (String.valueOf(editText.getId()).equals("78")) {
                                                        editText.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            } else {
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("78")) {
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText editText = (EditText) childView;
                                                    if (String.valueOf(editText.getId()).equals("78")) {
                                                        editText.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }


                                if (group.getId()==25){
                                    if (rb.isChecked()){
                                        //if(id.equals("1")){
                                        //setTerminattion(id);
                                        if (radioID.equals("1")||radioID.equals("2")||radioID.equals("3")
                                                ||radioID.equals("4")||radioID.equals("5")||radioID.equals("6")
                                                ||radioID.equals("7")) {
                                            if(radioID.equals("1")){
                                                radioButtonText="Marketing/Market Research";
                                            }else if(radioID.equals("2")){
                                                radioButtonText="Broadcasting Agency";
                                            }else if(radioID.equals("3")){
                                                radioButtonText="Working with DTH/IPTV/Cable Operator";
                                            }else if(radioID.equals("4")){
                                                radioButtonText="Advertising/Public Relations/Media Planning Agency";
                                            }else if(radioID.equals("5")){
                                                radioButtonText="Media (Print & TV)";
                                            }else if(radioID.equals("6")){
                                                radioButtonText="TV Channel Network";
                                            }else if(radioID.equals("7")){
                                                radioButtonText="Journalist/Anchor (Full time or Part time)";
                                            }
                                            showPopupForTerminateSurveyOnRadio(radioID,radioButtonText,radioGroup,groupID);
                                        }
                                        //Toast.makeText(context,"Termination true"+rb.getText()+"group.getId()"+group.getId(),Toast.LENGTH_LONG).show();
                                        //}
                                    }
                                }
                                if (group.getId()==26){
                                    if (rb.isChecked()){
                                        //if(id.equals("1")){
                                        //setTerminattion(id);
                                        if (radioID.equals("5")) {
                                            //showPopupForTerminateSurveyOnRadio(radioID,radioButtonText,radioGroup,groupID);
//                                            showPopupForTerminateSurveyOnRadio(radioID,"No-Does your home have a working TV",radioGroup,groupID);
//                                                sharedPrefHelper.setString("rq1a_selected", "2");
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("89")) {
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView = (EditText) childView;
                                                    if (String.valueOf(textView.getId()).equals("89")) {
                                                        textView.setVisibility(View.VISIBLE);
                                                        textView.setText(null);
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                final View childView = ll_parent.getChildAt(i);
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (String.valueOf(textView.getId()).equals("89")) {
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView = (EditText) childView;
                                                    if (String.valueOf(textView.getId()).equals("89")) {
                                                        textView.setVisibility(View.GONE);
                                                        textView.setText(""+radioID);
                                                    }
                                                }
                                            }
                                        }
                                        //Toast.makeText(context,"Termination true"+rb.getText()+"group.getId()"+group.getId(),Toast.LENGTH_LONG).show();
                                        //}
                                    }
                                }
                                if (group.getId()==27){
                                    if (rb.isChecked()){
                                        //if(id.equals("1")){
                                        //setTerminattion(id);
                                        if (radioID.equals("2")) {
                                            //showPopupForTerminateSurveyOnRadio(radioID,radioButtonText,radioGroup,groupID);
                                            showPopupForTerminateSurveyOnRadio(radioID,"No-Does you have a DTH/Cable Connection",radioGroup,groupID);
                                        }
                                        //Toast.makeText(context,"Termination true"+rb.getText()+"group.getId()"+group.getId(),Toast.LENGTH_LONG).show();
                                        //}
                                    }
                                }
                                if(group.getId()==244444){
                                    //start recording here
                                    if (rb.isChecked()) {
                                        if (radioID.equals("1")) {
                                            sharedPrefHelper.setBoolean("isRecording", true);
                                            iv_recording.setVisibility(View.VISIBLE);
                                            startRecordingAnimation(1);
//                                                startRecording();
                                        } else if (radioID.equals("2")) {
                                            iv_recording.setVisibility(View.GONE);
                                            startRecordingAnimation(2);
                                            //iv_recording.startAnimation(null);
                                            sharedPrefHelper.setBoolean("isRecording", false);
                                            stopRecording();
                                        } else {
                                            iv_recording.setVisibility(View.GONE);
                                            startRecordingAnimation(2);
                                            //iv_recording.startAnimation(null);
                                            sharedPrefHelper.setBoolean("isRecording", false);
                                            stopRecording();
                                            //showPopupForTerminateSurveyOnRadio(radioID,radioButtonText,radioGroup,groupID);
                                            showPopupForTerminateSurveyOnRadio(radioID,"No - Do not wish to continue the interview (with or without audio recording)",radioGroup,groupID);
                                        }
                                    }
                                }
                                //hide/show question condition for DTH connection free/paid
                                else if(group.getId()==114){
                                    if(questionID.equals("114")) {
                                        sharedPrefHelper.setString("DTH_Status",radioID);
                                        sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", radioID);
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (childView instanceof TextView) {
                                                TextView textView1 = (TextView) childView;
                                                if (String.valueOf(textView1.getId()).equals("115")) {
                                                    if (radioID.equals("1")) {
                                                        textView1.setVisibility(View.GONE);
                                                    } else if (radioID.equals("2")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                            else if (childView instanceof RadioGroup) {
                                                RadioGroup radioGroup1 = (RadioGroup) childView;
                                                if (String.valueOf(radioGroup1.getId()).equals("115")) {
                                                    if (radioID.equals("1")) {
                                                        radioGroup1.setVisibility(View.GONE);
                                                    } else if (radioID.equals("2")) {
                                                        radioGroup1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                            if (childView instanceof LinearLayout) {
                                                LinearLayout LinearLayout1 = (LinearLayout) childView;
                                                if (String.valueOf(LinearLayout1.getId()).equals("115")){
                                                    if (radioID.equals("1")) {
                                                        LinearLayout1.setVisibility(View.GONE);
                                                    }else{
                                                        LinearLayout1.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else if(group.getId()==104){
                                    if(questionID.equals("104")) {
                                        sharedPrefHelper.setString("isAccompanying",radioID);
                                        for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                            final View childView = ll_parent.getChildAt(i);
                                            if (childView instanceof TextView) {
                                                TextView textView1 = (TextView) childView;
                                                if (String.valueOf(textView1.getId()).equals("123") || String.valueOf(textView1.getId()).equals("124")) {
                                                    if (radioID.equals("1")) {
                                                        textView1.setVisibility(View.VISIBLE);
                                                    } else if (radioID.equals("2")) {
                                                        textView1.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                            else if (childView instanceof EditText) {
                                                EditText editText1 = (EditText) childView;
                                                if (String.valueOf(editText1.getId()).equals("123") || String.valueOf(editText1.getId()).equals("124")) {
                                                    if (radioID.equals("1")) {
                                                        if(questionID.equals("123")){
                                                            editText1.setText(sharedPrefHelper.getString("isAccompanyingName",""));
                                                        }
                                                        else if(questionID.equals("124")){
                                                            editText1.setText(sharedPrefHelper.getString("isAccompanyingSurName",""));
                                                        }
                                                        editText1.setVisibility(View.VISIBLE);
                                                    } else if (radioID.equals("2")) {
                                                        editText1.setText("");
                                                        sharedPrefHelper.setString("isAccompanyingName", "");
                                                        sharedPrefHelper.setString("isAccompanyingSurName", "");
                                                        editText1.setVisibility(View.GONE);
                                                    }
                                                }
                                            }

                                            if (childView instanceof EditText) {
                                                EditText editText1 = (EditText) childView;
                                                if (String.valueOf(editText1.getId()).equals("123") || String.valueOf(editText1.getId()).equals("124")) {
                                                    if (radioID.equals("1")) {
//                                                        editText1.setVisibility(View.VISIBLE);
                                                    } else if (radioID.equals("2")) {
                                                        editText1.setText("");
//                                                        editText1.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                else if(group.getId()==101){
                                    if (radioID.equals("1")){
                                        //sharedPrefHelper.setString("2100f_radio_ids", radioID);
                                    }
                                }
                                else if(group.getId()==111){
                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                        final View childView = ll_parent.getChildAt(i);
                                        if (childView instanceof EditText) {
                                            EditText editText = (EditText) childView;
                                            if (String.valueOf(editText.getId()).equals("13")) {
                                                if (radioID.equals("1")) {
                                                    editText.setEnabled(true);
                                                } else {
                                                    editText.setEnabled(false);
                                                }
                                                sharedPrefHelper.setString("isReplacementTown",radioID);
                                            }
                                        }
                                    }
                                }
                                else if(group.getId()==83){
                                   /*for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                       final View childView = ll_parent.getChildAt(i);
                                       sharedPrefHelper.setString("2100f_radio_ids",radioID);
                                       if (childView instanceof Spinner) {
                                           Spinner spinner = (Spinner) childView;
                                           if(String.valueOf(spinner.getId()).equals("84")){
                                               if (radioID.equals("1")){
                                                   spinner.setVisibility(View.VISIBLE);
                                               }else{
                                                   spinner.setVisibility(View.GONE);
                                               }
                                           }
                                       }else if (childView instanceof TextView) {
                                           TextView textView = (TextView) childView;
                                           if(String.valueOf(textView.getId()).equals("84")){
                                               if (radioID.equals("1")){
                                                   textView.setVisibility(View.VISIBLE);
                                               }else{
                                                   textView.setVisibility(View.GONE);
                                               }
                                           }
                                       }
                                   }*/
                                }
                                else if(group.getId()==28){
                                    sharedPrefHelper.setString("highest_education_of_HOUSEHOLD", radioID);
                                    //Toast.makeText(context, ""+radioID, Toast.LENGTH_SHORT).show();
                                } else if (group.getId()==130) {
                                    if (rb.isChecked()) {
                                        if (radioID.equals("1") || radioID.equals("2") || radioID.equals("3")) {
                                            showPopupForTerminateSurveyOnRadio(radioID, "No-Does your home have a working TV", radioGroup, groupID);
                                        }
                                    }
                                }
//                                }
                            }
                        });
                        //onAddRadioButton(jsonObjectQuesType);
                    }
                    //if question_type->3 then its Check Box
                    else if (jsonObjectQuesType.getString("question_type").equals("3")) {
                        TextView txtLabel = new TextView(this);
                        String description=jsonObjectQuesType.getString("question_name");
                        txtLabel.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        description=description.replaceAll("$name",sharedPrefHelper.getString("name","")+" "+sharedPrefHelper.getString("surname", ""));
                        txtLabel.setText(description);
                        txtLabel.setTextSize(14);
                        //add terminate button below edit text
                        LinearLayout layout2 = new LinearLayout(context);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.gravity = Gravity.RIGHT;
                        params.weight = 1.0f;
                        layout2.setLayoutParams(params);
                        layout2.setOrientation(LinearLayout.HORIZONTAL);
                        //add terminate button below edit text
                        Button buttonTerminate=new Button(this);
                        buttonTerminate.setLayoutParams(params);
                        buttonTerminate.setText("Terminate");
                        buttonTerminate.setTextColor(Color.parseColor("#FFFFFF"));
                        buttonTerminate.setBackgroundResource(R.drawable.btn_terminate_background);
                        buttonTerminate.setAllCaps(false);
                        buttonTerminate.setVisibility(View.GONE);

                        txtLabel.setTypeface(null, Typeface.BOLD);
                        ll_parent.addView(txtLabel);
                        JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                        TableLayout linearLayoutCheckbox= new TableLayout(this);
                        linearLayoutCheckbox.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        linearLayoutCheckbox.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                        String selectedOptions="";

                       /*if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>i){
                           selectedOptions=answerModelList.get(startPosition).getOption_id();
                           String[] arraySelectedOptions = selectedOptions.split(",");
                       }*/
                        if(questionID.equals("49")){
                            buttonTerminate.setVisibility(View.GONE);
                            buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if(checkedIdForCheckBoxLanguage.length()>1){
                                        showPopupForTerminateSurveyQuestionWise("11", "Ineligible Language");
                                    }else{
                                        Toast.makeText(context,"Please select language",Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                        }
                        if(questionID.equals("113")){
                            buttonTerminate.setVisibility(View.GONE);
                            buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if(checkedIdForCheckBox.length()>1){
                                        showPopupForTerminateSurveyQuestionWise("9", "Ineligible MOSR");
                                    }else{
                                        Toast.makeText(context,"Please select TV connection available currently",Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                        }

                        if(questionID.equals("55")){
                            selectedOptions=sharedPrefHelper.getString("selectedDurables","");
                            String[] arraySelectedOptions = selectedOptions.split(",");
                            boolean contains = Arrays.asList(arraySelectedOptions).contains("8");
                            if(contains){
                                txtLabel.setVisibility(View.GONE);
                                linearLayoutCheckbox.setVisibility(View.GONE);
                            }
                        }
                        if(jsonObjectQuesType.getString("question_id").equals("15")){
                            if (!qAccResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                linearLayoutCheckbox.setVisibility(View.GONE);
                            }
                        }
                        if(questionID.equals("70")){
                            String town_village_class=sharedPrefHelper.getString("town_village_class","");
                            if(!town_village_class.equalsIgnoreCase("Rural")){
                                txtLabel.setVisibility(View.GONE);
                                linearLayoutCheckbox.setVisibility(View.GONE);
                            }
                        }
                        int internetUse=0;
                        if(questionID.equals("44")){
                            Gson gson = new Gson();
                            java.lang.reflect.Type type = new TypeToken<HashMap<String, String>>(){}.getType();
                            HashMap<Integer, String> testHashMap2 = gson.fromJson(sharedPrefHelper.getString("internetUse",""), type);
                            ///JSONObject obj=new JSONObject(sharedPrefHelper.setString("householdMember","objMember.toString()"););
                            if (testHashMap2!=null) {
                                Map<Integer, String> treeMapName = new TreeMap<>(testHashMap2);

                                for (Map.Entry<Integer, String> entry : treeMapName.entrySet()) {
                                    if (entry.getValue().equals("1")) {
                                        internetUse = 1;
                                        break;
                                    }else if(entry.getValue().equals("2")){//30-01-2021
                                        internetUse = 2;
                                        //break;
                                    }//
                                }
                            }
                        }

                        // for shuffle Q8
                        if (questionID.equals("49") && answerModelList.size() < startPosition || questionID.equals("49") && checkAlForQ8.size() <= 0) {
                            checkAlForQ8.clear();
                            for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                JSONObject jsonObject1 = jsonArrayOptions.getJSONObject(k);
                                AnswerModel answerModel = new AnswerModel();
                                answerModel.setOption_value(jsonObject1.getString("option_value"));
                                answerModel.setOption_id(jsonObject1.getString("option_id"));
                                checkAlForQ8.add(answerModel);
                            }

                            // Sort alphabetically based on option_value
                            Collections.sort(checkAlForQ8, new Comparator<AnswerModel>() {
                                @Override
                                public int compare(AnswerModel a1, AnswerModel a2) {
                                    return a1.getOption_value().compareToIgnoreCase(a2.getOption_value());
                                }
                            });
                        }


                        for (int j = 0; j <jsonArrayOptions.length(); j++) {
                            TableRow row =new TableRow(this);
                            row.setId(j);
                            row.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                            JSONObject jsonObject1=jsonArrayOptions.getJSONObject(j);
                            CheckBox checkBox=new CheckBox(this);
                            checkBox.setText(jsonObject1.getString("option_value"));
                            checkBox.setTextSize(12);
                            checkBox.setId(Integer.parseInt(jsonObject1.getString("option_id")));

                            if(questionID.equals("49")) {
                                checkBox.setText(checkAlForQ8.get(j).getOption_value());
                                checkBox.setId(Integer.parseInt(checkAlForQ8.get(j).getOption_id()));
                            }

                            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                                @Override
                                public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                                    if (checkBox.isChecked()){
                                        try{
                                            String checkBoxText=checkBox.getText().toString().trim();
                                            String iddd=String.valueOf(checkBox.getId());
                                            if (questionID.equals("113")) {
                                                if (checkedIdForCheckBox.equals("")) {
                                                    checkedIdForCheckBox = ","+jsonObject1.getString("option_id");
                                                    checkedNameForCheckBox = ","+jsonObject1.getString("option_value");
                                                }else{
                                                    if (checkedIdForCheckBox.length()>1){
                                                        checkedIdForCheckBox = checkedIdForCheckBox + "," + jsonObject1.getString("option_id");
                                                        checkedNameForCheckBox = checkedNameForCheckBox + "," + jsonObject1.getString("option_value");
                                                    }
                                                }
                                                sharedPrefHelper.setString("cable_connection_condition", checkedNameForCheckBox);
                                                if(iddd.equals("1")) {
                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            if (String.valueOf(textView1.getId()).equals("114") || (String.valueOf(textView1.getId()).equals("115") && sharedPrefHelper.getString("DTH_Status","0").equals("2")))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        } else if (childView instanceof RadioGroup) {
                                                            RadioGroup radioGroup1 = (RadioGroup) childView;
                                                            if (String.valueOf(radioGroup1.getId()).equals("114") || (String.valueOf(radioGroup1.getId()).equals("115") && sharedPrefHelper.getString("DTH_Status","0").equals("2"))) {
                                                                radioGroup1.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                        if (childView instanceof LinearLayout) {
                                                            LinearLayout LinearLayout1 = (LinearLayout) childView;
                                                            if (String.valueOf(LinearLayout1.getId()).equals("114") || (String.valueOf(LinearLayout1.getId()).equals("115") && sharedPrefHelper.getString("DTH_Status","0").equals("2")))
                                                                LinearLayout1.setVisibility(View.VISIBLE);
                                                        }
                                                    }
                                                }
                                                else if(iddd.equals("4"))
                                                {
                                                    //btn_next.setEnabled(false);
                                                } else if (iddd.equals("5")) {
                                                    showPopupForTerminateCheckBox(checkBox);
                                                }
                                            }
                                            else if (questionID.equals("49")){
                                                if (checkedIdForCheckBoxLanguage.equals("")) {
                                                    checkedIdForCheckBoxLanguage = ","+jsonObject1.getString("option_id");
                                                    checkedIdForCheckBoxLanguageForValue = jsonObject1.getString("option_value");
                                                }else{
                                                    if (checkedIdForCheckBoxLanguage.length()>1){
                                                        checkedIdForCheckBoxLanguage = checkedIdForCheckBoxLanguage + "," + jsonObject1.getString("option_id");
                                                        checkedIdForCheckBoxLanguageForValue = checkedIdForCheckBoxLanguageForValue + ","+jsonObject1.getString("option_value");
                                                    }
                                                }
                                            }
                                            else if (questionID.equals("15")) {
                                                if (iddd.equals("1")) {

                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            int iid = textView1.getId();
                                                            if (String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80"))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        }
                                                        if (childView instanceof EditText) {
                                                            EditText edittext = (EditText) childView;
                                                            if (String.valueOf(edittext.getId()).equals("79") || String.valueOf(edittext.getId()).equals("80")) {
                                                                edittext.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                }
                                                if (iddd.equals("2")) {

                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            if (String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82"))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        }
                                                        if (childView instanceof EditText) {
                                                            EditText edittext = (EditText) childView;
                                                            if (String.valueOf(edittext.getId()).equals("81") || String.valueOf(edittext.getId()).equals("82")) {
                                                                edittext.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                }
                                                if (iddd.equals("3")) {

                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            if (String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84"))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        }
                                                        if (childView instanceof EditText) {
                                                            EditText edittext = (EditText) childView;
                                                            if (String.valueOf(edittext.getId()).equals("83") || String.valueOf(edittext.getId()).equals("84")) {
                                                                edittext.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                }
                                                if (iddd.equals("4")) {

                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            if (String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86"))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        }
                                                        if (childView instanceof EditText) {
                                                            EditText edittext = (EditText) childView;
                                                            if (String.valueOf(edittext.getId()).equals("85") || String.valueOf(edittext.getId()).equals("86")) {
                                                                edittext.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                }
                                                if (iddd.equals("5")) {

                                                    for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                        final View childView = ll_parent.getChildAt(i);
                                                        if (childView instanceof TextView) {
                                                            TextView textView1 = (TextView) childView;
                                                            if (String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88"))
                                                                textView1.setVisibility(View.VISIBLE);
                                                        }
                                                        if (childView instanceof EditText) {
                                                            EditText edittext = (EditText) childView;
                                                            if (String.valueOf(edittext.getId()).equals("87") || String.valueOf(edittext.getId()).equals("88")) {
                                                                edittext.setVisibility(View.VISIBLE);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }catch (Exception e){
                                            e.printStackTrace();
                                        }
                                    }else {
                                        if (questionID.equals("113")) {
                                            String checkBoxText = checkBox.getText().toString().trim();
                                            String iddd = String.valueOf(checkBox.getId());
                                            checkedIdForCheckBox=checkedIdForCheckBox.replace(","+iddd,"");
                                            checkedNameForCheckBox=checkedNameForCheckBox.replace(","+checkBoxText,"");
                                            sharedPrefHelper.setString("cable_connection_condition", checkedNameForCheckBox);
                                            if (iddd.equals("1")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        if (String.valueOf(textView1.getId()).equals("114") || String.valueOf(textView1.getId()).equals("115"))
                                                            textView1.setVisibility(View.GONE);
                                                    } else if (childView instanceof RadioGroup) {
                                                        RadioGroup radioGroup1 = (RadioGroup) childView;
                                                        if (String.valueOf(radioGroup1.getId()).equals("114") || String.valueOf(radioGroup1.getId()).equals("115")) {
                                                            radioGroup1.setVisibility(View.GONE);
                                                        }
                                                    }
                                                    if (childView instanceof LinearLayout) {
                                                        LinearLayout LinearLayout1 = (LinearLayout) childView;
                                                        if (String.valueOf(LinearLayout1.getId()).equals("114") || String.valueOf(LinearLayout1.getId()).equals("115"))
                                                            LinearLayout1.setVisibility(View.GONE);
                                                    }
                                                }
                                            } else if (iddd.equals("4")) {
                                                btn_next.setEnabled(true);
                                            }
                                        }
                                        else if (questionID.equals("49")){
                                            String checkBoxText = checkBox.getText().toString().trim();
                                            String iddd = ","+String.valueOf(checkBox.getId());
                                            checkedIdForCheckBoxLanguage=checkedIdForCheckBoxLanguage.replace(iddd,"");
                                        }
                                        else if (questionID.equals("15")) {
                                            String iddd = String.valueOf(checkBox.getId());
                                            if (iddd.equals("1")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        int iid = textView1.getId();
                                                        if (String.valueOf(textView1.getId()).equals("79") || String.valueOf(textView1.getId()).equals("80"))
                                                            textView1.setVisibility(View.GONE);
                                                    }
                                                    if (childView instanceof EditText) {
                                                        EditText edittext = (EditText) childView;
                                                        if (String.valueOf(edittext.getId()).equals("79") || String.valueOf(edittext.getId()).equals("80")) {
                                                            edittext.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }
                                            }
                                            if (iddd.equals("2")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        if (String.valueOf(textView1.getId()).equals("81") || String.valueOf(textView1.getId()).equals("82"))
                                                            textView1.setVisibility(View.GONE);
                                                    }
                                                    if (childView instanceof EditText) {
                                                        EditText edittext = (EditText) childView;
                                                        if (String.valueOf(edittext.getId()).equals("81") || String.valueOf(edittext.getId()).equals("82")) {
                                                            edittext.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }
                                            }
                                            if (iddd.equals("3")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        if (String.valueOf(textView1.getId()).equals("83") || String.valueOf(textView1.getId()).equals("84"))
                                                            textView1.setVisibility(View.GONE);
                                                    }
                                                    if (childView instanceof EditText) {
                                                        EditText edittext = (EditText) childView;
                                                        if (String.valueOf(edittext.getId()).equals("83") || String.valueOf(edittext.getId()).equals("84")) {
                                                            edittext.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }
                                            }
                                            if (iddd.equals("4")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        if (String.valueOf(textView1.getId()).equals("85") || String.valueOf(textView1.getId()).equals("86"))
                                                            textView1.setVisibility(View.GONE);
                                                    }
                                                    if (childView instanceof EditText) {
                                                        EditText edittext = (EditText) childView;
                                                        if (String.valueOf(edittext.getId()).equals("85") || String.valueOf(edittext.getId()).equals("86")) {
                                                            edittext.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }
                                            }
                                            if (iddd.equals("5")) {
                                                for (int i = 0; i < ll_parent.getChildCount(); i++) {
                                                    final View childView = ll_parent.getChildAt(i);
                                                    if (childView instanceof TextView) {
                                                        TextView textView1 = (TextView) childView;
                                                        if (String.valueOf(textView1.getId()).equals("87") || String.valueOf(textView1.getId()).equals("88"))
                                                            textView1.setVisibility(View.GONE);
                                                    }
                                                    if (childView instanceof EditText) {
                                                        EditText edittext = (EditText) childView;
                                                        if (String.valueOf(edittext.getId()).equals("87") || String.valueOf(edittext.getId()).equals("88")) {
                                                            edittext.setVisibility(View.GONE);
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            });
                           /*if (questionID.equals("113")){
                                   btn_previous.setEnabled(false);
                                   buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View view) {
                                           showPopupForTerminateSurveyQuestionWise("5", "Ineligible DTH Connection (Free/Paid)");
                                       }
                                   });
                           }else {
                               btn_previous.setEnabled(true);
                           }*/
                            if (questionID.equals("33")) {
                                if(jsonObject1.getString("option_id").equals("4")) {
                                    checkBox.setChecked(true);
                                    checkBox.setEnabled(false);
                                }


                                if(jsonObject1.getString("option_id").equals("2")) {
                                    String preFieldValue = sharedPrefHelper.getString("qrefrigerator", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                } else if(jsonObject1.getString("option_id").equals("3")) {
                                    String preFieldValue = sharedPrefHelper.getString("qwashing_machine", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                } else if(jsonObject1.getString("option_id").equals("1")) {
                                    String preFieldValue = sharedPrefHelper.getString("qair_conditioner", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                } else if(jsonObject1.getString("option_id").equals("5")) {
                                    String preFieldValue = sharedPrefHelper.getString("qlaptop_desktop_t", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                } else if(jsonObject1.getString("option_id").equals("7")) {
                                    String preFieldValue = sharedPrefHelper.getString("qelectric_fan", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                }
                            }
                            if (questionID.equals("35")) {
                                if(jsonObject1.getString("option_id").equals("3")) {
                                    String preFieldValue = sharedPrefHelper.getString("qmicrowave_oven", "");
                                    if (!preFieldValue.isEmpty()) {
                                        if (preFieldValue.equals("1")) {
                                            checkBox.setChecked(true);
//                                            checkBox.setEnabled(false);
                                        }
                                    }
                                }
                            }


                            if(questionID.equals("54")){
                                checkBox.setEnabled(false);
                            }
                            else if(questionID.equals("44")){
                                if(jsonObject1.getString("option_id").equals("6") && internetUse==1){
                                    checkBox.setVisibility(View.GONE);
                                    checkBox.setChecked(false);//30-01-2021
                                }else if(jsonObject1.getString("option_id").equals("6") && internetUse==2){
                                    checkBox.setVisibility(View.VISIBLE);
                                    checkBox.setChecked(true);
                                    checkBox.setEnabled(false);
                                }else if(jsonObject1.getString("option_id").equals("1") && internetUse==2){
                                    checkBox.setChecked(false);
                                    checkBox.setEnabled(false);
                                }else if(jsonObject1.getString("option_id").equals("2") && internetUse==2){
                                    checkBox.setChecked(false);
                                    checkBox.setEnabled(false);
                                }else if(jsonObject1.getString("option_id").equals("3") && internetUse==2){
                                    checkBox.setChecked(false);
                                    checkBox.setEnabled(false);
                                }else if(jsonObject1.getString("option_id").equals("4") && internetUse==2){
                                    checkBox.setChecked(false);
                                    checkBox.setEnabled(false);
                                }else if(jsonObject1.getString("option_id").equals("5") && internetUse==2){
                                    checkBox.setChecked(false);
                                    checkBox.setEnabled(false);
                                }//
                            }
                            if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>startPosition){
                                selectedOptions=answerModelList.get(startPosition).getOption_id();
                                String[] arraySelectedOptions = selectedOptions.split(",");
                                boolean contains = false;
                                // for shuffle Q8
                                if(questionID.equals("49")) {
                                    contains = Arrays.asList(arraySelectedOptions).contains(checkAlForQ8.get(j).getOption_id());
                                } else {
                                    contains = Arrays.asList(arraySelectedOptions).contains(jsonObject1.getString("option_id"));
                                }
//                                boolean contains = Arrays.asList(arraySelectedOptions).contains(jsonObject1.getString("option_id"));
                                if (questionID.equals("15")) {
                                    qAcc1Response = selectedOptions;
                                }
                                if(questionID.equals("44")){
                                    if(internetUse==2){
                                        if(jsonObject1.getString("option_id").equals("6"))
                                            checkBox.setChecked(true);
                                    }else{
                                        if(contains && !jsonObject1.getString("option_id").equals("6")){
                                            checkBox.setChecked(true);
                                        }
                                    }
                                }
                                else if((questionID.equals("54"))){
                                    selectedOptions=sharedPrefHelper.getString("selectedDurables","");
                                    String[] arraySelectedOptionsn = selectedOptions.split(",");
                                    boolean containsn = Arrays.asList(arraySelectedOptionsn).contains(jsonObject1.getString("option_id"));
                                    if(containsn){
                                        checkBox.setChecked(true);
                                    }
                                }
                                else if((questionID.equals("64"))){
                                    selectedOptions=sharedPrefHelper.getString("selectedDurables","");
                                    String[] arraySelectedOptionsn = selectedOptions.split(",");
                                    boolean containsn = Arrays.asList(arraySelectedOptionsn).contains(jsonObject1.getString("option_id"));
                                    if(containsn){
                                        checkBox.setChecked(true);
                                    }
                                }
                                else if(contains){
                                    if(questionID.equals("113")){
                                        checkedIdForCheckBox=","+selectedOptions;
                                        sharedPrefHelper.setString("rq3e_selected",selectedOptions);
                                    }
                                    if(questionID.equals("49")){
                                        checkedIdForCheckBoxLanguage=","+selectedOptions;
                                    }
                                    checkBox.setChecked(true);
                                }
                            }
                            if((questionID.equals("54"))){
                                selectedOptions=sharedPrefHelper.getString("selectedDurables","");
                                String[] arraySelectedOptionsn = selectedOptions.split(",");
                                boolean containsn = Arrays.asList(arraySelectedOptionsn).contains(jsonObject1.getString("option_id"));
                                if(containsn){
                                    checkBox.setChecked(true);
                                }
                            }
                            row.addView(checkBox);
                            linearLayoutCheckbox.addView(row);
                        }
                        startPosition++;
                        endPosition++;
                        ll_parent.addView(linearLayoutCheckbox);
                        layout2.addView(buttonTerminate);
                        ll_parent.addView(layout2);
                        //ll_parent.addView(buttonTerminate);
                        // onAddCheckBox(jsonObjectQuesType);
                    }
                    //if question_type->4 then its Spinner
                    else if (jsonObjectQuesType.getString("question_type").equals("4")) {
                        TextView txtLabel = new TextView(this);
                        String description=jsonObjectQuesType.getString("question_name");
                        description=description.replaceAll("\\$name",sharedPrefHelper.getString("name","")+" "+sharedPrefHelper.getString("surname", ""));
                        txtLabel.setText(description);
                        txtLabel.setTextSize(14);
                        LinearLayout layout2 = new LinearLayout(context);
                        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        params.gravity = Gravity.RIGHT;
                        params.weight = 1.0f;
                        layout2.setLayoutParams(params);
                        layout2.setOrientation(LinearLayout.HORIZONTAL);
                        //add terminate button below edit text
                        Button buttonTerminate=new Button(this);
                        buttonTerminate.setLayoutParams(params);
                        buttonTerminate.setText("Terminate");
                        buttonTerminate.setTextColor(Color.parseColor("#FFFFFF"));
                        buttonTerminate.setBackgroundResource(R.drawable.btn_terminate_background);
                        buttonTerminate.setAllCaps(false);
                        buttonTerminate.setVisibility(View.GONE);
                        txtLabel.setTypeface(null, Typeface.BOLD);
                        ll_parent.addView(txtLabel);

                        JSONArray jsonArrayOptions = jsonObjectQuesType.getJSONArray("question_options");
                        Spinner spinner=new Spinner(this);
                        spinner.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        txtLabel.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        ArrayList<String> spinnerAL=new ArrayList<>();
                        String selectedOptionsSpinner="";
                        String[] arrayselectedOptionsSpinner=null;
                        if((questionID.equals("50"))){
                            selectedOptionsSpinner=sharedPrefHelper.getString("family_language","");
                            arrayselectedOptionsSpinner = selectedOptionsSpinner.split(",");

                            buttonTerminate.setVisibility(View.GONE);
                            buttonTerminate.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    if(selectedLanguage>0){
                                        showPopupForTerminateSurveyQuestionWise("11", "Ineligible Language");
                                    }else{
                                        Toast.makeText(context,"Please select language",Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                        }
                        else if(questionID.equals("49") || questionID.equals("50") || questionID.equals("51") || questionID.equals("52")){
                            selectedOptionsSpinner=sharedPrefHelper.getString("CWE_Status","");
                            if(selectedOptionsSpinner.equals("1")){
                                spinner.setVisibility(View.GONE);
                                txtLabel.setVisibility(View.GONE);
                            }
                        }
                        else if ((questionID.equals("72"))) {
                            String stayWith = sharedPrefHelper.getString("stayWith", "");
                            if (!stayWith.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                        }
                        else if ((questionID.equals("73"))) {
                            String stayWith = sharedPrefHelper.getString("stayWith", "");
                            if (!stayWith.equals("2")) {
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                        }
                        else if ((questionID.equals("75"))) {
                            String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                            if (!town_village_class.equalsIgnoreCase("Urban")) {
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("71")) {
                            if (!q7aResponse.equals("1")) {
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                            if (selectedCity.equals("")) {
                                spinner.setEnabled(false);
                            }
                        }
                        int internetUse=0;
                        if(jsonObjectQuesType.getString("question_id").equals("84")){
                            Gson gson = new Gson();
                            java.lang.reflect.Type type = new TypeToken<HashMap<String, String>>(){}.getType();
                            HashMap<Integer, String> testHashMap2 = gson.fromJson(sharedPrefHelper.getString("internetUse",""), type);
                            ///JSONObject obj=new JSONObject(sharedPrefHelper.setString("householdMember","objMember.toString()"););
                            if (testHashMap2!=null) {
                                Map<Integer, String> treeMapName = new TreeMap<>(testHashMap2);

                                for (Map.Entry<Integer, String> entry : treeMapName.entrySet()) {
                                    if (entry.getValue().equals("1")) {
                                        internetUse = 1;
                                        break;
                                    }else if(entry.getValue().equals("2")){
                                        internetUse = 2;
                                        //break;
                                    }//
                                }
                            }
                            if (internetUse==2){
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                        }
                           /*if (jsonObjectQuesType.getString("question_id").equals("84")) {
                               String accessInternetOnMobile = sharedPrefHelper.getString("2100f_radio_ids", "");
                               if (accessInternetOnMobile.equals("1")) {
                                   txtLabel.setVisibility(View.VISIBLE);
                                   spinner.setVisibility(View.VISIBLE);
                               } else {
                                   txtLabel.setVisibility(View.GONE);
                                   spinner.setVisibility(View.GONE);
                               }
                           }*/
                        if (questionID.equals("85")) {
                            String lastTimeAccessInternet = sharedPrefHelper.getString("last_time_access_internet", "");
                            if (lastTimeAccessInternet.equals("9") || lastTimeAccessInternet.equals("8")) {
                                txtLabel.setVisibility(View.GONE);
                                spinner.setVisibility(View.GONE);
                            }
                        }
                        if (jsonObjectQuesType.getString("question_id").equals("100")) {
                            ArrayList<String> nameAL = new ArrayList<>();
                            Gson gson = new Gson();
                            java.lang.reflect.Type type = new TypeToken<HashMap<String, String>>(){}.getType();
                            HashMap<Integer, String> testHashMap2 = gson.fromJson(sharedPrefHelper.getString("householdMember","objMember.toString()"), type);
                            HashMap<Integer, String> testHashMap3 = gson.fromJson(sharedPrefHelper.getString("householdMemberAge","objMember.toString()"), type);
                            ///JSONObject obj=new JSONObject(sharedPrefHelper.setString("householdMember","objMember.toString()"););
                            Map<Integer, String> treeMapName = new TreeMap<>(testHashMap2);
                            Map<Integer, String> treeMapName2 = new TreeMap<>(testHashMap3);
                            int spinnerIndex=1;
                            for (Map.Entry<Integer, String> entry : treeMapName2.entrySet()) {
//                                if(sharedPrefHelper.getString("HH_Name","").equals(entry.getValue()) || sharedPrefHelper.getString("CWE_Name","").equals(entry.getValue())) {
//                                    //nameAL.add(entry.getValue() + "-" + spinnerIndex);
//                                    nameAL.add(entry.getValue());
//                                }

                                // condition change 19/06/2023
                                if (Integer.parseInt(entry.getValue()) > 15) {
                                    nameAL.add(treeMapName.get(entry.getKey()));
                                }
                                spinnerIndex++;
                            }
                            nameAL.add(0, getString(R.string.select_option));
                            ArrayAdapter arrayAdapter = new ArrayAdapter(context, R.layout.custom_spinner_dropdown, nameAL);
                            spinner.setAdapter(arrayAdapter);
                            if ( (back_status == true || screen_type.equals("survey_list")) && answerModelList.size() > startPosition) {
                                if(!answerModelList.get(startPosition).getOption_id().equals("0")) {
                                    int position = 0;
                                    int spnposI = 0;
                                    int spnposP = 0;
                                    Map<Integer, String> treeMapAge = new TreeMap<>(testHashMap2);
                                    try {
                                        for (Map.Entry<Integer, String> entry : treeMapAge.entrySet()) {
                                            if (Integer.parseInt(answerModelList.get(startPosition).getOption_id()) - 1 == spnposP) {
                                                position = spnposP;
                                                break;
                                            }
                                            spnposP++;
                                        }
                                        spinner.setSelection(position + 1);
                                    }catch(Exception ex){
                                        Log.e("CWE Error",ex.getMessage());
                                    }

                                }
                            }
                        } else if (jsonObjectQuesType.getString("question_id").equals("71")) {
                            for (int ij = 0; ij < ll_parent.getChildCount(); ij++) {
                                final View childView = ll_parent.getChildAt(ij);
                                spinner.setEnabled(true);
                                if (selectedCity.equals("Bangalore")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 0; k < 28; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==27) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }
//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Chennai")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 27; k < 49; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==48) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }
//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Delhi(Faridabad, Noida, Ghaziabad, Gurgaon)")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 48; k < 73; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==72) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }
//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Hyderabad")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 72; k < 92; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==91) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }
//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Kolkata")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 91; k < 116; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==115) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }
//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Mumbai(Thane, Navi Mumbai, Vasai - Virar)")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
                                    filteredOptions.clear();
                                    for (int k = 115; k < 166; k++) {
                                        try {
                                            String aa = String.valueOf(jsonArrayQuestions);
                                            JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                            JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                            JSONObject jsonObjectOptionValues1 = null;
                                            if (k==164) {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(164);
                                            } else {
                                                jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            }

//                                            JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(k);
                                            String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                            filteredOptions.add(spinnerOption);
                                        } catch (Exception e) {
                                            Log.d("fsdf", "Fail");
                                        }
                                    }

                                    filteredOptions.add(0,"Select Option");

                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }
                                }
                                else if (selectedCity.equals("Other")) {
                                    ArrayList<String> filteredOptions = new ArrayList<>();
//                                                            for (int k = 2; k < 7; k++) {
                                    filteredOptions.clear();
                                    try {
                                        String aa = String.valueOf(jsonArrayQuestions);
                                        JSONObject jsonObjectQuesType1=jsonArrayQuestions.getJSONObject(4);
                                        JSONArray questionOptionsArray = jsonObjectQuesType1.getJSONArray("question_options");
                                        JSONObject jsonObjectOptionValues1 = questionOptionsArray.getJSONObject(questionOptionsArray.length()-1);
                                        String spinnerOption = jsonObjectOptionValues1.getString("option_value");
                                        filteredOptions.add(spinnerOption);
                                    } catch (Exception e) {
                                        Log.d("fsdf", "Fail");
                                    }
//                                                            }

                                    filteredOptions.add(0,"Select Option");


                                    // Update Spinner with the filtered options
                                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                                            context, R.layout.custom_spinner_dropdown, filteredOptions);
                                    spinner.setAdapter(arrayAdapter);
                                    if (answerModelList.size()>=startPosition) {
                                        String selectedName = answerModelList.get(startPosition).getOption_value();
                                        int selectedPosition = filteredOptions.indexOf(selectedName);
                                        if (selectedPosition == -1) {
                                            selectedPosition = 0; // Default to first item if not found
                                        }
                                        spinner.setSelection(selectedPosition);
                                    }

                                }

                                if (selectedCity.equals("Other")) {
                                    if (childView instanceof TextView) {
                                        TextView textView = (TextView) childView;
                                        if (String.valueOf(textView.getId()).equals("76")) {
                                            textView.setVisibility(View.VISIBLE);
                                        }
                                    }
                                    if (childView instanceof EditText) {
                                        EditText editText = (EditText) childView;
                                        if (String.valueOf(editText.getId()).equals("76")) {
                                            editText.setVisibility(View.VISIBLE);
                                        }
                                    }
                                } else {
                                    if (childView instanceof TextView) {
                                        TextView textView = (TextView) childView;
                                        if (String.valueOf(textView.getId()).equals("76")) {
                                            textView.setVisibility(View.GONE);
                                        }
                                    }
                                    if (childView instanceof EditText) {
                                        EditText editText = (EditText) childView;
                                        if (String.valueOf(editText.getId()).equals("76")) {
                                            editText.setVisibility(View.GONE);
                                        }
                                    }
                                }
                            }

                        } else if (jsonObjectQuesType.getString("question_id").equals("50")) {
                            ArrayList<String> nameAL = new ArrayList<>();
                            Map<Integer, String> treeMapName = new TreeMap<>(languageHashMap);
                            int spinnerIndex=1;
                            for (Map.Entry<Integer, String> entry : treeMapName.entrySet()) {
                                nameAL.add(entry.getValue());
                                spinnerIndex++;
                            }
                            sharedPrefHelper.setString("value_of_Q8", nameAL.toString().replace("[","").replace("]",""));
                            nameAL.add(0, getString(R.string.select_option));
                            ArrayAdapter arrayAdapter = new ArrayAdapter(context, R.layout.custom_spinner_dropdown, nameAL);
                            spinner.setAdapter(arrayAdapter);
                            if ( (back_status == true || screen_type.equals("survey_list")) && answerModelList.size() > startPosition) {
                                if(!answerModelList.get(startPosition).getOption_id().equals("0")) {
                                    int position = 0;
                                    int spnposI = 0;
                                    int spnposP = 0;
                                    Map<Integer, String> treeMapLang = new TreeMap<>(languageHashMap);
                                    for (Map.Entry<Integer, String> entry : treeMapLang.entrySet()) {
                                        if (Integer.parseInt(answerModelList.get(startPosition).getOption_id()) == entry.getKey()) {
                                            position = spnposP;
                                            break;
                                        }
                                        spnposP++;
                                    }
                                    spinner.setSelection(position + 1);
                                }
                            }
                        }
                        else {
                           /*for (int j = 0; j < jsonArrayOptions.length(); j++) {
                               spinnerAL.clear();*/
                            if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) <5) {
                                for (int k = 0; k < 1; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=5
                                    && sharedPrefHelper.getInt("ageInYears", 0) <10) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(jsonObjectOptionValues.getString("option_id").equals("1") || jsonObjectOptionValues.getString("option_id").equals("2") || jsonObjectOptionValues.getString("option_id").equals("3")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=10
                                    && sharedPrefHelper.getInt("ageInYears", 0) <11) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(jsonObjectOptionValues.getString("option_id").equals("1") || jsonObjectOptionValues.getString("option_id").equals("2") || jsonObjectOptionValues.getString("option_id").equals("3") || jsonObjectOptionValues.getString("option_id").equals("11")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=11
                                    && sharedPrefHelper.getInt("ageInYears", 0) <15) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(jsonObjectOptionValues.getString("option_id").equals("1") || jsonObjectOptionValues.getString("option_id").equals("2") || jsonObjectOptionValues.getString("option_id").equals("3") || jsonObjectOptionValues.getString("option_id").equals("11") || jsonObjectOptionValues.getString("option_id").equals("4")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=15
                                    && sharedPrefHelper.getInt("ageInYears", 0) <17) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(!jsonObjectOptionValues.getString("option_id").equals("7") && !jsonObjectOptionValues.getString("option_id").equals("8") && !jsonObjectOptionValues.getString("option_id").equals("9") && !jsonObjectOptionValues.getString("option_id").equals("10")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=17
                                    && sharedPrefHelper.getInt("ageInYears", 0) <20) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(!jsonObjectOptionValues.getString("option_id").equals("8") && !jsonObjectOptionValues.getString("option_id").equals("9") && !jsonObjectOptionValues.getString("option_id").equals("10")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=20
                                    && sharedPrefHelper.getInt("ageInYears", 0) <23) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(!jsonObjectOptionValues.getString("option_id").equals("9") && !jsonObjectOptionValues.getString("option_id").equals("10")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("49") && sharedPrefHelper.getInt("ageInYears", 0) >=23) {
                                for (int k = 0; k < 11; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("50") && sharedPrefHelper.getInt("ageInYears", 0) <5) {
                                for (int k = 0; k < 1; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("50") && sharedPrefHelper.getInt("ageInYears", 0) >=5
                                    && sharedPrefHelper.getInt("ageInYears", 0) <10) {
                                for (int k = 0; k < 2; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("50") && sharedPrefHelper.getInt("ageInYears", 0) >=10
                                    && sharedPrefHelper.getInt("ageInYears", 0) <16) {
                                for (int k = 2; k < 7; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(!jsonObjectOptionValues.getString("option_id").equals("3") && !jsonObjectOptionValues.getString("option_id").equals("4") && !jsonObjectOptionValues.getString("option_id").equals("5")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("50") && sharedPrefHelper.getInt("ageInYears", 0) >=16
                                    && sharedPrefHelper.getInt("ageInYears", 0) <25) {
                                for (int k = 2; k < 7; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if(!jsonObjectOptionValues.getString("option_id").equals("3")) {
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("50") && sharedPrefHelper.getInt("ageInYears", 0) >=25) {
                                for (int k = 2; k < 7; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            //not working this condition when no. of family member <=3 then remove option one from spinner
                            else if (jsonObjectQuesType.getString("question_id").equals("72")){
                                int memberInFamily= sharedPrefHelper.getInt("memberInFamily", 0);
                                if (memberInFamily<=3){
                                    for (int j = 1; j < 3; j++) {
                                        JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(j);
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }else{
                                    for (int j = 0; j < 3; j++) {
                                        JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(j);
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("73")) {
                                int memberInFamily= sharedPrefHelper.getInt("memberInFamily", 0);
                                if (memberInFamily==1){
                                    for (int j = 0; j < 1; j++) {
                                        JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(j);
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }else{
                                    for (int j = 0; j < 3; j++) {
                                        JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(j);
                                        String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            else if (jsonObjectQuesType.getString("question_id").equals("51")) {//01-02-2021
                                String currentWorkingStatus=sharedPrefHelper.getString("currentWorkingStatus","");
                                String town_village_class = sharedPrefHelper.getString("town_village_class", "");
                                String currentOccupation = "99";
                                for (int k = 0; k < 40; k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    if (jsonObjectOptionValues.getString("option_type").equalsIgnoreCase(town_village_class)) {
                                       /*if (currentWorkingStatus.equals("1") || currentWorkingStatus.equals("2")) {
                                           if(jsonObjectOptionValues.getString("option_id").equals(currentOccupation)) {
                                               String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                               spinnerAL.add(spinnerOption);
                                           }
                                       }*/
                                        //else{
                                        if(!jsonObjectOptionValues.getString("option_id").equals(currentOccupation)) {
                                            String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                            spinnerAL.add(spinnerOption);
                                        }
                                        //}
                                    }
                                }
                            } else if (jsonObjectQuesType.getString("question_id").equals("80")) {
                                if(questionID.equals("80") && answerModelList.size()<startPosition || questionID.equals("80") && checkAlForQ8ai.size()<=0) {
                                    checkAlForQ8ai.clear();
                                    for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                        JSONObject jsonObject1 = jsonArrayOptions.getJSONObject(k);
                                        AnswerModel answerModel = new AnswerModel();
                                        answerModel.setOption_value(jsonObject1.getString("option_value"));
                                        answerModel.setOption_id(jsonObject1.getString("option_id"));
                                        checkAlForQ8ai.add(answerModel);
                                    }
                                    Collections.shuffle(checkAlForQ8ai);
                                }

                                for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                    String spinnerOption = checkAlForQ8ai.get(k).getOption_value();
                                    spinnerAL.add(spinnerOption);
                                }
                            }
                            else {
                                for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                    JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                    String spinnerOption = jsonObjectOptionValues.getString("option_value");
                                    if ((questionID.equals("50"))) {
                                        boolean contains = Arrays.asList(arrayselectedOptionsSpinner).contains(jsonObjectOptionValues.getString("option_id"));
                                        if (contains) {
                                            spinnerAL.add(spinnerOption);
                                        }
                                    } else {
                                        spinnerAL.add(spinnerOption);
                                    }
                                }
                            }
                            spinnerAL.add(0, getString(R.string.select_option));
                            ArrayAdapter arrayAdapter = new ArrayAdapter(this, R.layout.custom_spinner_dropdown, spinnerAL);
                            spinner.setAdapter(arrayAdapter);
                            if (spinner.getVisibility() == View.VISIBLE) {
                                if ((back_status == true || screen_type.equals("survey_list")) && answerModelList.size() > startPosition) {
                                    // spinner.setSelection(Integer.parseInt(answerModelList.get(startPosition).getOption_id()));
                                    int spinnerpos=0;
                                    boolean isBreak=false;
                                    if(!answerModelList.get(startPosition).getOption_id().equals("0")) {
                                        for (int j = 0; j < spinnerAL.size(); j++) {
                                            for (int k = 0; k < jsonArrayOptions.length(); k++) {
                                                JSONObject jsonObjectOptionValues = jsonArrayOptions.getJSONObject(k);
                                                String spinnerOptionOptionID = jsonObjectOptionValues.getString("option_id");
                                                if (spinnerOptionOptionID.equals(answerModelList.get(startPosition).getOption_id()) && spinnerAL.get(j).equals(jsonObjectOptionValues.getString("option_value"))) {
                                                    //spinnerpos++;
                                                    isBreak = true;
                                                    break;
                                                }
                                            }
                                            if (isBreak) {
                                                break;
                                            } else {
                                                if (spinnerpos < spinnerAL.size() - 1) {
                                                    spinnerpos++;
                                                }
                                            }
                                        }
                                    }
                                    //spinner.setSelection(Integer.parseInt(answerModelList.get(startPosition).getOption_id()));
                                    spinner.setSelection(spinnerpos);
                                    if (questionID.equals("80")) {
                                        sharedPrefHelper.setString("value_of_Q8ai", spinner.getSelectedItem().toString());
                                    }
                                    /*if (questionID.equals("71")) {
                                        if (!q7ai2Response.isEmpty()) {
                                            int pos = Integer.parseInt(q7ai2Response);
                                            spinner.setSelection(pos);
                                        } else {
                                            spinner.setSelection(spinnerpos);
                                        }
                                    }*/
                                }
                            }
                        }
                        // if (questionID.equals("84")) {
                        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override
                            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                                try {
                                    if (jsonObjectQuesType.getString("question_id").equals("84")) {
                                        long spinnerID=spinner.getSelectedItemId();
                                        for (int v = 0; v < ll_parent.getChildCount(); v++) {
                                            final View childView = ll_parent.getChildAt(v);
                                            sharedPrefHelper.setString("last_time_access_internet", Long.toString(spinnerID));
                                            if (childView instanceof Spinner) {
                                                Spinner spinner = (Spinner) childView;
                                                if(String.valueOf(spinner.getId()).equals("85")){
                                                    if (sharedPrefHelper.getString("last_time_access_internet", "").equals("9") || sharedPrefHelper.getString("last_time_access_internet", "").equals("8")){
                                                        spinner.setVisibility(View.GONE);
                                                    }else{
                                                        spinner.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                            else if (childView instanceof TextView) {
                                                TextView textView = (TextView) childView;
                                                if(String.valueOf(textView.getId()).equals("85")){
                                                    if (sharedPrefHelper.getString("last_time_access_internet", "").equals("9") || sharedPrefHelper.getString("last_time_access_internet", "").equals("8")){
                                                        textView.setVisibility(View.GONE);
                                                    }else{
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    else if (jsonObjectQuesType.getString("question_id").equals("74")){
                                        long spinnerID=spinner.getSelectedItemId();
                                        for (int v = 0; v < ll_parent.getChildCount(); v++) {
                                            final View childView = ll_parent.getChildAt(v);
                                            sharedPrefHelper.setString("selectedAsRented", Long.toString(spinnerID));
                                            if (childView instanceof TextView) {
                                                TextView textView = (TextView) childView;
                                                if(String.valueOf(textView.getId()).equals("117")||String.valueOf(textView.getId()).equals("119")){
                                                    if (sharedPrefHelper.getString("selectedAsRented", "").equals("2")){
                                                        textView.setVisibility(View.VISIBLE);
                                                    }else{
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                            else if (childView instanceof EditText) {
                                                EditText editText = (EditText) childView;
                                                if(String.valueOf(editText.getId()).equals("117")||String.valueOf(editText.getId()).equals("119")){
                                                    if (sharedPrefHelper.getString("selectedAsRented", "").equals("2")){
                                                        editText.setVisibility(View.VISIBLE);
                                                    }else{
                                                        editText.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    else if (jsonObjectQuesType.getString("question_id").equals("50")){
                                        selectedLanguage=(int)spinner.getSelectedItemId();
                                    } else if (jsonObjectQuesType.getString("question_id").equals("80")) {
                                        sharedPrefHelper.setString("value_of_Q8ai", spinner.getSelectedItem().toString());
                                        for (int v = 0; v < ll_parent.getChildCount(); v++) {
                                            final View childView = ll_parent.getChildAt(v);
                                            if (childView instanceof TextView) {
                                                TextView textView = (TextView) childView;
                                                if (textView.getId()==8999) {
                                                    if (!sharedPrefHelper.getString("value_of_Q8ai","").equalsIgnoreCase("Select Option")) {
                                                        textView.setText("LMOS  = " + sharedPrefHelper.getString("value_of_Q8ai", ""));
                                                    } else {
                                                        textView.setText("LMOS  = ");
                                                    }
                                                }
                                            }
                                        }
                                    } else if (jsonObjectQuesType.getString("question_id").equals("71")) {
                                        long spinnerID=spinner.getSelectedItemId();
                                        String spinnerValue = spinner.getSelectedItem().toString();
                                        if (spinnerValue.equals("Other Club")) {
                                            for (int v = 0; v < ll_parent.getChildCount(); v++) {
                                                final View childView = ll_parent.getChildAt(v);
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (textView.getId()==77) {
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView = (EditText) childView;
                                                    if (textView.getId()==77) {
                                                        textView.setVisibility(View.VISIBLE);
                                                    }
                                                }
                                            }
                                        } else {
                                            for (int v = 0; v < ll_parent.getChildCount(); v++) {
                                                final View childView = ll_parent.getChildAt(v);
                                                if (childView instanceof TextView) {
                                                    TextView textView = (TextView) childView;
                                                    if (textView.getId()==77) {
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                                if (childView instanceof EditText) {
                                                    EditText textView = (EditText) childView;
                                                    if (textView.getId()==77) {
                                                        textView.setVisibility(View.GONE);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }

                            }
                            @Override
                            public void onNothingSelected(AdapterView<?> adapterView) {

                            }
                        });
                        //}

                        startPosition++;
                        endPosition++;
                        ll_parent.addView(spinner);
                        layout2.addView(buttonTerminate);
                        ll_parent.addView(layout2);
                        //ll_parent.addView(buttonTerminate);
                        // onAddSpinner(jsonObjectQuesType);
                    }
                    ////if question_type->5 then its Button
                    else if (jsonObjectQuesType.getString("question_type").equals("5")) {
                        Button button=new Button(this);
                        TextView textView=new TextView(this);
                        textView.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        button.setText(jsonObjectQuesType.getString("question_name"));
                        button.setTypeface(null, Typeface.BOLD);
                        button.setTextColor(Color.WHITE);
                        button.setBackgroundResource(R.drawable.btn_background);

                        button.setVisibility(View.VISIBLE);
                        textView.setVisibility(View.VISIBLE);
                        ll_parent.addView(button);
                        ll_parent.addView(textView);
                        isGPSClicked=1;
                        textView.setText("Latitude: "+sharedPrefHelper.getString("LAT", "") +"\n"+
                                "Longitude: "+sharedPrefHelper.getString("LONG", ""));
                        button.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                checkGPSEnable();
                                if(isGPS==true){
                                    isGPSClicked=2;
                                    textView.setText("Latitude: "+sharedPrefHelper.getString("LAT", "") +"\n"+
                                            "Longitude: "+sharedPrefHelper.getString("LONG", ""));
                                }
                            }
                        });
                    }
                    //if question_type->6 then its Text View
                    else if (jsonObjectQuesType.getString("question_type").equals("6")) {
                        TextView textView=new TextView(this);
                        textView.setId(Integer.parseInt(jsonObjectQuesType.getString("question_id")));
                        String description=jsonObjectQuesType.getString("question_name");
                        description=description.replaceAll("\\$name",sharedPrefHelper.getString("interviewer_name",""));
                        description=description.replaceAll("\\$agency",sharedPrefHelper.getString("agency_name",""));
                        if((back_status==true || screen_type.equals("survey_list")) && answerModelList.size()>i){
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            textView.setText(Html.fromHtml(description, Html.FROM_HTML_MODE_COMPACT));
                        } else {
                            textView.setText(Html.fromHtml(description));
                        }
                        //textView.setText(jsonObjectQuesType.getString("question_name"));
                        ll_parent.addView(textView);
                    }

//                    if (jsonObjectQuesType.getString("question_id").equals("105")) {
//                        startRecordingAnimation();
//                        startRecordingQuestionAudio();
//                    }

                    if (screen_id.equals("9") && jsonObjectQuesType.getString("question_id").equals("80")) {
                        for (int iij=0; iij<2; iij++) {
                            TextView textView = new TextView(this);
                            LinearLayout.LayoutParams buttonLayoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                            buttonLayoutParams.setMargins(0, 20, 0, 0);
                            if (iij==0) {
                                textView.setText("LSAH = " + sharedPrefHelper.getString("value_of_Q8", ""));
                                textView.setLayoutParams(buttonLayoutParams);
                            } else {
                                textView.setId(8999);
                                if (!sharedPrefHelper.getString("value_of_Q8ai","").equalsIgnoreCase("Select Option")) {
                                    textView.setText("LMOS  = " + sharedPrefHelper.getString("value_of_Q8ai", ""));
                                } else {
                                    textView.setText("LMOS  = ");
                                }
                            }
                            ll_parent.addView(textView);
                        }
                        LinearLayout.LayoutParams buttonLayoutParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        buttonLayoutParams.setMargins(0, 20, 0, 0);
                        buttonLayoutParams.gravity=Gravity.END;
                        Button buttonTerminate=new Button(this);
                        buttonTerminate.setLayoutParams(buttonLayoutParams);
                        buttonTerminate.setText("Terminate");
                        buttonTerminate.setTextColor(Color.parseColor("#FFFFFF"));
                        buttonTerminate.setBackgroundResource(R.drawable.btn_terminate_background);
                        buttonTerminate.setAllCaps(false);
                        buttonTerminate.setVisibility(View.GONE);

                        buttonTerminate.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if(!sharedPrefHelper.getString("value_of_Q8ai", "").equals("")){
                                    showPopupForTerminateSurveyQuestionWise("11", "Ineligible Language");
                                }else{
                                    Toast.makeText(context,"Please select Mother Tongue",Toast.LENGTH_LONG).show();
                                }
                            }
                        });

                        ll_parent.addView(buttonTerminate);
                    }
                }
            }
            if(isBack_disable==true && Integer.parseInt(screen_id)<11){
                btn_previous.setEnabled(false);
            }else{
                btn_previous.setEnabled(true);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void showPopupForDataEraseEditText(int questionid,String value,EditText editText,int position) {
        String msg="";
        if(questionid==32 && sharedPrefHelper.getString("application_type", "").equals("pp")){
            msg="If you change no. of members then all members data will remove and you have to submit again";
        }
        else if(questionid==57777){
            msg="If you change no. of tv then all tv data will remove and you have to submit again";
        }
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText(msg)
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if(questionid==32&& sharedPrefHelper.getString("application_type", "").equals("pp")){
                            answerModelHouseholdMemberList.clear();
                            answerModelHouseholdMemberListTotal.clear();
                            sharedPrefHelper.setString("CWE_Yes","0");
                            sharedPrefHelper.setString("HH_Yes","0");
                            sharedPrefHelper.setString("CWE_Name","");
                            sharedPrefHelper.setString("HH_Name","");
                            answerModelList.get(position).setOption_value(editText.getText().toString().trim());
                        }
                        else if(questionid==57777){
                            answerModelTVList.clear();
                            answerModelTVListTotal.clear();
                            answerModelList.get(position).setOption_value(editText.getText().toString().trim());
                        }
                        sDialog.dismiss();

                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        editText.setText(value);
                        sDialog.dismiss();
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }
    private void showPopupForDataEraseRadio(int questionid, RadioGroup radiogroup,String value) {
        String msg="";
        msg="If you change CWE status then all data will remove and you have to submit again";
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText(msg)
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if(questionid==23){
                            ArrayList<AnswerModel> list= new ArrayList<>();
                            if (jsonArrayScreen != null) {
                                for (int i=0;i<25;i++)
                                {
                                    if(answerModelList.size()>i) {
                                        list.add(answerModelList.get(i));
                                    }else{
                                        break;
                                    }
                                }
                            }
                            answerModelList.clear();
                            answerModelList=list;
                            answerModelHouseholdMemberList.clear();
                            answerModelHouseholdMemberListTotal.clear();
                            answerModelTVList.clear();
                            answerModelTVListTotal.clear();
                            sharedPrefHelper.setString("CWE_Status",value);
                            sharedPrefHelper.setString("CWE_Yes","0");
                            sharedPrefHelper.setString("HH_Yes","0");
                            sharedPrefHelper.setString("CWE_Name","");
                            sharedPrefHelper.setString("HH_Name","");
                            sqliteHelper.updateGroupDataInTable("survey", "survey_id", survey_id);
                            if(value.equalsIgnoreCase("1")){
                                        /*jsonArrayScreen.remove(11);
                                        jsonArrayScreen.remove(11);*/
                                try{
                                    JSONArray jlist = new JSONArray();
                                    int len = jsonArrayScreen.length();
                                    if (jsonArrayScreen != null) {
                                        for (int i = 0; i < len; i++) {
                                            if (i != 11 && i != 12) {
                                                jlist.put(jsonArrayScreen.get(i));
                                            }
                                        }
                                    }
                                    if(jlist.length()>=23) {
                                        jsonArrayScreen = jlist;
                                    }
                                    totalScreen = jsonArrayScreen.length();
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            }
                            else{
                                try {
                                    //jsonArrayScreen=new JSONArray();
                                    jsonArrayScreen=jsonQuestions.getJSONArray("group").getJSONObject(0).getJSONArray("screens");
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                                totalScreen=jsonArrayScreen.length();
                            }
                        }
                        sDialog.dismiss();
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        try {
                            radiogroup.clearCheck();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }

    private void openDialogForAgeConfirmation(EditText editText,String value) {
        /*final AlertDialog.Builder builder = new AlertDialog.Builder(context);
        //new AlertDialog.Builder(context).setTitle("Alert!")
        builder.setMessage(value)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        //TODO here
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        //TODO here
                        editText.setText("");
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert).show();
        builder.setCancelable(false);*/
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Alert!")
                .setContentText(value)
                .setConfirmText("Yes")
                .setCancelText("No")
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
                        editText.setText("");
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }
    private void openDialogForAgeConfirmationSpinner(String value) {

        final AlertDialog.Builder builder = new AlertDialog.Builder(context);
        //new AlertDialog.Builder(context).setTitle("Alert!")
        builder.setMessage(value)
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        //TODO here
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        //TODO here
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert).show();
        builder.setCancelable(false);
    }

    private void startRecording() {
        if (checkPermission()) {
            mediaRecorder = new MediaRecorder();
            IntentFilter intentFilter = new IntentFilter(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED);
            registerReceiver(mBluetoothScoReceiver, intentFilter);
            audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
            // Start Bluetooth SCO.
            audioManager.setMode(audioManager.MODE_NORMAL);
            audioManager.setBluetoothScoOn(true);
            audioManager.startBluetoothSco();
            // Stop Speaker.
            audioManager.setSpeakerphoneOn(false);
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            File audioFile = new File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), timeStamp + ".mp3");
//            AudioSavePathInDevice = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" +
//                    timeStamp + ".mp3";

//            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());

            AudioSavePathInDevice = audioFile.getAbsolutePath();

            MediaRecorderReady();
            try {

                mediaRecorder.prepare();
                mediaRecorder.start();
                isRecording = true;

            } catch (IllegalStateException e) {
                // TODO Auto-generated catch block
                //Toast.makeText(context, "Recording Failed", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
                isRecording = false;
            } catch (IOException e) {
                // TODO Auto-generated catch block
                // Toast.makeText(context, "Recording Failed", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
                isRecording = false;
            }
        } else {
            requestPermission();
            // Toast.makeText(this, "Failed to create recording folder.", Toast.LENGTH_SHORT).show();
            isRecording = false;
        }
    }
    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                //mediaRecorder.release();
                //mediaRecorder = null;
            } catch (Exception e) {
                // Add your handling here.
                e.printStackTrace();
            }
        }
        sharedPrefHelper.setString("AudioSavePathInDevice",AudioSavePathInDevice);
        sqliteHelper.updateAudioFileInTable("survey", survey_id, AudioSavePathInDevice);
        //Toast.makeText(context, ""+AudioSavePathInDevice, Toast.LENGTH_SHORT).show();
    }
    public boolean checkPermission() {
        int result = ContextCompat.checkSelfPermission(context,
                WRITE_EXTERNAL_STORAGE);
        int result1 = ContextCompat.checkSelfPermission(context,
                RECORD_AUDIO);
        return result == PackageManager.PERMISSION_GRANTED &&
                result1 == PackageManager.PERMISSION_GRANTED;
    }
    private void requestPermission() {
        ActivityCompat.requestPermissions(this, new
                String[]{WRITE_EXTERNAL_STORAGE, RECORD_AUDIO}, RequestPermissionCode);
    }
    public void MediaRecorderReady() {
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.DEFAULT);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.OutputFormat.AMR_NB);
        mediaRecorder.setOutputFile(AudioSavePathInDevice);
    }

    private BroadcastReceiver mBluetoothScoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int state = intent.getIntExtra(AudioManager.EXTRA_SCO_AUDIO_STATE, -1);
            System.out.println("ANDROID Audio SCO state: " + state);
            if (AudioManager.SCO_AUDIO_STATE_CONNECTED == state) {
                /*
                 * Now the connection has been established to the bluetooth device.
                 * Record audio or whatever (on another thread).With AudioRecord you can record with an object created like this:
                 * new AudioRecord(MediaRecorder.AudioSource.MIC, 8000, AudioFormat.CHANNEL_CONFIGURATION_MONO,
                 * AudioFormat.ENCODING_PCM_16BIT, audioBufferSize);
                 *
                 * After finishing, don't forget to unregister this receiver and
                 * to stop the bluetooth connection with am.stopBluetoothSco();
                 */
            } else {
            }
        }
    };

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home){
            //finish();
            try {
                /*if(endScreenPosition==totalScreen){
                    startPosition=startPosition-1;
                }else{
                    startPosition=startPosition-length;
                }*/
                startScreenPosition=startScreenPosition-1;
                endScreenPosition=endScreenPosition-1;
                /*endPosition=startPosition;
                startPosition=endPosition-length;
                //endPosition = endPosition + length;
                sharedPrefHelper.setInt("endPosition", endPosition);
                Log.e(TAG, "Position >>> endPosition >>>" + endPosition + "startPosition >>>" + startPosition);*/
                back_status=true;

                if(endScreenPosition<=0){
                    Intent intentHom= new Intent(HouseholdSurveyActivity.this, ClusterDetails.class);
                    startActivity(intentHom);
                    finish();
                }else{
                    btn_next.setText("Next");
                    startPosition=startPosition-(endPosition+Integer.parseInt(arrayScreenWiseQuestionModel.get(startScreenPosition).getquestions()));
                    questionsPopulate();
                }
            }catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (item.getItemId()==R.id.stop_survey) {
            String screen_id = sharedPrefHelper.getString("screen_id", "");
            /*if (screen_id.equals("1")||screen_id.equals("2")||screen_id.equals("3")||screen_id.equals("4") ||screen_id.equals("5")||screen_id.equals("6")||screen_id.equals("7")||screen_id.equals("8")||screen_id.equals("9")) {
                Toast.makeText(context, "You can't halt survey from this screen.", Toast.LENGTH_LONG).show();
            } else {*/
            showPopupForTerminateSurvey();
            //}
        }
        if (item.getItemId()==R.id.home_icon) {
            Intent intentMainMenu=new Intent(context, MainMenu.class);
            intentMainMenu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intentMainMenu);
            finish();
        }
        return super.onOptionsItemSelected(item);
    }


    private void showPopupForTerminateCheckBox(CheckBox checkBox) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText("Want to Halt/Terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion("10",0,"Ineligible DTH Connection (Free/Paid)");
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        checkBox.setChecked(false);
                        sDialog.dismiss();
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }


    private void showPopupForTerminateSurvey() {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText("Want to Halt/Terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion("",0,"");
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

    private void showPopupForTerminateForTV(String id, String terminationCode, String terminationMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
//        pDialog.setTitleText("Electricity required in durables for continue the survey")
        pDialog.setTitleText(""+terminationMssg+" required in durables for continue the survey")
                .setContentText("Want to terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
//                        setTerminattion(id,0,"Electricity required in durables");
                        setTerminattion(id,0,terminationCode);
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

    private void showPopupForTerminateForTV2(String id, String terminationCode, String terminationMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
//        pDialog.setTitleText("Electricity required in durables for continue the survey")
        pDialog.setTitleText(terminationMssg)
                .setContentText("Want to terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
//                        setTerminattion(id,0,"Electricity required in durables");
                        setTerminattion(id,0,terminationCode);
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


    private void showPopupForError(String data) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Alert!")
                .setContentText(data)
                .setConfirmText("OK")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        //setTerminattion("");
                    }
                })
                /*.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                    }
                })*/
                .show();
        pDialog.setCancelable(false);
    }

    private void showPopupForTerminateSurveyQuestionWise(String id, String reason) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText("Want to Halt/Terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        btnNext();
                        setTerminattion(id,0,reason);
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu, menu);
        /*hide and show toolbar items*/
        //if (screen_type.equalsIgnoreCase("survey")) {
        String screen_id=sharedPrefHelper.getString("screen_id", "");
        if (screen_id.equals("1")||screen_id.equals("2")||screen_id.equals("3")){
            MenuItem item_stop_survey = menu.findItem(R.id.stop_survey);
            item_stop_survey.setVisible(false);
        }else{
            MenuItem item_stop_survey = menu.findItem(R.id.stop_survey);
            item_stop_survey.setVisible(true);
            //item_stop_survey.setVisible(true);
        }
        MenuItem item_logout=menu.findItem(R.id.logout);
        item_logout.setVisible(false);
        //}

        return true;
    }

    private void startRecordingAnimation(int type) {
        Animation animation=null;
        if(type==2){
            animation = new AlphaAnimation((float) 0, 0); //to change visibility from visible to invisible
        }else{
            animation = new AlphaAnimation((float) 0.5, 0); //to change visibility from visible to invisible
        }
        animation.setDuration(1000); //1 second duration for each animation cycle
        animation.setInterpolator(new LinearInterpolator());
        animation.setRepeatCount(Animation.INFINITE); //repeating indefinitely
        animation.setRepeatMode(Animation.REVERSE); //animation will start from end point once ended.
        iv_recording.startAnimation(animation); //to start animation
    }
    public void checkGPSEnable(){
        new GpsUtils(this).turnGPSOn(new GpsUtils.onGpsListener() {
            @Override
            public void gpsStatus(boolean isGPSEnable) {
                // turn on GPS
                isGPS = isGPSEnable;
            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            if (requestCode == AppConstants.GPS_REQUEST) {
                isGPS = true; // flag maintain before get location
            }
        }
        else if (resultCode == Activity.RESULT_CANCELED) {
            if (requestCode == AppConstants.GPS_REQUEST) {
                isGPS=false;
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e("pause","onpause Called");
        unregisterReceiver(mBluetoothScoReceiver);
        // Stop Bluetooth SCO.
        audioManager.stopBluetoothSco();
        audioManager.setMode(audioManager.MODE_NORMAL);
        audioManager.setBluetoothScoOn(false);
        // Start Speaker.
        audioManager.setSpeakerphoneOn(true);
    }
    protected OnBackPressedListener onBackPressedListener;

    public interface OnBackPressedListener {
        void doBack();
    }

    public void setOnBackPressedListener(OnBackPressedListener onBackPressedListener) {
        this.onBackPressedListener = onBackPressedListener;
    }

    @Override
    public void onBackPressed() {
        if (onBackPressedListener != null)
            onBackPressedListener.doBack();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("destroy call", "destroy calling");
        onBackPressedListener = null;
        stopRecording();
        stopRecording2();
    }
    @Override
    public void passDataToActivity(ArrayList<ArrayList<AnswerModel>> answerModelListTotal,ArrayList<AnswerModel> answerModelList,int type,int mode){
        // Log.e("Fragment Dismissed",someValue);
        onBackPressedListener = null;
        btn_next.setEnabled(true);
        if(type==1){
            //answerModelHouseholdMemberList.clear();
            ArrayList<ArrayList<AnswerModel>> answerModelListNTotal=answerModelListTotal;
            ArrayList<AnswerModel> answerModelListN=answerModelList;
            answerModelHouseholdMemberList=answerModelListN;
            answerModelHouseholdMemberListTotal=answerModelListNTotal;
        }
        else if(type==2){
            //answerModelTVList.clear();
            ArrayList<ArrayList<AnswerModel>> answerModelListNTotal=answerModelListTotal;
            ArrayList<AnswerModel> answerModelListN=answerModelList;
            answerModelTVList=answerModelListN;
            answerModelTVListTotal=answerModelListNTotal;
        }
        if(mode==2){
            btnPreviousFragment();
        }else{
            questionsPopulate();
        }
        //textView.setText(someValue);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (agentWeb != null) {
            agentWeb.getWebLifeCycle().onResume();
        }
        IntentFilter intentFilter = new IntentFilter(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED);
        registerReceiver(mBluetoothScoReceiver, intentFilter);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        // Start Bluetooth SCO.
        audioManager.setMode(audioManager.MODE_NORMAL);
        audioManager.setBluetoothScoOn(true);
        audioManager.startBluetoothSco();
        // Stop Speaker.
        audioManager.setSpeakerphoneOn(false);

    }

    // QR Code Popup
    private void showQRCode(){
        qrDialog = new Dialog(this);
        qrDialog.setContentView(R.layout.custom_qr_layout);
        qrDialog.setCancelable(false);
        qrDialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.float_transparent)));
        WindowManager.LayoutParams params = qrDialog.getWindow().getAttributes();
        params.gravity = Gravity.CENTER | Gravity.CENTER_HORIZONTAL;
        ImageView ivCancelImage = qrDialog.findViewById(R.id.ivCancelImage);
        ImageView idIVQrcode = qrDialog.findViewById(R.id.idIVQrcode);
        TextView txt_survey_id = qrDialog.findViewById(R.id.txt_survey_id);
        TextView txt_cluster_id = qrDialog.findViewById(R.id.txt_cluster_id);
        txt_survey_id.setText("Survey id : "+survey_id);
        txt_cluster_id.setText("Cluster : "+sharedPrefHelper.getString("cluster_no", ""));
        generateQR(idIVQrcode);
        ivCancelImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intentSurveyActivity1 = new Intent(context, NextSurvey.class);
                startActivity(intentSurveyActivity1);
                finish();
                qrDialog.dismiss();
            }
        });
        qrDialog.show();
        qrDialog.setCancelable(false);
    }

    private void generateQR(ImageView idIVQrcode) {
        Bitmap bitmap;
        QRGEncoder qrgEncoder;

        WindowManager manager = (WindowManager) getSystemService(WINDOW_SERVICE);

        // initializing a variable for default display.
        Display display = manager.getDefaultDisplay();

        // creating a variable for point which
        // is to be displayed in QR Code.
        Point point = new Point();
        display.getSize(point);

        // getting width and
        // height of a point
        int width = point.x;
        int height = point.y;

        // generating dimension from width and height.
        int dimen = width < height ? width : height;
        dimen = dimen * 3 / 4;

        // setting this dimensions inside our qr code
        // encoder to generate our qr code.
        String qr_data = survey_id+","+sharedPrefHelper.getString("cluster_no", "")+","+Encrypted_User_name+","+sharedPrefHelper.getString("town_village_class", "")+","+sharedPrefHelper.getString("interviewer_id", "");
        qrgEncoder = new QRGEncoder(qr_data, null, QRGContents.Type.TEXT, dimen);
//        qrgEncoder.setColorBlack(R.color.color_white);
//        qrgEncoder.setColorWhite(R.color.color_black);
        try {
            // Getting QR-Code as Bitmap
            bitmap = qrgEncoder.getBitmap();
            // Setting Bitmap to ImageView
            idIVQrcode.setImageBitmap(bitmap);
        } catch (Exception e) {
            Log.v(TAG, e.toString());
        }
    }

    private void showPopupForCWEEducationNotMatched2(String radioButtonText) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        pDialog.setTitleText("You can't make CWE")
                .setContentText(radioButtonText)
                .setConfirmText("Ok")
                //.setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        sDialog.dismiss();
                        try {
//                            radiogroup.clearCheck();
                        } catch (Exception e) {
                            e.printStackTrace();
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
        pDialog.setCancelable(false);
    }

    public static boolean containsOnlyDots(String input) {
        if (TextUtils.isEmpty(input)) {
            return false; // Return false if input is empty or null
        }
        return Pattern.matches(DOT_REGEX, input);
    }


    private void startRecordingAnimation() {
        Animation animation = new AlphaAnimation((float) 0.5, 0); //to change visibility from visible to invisible
        animation.setDuration(1000); //1 second duration for each animation cycle
        animation.setInterpolator(new LinearInterpolator());
        animation.setRepeatCount(Animation.INFINITE); //repeating indefinitely
        animation.setRepeatMode(Animation.REVERSE); //animation will start from end point once ended.
        iv_recording.startAnimation(animation); //to start animation
    }

    private void startRecordingQuestionAudio() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(new Intent(this, RecordingService.class));
        } else {
            startService(new Intent(this, RecordingService.class));
        }
    }

    private void stopRecording2() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                //mediaRecorder.release();
                //mediaRecorder = null;
            } catch (Exception e) {
                // Add your handling here.
                e.printStackTrace();
            }
        }
//        sharedPrefHelper.setString("AudioSavePathInDevice", QuestionAudioSavePathInDevice);
//        sqliteHelper.updateAudioFileInTable("survey", survey_id, QuestionAudioSavePathInDevice);
//        sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"1",surveyStartTime);
        //Toast.makeText(context, ""+AudioSavePathInDevice, Toast.LENGTH_SHORT).show();
    }

    public boolean isServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningServiceInfo> services = manager.getRunningServices(Integer.MAX_VALUE);
        for (ActivityManager.RunningServiceInfo service : services) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }







    private void showPopupForTerminateSurveyOnRadio(String id,String radioButtonText,
                                                    RadioGroup radiogroup,int groupID) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Are you sure?")
                .setContentText("Want to terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion(id,groupID,radioButtonText);
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        try {
                            radiogroup.clearCheck();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }


    private void showPopupForTerminateDynamic(String id, RadioGroup radiogroup,
                                              String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText(mssg)
                .setContentText("Want to terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion(id,0,autoCodeMssg);
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if (radiogroup!=null) {
                            if (!autoCodeMssg.equals("Non eligible premium listing")) {
                                radiogroup.clearCheck();
                            }
                        }
                        sDialog.dismiss();
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }


    public void setTerminattion(String id, int groupID,String radioButtonText) {
        stopRecording();
        stopRecording2();
        if (isServiceRunning(RecordingService.class)) {
//                        sharedPrefHelper.setString("FieldName",fieldName);
//                        sharedPrefHelper.setString("SurveyIdRecording",survey_id);
            // Service is still running
            sharedPrefHelper.setString("AudioSavePathInDevice", QuestionAudioSavePathInDevice);
//            sqliteHelper.updateAudioFileInTable("survey", survey_id, QuestionAudioSavePathInDevice);
            sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"3",surveyStartTime, sharedPrefHelper.getString("state_id", "0"), sharedPrefHelper.getString("application_type", ""));
            Intent serviceIntent = new Intent(HouseholdSurveyActivity.this, RecordingService.class);
            stopService(serviceIntent);

        }
        Intent intentTerminate = new Intent(context, TerminateActivity.class);
        intentTerminate.putExtra("screen_type", "terminate");
        intentTerminate.putExtra("radio_button_id", id);//termination id
        intentTerminate.putExtra("radioButtonText", radioButtonText);//termination reason
        Toast.makeText(HouseholdSurveyActivity.this, ""+radioButtonText, Toast.LENGTH_SHORT).show();
        intentTerminate.putExtra("answerModelList", answerModelList);
        intentTerminate.putExtra("answerFamilyMemberModelList", answerModelHouseholdMemberListTotal);
        intentTerminate.putExtra("answerTVModelList", answerModelTVListTotal);
        intentTerminate.putExtra("AudioSavePathInDevice", AudioSavePathInDevice);
        intentTerminate.putExtra("groupID", groupID);
        intentTerminate.putExtra("termination_reason", groupID);
        intentTerminate.putExtra("screen_id", sharedPrefHelper.getString("screen_id", ""));
        intentTerminate.putExtra("survey_start_time", surveyStartTime);
        startActivity(intentTerminate);
        finish();
        /*//save data in to local DB.
        Gson gson = new Gson();
        String listString = gson.toJson(
                answerModelList,
                new TypeToken<ArrayList<AnswerModel>>() {
                }.getType());
        try {
            JSONArray json_array = null;
            JSONObject json_object = null;
            try {
                json_array = new JSONArray(listString);
                json_object = new JSONObject();
                json_object.put("user_id", sharedPrefHelper.getString("user_id", ""));
                json_object.put("survey_id", survey_id);
                if (!id.equals("")) {
                    json_object.put("reason", id);
                }
                json_object.put("survey_data", json_array);
                Log.e(TAG, "onClick: " + json_object.toString());

                sqliteHelper.saveSurveyDataInTable(json_object, survey_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            intentTerminate.putExtra("json_object", json_object.toString());
            startActivity(intentTerminate);
        } catch (Exception e) {
        e.printStackTrace();
        }*/
    }

    public void setTerminattion2(String id, int groupID,String radioButtonText,String date, String time) {
        stopRecording();
        stopRecording2();
        if (isServiceRunning(RecordingService.class)) {
//                        sharedPrefHelper.setString("FieldName",fieldName);
//                        sharedPrefHelper.setString("SurveyIdRecording",survey_id);
            // Service is still running
            sharedPrefHelper.setString("AudioSavePathInDevice", QuestionAudioSavePathInDevice);
//            sqliteHelper.updateAudioFileInTable("survey", survey_id, QuestionAudioSavePathInDevice);
            sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"3",surveyStartTime, sharedPrefHelper.getString("state_id", "0"),sharedPrefHelper.getString("application_type", ""));
            Intent serviceIntent = new Intent(HouseholdSurveyActivity.this, RecordingService.class);
            stopService(serviceIntent);

        }
        Intent intentTerminate = new Intent(context, TerminateActivity.class);
        intentTerminate.putExtra("screen_type", "terminate");
        intentTerminate.putExtra("radio_button_id", id);//termination id
        intentTerminate.putExtra("radioButtonText", radioButtonText);//termination reason
        Toast.makeText(HouseholdSurveyActivity.this, ""+radioButtonText, Toast.LENGTH_SHORT).show();
        intentTerminate.putExtra("answerModelList", answerModelList);
        intentTerminate.putExtra("answerFamilyMemberModelList", answerModelHouseholdMemberListTotal);
        intentTerminate.putExtra("answerTVModelList", answerModelTVListTotal);
        intentTerminate.putExtra("AudioSavePathInDevice", AudioSavePathInDevice);
        intentTerminate.putExtra("groupID", groupID);
        intentTerminate.putExtra("termination_reason", groupID);
        intentTerminate.putExtra("screen_id", sharedPrefHelper.getString("screen_id", ""));
        intentTerminate.putExtra("survey_start_time", surveyStartTime);
        intentTerminate.putExtra("appointment_date", date);
        intentTerminate.putExtra("appointment_time", time);
        startActivity(intentTerminate);
        finish();
        /*//save data in to local DB.
        Gson gson = new Gson();
        String listString = gson.toJson(
                answerModelList,
                new TypeToken<ArrayList<AnswerModel>>() {
                }.getType());
        try {
            JSONArray json_array = null;
            JSONObject json_object = null;
            try {
                json_array = new JSONArray(listString);
                json_object = new JSONObject();
                json_object.put("user_id", sharedPrefHelper.getString("user_id", ""));
                json_object.put("survey_id", survey_id);
                if (!id.equals("")) {
                    json_object.put("reason", id);
                }
                json_object.put("survey_data", json_array);
                Log.e(TAG, "onClick: " + json_object.toString());

                sqliteHelper.saveSurveyDataInTable(json_object, survey_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            intentTerminate.putExtra("json_object", json_object.toString());
            startActivity(intentTerminate);
        } catch (Exception e) {
        e.printStackTrace();
        }*/
    }


    public void setTerminattion3(String id, int groupID,String radioButtonText, String terminate_type, String name, String number) {
//        stopRecording();
        stopRecording2();
        if (isServiceRunning(RecordingService.class)) {
//                        sharedPrefHelper.setString("FieldName",fieldName);
//                        sharedPrefHelper.setString("SurveyIdRecording",survey_id);
            // Service is still running
            sharedPrefHelper.setString("AudioSavePathInDevice", QuestionAudioSavePathInDevice);
//            sqliteHelper.updateAudioFileInTable("survey", survey_id, QuestionAudioSavePathInDevice);
            sqliteHelper.insertAudioFileInTable(survey_id,QuestionAudioSavePathInDevice,sharedPrefHelper.getString("cluster_no", ""),"3",surveyStartTime, sharedPrefHelper.getString("state_id", "0"), sharedPrefHelper.getString("application_type", ""));
            Intent serviceIntent = new Intent(HouseholdSurveyActivity.this, RecordingService.class);
            stopService(serviceIntent);

        }
        Intent intentTerminate = new Intent(context, TerminateActivity.class);
        if (terminate_type.equals("quota_terminate")) {
            intentTerminate.putExtra("terminate_type", "quota");
            intentTerminate.putExtra("blockQuesId28", blockQuesId28);
            intentTerminate.putExtra("blockQuesId113", blockQuesId113);
            intentTerminate.putExtra("blockQuesId114", blockQuesId114);
            intentTerminate.putExtra("blockQuesId116", blockQuesId116);
            intentTerminate.putExtra("blockQuesId29", blockQuesId29);
            intentTerminate.putExtra("blockQuesId78", blockQuesId78);
            intentTerminate.putExtra("blockQuesId79", blockQuesId79);
            intentTerminate.putExtra("blockQuesIdDTH", blockQuesIdDTH);
            intentTerminate.putExtra("blockQuesId30", blockQuesId30);
            intentTerminate.putExtra("blockQuesId32", blockQuesId32);
            intentTerminate.putExtra("respondent_name", name);
            intentTerminate.putExtra("respondent_mobile", number);
        }
        intentTerminate.putExtra("screen_type", "terminate");
        intentTerminate.putExtra("radio_button_id", id);//termination id
        intentTerminate.putExtra("radioButtonText", radioButtonText);//termination reason
        Toast.makeText(HouseholdSurveyActivity.this, ""+radioButtonText, Toast.LENGTH_SHORT).show();
        intentTerminate.putExtra("answerModelList", answerModelList);
        intentTerminate.putExtra("answerFamilyMemberModelList", answerModelHouseholdMemberListTotal);
        intentTerminate.putExtra("answerTVModelList", answerModelTVListTotal);
        intentTerminate.putExtra("AudioSavePathInDevice", AudioSavePathInDevice);
        intentTerminate.putExtra("groupID", groupID);
        intentTerminate.putExtra("screen_id", sharedPrefHelper.getString("screen_id", ""));
        intentTerminate.putExtra("survey_start_time", surveyStartTime);
        startActivity(intentTerminate);
        finish();
        /*//save data in to local DB.
        Gson gson = new Gson();
        String listString = gson.toJson(
                answerModelList,
                new TypeToken<ArrayList<AnswerModel>>() {
                }.getType());
        try {
            JSONArray json_array = null;
            JSONObject json_object = null;
            try {
                json_array = new JSONArray(listString);
                json_object = new JSONObject();
                json_object.put("user_id", sharedPrefHelper.getString("user_id", ""));
                json_object.put("survey_id", survey_id);
                if (!id.equals("")) {
                    json_object.put("reason", id);
                }
                json_object.put("survey_data", json_array);
                Log.e(TAG, "onClick: " + json_object.toString());

                sqliteHelper.saveSurveyDataInTable(json_object, survey_id);

            } catch (JSONException e) {
                e.printStackTrace();
            }
            intentTerminate.putExtra("json_object", json_object.toString());
            startActivity(intentTerminate);
        } catch (Exception e) {
        e.printStackTrace();
        }*/
    }

    private void showPopupForError2(String selectedOptions) {

        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Alert!")
                .setContentText("Are you sure this house does not have the color tv?")
                .setConfirmText("Ok")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sharedPrefHelper.setString("selectedDurables",selectedOptions);
                        sharedPrefHelper.setString("colorTvConfirmation", "ok");
                        sDialog.dismiss();
                        //setTerminattion("");
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }

    private void showPopupForError3(String mssg) {

        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Alert!")
                .setContentText(mssg)
                .setConfirmText("Ok")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
//                        sharedPrefHelper.setString("selectedDurables",selectedOptions);
//                        sharedPrefHelper.setString("colorTvConfirmation", "ok");
                        sDialog.dismiss();
                        //setTerminattion("");
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }


    private void showConfirmationPopupForError(String selectedOptions, String mssg) {

        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("Alert!")
                .setContentText(mssg)
                .setConfirmText("Ok")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sharedPrefHelper.setString("selectedDurables",selectedOptions);
                        sharedPrefHelper.setString("colorTvConfirmation", "ok");
                        sDialog.dismiss();
                        //setTerminattion("");
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }



    private void showPopupForTerminateNCCS(String id,
                                           String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText(mssg)
                .setContentText("Want to terminate the interview!")
                .setConfirmText("Yes")
                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion(id,0,autoCodeMssg);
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




    private void showPopupForTerminateDynamic2(String id, RadioGroup radiogroup,
                                               String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);

        pDialog.setTitleText(mssg)
                .setContentText("Select a date and time for rescheduling this survey interview")
                .setConfirmText("Pick Date & Time")
                .setCancelText("Cancel")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        showDateTimePicker(id, radiogroup, autoCodeMssg);
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if (radiogroup != null) {
                            radiogroup.clearCheck();
                        }
                        sDialog.dismiss();
                    }
                })
                .show();

        pDialog.setCancelable(false);
    }

    private void showDateTimePicker(String id, RadioGroup radiogroup, String autoCodeMssg) {
        final Calendar calendar = Calendar.getInstance();

        // Date Picker
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    // Format selected date
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    String selectedDate = sdf.format(calendar.getTime());

                    // Show Time Selection Dialog (Spinner)
                    showTimeSelectionDialog(id, radiogroup, selectedDate, autoCodeMssg);

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        // Disable past dates
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());

        datePickerDialog.show();
    }

    private void showTimeSelectionDialog(String id, RadioGroup radiogroup, String selectedDate, String autoCodeMssg) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Select Time Slot");

        // Time Slots
        String[] timeSlots = {
                "06:30 - 07:30", "07:30 - 08:30", "08:30 - 09:30", "09:30 - 10:30",
                "10:30 - 11:30", "11:30 - 12:30", "12:30 - 13:30", "13:30 - 14:30",
                "14:30 - 15:30", "15:30 - 16:30", "16:30 - 17:30", "17:30 - 18:30",
                "18:30 - 19:30", "19:30 - 20:30", "20:30 - 21:30", "21:30 - 22:00"
        };

        // Spinner for time selection
        final Spinner timeSpinner = new Spinner(context);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_dropdown_item, timeSlots);
        timeSpinner.setAdapter(adapter);

        builder.setView(timeSpinner);

        builder.setPositiveButton("Confirm", (dialog, which) -> {
            String selectedTimeSlot = timeSpinner.getSelectedItem().toString();
            showConfirmationDialog(id, radiogroup, selectedDate, selectedTimeSlot, autoCodeMssg);
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog alertDialog = builder.create();
        alertDialog.show();
    }

    private void showConfirmationDialog(String id, RadioGroup radiogroup, String dateTime, String time, String autoCodeMssg) {
        final SweetAlertDialog confirmDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);

        confirmDialog.setTitleText("Confirm Termination")
                .setContentText("Selected Date & Time: " + dateTime + " " +time)
                .setConfirmText("Confirm")
                .setCancelText("Cancel")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        setTerminattion2(id, 0, autoCodeMssg, dateTime, time);
                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if (radiogroup != null) {
                            radiogroup.clearCheck();
                        }
                        sDialog.dismiss();
                    }
                })
                .show();

        confirmDialog.setCancelable(false);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void showWebViewPopup(String url) {
        webDialog = new Dialog(this);
        webDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        webDialog.setContentView(R.layout.webview_popup);
        webDialog.setCancelable(true);
//        webDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        FrameLayout webViewContainer = webDialog.findViewById(R.id.webViewContainer);
        Button closeButton = webDialog.findViewById(R.id.closeButton);

        // Initialize AgentWeb
        agentWeb = AgentWeb.with(this)
                .setAgentWebParent(webViewContainer, new FrameLayout.LayoutParams(-1, -1))
                .useDefaultIndicator()    // Shows a default progress indicator
                .setWebViewClient(new WebViewClient())  // Handle page navigation
                .setWebChromeClient(new WebChromeClient())  // Handle JavaScript alerts, title, etc.
                .createAgentWeb()
                .ready()
                .go(url);
        WebSettings webSettings = agentWeb.getWebCreator().getWebView().getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setUseWideViewPort(true);  // Enable responsive layout
        webSettings.setLoadWithOverviewMode(true);  // Fit content to screen
        webSettings.setBuiltInZoomControls(true);  // Allow zooming
        webSettings.setDisplayZoomControls(false);

        // Close button to dismiss the dialog
        closeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webDialog.dismiss();
            }
        });

        // Handle back press for WebView navigation
        webDialog.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_BACK && agentWeb != null) {
                if (agentWeb.handleKeyEvent(keyCode, event)) {
                    return true;  // WebView handles the back press
                }
            }
            dialog.dismiss();  // Close dialog if WebView does not handle back press
            return false;
        });
// Enable mixed content mode if needed
        agentWeb.getWebCreator().getWebView().getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webDialog.show();
    }

    public void callPreviousFromFragment() {
        btn_previous.callOnClick();
    }

}
