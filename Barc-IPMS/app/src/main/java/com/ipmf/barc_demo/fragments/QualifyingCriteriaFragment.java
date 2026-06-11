package com.ipmf.barc_demo.fragments;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.activities.HouseholdSurveyActivity;
import com.ipmf.barc_demo.models.BlockQuestionsModel;
import com.ipmf.barc_demo.models.BlockSurveyDataModel;
import com.ipmf.barc_demo.models.CheckQuotaModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.ActivityCommunicator;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.FragmentCommunicator;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import cn.pedant.SweetAlert.SweetAlertDialog;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QualifyingCriteriaFragment extends Fragment implements HouseholdSurveyActivity.OnBackPressedListener, FragmentCommunicator {

    public Context context;
    private ActivityCommunicator activityCommunicator;
    ArrayList<BlockQuestionsModel> arrayList;
    SqliteHelper sqliteHelper;
    SharedPrefHelper sharedPrefHelper;
    private Unbinder unbinder;
    @BindView(R.id.btn_previous)
    MaterialButton btn_previous;
    @BindView(R.id.btn_next)
    MaterialButton btn_next;
    @BindView(R.id.rgBlock1)
    RadioGroup rgBlock1;
    @BindView(R.id.txt_b1)
    TextView txt_b1;
    @BindView(R.id.ll_reason_b1)
    LinearLayout ll_reason_b1;
    @BindView(R.id.spn_reason_block1)
    Spinner spn_reason_block1;
    @BindView(R.id.txt_b2_q1)
    TextView txt_b2_q1;
    @BindView(R.id.cbBlock2_O1)
    CheckBox cbBlock2_O1;
    @BindView(R.id.cbBlock2_O2)
    CheckBox cbBlock2_O2;
    @BindView(R.id.cbBlock2_O3)
    CheckBox cbBlock2_O3;
    @BindView(R.id.cbBlock2_O4)
    CheckBox cbBlock2_O4;
    @BindView(R.id.cbBlock2_O5)
    CheckBox cbBlock2_O5;
    @BindView(R.id.cbBlock2_O6)
    CheckBox cbBlock2_O6;
    @BindView(R.id.cbBlock2_O7)
    CheckBox cbBlock2_O7;
    @BindView(R.id.llb2q2)
    LinearLayout llb2q2;
    @BindView(R.id.txt_b2_q2)
    TextView txt_b2_q2;
    @BindView(R.id.rgBlock2q2)
    RadioGroup rgBlock2q2;
    @BindView(R.id.rbBlock2q2_O1)
    RadioButton rbBlock2q2_O1;
    @BindView(R.id.rbBlock2q2_O2)
    RadioButton rbBlock2q2_O2;
    @BindView(R.id.txt_b2_q3)
    TextView txt_b2_q3;
    @BindView(R.id.etBlock2q3)
    EditText etBlock2q3;
    @BindView(R.id.txt_b2_q4)
    TextView txt_b2_q4;
    @BindView(R.id.rgBlock2q4)
    RadioGroup rgBlock2q4;
    @BindView(R.id.rbBlock2q4_O1)
    RadioButton rbBlock2q4_O1;
    @BindView(R.id.rbBlock2q4_O2)
    RadioButton rbBlock2q4_O2;
    @BindView(R.id.rbBlock2q4_O3)
    RadioButton rbBlock2q4_O3;
    @BindView(R.id.txt_b2_q5)
    TextView txt_b2_q5;
    @BindView(R.id.cbBlock2_q5O1)
    CheckBox cbBlock2_q5O1;
    @BindView(R.id.cbBlock2_q5O2)
    CheckBox cbBlock2_q5O2;
    @BindView(R.id.cbBlock2_q5O3)
    CheckBox cbBlock2_q5O3;
    @BindView(R.id.cbBlock2_q5O4)
    CheckBox cbBlock2_q5O4;
    @BindView(R.id.cbBlock2_q5O5)
    CheckBox cbBlock2_q5O5;
    @BindView(R.id.cbBlock2_q5O6)
    CheckBox cbBlock2_q5O6;
    @BindView(R.id.cbBlock2_q5O7)
    CheckBox cbBlock2_q5O7;
    @BindView(R.id.cbBlock2_q5O8)
    CheckBox cbBlock2_q5O8;
    @BindView(R.id.cbBlock2_q5O9)
    CheckBox cbBlock2_q5O9;
    @BindView(R.id.cbBlock2_q5O10)
    CheckBox cbBlock2_q5O10;
    @BindView(R.id.cbBlock2_q5O11)
    CheckBox cbBlock2_q5O11;
    @BindView(R.id.cbBlock2_q5O12)
    CheckBox cbBlock2_q5O12;
    @BindView(R.id.cbBlock2_q5O13)
    CheckBox cbBlock2_q5O13;
    @BindView(R.id.cbBlock2_q5O14)
    CheckBox cbBlock2_q5O14;
    @BindView(R.id.cbBlock2_q5O15)
    CheckBox cbBlock2_q5O15;
    @BindView(R.id.cbBlock2_q5O16)
    CheckBox cbBlock2_q5O16;
    @BindView(R.id.cbBlock2_q5O17)
    CheckBox cbBlock2_q5O17;
    @BindView(R.id.cbBlock2_q5O18)
    CheckBox cbBlock2_q5O18;
    @BindView(R.id.cbBlock2_q5O19)
    CheckBox cbBlock2_q5O19;
    @BindView(R.id.cbBlock2_q5O20)
    CheckBox cbBlock2_q5O20;
    @BindView(R.id.cbBlock2_q5O21)
    CheckBox cbBlock2_q5O21;
    @BindView(R.id.cbBlock2_q5O22)
    CheckBox cbBlock2_q5O22;
    @BindView(R.id.cbBlock2_q5O23)
    CheckBox cbBlock2_q5O23;
    @BindView(R.id.cbBlock2_q5O24)
    CheckBox cbBlock2_q5O24;
    @BindView(R.id.cbBlock2_q5O25)
    CheckBox cbBlock2_q5O25;
    @BindView(R.id.cbBlock2_q5O26)
    CheckBox cbBlock2_q5O26;
    @BindView(R.id.cbBlock2_q5O27)
    CheckBox cbBlock2_q5O27;
    @BindView(R.id.cbBlock2_q5O28)
    CheckBox cbBlock2_q5O28;
    @BindView(R.id.cbBlock2_q5O29)
    CheckBox cbBlock2_q5O29;
    @BindView(R.id.cbBlock2_q5O30)
    CheckBox cbBlock2_q5O30;
    @BindView(R.id.cbBlock2_q5O31)
    CheckBox cbBlock2_q5O31;
    @BindView(R.id.cbBlock2_q5O32)
    CheckBox cbBlock2_q5O32;
    @BindView(R.id.cbBlock2_q5O33)
    CheckBox cbBlock2_q5O33;
    @BindView(R.id.cbBlock2_q5O34)
    CheckBox cbBlock2_q5O34;
    @BindView(R.id.cbBlock2_q5O35)
    CheckBox cbBlock2_q5O35;
    @BindView(R.id.cbBlock2_q5O36)
    CheckBox cbBlock2_q5O36;
    @BindView(R.id.cbBlock2_q5O37)
    CheckBox cbBlock2_q5O37;
    @BindView(R.id.cbBlock2_q5O38)
    CheckBox cbBlock2_q5O38;

    @BindView(R.id.txt_b2_q6)
    TextView txt_b2_q6;
    @BindView(R.id.rgb2q6)
    RadioGroup rgb2q6;
    @BindView(R.id.cbBlock2_q6O1)
    RadioButton cbBlock2_q6O1;
    @BindView(R.id.cbBlock2_q6O2)
    RadioButton cbBlock2_q6O2;
    @BindView(R.id.cbBlock2_q6O3)
    RadioButton cbBlock2_q6O3;
    @BindView(R.id.cbBlock2_q6O4)
    RadioButton cbBlock2_q6O4;
    @BindView(R.id.cbBlock2_q6O5)
    RadioButton cbBlock2_q6O5;
    @BindView(R.id.cbBlock2_q6O6)
    RadioButton cbBlock2_q6O6;
    @BindView(R.id.cbBlock2_q6O7)
    RadioButton cbBlock2_q6O7;
    @BindView(R.id.cbBlock2_q6O8)
    RadioButton cbBlock2_q6O8;
    @BindView(R.id.cbBlock2_q6O9)
    RadioButton cbBlock2_q6O9;
    @BindView(R.id.cbBlock2_q6O10)
    RadioButton cbBlock2_q6O10;
    @BindView(R.id.cbBlock2_q6O11)
    RadioButton cbBlock2_q6O11;
    @BindView(R.id.cbBlock2_q6O12)
    RadioButton cbBlock2_q6O12;
    @BindView(R.id.cbBlock2_q6O13)
    RadioButton cbBlock2_q6O13;
    @BindView(R.id.cbBlock2_q6O14)
    RadioButton cbBlock2_q6O14;
    @BindView(R.id.cbBlock2_q6O15)
    RadioButton cbBlock2_q6O15;
    @BindView(R.id.cbBlock2_q6O16)
    RadioButton cbBlock2_q6O16;
    @BindView(R.id.cbBlock2_q6O17)
    RadioButton cbBlock2_q6O17;
    @BindView(R.id.cbBlock2_q6O18)
    RadioButton cbBlock2_q6O18;
    @BindView(R.id.cbBlock2_q6O19)
    RadioButton cbBlock2_q6O19;
    @BindView(R.id.cbBlock2_q6O20)
    RadioButton cbBlock2_q6O20;
    @BindView(R.id.cbBlock2_q6O21)
    RadioButton cbBlock2_q6O21;
    @BindView(R.id.cbBlock2_q6O22)
    RadioButton cbBlock2_q6O22;
    @BindView(R.id.cbBlock2_q6O23)
    RadioButton cbBlock2_q6O23;
    @BindView(R.id.cbBlock2_q6O24)
    RadioButton cbBlock2_q6O24;
    @BindView(R.id.cbBlock2_q6O25)
    RadioButton cbBlock2_q6O25;
    @BindView(R.id.cbBlock2_q6O26)
    RadioButton cbBlock2_q6O26;
    @BindView(R.id.cbBlock2_q6O27)
    RadioButton cbBlock2_q6O27;
    @BindView(R.id.cbBlock2_q6O28)
    RadioButton cbBlock2_q6O28;
    @BindView(R.id.cbBlock2_q6O29)
    RadioButton cbBlock2_q6O29;
    @BindView(R.id.cbBlock2_q6O30)
    RadioButton cbBlock2_q6O30;
    @BindView(R.id.cbBlock2_q6O31)
    RadioButton cbBlock2_q6O31;
    @BindView(R.id.cbBlock2_q6O32)
    RadioButton cbBlock2_q6O32;
    @BindView(R.id.cbBlock2_q6O33)
    RadioButton cbBlock2_q6O33;
    @BindView(R.id.cbBlock2_q6O34)
    RadioButton cbBlock2_q6O34;
    @BindView(R.id.cbBlock2_q6O35)
    RadioButton cbBlock2_q6O35;
    @BindView(R.id.cbBlock2_q6O36)
    RadioButton cbBlock2_q6O36;
    @BindView(R.id.cbBlock2_q6O37)
    RadioButton cbBlock2_q6O37;
    @BindView(R.id.cbBlock2_q6O38)
    RadioButton cbBlock2_q6O38;
    @BindView(R.id.llb2q6)
    LinearLayout llb2q6;
    @BindView(R.id.llBlock2)
    LinearLayout llBlock2;
    @BindView(R.id.txt_b2_q7)
    TextView txt_b2_q7;
    @BindView(R.id.rgBlock2q7)
    RadioGroup rgBlock2q7;
    @BindView(R.id.rbBlock2q7_O1)
    RadioButton rbBlock2q7_O1;
    @BindView(R.id.rbBlock2q7_O2)
    RadioButton rbBlock2q7_O2;
    @BindView(R.id.rbBlock2q7_O3)
    RadioButton rbBlock2q7_O3;
    @BindView(R.id.rbBlock2q7_O4)
    RadioButton rbBlock2q7_O4;
    @BindView(R.id.rbBlock2q7_O5)
    RadioButton rbBlock2q7_O5;
    @BindView(R.id.rbBlock2q7_O6)
    RadioButton rbBlock2q7_O6;
    @BindView(R.id.rbBlock2q7_O7)
    RadioButton rbBlock2q7_O7;
    @BindView(R.id.rbBlock2q7_O8)
    RadioButton rbBlock2q7_O8;
    @BindView(R.id.rbBlock2q7_O9)
    RadioButton rbBlock2q7_O9;
    @BindView(R.id.rbBlock2q7_O10)
    RadioButton rbBlock2q7_O10;
    @BindView(R.id.rbBlock2q7_O11)
    RadioButton rbBlock2q7_O11;

    @BindView(R.id.txt_b2_q8)
    TextView txt_b2_q8;
    @BindView(R.id.cbBlock2_q7O1)
    CheckBox cbBlock2_q7O1;
    @BindView(R.id.cbBlock2_q7O2)
    CheckBox cbBlock2_q7O2;
    @BindView(R.id.cbBlock2_q7O3)
    CheckBox cbBlock2_q7O3;
    @BindView(R.id.cbBlock2_q7O4)
    CheckBox cbBlock2_q7O4;
    @BindView(R.id.cbBlock2_q7O5)
    CheckBox cbBlock2_q7O5;
    @BindView(R.id.cbBlock2_q7O6)
    CheckBox cbBlock2_q7O6;
    @BindView(R.id.cbBlock2_q7O7)
    CheckBox cbBlock2_q7O7;
    @BindView(R.id.cbBlock2_q7O8)
    CheckBox cbBlock2_q7O8;
    @BindView(R.id.cbBlock2_q7O9)
    CheckBox cbBlock2_q7O9;
    @BindView(R.id.cbBlock2_q7O10)
    CheckBox cbBlock2_q7O10;
    @BindView(R.id.cbBlock2_q7O11)
    CheckBox cbBlock2_q7O11;
    @BindView(R.id.txt_b2_q9)
    TextView txt_b2_q9;
    @BindView(R.id.etBlock2q9)
    EditText etBlock2q9;

    @BindView(R.id.rbBlock1_O5)
    RadioButton rbBlock1_O5op;
    @BindView(R.id.getnccs)
    Button getnccs;
    @BindView(R.id.ll_parentblock)
    LinearLayout ll_parent;
    @BindView(R.id.btnValidate1)
    Button btnValidate1;
    @BindView(R.id.btnValidate2)
    Button btnValidate2;
    @BindView(R.id.btnValidate3)
    Button btnValidate3;
    @BindView(R.id.btnValidate4)
    Button btnValidate4;
    @BindView(R.id.btnValidate6)
    Button btnValidate6;
    @BindView(R.id.btnValidate7)
    Button btnValidate7;
    @BindView(R.id.btnValidate8)
    Button btnValidate8;
    @BindView(R.id.txtb1q1)
    TextView txtb1q1;
    @BindView(R.id.rbBlock1_O1)
    RadioButton rbBlock1_O1;
    @BindView(R.id.rbBlock1_O2)
    RadioButton rbBlock1_O2;
    @BindView(R.id.rbBlock1_O3)
    RadioButton rbBlock1_O3;
    @BindView(R.id.rbBlock1_O4)
    RadioButton rbBlock1_O4;


    String b1q1 = "";
    String b2q1 = "";
    String b2q2 = "";
    String b2q3 = "";
    String b2q4 = "";
    String b2q5 = "";
    String b2q6 = "";
    String b2q7 = "";
    String b2q8 = "";
    String b2q9 = "";

    String b2A2 = "";
    String b2A4 = "";
    String b2A7 = "";
    String b2A6 = "";
    String b2A1 = "";

    ArrayList<String> b2q1Al = new ArrayList<>();
    ArrayList<String> b2q5Al = new ArrayList<>();
    ArrayList<String> b2q6Al = new ArrayList<>();
    ArrayList<String> b2q8Al = new ArrayList<>();

    String q1Id = "";
    String q2Id = "";
    String q3Id = "";
    String q4Id = "";
    String q5Id = "";
    String q6Id = "";
    String q7Id = "";
    String q8Id = "";
    String q9Id = "";

    List<String> b2list1;
    List<String> b2list2;
    List<String> b2list3;
    List<String> b2list4;
    List<String> b2list5;
    List<String> b2list6;
    List<String> b2list7;
    List<String> b2list8;

    ArrayList<BlockSurveyDataModel> blockSurveyDataAl = new ArrayList<>();
    int lanId = 0;
    ArrayAdapter<String> adapter = null;


    public static GroupRelationFragment newInstance(){
        return new GroupRelationFragment();
    }
    @Override
    public void onAttach(Activity activity){
        super.onAttach(activity);
        context = getActivity();
        activityCommunicator =(ActivityCommunicator)context;
        ((HouseholdSurveyActivity)context).fragmentCommunicator = this;
    }
    //now on your entire fragment use context rather than getActivity()
    @Override
    public void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(false);
    }
    @Override
    public void onSaveInstanceState(Bundle outState){
        super.onSaveInstanceState(outState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_qualifying_criteria, container, false);
        unbinder = ButterKnife.bind(this, view);
        sqliteHelper = new SqliteHelper(context);
        sharedPrefHelper = new SharedPrefHelper(context);
        arrayList = new ArrayList<BlockQuestionsModel>();
//        arrayList = sqliteHelper.getBlockQuestion(sharedPrefHelper.getInt("langID", 1));
//        blockSurveyDataAl = sqliteHelper.getBlockData(sharedPrefHelper.getString("survey_id", ""));

        int lanId = sharedPrefHelper.getInt("langIDDD", 1);
        if (lanId >= 6) {
            lanId++;
        }
        this.lanId = lanId;
        if (lanId==2) {
            txtb1q1.setText("प्रश्न 1. क्या HH पात्रता मानदंड के माध्यम से पास होते हैं?");
            rbBlock1_O1.setText("शहर/गाँव में पहुंच संबंधी समस्याएँ");
            rbBlock1_O2.setText("दरवाजा बंद / घर का सदस्य इच्छुक नहीं है");
            rbBlock1_O3.setText("BARC पालिसी ");
            rbBlock1_O4.setText("इंडस्ट्री टर्मिनेशन");
        } else if (lanId==3) {
            txtb1q1.setText("HH இன் தேர்ச்சி,தகுதியின் அளவுகோலில் உள்ளதா?");
            rbBlock1_O1.setText("நகரம்/கிராமத்துடன் அணுகல் ஏற்படும் சிக்கல்கள்");
            rbBlock1_O2.setText("கதவு பூட்டப்பட்டது / HH விருப்பமில்லை");
            rbBlock1_O3.setText("BARC கொள்கை");
            rbBlock1_O4.setText("தொழில்துறை சார்ந்த நிறுத்தம்");
        } else if (lanId==4) {
            txtb1q1.setText("Q1. ಅರ್ಹತಾ ಮಾನದಂಡಗಳ ಮೂಲಕ ಎಚ್ಎಚ್ ಪಾಸ್ ಆಗಿದೆಯೇ?");
            rbBlock1_O1.setText("ಪಟ್ಟಣ / ಹಳ್ಳಿಯೊಂದಿಗೆ ಪ್ರವೇಶಿಸುವಿಕೆ ಸಮಸ್ಯೆಗಳು");
            rbBlock1_O2.setText("ಬಾಗಿಲು ಲಾಕ್ ಆಗಿದೆ /HH ಸಿದ್ಧವಿಲ್ಲ");
            rbBlock1_O3.setText("BARC ನೀತಿ");
            rbBlock1_O4.setText("ಉದ್ಯಮ ಮುಕ್ತಾಯ");
        } else if (lanId==5) {
            txtb1q1.setText("प्रश्न 1. HH पात्रता निकषांवर पास होतात का?");
            rbBlock1_O1.setText("शहर/गावातील प्रवेश संबंधित समस्या");
            rbBlock1_O2.setText("दरवाजा लॉक / घराचा सदस्य इच्छुक नाही");
            rbBlock1_O3.setText("BARC नीती");
            rbBlock1_O4.setText("इंडस्ट्री टर्मिनेशन");
        } else if (lanId==7) {
            txtb1q1.setText("Q1. HH-കൾ യോഗ്യതാ മാനദണ്ഡങ്ങളിലൂടെ കടന്നുപോകുന്നുണ്ടോ?");
            rbBlock1_O1.setText("നഗരം/ഗ്രാമത്തിൽ  എത്തിചേരുന്നതിലുള്ള പ്രശ്നങ്ങൾ");
            rbBlock1_O2.setText("വാതിൽ അടച്ചിട്ടിരിക്കുന്നു / HH തയ്യാറല്ല");
            rbBlock1_O3.setText("BARC പോളിസി");
            rbBlock1_O4.setText("ഇൻഡസ്ട്രി  ടെർമിനേഷൻ ");
        } else if (lanId==8) {
            txtb1q1.setText("Q1. అర్హత ప్రమాణాల ద్వారా HH పాస్ అవుతుందా?");
            rbBlock1_O1.setText("పట్టణం/గ్రామంతో అందుబాటు సమస్యలు");
            rbBlock1_O2.setText("తలుపు లాక్ చేయబడింది / HH ఇష్టపడలేదు");
            rbBlock1_O3.setText("BARC విధానం");
            rbBlock1_O4.setText("ఇండస్ట్రీ టెర్మీషన్ ");
        } else if (lanId==9) {
            txtb1q1.setText("ପ୍ରଶ୍ନ-୧ -ଯୋଗ୍ୟତା ମାନଦଣ୍ଡ ମାଧ୍ୟମରେ HH ର ପାସ୍ ?");
            rbBlock1_O1.setText("ଟାଉନ୍ / ଗ୍ରାମ ସହିତ ଉପଲବ୍ଧତା ସମସ୍ୟା ");
            rbBlock1_O2.setText("କବାଟ ବନ୍ଦ / ଘରେ ଇଛୁକ ନୁହେଁ ");
            rbBlock1_O3.setText("BARC ନୀତି");
            rbBlock1_O4.setText("ଶିଳ୍ପ ସମାପ୍ତି");
        } else if (lanId==10) {
            txtb1q1.setText("প্ৰশ্ন 1। যোগ্যতা অৰ্জনৰ চৰ্তৰ জৰিয়তে এইচ.এইচ.-ৰ পাছ হয় নেকি?");
            rbBlock1_O1.setText("টাউন/ভিলেজৰ সৈতে অভিগম্যতাৰ সমস্যা");
            rbBlock1_O2.setText("দুৱাৰ বন্ধ /HH ইচ্ছুক নহয়");
            rbBlock1_O3.setText("BARC নীতি");
            rbBlock1_O4.setText("উদ্যোগ সমাপ্তি");
        } else if (lanId==11) {
            txtb1q1.setText("প্রশ্ন ১. HH কি যোগ্যতার মানদণ্ডের মধ্য দিয়ে যায়?");
            rbBlock1_O1.setText("শহর/গ্রামে প্রবেশযোগ্য নয়");
            rbBlock1_O2.setText("দরজা বন্ধ /HH ইচ্ছুক না");
            rbBlock1_O3.setText("BRC- এর নীতি");
            rbBlock1_O4.setText("Industry Termination");
        } else if (lanId==12) {
            txtb1q1.setText("પ્રશ્ન 1. શું HH યોગ્યતા ધોરણો પાસ કરે છે?");
            rbBlock1_O1.setText("શહેર/ગામમાં પહોંચવાની સમસ્યાઓ");
            rbBlock1_O2.setText("દ્વારો બંધ / ઘરનું સભ્ય ઈચ્છુક નથી");
            rbBlock1_O3.setText("BARC નીતિ");
            rbBlock1_O4.setText("ઇન્ડસ્ટ્રી ટર્મિનેશન");
        }

        arrayList = sqliteHelper.getBlockQuestion(lanId);
        blockSurveyDataAl = sqliteHelper.getBlockData(sharedPrefHelper.getString("survey_id", ""));

        for (int i = 0; i < arrayList.size(); i++) {
            if (arrayList.get(i).getQuestion_id().equals("40")) {
                q1Id = arrayList.get(i).getQuestion_id();
                b2q1 = arrayList.get(i).getQuestion_text();
                b2list1 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("41")) {
                q2Id = arrayList.get(i).getQuestion_id();
                b2q2 = arrayList.get(i).getQuestion_text();
                b2list2 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("43")) {
                q3Id = arrayList.get(i).getQuestion_id();
                b2q3 = arrayList.get(i).getQuestion_text();
            } else if (arrayList.get(i).getQuestion_id().equals("42")) {
                q4Id = arrayList.get(i).getQuestion_id();
                b2q4 = arrayList.get(i).getQuestion_text();
                b2list4 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("44")) {
                q5Id = arrayList.get(i).getQuestion_id();
                b2q5 = arrayList.get(i).getQuestion_text();
                b2list5 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("45")) {
                q6Id = arrayList.get(i).getQuestion_id();
                b2q6 = arrayList.get(i).getQuestion_text();
                b2list6 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("37")) {
                q7Id = arrayList.get(i).getQuestion_id();
                b2q7 = arrayList.get(i).getQuestion_text();
                b2list7 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("38")) {
                q8Id = arrayList.get(i).getQuestion_id();
                b2q8 = arrayList.get(i).getQuestion_text();
                b2list8 = Arrays.asList(arrayList.get(i).getQuestion_options().split(",,"));
            } else if (arrayList.get(i).getQuestion_id().equals("39")) {
                q9Id = arrayList.get(i).getQuestion_id();
                b2q9 = arrayList.get(i).getQuestion_text();
            }
        }

        etBlock2q3.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!etBlock2q3.getText().toString().trim().equals("")) {
                    int limit = 12;
                    int memberInFamily= Integer.parseInt(etBlock2q3.getText().toString().trim());
                    int value = Integer.parseInt(etBlock2q3.getText().toString().trim());
                    sharedPrefHelper.setInt("memberInFamily", memberInFamily);
                    if (value > limit) {
                        //if family member greater than 12 terminate popup
                        Toast.makeText(context, "Household member can't be greater than 12", Toast.LENGTH_SHORT).show();
//                                                    showPopupForTerminateSurveyQuestionWise("7", "Ineligible Household Size");
                        // new changes 02-12-24
//                        showPopupForTerminateDynamic(q3Id, "Are you sure?", "Ineligible Household Size");
                        showPopupForTerminateDynamic(q3Id, "Are you sure?", "Ineligible Household Size (12+)");
                    } else if (value == 0) {
                        Toast.makeText(context, "Household member can't be 0", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        blockRadioClicks(view);
        setSpinnerValues(getOption1Values());
        setUIValues();


        btn_next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialogClass.showProgressDialog(context);
                getnccs.callOnClick();
                sharedPrefHelper.setString("nccs_matrix_check", etBlock2q9.getText().toString().trim());
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    AlertDialogClass.dismissProgressDialog();
                    if (checkValidation()) {
                        if (!b2q8Al.contains("6")) {
                            showPopupForTerminateForTV("0");
                            return;
                        }
                        boolean success = sqliteHelper.insertOrUpdate(sharedPrefHelper.getString("survey_id", ""),
                                sharedPrefHelper.getString("cluster_no", ""),
                                b2q1Al,b2A2,etBlock2q3.getText().toString().trim(),
                                b2A4,b2q5Al,b2A6,b2A7,b2q8Al,etBlock2q9.getText().toString().trim()
                        );
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId30 = etBlock2q9.getText().toString().trim();
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId28 = b2A7;
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId113 = b2q1Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId114 = b2A2;
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId116 = b2A4;
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId29 = b2q8Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId78 = b2q5Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId79 = b2A6;
                        ((HouseholdSurveyActivity) getActivity()).blockQuesIdDTH = b2A1;
                        ((HouseholdSurveyActivity) getActivity()).blockQuesId32 = etBlock2q3.getText().toString().trim();
                        String a = etBlock2q3.getText().toString().trim();
                        String b = ((HouseholdSurveyActivity) getActivity()).blockQuesId32;
                        Log.d("dfsds", a);
                        Log.d("dfsds", b);
                        if (etBlock2q3.getText().toString().trim().equals("")) {
                            sharedPrefHelper.setInt("memberInFamily", 0);
                        } else {
                            sharedPrefHelper.setInt("memberInFamily", Integer.parseInt(etBlock2q3.getText().toString().trim()));
                        }

                        String durable = "";
                        for (int i=0; i< b2q1Al.size(); i++) {
                            if (durable=="") {
                                durable = b2q1Al.get(i);
                            } else {
                                durable = durable + "," + b2q1Al.get(i);
                            }
                        }
                        sharedPrefHelper.setString("selectedDurabless",durable);
                        if (success) {
                            checkQuota();
//                        doBack();
                        } else {
                            Toast.makeText(context, "Insert/Update failed", Toast.LENGTH_SHORT).show();
                        }
                    }

                }, 2000);
            }
        });

        btn_previous.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                doBack();
                ((HouseholdSurveyActivity) getActivity()).callPreviousFromFragment();
            }
        });

        checkboxClicks();

        getnccs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String status="";
                try {
                    status=sqliteHelper.getNCCMatrix2(b2A7,b2q8Al.toString().replaceAll("\\[", "").replaceAll("\\]", ""));
                    sharedPrefHelper.setString("status_nccs_hh", status);
                }catch(Exception e){
                    Log.d("status crash", ""+e);
                }
                etBlock2q9.setText(status);
            }
        });

        if (!blockSurveyDataAl.isEmpty()) {
            rbBlock1_O4.setChecked(true);
            rbBlock2q7_O1.setEnabled(true);
            rbBlock2q7_O2.setEnabled(true);
            rbBlock2q7_O3.setEnabled(true);
            rbBlock2q7_O4.setEnabled(true);
            rbBlock2q7_O5.setEnabled(true);
            rbBlock2q7_O6.setEnabled(true);
            rbBlock2q7_O7.setEnabled(true);
            rbBlock2q7_O8.setEnabled(true);
            rbBlock2q7_O9.setEnabled(true);
            rbBlock2q7_O10.setEnabled(true);
            rbBlock2q7_O11.setEnabled(true);
            cbBlock2_q7O1.setEnabled(true);
            cbBlock2_q7O2.setEnabled(true);
            cbBlock2_q7O3.setEnabled(true);
            cbBlock2_q7O4.setEnabled(true);
            cbBlock2_q7O5.setEnabled(true);
            cbBlock2_q7O6.setEnabled(true);
            cbBlock2_q7O7.setEnabled(true);
            cbBlock2_q7O8.setEnabled(true);
            cbBlock2_q7O9.setEnabled(true);
            cbBlock2_q7O10.setEnabled(true);
            cbBlock2_q7O11.setEnabled(true);
            cbBlock2_q5O1.setEnabled(true);
            cbBlock2_q5O2.setEnabled(true);
            cbBlock2_q5O3.setEnabled(true);
            cbBlock2_q5O4.setEnabled(true);
            cbBlock2_q5O5.setEnabled(true);
            cbBlock2_q5O6.setEnabled(true);
            cbBlock2_q5O7.setEnabled(true);
            cbBlock2_q5O8.setEnabled(true);
            cbBlock2_q5O9.setEnabled(true);
            cbBlock2_q5O10.setEnabled(true);
            cbBlock2_q5O11.setEnabled(true);
            cbBlock2_q5O12.setEnabled(true);
            cbBlock2_q5O13.setEnabled(true);
            cbBlock2_q5O14.setEnabled(true);
            cbBlock2_q5O15.setEnabled(true);
            cbBlock2_q5O16.setEnabled(true);
            cbBlock2_q5O17.setEnabled(true);
            cbBlock2_q5O18.setEnabled(true);
            cbBlock2_q5O19.setEnabled(true);
            cbBlock2_q5O20.setEnabled(true);
            cbBlock2_q5O21.setEnabled(true);
            cbBlock2_q5O22.setEnabled(true);
            cbBlock2_q5O23.setEnabled(true);
            cbBlock2_q5O24.setEnabled(true);
            cbBlock2_q5O25.setEnabled(true);
            cbBlock2_q5O26.setEnabled(true);
            cbBlock2_q5O27.setEnabled(true);
            cbBlock2_q5O28.setEnabled(true);
            cbBlock2_q5O29.setEnabled(true);
            cbBlock2_q5O30.setEnabled(true);
            cbBlock2_q5O31.setEnabled(true);
            cbBlock2_q5O32.setEnabled(true);
            cbBlock2_q5O33.setEnabled(true);
            cbBlock2_q5O34.setEnabled(true);
            cbBlock2_q5O35.setEnabled(true);
            cbBlock2_q5O36.setEnabled(true);
            cbBlock2_q5O37.setEnabled(true);
            cbBlock2_q5O38.setEnabled(true);
            btnValidate6.setEnabled(true);
            rbBlock2q4_O1.setEnabled(true);
            rbBlock2q4_O2.setEnabled(true);
            rbBlock2q4_O3.setEnabled(true);
            btnValidate4.setEnabled(true);
            etBlock2q3.setEnabled(true);
            btnValidate3.setEnabled(true);
            etBlock2q3.setEnabled(true);
            btnValidate3.setEnabled(true);
            spn_reason_block1.setSelection(adapter.getCount() - 1);
            String[] b2q1 = blockSurveyDataAl.get(0).getB2q1().replace("[","").replace("]","").split(",");
            b2q1Al.clear();
            for(int i=0; i<b2q1.length; i++) {
                if (b2q1[i].trim().equals("1")) {
                    cbBlock2_O1.setChecked(true);
//                    b2q1Al.add("1");
                } else if (b2q1[i].trim().equals("2")) {
                    cbBlock2_O2.setChecked(true);
//                    b2q1Al.add("2");
                } else if (b2q1[i].trim().equals("3")) {
                    cbBlock2_O3.setChecked(true);
//                    b2q1Al.add("3");
                } else if (b2q1[i].trim().equals("4")) {
                    cbBlock2_O4.setChecked(true);
//                    b2q1Al.add("4");
                } else if (b2q1[i].trim().equals("5")) {
                    cbBlock2_O5.setChecked(true);
//                    b2q1Al.add("5");
                } else if (b2q1[i].trim().equals("6")) {
                    cbBlock2_O6.setChecked(true);
//                    b2q1Al.add("6");
                } else if (b2q1[i].trim().equals("7")) {
                    cbBlock2_O7.setChecked(true);
                    sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", "2");
//                    b2q1Al.add("7");
                }
            }
            if (blockSurveyDataAl.get(0).getB2q2().equals("1")) {
                rbBlock2q2_O1.setChecked(true);
                sharedPrefHelper.setString("DTH_Status","1");
            } else if (blockSurveyDataAl.get(0).getB2q2().equals("2")) {
                rbBlock2q2_O2.setChecked(true);
                sharedPrefHelper.setString("DTH_Status","2");
            }

            etBlock2q3.setText(blockSurveyDataAl.get(0).getB2q3());
            if (blockSurveyDataAl.get(0).getB2q4().equals("1")) {
                rbBlock2q4_O1.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q4().equals("2")) {
                rbBlock2q4_O2.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q4().equals("3")) {
                rbBlock2q4_O3.setChecked(true);
            }

            String[] b2q5 = blockSurveyDataAl.get(0).getB2q5().replace("[","").replace("]","").split(",");
            for(int i=0; i<b2q5.length; i++) {
                if (b2q5[i].trim().equals("1")) {
                    cbBlock2_q5O1.setChecked(true);
                } else if (b2q5[i].trim().equals("2")) {
                    cbBlock2_q5O2.setChecked(true);
                } else if (b2q5[i].trim().equals("3")) {
                    cbBlock2_q5O3.setChecked(true);
                } else if (b2q5[i].trim().equals("4")) {
                    cbBlock2_q5O4.setChecked(true);
                } else if (b2q5[i].trim().equals("5")) {
                    cbBlock2_q5O5.setChecked(true);
                } else if (b2q5[i].trim().equals("6")) {
                    cbBlock2_q5O6.setChecked(true);
                } else if (b2q5[i].trim().equals("7")) {
                    cbBlock2_q5O7.setChecked(true);
                } else if (b2q5[i].trim().equals("8")) {
                    cbBlock2_q5O8.setChecked(true);
                } else if (b2q5[i].trim().equals("9")) {
                    cbBlock2_q5O9.setChecked(true);
                } else if (b2q5[i].trim().equals("10")) {
                    cbBlock2_q5O10.setChecked(true);
                } else if (b2q5[i].trim().equals("11")) {
                    cbBlock2_q5O11.setChecked(true);
                } else if (b2q5[i].trim().equals("12")) {
                    cbBlock2_q5O12.setChecked(true);
                } else if (b2q5[i].trim().equals("13")) {
                    cbBlock2_q5O13.setChecked(true);
                } else if (b2q5[i].trim().equals("14")) {
                    cbBlock2_q5O14.setChecked(true);
                } else if (b2q5[i].trim().equals("15")) {
                    cbBlock2_q5O15.setChecked(true);
                } else if (b2q5[i].trim().equals("16")) {
                    cbBlock2_q5O16.setChecked(true);
                } else if (b2q5[i].trim().equals("17")) {
                    cbBlock2_q5O17.setChecked(true);
                } else if (b2q5[i].trim().equals("18")) {
                    cbBlock2_q5O18.setChecked(true);
                } else if (b2q5[i].trim().equals("19")) {
                    cbBlock2_q5O19.setChecked(true);
                } else if (b2q5[i].trim().equals("20")) {
                    cbBlock2_q5O20.setChecked(true);
                } else if (b2q5[i].trim().equals("21")) {
                    cbBlock2_q5O21.setChecked(true);
                } else if (b2q5[i].trim().equals("22")) {
                    cbBlock2_q5O22.setChecked(true);
                } else if (b2q5[i].trim().equals("23")) {
                    cbBlock2_q5O23.setChecked(true);
                } else if (b2q5[i].trim().equals("24")) {
                    cbBlock2_q5O24.setChecked(true);
                } else if (b2q5[i].trim().equals("25")) {
                    cbBlock2_q5O25.setChecked(true);
                } else if (b2q5[i].trim().equals("26")) {
                    cbBlock2_q5O26.setChecked(true);
                } else if (b2q5[i].trim().equals("27")) {
                    cbBlock2_q5O27.setChecked(true);
                } else if (b2q5[i].trim().equals("37")) {
                    cbBlock2_q5O28.setChecked(true);
                } else if (b2q5[i].trim().equals("29")) {
                    cbBlock2_q5O29.setChecked(true);
                } else if (b2q5[i].trim().equals("30")) {
                    cbBlock2_q5O30.setChecked(true);
                } else if (b2q5[i].trim().equals("31")) {
                    cbBlock2_q5O31.setChecked(true);
                } else if (b2q5[i].trim().equals("43")) {
                    cbBlock2_q5O32.setChecked(true);
                } else if (b2q5[i].trim().equals("33")) {
                    cbBlock2_q5O33.setChecked(true);
                } else if (b2q5[i].trim().equals("34")) {
                    cbBlock2_q5O34.setChecked(true);
                } else if (b2q5[i].trim().equals("35")) {
                    cbBlock2_q5O35.setChecked(true);
                } else if (b2q5[i].trim().equals("36")) {
                    cbBlock2_q5O36.setChecked(true);
                } else if (b2q5[i].trim().equals("37")) {
                    cbBlock2_q5O37.setChecked(true);
                } else if (b2q5[i].trim().equals("38")) {
                    cbBlock2_q5O38.setChecked(true);
                }
            }

            /*String[] b2q6 = blockSurveyDataAl.get(0).getB2q6().replace("[","").replace("]","").split(",");
            for(int i=0; i<b2q6.length; i++) {*/
                if (blockSurveyDataAl.get(0).getB2q6().trim().equals("1")) {
                    cbBlock2_q6O1.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("2")) {
                    cbBlock2_q6O2.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("3")) {
                    cbBlock2_q6O3.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("4")) {
                    cbBlock2_q6O4.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("5")) {
                    cbBlock2_q6O5.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("6")) {
                    cbBlock2_q6O6.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("7")) {
                    cbBlock2_q6O7.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("8")) {
                    cbBlock2_q6O8.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("9")) {
                    cbBlock2_q6O9.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("10")) {
                    cbBlock2_q6O10.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("11")) {
                    cbBlock2_q6O11.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("12")) {
                    cbBlock2_q6O12.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("13")) {
                    cbBlock2_q6O13.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("14")) {
                    cbBlock2_q6O14.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("15")) {
                    cbBlock2_q6O15.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("16")) {
                    cbBlock2_q6O16.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("17")) {
                    cbBlock2_q6O17.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("18")) {
                    cbBlock2_q6O18.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("19")) {
                    cbBlock2_q6O19.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("20")) {
                    cbBlock2_q6O20.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("21")) {
                    cbBlock2_q6O21.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("22")) {
                    cbBlock2_q6O22.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("23")) {
                    cbBlock2_q6O23.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("24")) {
                    cbBlock2_q6O24.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("25")) {
                    cbBlock2_q6O25.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("26")) {
                    cbBlock2_q6O26.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("27")) {
                    cbBlock2_q6O27.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("28")) {
                    cbBlock2_q6O28.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("29")) {
                    cbBlock2_q6O29.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("30")) {
                    cbBlock2_q6O30.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("31")) {
                    cbBlock2_q6O31.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("32")) {
                    cbBlock2_q6O32.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("33")) {
                    cbBlock2_q6O33.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("34")) {
                    cbBlock2_q6O34.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("35")) {
                    cbBlock2_q6O35.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("36")) {
                    cbBlock2_q6O36.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("37")) {
                    cbBlock2_q6O37.setChecked(true);
                } else if (blockSurveyDataAl.get(0).getB2q6().trim().equals("38")) {
                    cbBlock2_q6O38.setChecked(true);
                }
//            }

            if (blockSurveyDataAl.get(0).getB2q7().equals("1")) {
                rbBlock2q7_O1.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("2")) {
                rbBlock2q7_O2.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("3")) {
                rbBlock2q7_O3.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("11")) {
                rbBlock2q7_O4.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("4")) {
                rbBlock2q7_O5.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("5")) {
                rbBlock2q7_O6.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("6")) {
                rbBlock2q7_O7.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("7")) {
                rbBlock2q7_O8.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("8")) {
                rbBlock2q7_O9.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("9")) {
                rbBlock2q7_O10.setChecked(true);
            } else if (blockSurveyDataAl.get(0).getB2q7().equals("10")) {
                rbBlock2q7_O11.setChecked(true);
            }

            String[] b2q8 = blockSurveyDataAl.get(0).getB2q8().replace("[","").replace("]","").split(",");
            for(int i=0; i<b2q8.length; i++) {
                if (b2q8[i].trim().equals("1")) {
                    cbBlock2_q7O1.setChecked(true);
                } else if (b2q8[i].trim().equals("2")) {
                    cbBlock2_q7O2.setChecked(true);
                } else if (b2q8[i].trim().equals("3")) {
                    cbBlock2_q7O3.setChecked(true);
                } else if (b2q8[i].trim().equals("4")) {
                    cbBlock2_q7O4.setChecked(true);
                    sharedPrefHelper.setString("colorTvConfirmation2", "ok");
                } else if (b2q8[i].trim().equals("5")) {
                    cbBlock2_q7O5.setChecked(true);
                } else if (b2q8[i].trim().equals("6")) {
                    cbBlock2_q7O6.setChecked(true);
                } else if (b2q8[i].trim().equals("7")) {
                    cbBlock2_q7O7.setChecked(true);
                } else if (b2q8[i].trim().equals("8")) {
                    cbBlock2_q7O8.setChecked(true);
                } else if (b2q8[i].trim().equals("9")) {
                    cbBlock2_q7O9.setChecked(true);
                } else if (b2q8[i].trim().equals("10")) {
                    cbBlock2_q7O10.setChecked(true);
                } else if (b2q8[i].trim().equals("11")) {
                    cbBlock2_q7O11.setChecked(true);
                }
            }

            etBlock2q9.setText(blockSurveyDataAl.get(0).getB2q9());
        }

        btnValidate1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                checkQuota2(1);
                if (b2q1Al.isEmpty()) {
                    Toast.makeText(context, "Please select TV connection", Toast.LENGTH_SHORT).show();
                    return;
                }
                Log.e("version","button");
//                checkQuota2("In Eligible MOSR");
                checkQuota2("Ineligible MOSR");
                etBlock2q3.setEnabled(true);
                btnValidate3.setEnabled(true);
            }
        });

        btnValidate2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                checkQuota2(1);
                if (b2A2.equals("") && b2q1Al.contains("1")) {
                    Toast.makeText(context, "Please select connection type", Toast.LENGTH_SHORT).show();
                    return;
                }
                // new changes 02-12-24
                checkQuota2("In Eligible DTH Type (Free/Paid)");
                etBlock2q3.setEnabled(true);
                btnValidate3.setEnabled(true);
            }
        });

        btnValidate3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                checkQuota2(2);
                if (etBlock2q3.getText().toString().trim().equals("")) {
                    Toast.makeText(context, "Please enter number of members", Toast.LENGTH_SHORT).show();
                    return;
                }
                // new changes 02-12-24
                checkQuota2("Ineligible Household Size");
//                checkQuota2("In Eligible Family Size");
                rbBlock2q4_O1.setEnabled(true);
                rbBlock2q4_O2.setEnabled(true);
                rbBlock2q4_O3.setEnabled(true);
                btnValidate4.setEnabled(true);
            }
        });

        btnValidate4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (b2A4.equals("")) {
                    Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
                    return;
                }
                checkQuota2("In Eligible Highest Education");
                cbBlock2_q5O1.setEnabled(true);
                cbBlock2_q5O2.setEnabled(true);
                cbBlock2_q5O3.setEnabled(true);
                cbBlock2_q5O4.setEnabled(true);
                cbBlock2_q5O5.setEnabled(true);
                cbBlock2_q5O6.setEnabled(true);
                cbBlock2_q5O7.setEnabled(true);
                cbBlock2_q5O8.setEnabled(true);
                cbBlock2_q5O9.setEnabled(true);
                cbBlock2_q5O10.setEnabled(true);
                cbBlock2_q5O11.setEnabled(true);
                cbBlock2_q5O12.setEnabled(true);
                cbBlock2_q5O13.setEnabled(true);
                cbBlock2_q5O14.setEnabled(true);
                cbBlock2_q5O15.setEnabled(true);
                cbBlock2_q5O16.setEnabled(true);
                cbBlock2_q5O17.setEnabled(true);
                cbBlock2_q5O18.setEnabled(true);
                cbBlock2_q5O19.setEnabled(true);
                cbBlock2_q5O20.setEnabled(true);
                cbBlock2_q5O21.setEnabled(true);
                cbBlock2_q5O22.setEnabled(true);
                cbBlock2_q5O23.setEnabled(true);
                cbBlock2_q5O24.setEnabled(true);
                cbBlock2_q5O25.setEnabled(true);
                cbBlock2_q5O26.setEnabled(true);
                cbBlock2_q5O27.setEnabled(true);
                cbBlock2_q5O28.setEnabled(true);
                cbBlock2_q5O29.setEnabled(true);
                cbBlock2_q5O30.setEnabled(true);
                cbBlock2_q5O31.setEnabled(true);
                cbBlock2_q5O32.setEnabled(true);
                cbBlock2_q5O33.setEnabled(true);
                cbBlock2_q5O34.setEnabled(true);
                cbBlock2_q5O35.setEnabled(true);
                cbBlock2_q5O36.setEnabled(true);
                cbBlock2_q5O37.setEnabled(true);
                cbBlock2_q5O38.setEnabled(true);
                btnValidate6.setEnabled(true);
            }
        });

        btnValidate6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (b2q5Al.isEmpty()) {
                    Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
                    return;
                } else if (b2A6.equals("")) {
                    Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
                    return;
                }
                checkQuota2("In Eligible Languages");
                rbBlock2q7_O1.setEnabled(true);
                rbBlock2q7_O2.setEnabled(true);
                rbBlock2q7_O3.setEnabled(true);
                rbBlock2q7_O4.setEnabled(true);
                rbBlock2q7_O5.setEnabled(true);
                rbBlock2q7_O6.setEnabled(true);
                rbBlock2q7_O7.setEnabled(true);
                rbBlock2q7_O8.setEnabled(true);
                rbBlock2q7_O9.setEnabled(true);
                rbBlock2q7_O10.setEnabled(true);
                rbBlock2q7_O11.setEnabled(true);
                cbBlock2_q7O1.setEnabled(true);
                cbBlock2_q7O2.setEnabled(true);
                cbBlock2_q7O3.setEnabled(true);
                cbBlock2_q7O4.setEnabled(true);
                cbBlock2_q7O5.setEnabled(true);
                cbBlock2_q7O6.setEnabled(true);
                cbBlock2_q7O7.setEnabled(true);
                cbBlock2_q7O8.setEnabled(true);
                cbBlock2_q7O9.setEnabled(true);
                cbBlock2_q7O10.setEnabled(true);
                cbBlock2_q7O11.setEnabled(true);
            }
        });

        btnValidate7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.e("version","button");
//                checkQuota2("In Eligible MOSR");
                checkQuota2("Ineligible MOSR");
            }
        });

        btnValidate8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                checkQuota2("In Eligible MOSR");
                checkQuota2("Ineligible MOSR");
            }
        });
        return view;
    }

    private void setData() {
        ((HouseholdSurveyActivity) getActivity()).blockQuesId30 = etBlock2q9.getText().toString().trim();
        ((HouseholdSurveyActivity) getActivity()).blockQuesId28 = b2A7;
        ((HouseholdSurveyActivity) getActivity()).blockQuesId113 = b2q1Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
        ((HouseholdSurveyActivity) getActivity()).blockQuesId114 = b2A2;
        ((HouseholdSurveyActivity) getActivity()).blockQuesId116 = b2A4;
        ((HouseholdSurveyActivity) getActivity()).blockQuesId29 = b2q8Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
        ((HouseholdSurveyActivity) getActivity()).blockQuesId78 = b2q5Al.toString().replaceAll("\\[", "").replaceAll("\\]", "");
        ((HouseholdSurveyActivity) getActivity()).blockQuesId79 = b2A6;
        ((HouseholdSurveyActivity) getActivity()).blockQuesIdDTH = b2A1;
        ((HouseholdSurveyActivity) getActivity()).blockQuesId32 = etBlock2q3.getText().toString().trim();
        String a = etBlock2q3.getText().toString().trim();
        String b = ((HouseholdSurveyActivity) getActivity()).blockQuesId32;
        Log.d("dfsds", a);
        Log.d("dfsds", b);
    }

    private void setUIValues() {
        // q1
        txt_b2_q1.setText(b2q1);
        for (int i=0; i<b2list1.size(); i++){
            if (i==0) {
                cbBlock2_O1.setText(b2list1.get(i));
            } else if (i==1) {
                cbBlock2_O2.setText(b2list1.get(i));
            } else if (i==2) {
                cbBlock2_O3.setText(b2list1.get(i));
            } else if (i==3) {
                cbBlock2_O4.setText(b2list1.get(i));
            } else if (i==4) {
                cbBlock2_O5.setText(b2list1.get(i));
            } else if (i==5) {
                cbBlock2_O6.setText(b2list1.get(i));
            } else if (i==6) {
                cbBlock2_O7.setText(b2list1.get(i));
            }
        }

        //q2
        txt_b2_q2.setText(b2q2);
        for (int i=0; i<b2list2.size(); i++) {
            if (i==0) {
                rbBlock2q2_O1.setText(b2list2.get(i));
            } else if (i==1) {
                rbBlock2q2_O2.setText(b2list2.get(i));
            }
        }

        txt_b2_q3.setText(b2q3);

        txt_b2_q4.setText(b2q4);
        for (int i=0; i<b2list4.size(); i++) {
            if (i==0) {
                rbBlock2q4_O1.setText(b2list4.get(i));
            } else if (i==1) {
                rbBlock2q4_O2.setText(b2list4.get(i));
            } else if (i==2) {
                rbBlock2q4_O3.setText(b2list4.get(i));
            }
        }

        txt_b2_q5.setText(b2q5);
        for (int i=0; i<b2list5.size(); i++) {
            if (i==0) {
                cbBlock2_q5O1.setText(b2list5.get(i));
            } else if (i==1) {
                cbBlock2_q5O2.setText(b2list5.get(i));
            } else if (i==2) {
                cbBlock2_q5O3.setText(b2list5.get(i));
            } else if (i==3) {
                cbBlock2_q5O4.setText(b2list5.get(i));
            } else if (i==4) {
                cbBlock2_q5O5.setText(b2list5.get(i));
            } else if (i==5) {
                cbBlock2_q5O6.setText(b2list5.get(i));
            } else if (i==6) {
                cbBlock2_q5O7.setText(b2list5.get(i));
            } else if (i==7) {
                cbBlock2_q5O8.setText(b2list5.get(i));
            } else if (i==8) {
                cbBlock2_q5O9.setText(b2list5.get(i));
            } else if (i==9) {
                cbBlock2_q5O10.setText(b2list5.get(i));
            } else if (i==10) {
                cbBlock2_q5O11.setText(b2list5.get(i));
            } else if (i==11) {
                cbBlock2_q5O12.setText(b2list5.get(i));
            } else if (i==12) {
                cbBlock2_q5O13.setText(b2list5.get(i));
            } else if (i==13) {
                cbBlock2_q5O14.setText(b2list5.get(i));
            } else if (i==14) {
                cbBlock2_q5O15.setText(b2list5.get(i));
            } else if (i==15) {
                cbBlock2_q5O16.setText(b2list5.get(i));
            } else if (i==16) {
                cbBlock2_q5O17.setText(b2list5.get(i));
            } else if (i==17) {
                cbBlock2_q5O18.setText(b2list5.get(i));
            } else if (i==18) {
                cbBlock2_q5O19.setText(b2list5.get(i));
            } else if (i==19) {
                cbBlock2_q5O20.setText(b2list5.get(i));
            } else if (i==20) {
                cbBlock2_q5O21.setText(b2list5.get(i));
            } else if (i==21) {
                cbBlock2_q5O22.setText(b2list5.get(i));
            } else if (i==22) {
                cbBlock2_q5O23.setText(b2list5.get(i));
            } else if (i==23) {
                cbBlock2_q5O24.setText(b2list5.get(i));
            } else if (i==24) {
                cbBlock2_q5O25.setText(b2list5.get(i));
            } else if (i==25) {
                cbBlock2_q5O26.setText(b2list5.get(i));
            } else if (i==26) {
                cbBlock2_q5O27.setText(b2list5.get(i));
            } else if (i==27) {
                cbBlock2_q5O28.setText(b2list5.get(i));
            } else if (i==28) {
                cbBlock2_q5O29.setText(b2list5.get(i));
            } else if (i==29) {
                cbBlock2_q5O30.setText(b2list5.get(i));
            } else if (i==30) {
                cbBlock2_q5O31.setText(b2list5.get(i));
            } else if (i==31) {
                cbBlock2_q5O32.setText(b2list5.get(i));
            } else if (i==32) {
                cbBlock2_q5O33.setText(b2list5.get(i));
            } else if (i==33) {
                cbBlock2_q5O34.setText(b2list5.get(i));
            } else if (i==34) {
                cbBlock2_q5O35.setText(b2list5.get(i));
            } else if (i==35) {
                cbBlock2_q5O36.setText(b2list5.get(i));
            } else if (i==36) {
                cbBlock2_q5O37.setText(b2list5.get(i));
            } else if (i==37) {
                cbBlock2_q5O38.setText(b2list5.get(i));
            }
        }

        txt_b2_q6.setText(b2q6);
        for (int i=0; i<b2list6.size(); i++) {
            if (i==0) {
                cbBlock2_q6O1.setText(b2list6.get(i));
            } else if (i==1) {
                cbBlock2_q6O2.setText(b2list6.get(i));
            } else if (i==2) {
                cbBlock2_q6O3.setText(b2list6.get(i));
            } else if (i==3) {
                cbBlock2_q6O4.setText(b2list6.get(i));
            } else if (i==4) {
                cbBlock2_q6O5.setText(b2list6.get(i));
            } else if (i==5) {
                cbBlock2_q6O6.setText(b2list6.get(i));
            } else if (i==6) {
                cbBlock2_q6O7.setText(b2list6.get(i));
            } else if (i==7) {
                cbBlock2_q6O8.setText(b2list6.get(i));
            } else if (i==8) {
                cbBlock2_q6O9.setText(b2list6.get(i));
            } else if (i==9) {
                cbBlock2_q6O10.setText(b2list6.get(i));
            } else if (i==10) {
                cbBlock2_q6O11.setText(b2list6.get(i));
            } else if (i==11) {
                cbBlock2_q6O12.setText(b2list6.get(i));
            } else if (i==12) {
                cbBlock2_q6O13.setText(b2list6.get(i));
            } else if (i==13) {
                cbBlock2_q6O14.setText(b2list6.get(i));
            } else if (i==14) {
                cbBlock2_q6O15.setText(b2list6.get(i));
            } else if (i==15) {
                cbBlock2_q6O16.setText(b2list6.get(i));
            } else if (i==16) {
                cbBlock2_q6O17.setText(b2list6.get(i));
            } else if (i==17) {
                cbBlock2_q6O18.setText(b2list6.get(i));
            } else if (i==18) {
                cbBlock2_q6O19.setText(b2list6.get(i));
            } else if (i==19) {
                cbBlock2_q6O20.setText(b2list6.get(i));
            } else if (i==20) {
                cbBlock2_q6O21.setText(b2list6.get(i));
            } else if (i==21) {
                cbBlock2_q6O22.setText(b2list6.get(i));
            } else if (i==22) {
                cbBlock2_q6O23.setText(b2list6.get(i));
            } else if (i==23) {
                cbBlock2_q6O24.setText(b2list6.get(i));
            } else if (i==24) {
                cbBlock2_q6O25.setText(b2list6.get(i));
            } else if (i==25) {
                cbBlock2_q6O26.setText(b2list6.get(i));
            } else if (i==26) {
                cbBlock2_q6O27.setText(b2list6.get(i));
            } else if (i==27) {
                cbBlock2_q6O28.setText(b2list6.get(i));
            } else if (i==28) {
                cbBlock2_q6O29.setText(b2list6.get(i));
            } else if (i==29) {
                cbBlock2_q6O30.setText(b2list6.get(i));
            } else if (i==30) {
                cbBlock2_q6O31.setText(b2list6.get(i));
            } else if (i==31) {
                cbBlock2_q6O32.setText(b2list6.get(i));
            } else if (i==32) {
                cbBlock2_q6O33.setText(b2list6.get(i));
            } else if (i==33) {
                cbBlock2_q6O34.setText(b2list6.get(i));
            } else if (i==34) {
                cbBlock2_q6O35.setText(b2list6.get(i));
            } else if (i==35) {
                cbBlock2_q6O36.setText(b2list6.get(i));
            } else if (i==36) {
                cbBlock2_q6O37.setText(b2list6.get(i));
            } else if (i==37) {
                cbBlock2_q6O38.setText(b2list6.get(i));
            }
        }

        txt_b2_q7.setText(b2q7);
        for (int i=0; i<b2list7.size(); i++) {
            if (i==0) {
                rbBlock2q7_O1.setText(b2list7.get(i));
            } else if (i==1) {
                rbBlock2q7_O2.setText(b2list7.get(i));
            } else if (i==2) {
                rbBlock2q7_O3.setText(b2list7.get(i));
            } else if (i==3) {
                rbBlock2q7_O4.setText(b2list7.get(i));
            } else if (i==4) {
                rbBlock2q7_O5.setText(b2list7.get(i));
            } else if (i==5) {
                rbBlock2q7_O6.setText(b2list7.get(i));
            } else if (i==6) {
                rbBlock2q7_O7.setText(b2list7.get(i));
            } else if (i==7) {
                rbBlock2q7_O8.setText(b2list7.get(i));
            } else if (i==8) {
                rbBlock2q7_O9.setText(b2list7.get(i));
            } else if (i==9) {
                rbBlock2q7_O10.setText(b2list7.get(i));
            } else if (i==10) {
                rbBlock2q7_O11.setText(b2list7.get(i));
            }
        }

        txt_b2_q8.setText(b2q8);
        for (int i=0; i<b2list8.size(); i++) {
            if (i==0) {
                cbBlock2_q7O1.setText(b2list8.get(i));
            } else if (i==1) {
                cbBlock2_q7O2.setText(b2list8.get(i));
            } else if (i==2) {
                cbBlock2_q7O3.setText(b2list8.get(i));
            } else if (i==3) {
                cbBlock2_q7O4.setText(b2list8.get(i));
            } else if (i==4) {
                cbBlock2_q7O5.setText(b2list8.get(i));
            } else if (i==5) {
                cbBlock2_q7O6.setText(b2list8.get(i));
            } else if (i==6) {
                cbBlock2_q7O7.setText(b2list8.get(i));
            } else if (i==7) {
                cbBlock2_q7O8.setText(b2list8.get(i));
            } else if (i==8) {
                cbBlock2_q7O9.setText(b2list8.get(i));
            } else if (i==9) {
                cbBlock2_q7O10.setText(b2list8.get(i));
            } else if (i==10) {
                cbBlock2_q7O11.setText(b2list8.get(i));
            }
        }

        txt_b2_q9.setText(b2q9);
    }

    private void blockRadioClicks(View view) {
        rgBlock1.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {

                RadioButton selectedRadioButton = view.findViewById(i);

                if (selectedRadioButton != null) {
                    // Handle visibility based on the selected option
                    if (selectedRadioButton.getId() == R.id.rbBlock1_O1) {
                        // Show the view if "Yes" is selected
                        txt_b1.setVisibility(View.VISIBLE);
                        ll_reason_b1.setVisibility(View.VISIBLE);
                        spn_reason_block1.setVisibility(View.VISIBLE);
                        llBlock2.setVisibility(View.GONE);
                        setSpinnerValues(getOption1Values());
                        b1q1 = "Accessibility Issues with Town/ Village";
                        ll_parent.setVisibility(View.GONE);
                    } else if (selectedRadioButton.getId() == R.id.rbBlock1_O2) {
                        // Hide the view if "No" is selected
                        txt_b1.setVisibility(View.VISIBLE);
                        ll_reason_b1.setVisibility(View.VISIBLE);
                        spn_reason_block1.setVisibility(View.VISIBLE);
                        llBlock2.setVisibility(View.GONE);
                        setSpinnerValues(getOption2Values());
                        b1q1 = "Door locked /HH not willing";
                        ll_parent.setVisibility(View.GONE);
                    } else if (selectedRadioButton.getId() == R.id.rbBlock1_O3) {
                        // Hide the view if "No" is selected
                        txt_b1.setVisibility(View.VISIBLE);
                        ll_reason_b1.setVisibility(View.VISIBLE);
                        spn_reason_block1.setVisibility(View.VISIBLE);
                        llBlock2.setVisibility(View.GONE);
                        setSpinnerValues(getOption3Values());
                        b1q1 = "BARC Policy";
                        ll_parent.setVisibility(View.GONE);
                    } else if (selectedRadioButton.getId() == R.id.rbBlock1_O4) {
                        // Hide the view if "No" is selected
                        txt_b1.setVisibility(View.VISIBLE);
                        ll_reason_b1.setVisibility(View.VISIBLE);
                        spn_reason_block1.setVisibility(View.VISIBLE);
                        llBlock2.setVisibility(View.GONE);
                        setSpinnerValues(getOption4Values());
                        b1q1 = "Industry Termination";
                        ll_parent.setVisibility(View.GONE);
                    } else if (selectedRadioButton.getId() == R.id.rbBlock1_O5) {
                        // Hide the view if "No" is selected
                        txt_b1.setVisibility(View.GONE);
                        ll_reason_b1.setVisibility(View.GONE);
                        spn_reason_block1.setVisibility(View.GONE);
                        llBlock2.setVisibility(View.VISIBLE);
                        b1q1 = "";
                        ll_parent.setVisibility(View.VISIBLE);
                    }
                }
            }
        });

        // block 2 q2
        rgBlock2q2.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                RadioButton selectedRadioButton = view.findViewById(i);

                // Handle visibility based on the selected option
                if (selectedRadioButton.getId() == R.id.rbBlock2q2_O1) {
                    b2A2 = "1";
                    sharedPrefHelper.setString("DTH_Status","1");
                    sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", "1");
                } else if (selectedRadioButton.getId() == R.id.rbBlock2q2_O2) {
                    b2A2 = "2";
                    sharedPrefHelper.setString("DTH_Status","2");
                    sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", "2");
                }
            }
        });

        rgBlock2q4.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                RadioButton selectedRadioButton = view.findViewById(i);

                if (selectedRadioButton.getId() == R.id.rbBlock2q4_O1) {
                    b2A4 = "1";
                    rbBlock2q7_O1.setChecked(false);
                    rbBlock2q7_O2.setChecked(false);
                    rbBlock2q7_O3.setChecked(false);
                    rbBlock2q7_O4.setChecked(false);
                    rbBlock2q7_O5.setChecked(false);
                    rbBlock2q7_O6.setChecked(false);
                    rbBlock2q7_O7.setChecked(false);
                    rbBlock2q7_O8.setChecked(false);
                    rbBlock2q7_O9.setChecked(false);
                    rbBlock2q7_O10.setChecked(false);
                    rbBlock2q7_O11.setChecked(false);
                    b2A7="";
                } else if (selectedRadioButton.getId() == R.id.rbBlock2q4_O2) {
                    b2A4 = "2";
                    rbBlock2q7_O1.setChecked(false);
                    rbBlock2q7_O2.setChecked(false);
                    rbBlock2q7_O3.setChecked(false);
                    rbBlock2q7_O4.setChecked(false);
                    rbBlock2q7_O5.setChecked(false);
                    rbBlock2q7_O6.setChecked(false);
                    rbBlock2q7_O7.setChecked(false);
                    rbBlock2q7_O8.setChecked(false);
                    rbBlock2q7_O9.setChecked(false);
                    rbBlock2q7_O10.setChecked(false);
                    rbBlock2q7_O11.setChecked(false);
                    b2A7="";
                } else if (selectedRadioButton.getId() == R.id.rbBlock2q4_O3) {
                    b2A4 = "3";
                    rbBlock2q7_O1.setChecked(false);
                    rbBlock2q7_O2.setChecked(false);
                    rbBlock2q7_O3.setChecked(false);
                    rbBlock2q7_O4.setChecked(false);
                    rbBlock2q7_O5.setChecked(false);
                    rbBlock2q7_O6.setChecked(false);
                    rbBlock2q7_O7.setChecked(false);
                    rbBlock2q7_O8.setChecked(false);
                    rbBlock2q7_O9.setChecked(false);
                    rbBlock2q7_O10.setChecked(false);
                    rbBlock2q7_O11.setChecked(false);
                    b2A7="";
                }
            }
        });

        rgBlock2q7.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                RadioButton selectedRadioButton = view.findViewById(i);

                if (selectedRadioButton.isChecked()) {
                    if (selectedRadioButton.getId() == R.id.rbBlock2q7_O1) {
                        b2A7 = "1";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O2) {
                        b2A7 = "2";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O3) {
                        b2A7 = "3";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O4) {
                        b2A7 = "11";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O5) {
                        b2A7 = "4";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O6) {
                        if (b2A4.equals("1")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O7.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "5";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O7) {
                        if (b2A4.equals("1")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O7.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "6";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O8) {
                        if (b2A4.equals("1") || b2A4.equals("2")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O8.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "7";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O9) {
                        if (b2A4.equals("1") || b2A4.equals("2")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O9.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "8";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O10) {
                        if (b2A4.equals("1") || b2A4.equals("2")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O10.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "9";
                    } else if (selectedRadioButton.getId() == R.id.rbBlock2q7_O11) {
                        if (b2A4.equals("1") || b2A4.equals("2")) {
//                        radioGroup.clearCheck();
                            rbBlock2q7_O11.setChecked(false);
                            b2A7 = "";
                            showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");
                            return;
                        }
                        b2A7 = "10";
                    }

                    if (b2q8Al.size() > 0) {
                        getnccs.callOnClick();
                    }
                }
            }
        });
        rgb2q6.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                RadioButton selectedRadioButton = view.findViewById(i);

                if (selectedRadioButton != null) {
                    // Handle visibility based on the selected option
                    if (selectedRadioButton.getId() == R.id.cbBlock2_q6O1) {
                        b2A6 = "1";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O2) {
                        b2A6 = "2";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O3) {
                        b2A6 = "3";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O4) {
                        b2A6 = "4";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O5) {
                        b2A6 = "5";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O6) {
                        b2A6 = "6";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O7) {
                        b2A6 = "7";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O8) {
                        b2A6 = "8";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O9) {
                        b2A6 = "9";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O10) {
                        b2A6 = "10";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O11) {
                        b2A6 = "11";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O12) {
                        b2A6 = "12";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O13) {
                        b2A6 = "13";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O14) {
                        b2A6 = "14";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O15) {
                        b2A6 = "15";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O16) {
                        b2A6 = "16";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O17) {
                        b2A6 = "17";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O18) {
                        b2A6 = "18";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O19) {
                        b2A6 = "19";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O20) {
                        b2A6 = "20";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O21) {
                        b2A6 = "21";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O22) {
                        b2A6 = "22";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O23) {
                        b2A6 = "23";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O24) {
                        b2A6 = "24";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O25) {
                        b2A6 = "25";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O26) {
                        b2A6 = "26";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O27) {
                        b2A6 = "27";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O28) {
                        b2A6 = "28";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O29) {
                        b2A6 = "29";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O30) {
                        b2A6 = "30";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O31) {
                        b2A6 = "31";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O32) {
                        b2A6 = "32";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O33) {
                        b2A6 = "33";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O34) {
                        b2A6 = "34";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O35) {
                        b2A6 = "35";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O36) {
                        b2A6 = "36";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O37) {
                        b2A6 = "37";
                    } else if (selectedRadioButton.getId() == R.id.cbBlock2_q6O38) {
                        b2A6 = "38";
                    }
                }
            }
        });
    }

    private void setSpinnerValues(List<String> values) {
        adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_reason_block1.setAdapter(adapter);

        spn_reason_block1.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!spn_reason_block1.getSelectedItem().toString().trim().equals("Select reason")){
                    String value = spn_reason_block1.getSelectedItem().toString();
                    if (spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("None of the above") || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("उपर्युक्त में से कोई नहीं")
                            || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("மேற்கூறிய எதுவும் இல்லை") || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("ಮೇಲಿನವುಗಳಲ್ಲಿ ಯಾವುದು ಕೂಡ ಅಲ್ಲ")
                            || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("वरीलपैकी काहीही नाही") || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("മുകളിൽ പറയുന്നവയിൽ ഒന്നും അല്ല")
                            || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("పైవాటిలో ఏదీ కాదు") || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("ଉପରୋକ୍ତଗୁଡ଼ିକରୁ କିଛି ନୁହେଁ")
                            || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("ওপৰোক্তৰ কোনোটোও নহয়") || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("উপরোক্তগুলির মধ্যে কোনোটিই নয়")
                            || spn_reason_block1.getSelectedItem().toString().trim().equalsIgnoreCase("ઉપરોક્તમાંથી કંઈપણ નથી")) {

                        txt_b1.setVisibility(View.VISIBLE);
                        ll_reason_b1.setVisibility(View.VISIBLE);
//                        spn_reason_block1.setVisibility(View.GONE);
                        llBlock2.setVisibility(View.VISIBLE);
                        b1q1 = "";
                        ll_parent.setVisibility(View.VISIBLE);

                    } else {
                        String subReason = "";
                        if (b1q1.equals("Accessibility Issues with Town/ Village")) {
                            if (spn_reason_block1.getSelectedItemPosition()==1) {
                                subReason = "Permission denied by Local authority";
                            } else if (spn_reason_block1.getSelectedItemPosition()==2) {
                                subReason = "Due to Natural Calamities, Social or Political issues";
                            } else if (spn_reason_block1.getSelectedItemPosition()==3) {
                                subReason = "Naxalites/ Terrorist activity in the Town";
                            } else if (spn_reason_block1.getSelectedItemPosition()==4) {
                                subReason = "No Network";
                            }
                        } else if (b1q1.equals("Door locked /HH not willing")) {
                            if (spn_reason_block1.getSelectedItemPosition()==1) {
                                subReason = "Door Locked";
                            } else if (spn_reason_block1.getSelectedItemPosition()==2) {
                                subReason = "Door knocked but no reply from the Household";
                            } else if (spn_reason_block1.getSelectedItemPosition()==3) {
                                subReason = "Refused to start Interview";
                            } else if (spn_reason_block1.getSelectedItemPosition()==4) {
                                subReason = "Minor Respondent (Below 15 Years)";
                            }
                        } else if (b1q1.equals("BARC Policy")) {
                            if (spn_reason_block1.getSelectedItemPosition()==1) {
                                subReason = "No Electricity in the Household";
                            } else if (spn_reason_block1.getSelectedItemPosition()==2) {
                                subReason = "No working TV in the Household";
                            } else if (spn_reason_block1.getSelectedItemPosition()==3) {
                                subReason = "Previously Installed CP Home";
                            } else if (spn_reason_block1.getSelectedItemPosition()==4) {
                                subReason = "Forming a Clutter";
                            } else if (spn_reason_block1.getSelectedItemPosition()==5) {
                                subReason = "Existing CP Home";
                            }
                        } else if (b1q1.equals("Industry Termination")) {
                            if (spn_reason_block1.getSelectedItemPosition()==1) {
                                subReason = "Advertising/Public Relations/Media Planning Agency";
                            } else if (spn_reason_block1.getSelectedItemPosition()==2) {
                                subReason = "Journalist/Anchor (Full time or Part time)";
                            } else if (spn_reason_block1.getSelectedItemPosition()==3) {
                                subReason = "Marketing/Market Research";
                            } else if (spn_reason_block1.getSelectedItemPosition()==4) {
                                subReason = "Media (Print & TV)";
                            } else if (spn_reason_block1.getSelectedItemPosition()==5) {
                                subReason = "Working with Broadcaster/TV Channel";
                            } else if (spn_reason_block1.getSelectedItemPosition()==6) {
                                subReason = "Working with DTH/IPTV/Cable Operator";
                            } else if (spn_reason_block1.getSelectedItemPosition()==7) {
                                subReason = "Newspaper Retailer/ Vendor";
                            }
                        }
                        showPopupForTerminateDynamic2("999", spn_reason_block1, "Are you sure?", subReason);
                    }
                } else {

                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void checkboxClicks() {

//        Block2 question 2
        cbBlock2_O1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("1");
                    b2A1="1";
                    llb2q2.setVisibility(View.VISIBLE);
//                    rgBlock2q2.clearCheck();
                    rbBlock2q2_O1.setChecked(false);
                    rbBlock2q2_O2.setChecked(false);
                    b2A2 = "";
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O5.setChecked(false);
                    cbBlock2_O6.setChecked(false);
                    cbBlock2_O7.setChecked(false);
                    btnValidate1.setVisibility(View.GONE);
                } else {
                    b2q1Al.remove("1");
                    llb2q2.setVisibility(View.GONE);
//                    rgBlock2q2.clearCheck();
                    rbBlock2q2_O1.setChecked(false);
                    rbBlock2q2_O2.setChecked(false);
                    b2A2 = "";
                }
            }
        });

        cbBlock2_O2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("2");
                    b2A1="2";
                    cbBlock2_O1.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O5.setChecked(false);
                    cbBlock2_O6.setChecked(false);
                    cbBlock2_O7.setChecked(false);
                    setData();
                    showPopupForTerminateDynamic(q2Id, null, "", "Ineligible MOSR");
                    btnValidate1.setVisibility(View.VISIBLE);
                } else {
                    b2q1Al.remove("2");
                }
            }
        });

        cbBlock2_O3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("3");
                    b2A1="3";
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O1.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O5.setChecked(false);
                    cbBlock2_O6.setChecked(false);
                    cbBlock2_O7.setChecked(false);
                    btnValidate1.setVisibility(View.VISIBLE);
                } else {
                    b2q1Al.remove("3");
                }
            }
        });

        cbBlock2_O4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("4");
                    cbBlock2_O1.setChecked(false);
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O7.setChecked(false);
                    setData();
                    showPopupForTerminateDynamic(q2Id, null, "", "Ineligible MOSR");
                    cbBlock2_O4.setChecked(false);
                    btnValidate1.setVisibility(View.VISIBLE);
                } else {
                    b2q1Al.remove("4");
                }
            }
        });

        cbBlock2_O5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("5");
                    b2A1="5";
                    cbBlock2_O1.setChecked(false);
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O6.setChecked(false);
                    cbBlock2_O7.setChecked(false);
//                    showPopupForTerminateDynamic(q2Id, null, "", "Ineligible MOSR");
//                    cbBlock2_O5.setChecked(false);
                    btnValidate1.setVisibility(View.VISIBLE);
                } else {
                    b2q1Al.remove("5");
                }
            }
        });

        cbBlock2_O6.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("6");
                    b2A1="6";
                    cbBlock2_O1.setChecked(false);
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O5.setChecked(false);
                    cbBlock2_O7.setChecked(false);
//                    showPopupForTerminateDynamic(q2Id, null, "", "Ineligible MOSR");
//                    cbBlock2_O6.setChecked(false);
                    btnValidate1.setVisibility(View.VISIBLE);
                } else {
                    b2q1Al.remove("6");
                }
            }
        });

        cbBlock2_O7.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    b2q1Al.clear();
                    b2q1Al.add("7");
                    b2A1="7";
                    cbBlock2_O2.setChecked(false);
                    cbBlock2_O3.setChecked(false);
                    cbBlock2_O4.setChecked(false);
                    cbBlock2_O5.setChecked(false);
                    cbBlock2_O6.setChecked(false);
                    cbBlock2_O1.setChecked(false);
                    btnValidate1.setVisibility(View.VISIBLE);
//                    sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", "2");
                    rbBlock2q2_O2.setChecked(false);
                } else {
                    b2q1Al.remove("7");
                    sharedPrefHelper.setString("DTH_Connection_FreeOrPaid", "");
                    rbBlock2q2_O2.setChecked(false);
                }
            }
        });

        // Block 2 question 5
        cbBlock2_q5O1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("1");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O1.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("1");
                    cbBlock2_q6O1.setVisibility(View.GONE);
                    cbBlock2_q6O1.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("2");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O2.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("2");
                    cbBlock2_q6O2.setVisibility(View.GONE);
                    cbBlock2_q6O2.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("3");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O3.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("3");
                    cbBlock2_q6O3.setVisibility(View.GONE);
                    cbBlock2_q6O3.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("4");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O4.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("4");
                    cbBlock2_q6O4.setVisibility(View.GONE);
                    cbBlock2_q6O4.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("5");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O5.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("5");
                    cbBlock2_q6O5.setVisibility(View.GONE);
                    cbBlock2_q6O5.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O6.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("6");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O6.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("6");
                    cbBlock2_q6O6.setVisibility(View.GONE);
                    cbBlock2_q6O6.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O7.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("7");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O7.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("7");
                    cbBlock2_q6O7.setVisibility(View.GONE);
                    cbBlock2_q6O7.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O8.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("8");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O8.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("8");
                    cbBlock2_q6O8.setVisibility(View.GONE);
                    cbBlock2_q6O8.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O9.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("9");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O9.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("9");
                    cbBlock2_q6O9.setVisibility(View.GONE);
                    cbBlock2_q6O9.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O10.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("10");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O10.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("10");
                    cbBlock2_q6O10.setVisibility(View.GONE);
                    cbBlock2_q6O10.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O11.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("11");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O11.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("11");
                    cbBlock2_q6O11.setVisibility(View.GONE);
                    cbBlock2_q6O11.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O12.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("12");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O12.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("12");
                    cbBlock2_q6O12.setVisibility(View.GONE);
                    cbBlock2_q6O12.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O13.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("13");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O13.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("13");
                    cbBlock2_q6O13.setVisibility(View.GONE);
                    cbBlock2_q6O13.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O14.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("14");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O14.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("14");
                    cbBlock2_q6O14.setVisibility(View.GONE);
                    cbBlock2_q6O14.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O15.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("15");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O15.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("15");
                    cbBlock2_q6O15.setVisibility(View.GONE);
                    cbBlock2_q6O15.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O16.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("16");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O16.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("16");
                    cbBlock2_q6O16.setVisibility(View.GONE);
                    cbBlock2_q6O16.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O17.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("17");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O17.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("17");
                    cbBlock2_q6O17.setVisibility(View.GONE);
                    cbBlock2_q6O17.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O18.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("18");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O18.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("18");
                    cbBlock2_q6O18.setVisibility(View.GONE);
                    cbBlock2_q6O18.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O19.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("19");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O19.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("19");
                    cbBlock2_q6O19.setVisibility(View.GONE);
                    cbBlock2_q6O19.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O20.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("20");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O20.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("20");
                    cbBlock2_q6O20.setVisibility(View.GONE);
                    cbBlock2_q6O20.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O21.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("21");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O21.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("21");
                    cbBlock2_q6O21.setVisibility(View.GONE);
                    cbBlock2_q6O21.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O22.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("22");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O22.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("22");
                    cbBlock2_q6O22.setVisibility(View.GONE);
                    cbBlock2_q6O22.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O23.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("23");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O23.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("23");
                    cbBlock2_q6O23.setVisibility(View.GONE);
                    cbBlock2_q6O23.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O24.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("24");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O24.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("24");
                    cbBlock2_q6O24.setVisibility(View.GONE);
                    cbBlock2_q6O24.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O25.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("25");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O25.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("25");
                    cbBlock2_q6O25.setVisibility(View.GONE);
                    cbBlock2_q6O25.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O26.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("26");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O26.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("26");
                    cbBlock2_q6O26.setVisibility(View.GONE);
                    cbBlock2_q6O26.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O27.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("27");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O27.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("27");
                    cbBlock2_q6O27.setVisibility(View.GONE);
                    cbBlock2_q6O27.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O28.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("28");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O28.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("28");
                    cbBlock2_q6O28.setVisibility(View.GONE);
                    cbBlock2_q6O28.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O29.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("29");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O29.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("29");
                    cbBlock2_q6O29.setVisibility(View.GONE);
                    cbBlock2_q6O29.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O30.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("30");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O30.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("30");
                    cbBlock2_q6O30.setVisibility(View.GONE);
                    cbBlock2_q6O30.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O31.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("31");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O31.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("31");
                    cbBlock2_q6O31.setVisibility(View.GONE);
                    cbBlock2_q6O31.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O32.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("32");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O32.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("32");
                    cbBlock2_q6O32.setVisibility(View.GONE);
                    cbBlock2_q6O32.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O33.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("33");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O33.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("33");
                    cbBlock2_q6O33.setVisibility(View.GONE);
                    cbBlock2_q6O33.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O34.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("34");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O34.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("34");
                    cbBlock2_q6O34.setVisibility(View.GONE);
                    cbBlock2_q6O34.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O35.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("35");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O35.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("35");
                    cbBlock2_q6O35.setVisibility(View.GONE);
                    cbBlock2_q6O35.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O36.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("36");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O36.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("36");
                    cbBlock2_q6O36.setVisibility(View.GONE);
                    cbBlock2_q6O36.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O37.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("37");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O37.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("37");
                    cbBlock2_q6O37.setVisibility(View.GONE);
                    cbBlock2_q6O37.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });
        cbBlock2_q5O38.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q5Al.add("38");
                    llb2q6.setVisibility(View.VISIBLE);
                    cbBlock2_q6O38.setVisibility(View.VISIBLE);
                } else {
                    b2q5Al.remove("38");
                    cbBlock2_q6O38.setVisibility(View.GONE);
                    cbBlock2_q6O38.setChecked(false);
                    if (b2q5Al.isEmpty()) {
                        llb2q6.setVisibility(View.GONE);
                    }
                }
            }
        });

        // b2 q6
        /*cbBlock2_q6O1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("1");
                } else {
                    b2q6Al.remove("1");
                }
            }
        });
        cbBlock2_q6O2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("2");
                } else {
                    b2q6Al.remove("2");
                }
            }
        });
        cbBlock2_q6O3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("3");
                } else {
                    b2q6Al.remove("3");
                }
            }
        });
        cbBlock2_q6O4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("4");
                } else {
                    b2q6Al.remove("4");
                }
            }
        });
        cbBlock2_q6O5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("5");
                } else {
                    b2q6Al.remove("5");
                }
            }
        });
        cbBlock2_q6O6.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("6");
                } else {
                    b2q6Al.remove("6");
                }
            }
        });
        cbBlock2_q6O7.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("7");
                } else {
                    b2q6Al.remove("7");
                }
            }
        });
        cbBlock2_q6O8.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("8");
                } else {
                    b2q6Al.remove("8");
                }
            }
        });
        cbBlock2_q6O9.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("9");
                } else {
                    b2q6Al.remove("9");
                }
            }
        });
        cbBlock2_q6O10.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("10");
                } else {
                    b2q6Al.remove("10");
                }
            }
        });
        cbBlock2_q6O11.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("11");
                } else {
                    b2q6Al.remove("11");
                }
            }
        });
        cbBlock2_q6O12.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("12");
                } else {
                    b2q6Al.remove("12");
                }
            }
        });
        cbBlock2_q6O13.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("13");
                } else {
                    b2q6Al.remove("13");
                }
            }
        });
        cbBlock2_q6O14.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("14");
                } else {
                    b2q6Al.remove("14");
                }
            }
        });
        cbBlock2_q6O15.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("15");
                } else {
                    b2q6Al.remove("15");
                }
            }
        });
        cbBlock2_q6O16.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("16");
                } else {
                    b2q6Al.remove("16");
                }
            }
        });
        cbBlock2_q6O17.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("17");
                } else {
                    b2q6Al.remove("17");
                }
            }
        });
        cbBlock2_q6O18.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("18");
                } else {
                    b2q6Al.remove("18");
                }
            }
        });
        cbBlock2_q6O19.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("19");
                } else {
                    b2q6Al.remove("19");
                }
            }
        });
        cbBlock2_q6O20.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("20");
                } else {
                    b2q6Al.remove("20");
                }
            }
        });
        cbBlock2_q6O21.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("21");
                } else {
                    b2q6Al.remove("21");
                }
            }
        });
        cbBlock2_q6O22.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("22");
                } else {
                    b2q6Al.remove("22");
                }
            }
        });
        cbBlock2_q6O23.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("23");
                } else {
                    b2q6Al.remove("23");
                }
            }
        });
        cbBlock2_q6O24.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("24");
                } else {
                    b2q6Al.remove("24");
                }
            }
        });
        cbBlock2_q6O25.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("25");
                } else {
                    b2q6Al.remove("25");
                }
            }
        });
        cbBlock2_q6O26.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("26");
                } else {
                    b2q6Al.remove("26");
                }
            }
        });
        cbBlock2_q6O27.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("27");
                } else {
                    b2q6Al.remove("27");
                }
            }
        });
        cbBlock2_q6O28.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("28");
                } else {
                    b2q6Al.remove("28");
                }
            }
        });
        cbBlock2_q6O29.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("29");
                } else {
                    b2q6Al.remove("29");
                }
            }
        });
        cbBlock2_q6O30.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("30");
                } else {
                    b2q6Al.remove("30");
                }
            }
        });
        cbBlock2_q6O31.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("31");
                } else {
                    b2q6Al.remove("31");
                }
            }
        });
        cbBlock2_q6O32.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("32");
                } else {
                    b2q6Al.remove("32");
                }
            }
        });
        cbBlock2_q6O33.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("33");
                } else {
                    b2q6Al.remove("33");
                }
            }
        });
        cbBlock2_q6O34.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("34");
                } else {
                    b2q6Al.remove("34");
                }
            }
        });
        cbBlock2_q6O35.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("35");
                } else {
                    b2q6Al.remove("35");
                }
            }
        });
        cbBlock2_q6O36.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("36");
                } else {
                    b2q6Al.remove("36");
                }
            }
        });
        cbBlock2_q6O37.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("37");
                } else {
                    b2q6Al.remove("37");
                }
            }
        });
        cbBlock2_q6O38.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q6Al.add("38");
                } else {
                    b2q6Al.remove("38");
                }
            }
        });*/

        // b2 q8
        cbBlock2_q7O1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("1");
                } else {
                    b2q8Al.remove("1");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("2");
                } else {
                    b2q8Al.remove("2");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("3");
                } else {
                    b2q8Al.remove("3");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("4");
                    sharedPrefHelper.setString("colorTvConfirmation2", "ok");
                } else {
                    b2q8Al.remove("4");
                    sharedPrefHelper.setString("colorTvConfirmation2", "");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O5.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("5");
                } else {
                    b2q8Al.remove("5");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O6.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("6");
                } else {
                    b2q8Al.remove("6");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O7.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("7");
                } else {
                    b2q8Al.remove("7");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O8.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("8");
                } else {
                    b2q8Al.remove("8");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O9.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("9");
                } else {
                    b2q8Al.remove("9");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O10.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("10");
                } else {
                    b2q8Al.remove("10");
                }
                getnccs.callOnClick();
            }
        });

        cbBlock2_q7O11.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    b2q8Al.add("11");
                } else {
                    b2q8Al.remove("11");
                }
                getnccs.callOnClick();
            }
        });

    }

    // Values for Option 1
    private List<String> getOption1Values() {
        List<String> option1Values = new ArrayList<>();
        option1Values.add("Select reason");
        if (lanId==2) {
            option1Values.add("स्थानीय प्राधिकरण द्वारा अनुमति अस्वीकृत");
            option1Values.add("प्राकृतिक आपदाओं, सामाजिक या राजनीतिक मुद्दों के कारण");
            option1Values.add("शहर में नक्सलियों/आतंकवादी गतिविधियाँ");
            option1Values.add("कोई नेटवर्क नहीं");
        } else if (lanId==3) {
            option1Values.add("உள்ளூர் அதிகாரிகளே அனுமதி மறுக்கப்பட்டது");
            option1Values.add("இயற்கை பேரழிவுகள், சமூக அல்லது அரசியல் பிரச்சினைகள் காரணமாக");
            option1Values.add("ஊரில் நக்சலைட்டுகள்/தீவிரவாத செயல்கள்.");
            option1Values.add("நெட்வொர்க் இல்லை");
        } else if (lanId==4) {
            option1Values.add("ಸ್ಥಳೀಯ ಪ್ರಾಧಿಕಾರದಿಂದ ಅನುಮತಿ ನಿರಾಕರಣೆ");
            option1Values.add("ನೈಸರ್ಗಿಕ ವಿಪತ್ತುಗಳು, ಸಾಮಾಜಿಕ ಅಥವಾ ರಾಜಕೀಯ ಸಮಸ್ಯೆಗಳಿಂದಾಗಿ");
            option1Values.add("ಪಟ್ಟಣದಲ್ಲಿ ನಕ್ಸಲೀಯರು/ ಭಯೋತ್ಪಾದಕ ಚಟುವಟಿಕೆಗಳು.");
            option1Values.add("ನೆಟ್ವರ್ಕ್ ಇಲ್ಲ");
        } else if (lanId==5) {
            option1Values.add("स्थानिक प्राधिकरणाने परवानगी नाकारली");
            option1Values.add("नैसर्गिक आपत्ती, सामाजिक किंवा राजकीय समस्यांमुळे");
            option1Values.add("शहरात नक्षलवादी/आतंकवादी क्रियाकलाप");
            option1Values.add("नेटवर्क नाही");
        } else if (lanId==7) {
            option1Values.add("ലോക്കൽ  അതോറിറ്റി അനുമതി നിഷേധിച്ചു");
            option1Values.add("പ്രകൃതി ദുരന്തങ്ങൾ, സാമൂഹിക അല്ലെങ്കിൽ രാഷ്ട്രീയ പ്രശ്നങ്ങൾ കാരണം");
            option1Values.add("നക്സലൈറ്റ്/തീവ്രവാദ പ്രവർത്തനമുള്ള നഗരം.");
            option1Values.add("നെറ്റ്വർക്ക് ഇല്ല");
        } else if (lanId==8) {
            option1Values.add("స్థానిక అధికారం ద్వారా అనుమతి నిరాకరించబడింది");
            option1Values.add("ప్రకృతి వైపరీత్యాలు, సామాజిక లేదా రాజకీయ సమస్యల కారణంగా");
            option1Values.add("పట్టణంలో నక్సలైట్లు/ఉగ్రవాద కార్యకలాపాలు.");
            option1Values.add("నెట్వర్క్ లేదు");
        } else if (lanId==9) {
            option1Values.add("ସ୍ଥାନୀୟ କର୍ତ୍ତୃପକ୍ଷଙ୍କ ଦ୍ୱାରା ଅନୁମତି ପ୍ରତ୍ୟାଖ୍ୟାନ ");
            option1Values.add("ପ୍ରାକୃତିକ ବିପର୍ଯ୍ୟୟ, ସାମାଜିକ କିମ୍ବା ରାଜନତିକ ସମସ୍ୟା ହେତୁ ");
            option1Values.add("ଟାଉନରେ ନକ୍ସଲ / ଆତଙ୍କବାଦୀ କାର୍ଯ୍ୟକଳାପ |");
            option1Values.add(" କୌଣସି ନେଟୱାର୍କ ନାହିଁ ");
        } else if (lanId==10) {
            option1Values.add("স্থানীয় কৰ্তৃপক্ষৰ দ্বাৰা অস্বীকাৰ কৰা অনুমতি");
            option1Values.add("প্ৰাকৃতিক দুৰ্যোগ, সামাজিক বা ৰাজনৈতিক সমস্যাৰ বাবে");
            option1Values.add("চহৰত নক্সালবাদী/ সন্ত্ৰাসবাদী কাৰ্যকলাপ।");
            option1Values.add("নেটৱাৰ্ক নাই");
        } else if (lanId==11) {
            option1Values.add("স্থানীয় কর্তৃপক্ষের দারা অনুমতি অস্বীকার করা হয়েছে");
            option1Values.add("প্রাকৃতিক দুর্যোগ, সামাজিক বা রাজনৈতিক সমস্যার কারণে");
            option1Values.add("শহরে নকশাল/সন্ত্রাসী কার্যকলাপ।");
            option1Values.add("নেটওয়ার্ক নেই");
        } else if (lanId==12) {
            option1Values.add("સ્થાનિક સત્તા દ્વારા પરવાનગી નકારવામાં આવી");
            option1Values.add("પ્રાકૃતિક વિપત્તિઓ, સામાજિક અથવા રાજકીય મુદ્દાઓને કારણે");
            option1Values.add("શહેરમાં નક્સલવાદીઓ/આતંકવાદી પ્રવૃત્તિ");
            option1Values.add("નેટવર્ક નથી");
        } else {
            option1Values.add("Permission denied by Local authority");
            option1Values.add("Due to Natural Calamities, Social or Political issues");
            option1Values.add("Naxalites/ Terrorist activity in the Town.");
            option1Values.add("No Network");
        }
        return option1Values;
    }

    // Values for Option 2
    private List<String> getOption2Values() {
        List<String> option2Values = new ArrayList<>();
        option2Values.add("Select reason");
        if (lanId==2) {
            option2Values.add("दरवाजा बंद है");
            option2Values.add("दरवाजा खटखटाया लेकिन घर से कोई जवाब नहीं मिला");
            option2Values.add("इंटरव्यू शुरू करने से इनकार किया");
            option2Values.add("नाबालिग उत्तरदाता (15 वर्ष से कम)");
        } else if (lanId==3) {
            option2Values.add("கதவு பூட்டு போடபட்டியிருந்தது ");
            option2Values.add("கதவு தட்டப்பட்டது, ஆனால் வீட்டிலிருந்து எந்த பதிலும் இல்லை");
            option2Values.add("நேர்காணலை தொடங்க மறுத்துவிட்டார்");
            option2Values.add("சிறிய எதிர்மனுதாரர் (15 வயதிற்குக் குறைவான)");
        } else if (lanId==4) {
            option2Values.add("ಬಾಗಿಲು ಲಾಕ್ ಆಗಿದೆ");
            option2Values.add("ಬಾಗಿಲು ತಟ್ಟಿದೆವು ಆದರೆ ಮನೆಯಿಂದ ಯಾವುದೇ ಉತ್ತರ ಬರಲಿಲ್ಲ");
            option2Values.add("ಸಂದರ್ಶನವನ್ನು ಪ್ರಾರಂಭಿಸಲು ನಿರಾಕರಿಸಿದರು");
            option2Values.add("ಅಪ್ರಾಪ್ತ ಪ್ರತಿಸ್ಪಂದಕ (15 ವರ್ಷಕ್ಕಿಂತ ಕಡಿಮೆ)");
        } else if (lanId==5) {
            option2Values.add("दरवाजा लॉक आहे");
            option2Values.add("दरवाजा ठोठावला, पण घरातून कोणताही प्रतिसाद नाही");
            option2Values.add("इंटरव्यू सुरू करण्यास नकारला");
            option2Values.add("किशोर उत्तरदाता (15 वर्षांखालील)");
        } else if (lanId==7) {
            option2Values.add("വാതിൽ അടച്ചിട്ടിരിക്കുന്നു.");
            option2Values.add("വാതിലിൽ മുട്ടിയെങ്കിലും വീട്ടുകാരിൽ നിന്ന് മറുപടിയില്ല");
            option2Values.add("അഭിമുഖം ആരംഭിക്കാൻ വിസമ്മതിച്ചു");
            option2Values.add("മൈനർ റെസ് പോണ്ടൻ്റ് (15 ବର୍ଷରୁ କମ୍)");
        } else if (lanId==8) {
            option2Values.add("డోర్ లాక్ చేయబడింది");
            option2Values.add("తలుపు తట్టింది కానీ ఇంటి నుండి సమాధానం లేదు");
            option2Values.add("ఇంటర్వ్యూ ప్రారంభించేందుకు నిరాకరించారు");
            option2Values.add("చిన్న వయసు  (మైనర్ )రెస్పాండెంట్ (15 సంవత్సరాల కంటే తక్కువ)");
        } else if (lanId==9) {
            option2Values.add("କବାଟ ବନ୍ଦ");
            option2Values.add("କବାଟ ବାଡେଇଲା ପରେ କିନ୍ତୁ ଘରର କୌଣସି ଉତ୍ତର ନାହିଁ ");
            option2Values.add("ସାକ୍ଷାତକାର ଆରମ୍ଭ କରିବାକୁ ମନାକଲେ   ");
            option2Values.add("ନାବାଳକ ଉତ୍ତରଦାତା (15 ବର୍ଷରୁ କମ୍)");
        } else if (lanId==10) {
            option2Values.add("দুৱাৰ বন্ধ");
            option2Values.add("দুৱাৰখন নক কৰা হৈছে কিন্তু ঘৰৰ পৰা কোনো উত্তৰ নাই");
            option2Values.add("সাক্ষাৎকাৰ আৰম্ভ কৰিবলৈ অস্বীকাৰ কৰা হৈছে");
            option2Values.add("সৰু উত্তৰদাতা (15 বছৰৰ তলত)");
        } else if (lanId==11) {
            option2Values.add("দরজা বন্ধ");
            option2Values.add("দরজায় কড়া নাড়লেও বাড়ির পক্ষ থেকে কোনো সাড়া মেলেনি");
            option2Values.add("ইন্টারভিউ শুরু করতে রাজি নয়");
            option2Values.add("উত্তরদাতা অপ্রাপ্তবয়স্ক (15 বছরের নিচে)");
        } else if (lanId==12) {
            option2Values.add("દ્વારો બંધ છે");
            option2Values.add("દ્વાર પર નોક કર્યું, પરંતુ ઘરના સભ્ય તરફથી કોઈ પ્રતિસાદ નહીં");
            option2Values.add("ઇન્ટરવ્યુ શરૂ કરવા ઈન્કાર કર્યો");
            option2Values.add("નાબાલિક પ્રતિસાદક (15 વર્ષથી ઓછી)");
        } else {
            option2Values.add("Door Locked");
            option2Values.add("Door knocked but no reply from the Household");
            option2Values.add("Refused to start Interview");
            option2Values.add("Minor Respondent (Below 15 Years)");
        }
        return option2Values;
    }

    // Values for Option 3
    private List<String> getOption3Values() {
        List<String> option2Values = new ArrayList<>();
        option2Values.add("Select reason");
        if (lanId==2) {
            option2Values.add("घर में बिजली नहीं है");
            option2Values.add("घर में टीवी काम नहीं कर रहा है");
//            option2Values.add("चार से अधिक टीवी काम करने की स्थिति में हैं।");
//            option2Values.add("परिवार में 12 से अधिक सदस्य हैं।");
            option2Values.add("पहले से स्थापित सीपी होम");
            option2Values.add("क्लटर बनाना");
            option2Values.add("मौजूदा सीपी होम");
//            option2Values.add("कोई नेटवर्क नहीं");
        } else if (lanId==3) {
            option2Values.add("வீட்டில் மின்சாரம் இணைப்பு இல்லை");
            option2Values.add("வீட்டில் வேலை செய்யும் டிவி இல்லை");
//            option2Values.add("4 க்கும் மேற்பட்ட தொலைக்காட்சிகள் வேலை செய்யும் நிலையில் உள்ளன");
//            option2Values.add("குடும்பத்தில் 12 க்கும் மேற்பட்ட உறுப்பினர்கள் உள்ளனார்");
            option2Values.add("Currency Panel முன்பே நிறுவப்பட்ட வீடு");
            option2Values.add("ஒரு ஒழுங்கீனத்தை உருவாக்குதல் ");
            option2Values.add("தற்போது CPஉள்ள வீடு");
//            option2Values.add("நெட்வொர்க் இல்லை");
        } else if (lanId==4) {
            option2Values.add("ಮನೆಯಲ್ಲಿ ವಿದ್ಯುತ್ ಇಲ್ಲ");
            option2Values.add("ಮನೆಯಲ್ಲಿ ಕೆಲಸ ಮಾಡುವ ಟಿವಿ ಇಲ್ಲ");
//            option2Values.add("ಕೆಲಸ ಮಾಡುವ ಸ್ಥಿತಿಯಲ್ಲಿ 4 ಕ್ಕೂ ಹೆಚ್ಚು ಟಿವಿಗಳು");
//            option2Values.add("ಕುಟುಂಬದಲ್ಲಿ 12 ಕ್ಕೂ ಹೆಚ್ಚು ಸದಸ್ಯರು");
            option2Values.add("ಈ ಹಿಂದೆ ಸ್ಥಾಪಿಸಲಾದ CP ಹೋಮ್");
            option2Values.add("ಅಸ್ತವ್ಯಸ್ತತೆ ರೂಪಿಸುವುದು (ಕ್ಲಟರ)");
            option2Values.add("ಅಸ್ತಿತ್ವದಲ್ಲಿರುವ CP ಹೋಮ್");
//            option2Values.add("ನೆಟ್ವರ್ಕ್ ಇಲ್ಲ");
        } else if (lanId==5) {
            option2Values.add("घरात वीज नाही");
            option2Values.add("घरात टीव्ही काम करत नाही");
//            option2Values.add("चारपेक्षा अधिक टीव्ही कार्यरत स्थितीत आहेत.");
//            option2Values.add("कुटुंबात 12 पेक्षा अधिक सदस्य आहेत.");
            option2Values.add("पूर्वी स्थापित सीपी होम");
            option2Values.add("क्लटर निर्माण करणे");
            option2Values.add("विद्यमान सीपी होम");
//            option2Values.add("नेटवर्क नाही");
        } else if (lanId==7) {
            option2Values.add("വീട്ടിൽ വൈദ്യുതിയില്ല");
            option2Values.add("വീട്ടിൽ പ്രവർത്തനാവസ്ഥയിലുള്ള ടിവി ഇല്ല");
//            option2Values.add("4-ലിൽ അധികം ടിവികൾ പ്രവർത്തനാവസ്ഥയിലാണ്");
//            option2Values.add("12-ലിൽ അധികം അംഗങ്ങൾ ഉള്ള കുടുംബം");
            option2Values.add("മുമ്പ് ഇൻസ്റ്റാൾ ചെയ്ത CP ഹോം");
            option2Values.add("ഒരു ക്ലട്ടെർ രൂപീകരിക്കുന്നു");
            option2Values.add("നിലവിലുള്ള CP ഹോം");
//            option2Values.add("നെറ്റ്വർക്ക് ഇല്ല");
        } else if (lanId==8) {
            option2Values.add("ఇంట్లో కరెంటు లేదు");
            option2Values.add("ఇంట్లో టీవీ పని చేయడం లేదు");
//            option2Values.add("4 కంటే ఎక్కువ టీవీలు పని చేసే స్థితిలో ఉన్నాయి");
//            option2Values.add("కుటుంబంలో 12 మందికి పైగా సభ్యులు");
            option2Values.add("గతంలో ఇన్స్టాల్ చేసిన CP హోమ్");
            option2Values.add("క్లటర్ హౌస్  ఏర్పడుతోంది");
            option2Values.add("ఇప్పటికే ఉన్న CP హోమ్");
//            option2Values.add("నెట్వర్క్ లేదు");
        } else if (lanId==9) {
            option2Values.add("ଘରେ ବିଦ୍ୟୁତ୍ ନାହିଁ ");
            option2Values.add("ଗୃହରେ  କାର୍ଯ୍ୟରତ ଅବସ୍ଥାରେ କୌଣସି ଟିଭି ନାହିଁ ");
//            option2Values.add("କାର୍ଯ୍ୟ ଅବସ୍ଥାରେ ୪ ରୁ ଅଧିକ ଟିଭି ");
//            option2Values.add("ପରିବାରରେ 12 ରୁ ଅଧିକ ସଦସ୍ୟ ଅଛନ୍ତି ");
            option2Values.add("ପୂର୍ବରୁ ସିପି ( CP )ହୋମ୍ ସଂସ୍ଥାପିତ |");
            option2Values.add("ଏକ କ୍ଲଟର୍ ଗଠନ ହେବା");
            option2Values.add("ବିଦ୍ୟମାନ ସିପି ( CP )ହୋମ୍  |");
//            option2Values.add(" କୌଣସି ନେଟୱାର୍କ ନାହିଁ ");
        } else if (lanId==10) {
            option2Values.add("ঘৰত বিদ্যুৎ নাই");
            option2Values.add("ঘৰত কোনো কাম কৰা টিভি নাই ");
//            option2Values.add("কামৰ অৱস্থাত 4 টাতকৈ অধিক টিভি আছে");
//            option2Values.add("পৰিয়ালৰ 12 জনতকৈ অধিক সদস্য");
            option2Values.add("আগতে ইনষ্টল কৰা চিপি ঘৰ");
            option2Values.add("এটা বিশৃংখলতা গঠন কৰা");
            option2Values.add("বিদ্যমান চিপি গৃহ");
//            option2Values.add("নেটৱাৰ্ক নাই");
        } else if (lanId==11) {
            option2Values.add("বাড়িতে বিদ্যুৎ নেই");
            option2Values.add("বাড়িতে কোনো চালু অবস্থায় টিভি নেই");
//            option2Values.add("বাড়িতে 4টিরও বেশি টিভি চালু অবস্থায় আছে");
//            option2Values.add("পরিবারে সদস্যসংখ্যা 12 জনের বেশি ");
            option2Values.add("পূর্বে ইনস্টল করা CP হোম");
            option2Values.add("এটি একটি Clutter home");
            option2Values.add("এটি একটি already CP home");
//            option2Values.add("নেটওয়ার্ক নেই");
        } else if (lanId==12) {
            option2Values.add("ઘરમાં વિજળી નથી");
            option2Values.add("ઘરમાં ટીવી કાર્યરત નથી");
//            option2Values.add("ચારથી વધુ ટીવી કાર્યરત સ્થિતિમાં છે।");
//            option2Values.add("પરિવારમાં 12 કરતાં વધુ સભ્યો છે।");
            option2Values.add("અગાઉથી સ્થાપિત સીપી હોમ");
            option2Values.add("ક્લટર બનાવવી");
            option2Values.add("હાજર સીપી હોમ");
//            option2Values.add("નેટવર્ક નથી");
        } else {
            option2Values.add("No Electricity in the Household");
            option2Values.add("No working TV in the Household");
//            option2Values.add("More than 4 TVs in working condition ");
//            option2Values.add("More than 12 members in the family");
            option2Values.add("Previously Installed CP Home");
            option2Values.add("Forming a Clutter");
            option2Values.add("Existing CP Home");
//            option2Values.add("No Network");
        }
        return option2Values;
    }

    // Values for Option 4
    private List<String> getOption4Values() {
        List<String> option2Values = new ArrayList<>();
        option2Values.add("Select reason");
        if (lanId==2) {
            option2Values.add("विज्ञापन/ पब्लिक रिलेशंस/ मीडिया प्लानिंग");
            option2Values.add("पत्रकार/ एंकर (फुल टाइम या पार्ट ट");
            option2Values.add("मार्केटिंग/ मार्केट रिसर्च  ");
            option2Values.add("मीडिया (प्रिंट और टीवी) ");
            option2Values.add("ब्रॉडकास्टर/टीवी चैनल के साथ काम करना");
            option2Values.add(" डीटीएच/ आईपीटीवी/ केबल ऑपरेटर के साथ काम करते हैं ");
            option2Values.add("समाचार पत्र विक्रेता/वेंडर");
            option2Values.add("उपर्युक्त में से कोई नहीं");
        } else if (lanId==3) {
            option2Values.add("விளம்பரம் /மக்கள் தொடர்பு /ஊடக திட்ட முகம");
            option2Values.add("பத்திரிகையாளர்/Anchor (முழு நேரம் அல்லது பகுதி நேர");
            option2Values.add("சந்தைப்படுத்தல்/சந்தை ஆராய்ச்சி  ");
            option2Values.add("ஊடகம் (அச்சு & தொலைக்காட்சி)");
            option2Values.add("பிராட்காஸ்டர்/டிவி சேனலுடன் வேலை செய்தல்");
            option2Values.add(" DTH /IPTV /கேபிள் ஆபரேட்டருடன் வேலை ");
            option2Values.add("செய்தித்தாள் மறைமுக விற்பனைக்காரர்/வெண்டர்");
            option2Values.add("மேற்கூறிய எதுவும் இல்லை");
        } else if (lanId==4) {
            option2Values.add("ಜಾಹಿರಾತು/ಸಾರ್ವಜನಿಕ ಸಂಪರ್ಕ/ಮಿಡಿಯಾ ಪ್ಲಾನಿಂಗ್ ಏ");
            option2Values.add("ಪತ್ರಿಕೋದ್ಯಮಿ/ಆಂಕೋರ್ (ಪೂರ್ಣಕಾಲಿಕ ಅಥವಾ ಅರೆಕಾಲಿ");
            option2Values.add("ಮಾರ್ಕೆಟಿಂಗ್ / ಮಾರ್ಕೆಟ್ ರಿಸರ್ಚ್ (ಮಾರುಕಟ್ಟೆ ಸಂಶೋಧನೆ)  ");
            option2Values.add("ಮಾಧ್ಯಮ (ಮುದ್ರಣ & ಟಿವಿ) ");
            option2Values.add("ಬ್ರಾಡ್ಕಾಸ್ಟರ್/ಟಿವಿ ಚಾನೆಲ್ ಜೊತೆ ಕೆಲಸ ಮಾಡುವುದು");
            option2Values.add(" ಡಿಟಿಹೆಚ್/ಐಪಿಟಿವಿ/ಕೇಬಲ್ ಆಪರೇಟರ್ ನೊಂದಿಗೆ ಕೆಲಸ ಮಾಡುವುದು ");
            option2Values.add("ಮಾತುಕತೆಯ ಪತ್ರಿಕೆ ಮಾರಾಟಗಾರ/ವೆಂಡರ್");
            option2Values.add("ಮೇಲಿನವುಗಳಲ್ಲಿ ಯಾವುದು ಕೂಡ ಅಲ್ಲ");
        } else if (lanId==5) {
            option2Values.add("अॅडवर्टायजिंग/ जनसंपर्क/ मीडिया प्लानिंग एजन्सी");
            option2Values.add("पत्रकार/ अँकर (फुल टाईम किंवा पार्ट टाई");
            option2Values.add("मार्केटिंग/ मार्केट रिसर्च  ");
            option2Values.add("मीडिया/ प्रसार माध्यमे (प्रिंट आणि टिव्ही)   ");
            option2Values.add("ब्रॉडकास्टर/टीवी चॅनलसह काम करणे");
            option2Values.add(" डीटीएच/ आयपीटिव्ही/ केबल ऑपरेटर सोबत काम करतात ");
            option2Values.add("समाचार पत्र वितरक/वेंडर");
            option2Values.add("वरीलपैकी काहीही नाही");
        } else if (lanId==7) {
            option2Values.add(" പരസ്യം /പബ്ലിക് റിലേഷന്സ് /മീഡിയ പ്ലാനിങ് ഏജന്സ");
            option2Values.add(" ജേണലിസ്റ്റ് /ആങ്കര് (ഫുള് ടൈം അല്ലെങ്കില് പാര്്");
            option2Values.add("മാര്ക്കറ്റിങ് /മാര്ക്കറ്റ് റിസര്ച്ച്   ");
            option2Values.add("മീഡിയ (പ്രിന്റ് & ടിവി ) ");
            option2Values.add("ബ്രോഡ്കാസ്റ്റർ/ടിവി ചാനലുമായി ജോലി ചെയ്യുന്നത്");
            option2Values.add(" ഡി ട്ടി എച്ച് /ഐ പി ടി വി /കേബിള് ഓപ്പറേറ്ററോടൊപ്പം ജോലി ചെയ്യുന്നു  ");
            option2Values.add("പത്ര വിൽപ്പനക്കാരൻ/വെൻഡർ");
            option2Values.add("മുകളിൽ പറയുന്നവയിൽ ഒന്നും അല്ല");
        } else if (lanId==8) {
            option2Values.add("ప్రకటనా సంస్థ/ ప్రజా సంబంధాలు/ మీడియా ప్లానింగ్ ");
            option2Values.add("జర్నలిస్ట్/యాంకర్ (ఫుల్ టైం లేక పార్ట్ టైం)");
            option2Values.add("మార్కెటింగ్/ మార్కెట్ రీసెర్చ్  ");
            option2Values.add("మీడియా (ప్రింట్ అండ్ టివి) ");
            option2Values.add("బ్రాడ్కాస్టర్/టీవీ ఛానల్తో పనిచేయడం");
            option2Values.add(" డిటిహెచ్/ఐపిటివి/ కేబుల్ ఆపరేటర్తో పని చేస్తున్నారు ");
            option2Values.add("పత్రిక విక్రేత/వెండర్");
            option2Values.add("పైవాటిలో ఏదీ కాదు");
        } else if (lanId==9) {
            option2Values.add("বিজ্ঞাপন/পাব্লিক ৰিলেচন/মিডিয়া প্লেনিং এজ");
            option2Values.add("ସାମ୍ବାଦିକତା / ଆଙ୍କର (ପୁରା ସମୟ କିମ୍ବା ଆଂଶିକ ସମୟ)");
            option2Values.add("ମାର୍କେଟିଙ୍ଗ / ମାର୍କେଟ୍ ରିସର୍ଚ୍ଚ  ");
            option2Values.add("ଗଣମାଧ୍ୟମ (ପ୍ରିଣ୍ଟ ଏବଂ ଟିଭି) ");
            option2Values.add("ବ୍ରଡ୍କାଷ୍ଟର/ଟିଭି ଚ୍ୟାନେଲ ସହିତ କାମ କରିବା");
            option2Values.add(" ଡିଟିଏଚ୍ / ଆଇପିଟିଭି / କେବୁଲ୍ ଅପରେଟର ସହିତ କାର୍ଯ୍ୟ କରୁଛନ୍ତି ");
            option2Values.add("ସମ୍ବାଦ ପତ୍ର ବିକ୍ରେତା/ଭେଣ୍ଡର");
            option2Values.add("ଉପରୋକ୍ତଗୁଡ଼ିକରୁ କିଛି ନୁହେଁ");
        } else if (lanId==10) {
            option2Values.add("বিজ্ঞাপন /জনসংযোগ /মিডিয়া পরিকল্পনা পনা সংস্থা");
            option2Values.add("সাংবাদিক/এংকৰ (সম্পূর্ণ সময় বা আংশিক সময়)");
            option2Values.add("মার্কেটিং/মার্কেট ৰিচার্চ  ");
            option2Values.add("মিডিয়া (প্ৰিন্ট আৰু টিভি) ");
            option2Values.add("ব্ৰডকাষ্টাৰ/টিভি চেনেলৰ সৈতে কাম কৰাটো");
            option2Values.add(" ডিটিএইচ/আইপিটিভি/কেবুল অপাৰেটৰৰ সৈতে কাম কৰি আছে ");
            option2Values.add("সংবাদ পত্ৰ বिक्रেতা/ভেণ্ডৰ");
            option2Values.add("ওপৰোক্তৰ কোনোটোও নহয়");
        } else if (lanId==11) {
            option2Values.add("বিজ্ঞাপন /জনসংযোগ /মিডিয়া পরিকল্পনা সংস");
            option2Values.add("সাংবাদিক/উপস্থাপক বা অ্যাঙ্কর(ফুলটাইম বা পার্ট টাই");
            option2Values.add("মার্কেটিং/মার্কেট রিসার্চ  ");
            option2Values.add("মিডিয়া (প্রিন্ট ও টিভি) ");
            option2Values.add("ব্রডকাস্টার/টিভি চ্যানেলের সাথে কাজ করা");
            option2Values.add(" ডিটিএইচ /আইপিটিভি /কেবল অপারেটরের সাথে কাজ করা ");
            option2Values.add("সংবাদপত্র বিক্রেতা/ভেন্ডার");
            option2Values.add("উপরোক্তগুলির মধ্যে কোনোটিই নয়");
        } else if (lanId==12) {
            option2Values.add("જાહેરાત/જાહેર સંબધો/મીડિયા યોજના એજન્સી");
            option2Values.add("પત્રકાર/એન્કર(ફુલ ટાઇમ અથવા પાર્ટ ટાઇમ)");
            option2Values.add("માર્કેટિંગ/માર્કેટ રિસર્ચ ");
            option2Values.add("મીડિયા(પ્રિન્ટ અને ટીવી)");
            option2Values.add("બ્રોડકાસ્ટર/ટીવી ચેનલ સાથે કામ કરવું");
            option2Values.add(" ડીટીએચ/આઇપીટીવી/કેબલ ઓપરેટર સાથે કામ કરે છે ");
            option2Values.add("સમાચાર પત્ર વિક્રેતા/વેન્ડર");
            option2Values.add("ઉપરોક્તમાંથી કંઈપણ નથી");
        } else {
            option2Values.add("Advertising/Public Relations/Media Planning Agency");
            option2Values.add("Journalist/Anchor (Full time or Part time)");
            option2Values.add("Marketing/Market Research");
            option2Values.add("Media (Print & TV)");
            option2Values.add("Working with Broadcaster/TV Channel ");
            option2Values.add("Working with DTH/IPTV/Cable Operator");
            option2Values.add("Newspaper Retailer/ Vendor");
            option2Values.add("None of the Above");
        }
        return option2Values;
    }



    private void showRespondentDetailsPopup(String id, String autoCodeMssg, int group_id) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View view = LayoutInflater.from(context).inflate(R.layout.popup_respondent_details, null);
        builder.setView(view);

        EditText etName = view.findViewById(R.id.etRespondentName);
        EditText etMobile = view.findViewById(R.id.etRespondentMobile);

        builder.setTitle("Respondent Details");
        builder.setCancelable(false);

        builder.setPositiveButton("Submit", (dialog, which) -> {

            String name = etName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Required");
                return;
            }

            if (mobile.length() != 10) {
                etMobile.setError("Enter valid 10 digit number");
                return;
            }

            // Call your function after input is valid
            ((HouseholdSurveyActivity) getActivity())
                    .setTerminattion3(id, group_id, autoCodeMssg, "quota_terminate", name, mobile);

            dialog.dismiss();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }


    private void showPopupForTerminateDynamic(String id, RadioGroup radiogroup,
                                              String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText(mssg)
                .setContentText("Terminating Interview")
                .setConfirmText("Ok")
//                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        if (!etBlock2q9.getText().toString().trim().equals("")) {
                            showRespondentDetailsPopup(q2Id, autoCodeMssg, 0);
                        } else {
                            ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 0, autoCodeMssg, "quota_terminate", "", "");
                        } //uncomment this code and comment below
//                        ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 0, autoCodeMssg, "quota_terminate", "", "");
//
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
//                        if (radiogroup!=null) {
//                            radiogroup.clearCheck();
//                        }
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }

    private void showPopupForTerminateDynamic(String id,
                                              String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText(mssg)
                .setContentText("Terminating Interview")
                .setConfirmText("Ok")
//                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        if (!etBlock2q9.getText().toString().trim().equals("")) {
                            showRespondentDetailsPopup(q2Id, autoCodeMssg, 9898);
                        } else {
                            ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 9898, autoCodeMssg, "quota_terminate", "", "");
                        }  //uncomment this code and comment below
//                        ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 9898, autoCodeMssg, "quota_terminate", "", "");
//
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
//                        etBlock2q3.setText("");
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }

    private void showPopupForTerminateDynamicnew(String id,
                                              String mssg, String autoCodeMssg) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText(mssg)
                .setContentText("Terminating Interview")
                .setConfirmText("Ok")
//                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
                        if (!etBlock2q9.getText().toString().trim().equals("")) {
                            showRespondentDetailsPopup(q2Id, autoCodeMssg, 9898);
                        } else {
                            ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 9898, autoCodeMssg, "quota_terminate", "", "");
                        }  //uncomment this code and comment below

//                        ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q2Id, 9898, autoCodeMssg, "quota_terminate", "", "");
//
                    }
                })
//                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
//                    @Override
//                    public void onClick(SweetAlertDialog sDialog) {
////                        etBlock2q3.setText("");
//                        sDialog.dismiss();
//                    }
//                })
                .show();
        pDialog.setCancelable(false);
    }

    private void showPopupForTerminateDynamic2(String id, Spinner spn_reason_block1,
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
                        if (getActivity() != null) {
                            if (b1q1.equals("Accessibility Issues with Town/ Village")) {
                                ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q1Id, 9990, autoCodeMssg,"quota_terminate", "", "");
                            } else if (b1q1.equals("Door locked /HH not willing")) {
                                ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q1Id, 9991, autoCodeMssg,"quota_terminate", "", "");
                            } else if (b1q1.equals("BARC Policy")) {
                                ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q1Id, 9992, autoCodeMssg, "quota_terminate", "", "");
                            } else if (b1q1.equals("Industry Termination")) {
                                ((HouseholdSurveyActivity) getActivity()).setTerminattion3(q1Id, 9993, autoCodeMssg, "quota_terminate", "", "");
                            }
                        }

                    }
                })
                .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        if (spn_reason_block1!=null) {
                            spn_reason_block1.setSelection(0);
                        }
                        sDialog.dismiss();
                    }
                })
                .show();
        pDialog.setCancelable(false);
    }

    @Override
    public void doBack() {
        getFragmentManager().popBackStack();
    }

    @Override
    public void passDataToFragment(String someValue) {

    }

    private void checkQuota() {
        CheckQuotaModel checkQuotaModel = new CheckQuotaModel();
//        checkQuotaModel.setTown_code(sharedPrefHelper.getString("Original_Town_Village_Code", ""));
//        checkQuotaModel.setTown_class(sharedPrefHelper.getString("BI_Weighting_town_class", ""));
        checkQuotaModel.setState_code(sharedPrefHelper.getString("censusStateCode",""));
        checkQuotaModel.setBI_Weighting_town_class(sharedPrefHelper.getString("BI_Weighting_town_class", ""));
        checkQuotaModel.setState_Group_id(sharedPrefHelper.getString("State_Group_id", ""));
//        checkQuotaModel.setSampling_town_class(sharedPrefHelper.getString("Sampling_town_class", ""));
        checkQuotaModel.setDetailed_tc(sharedPrefHelper.getString("block_detailed_tc", ""));
        if (!etBlock2q3.getText().toString().equals("")) {
            int size = Integer.parseInt(etBlock2q3.getText().toString());
            if (size == 1 || size == 2) {
                checkQuotaModel.setHh_size("1");
            } else if (size == 3 || size == 4) {
                checkQuotaModel.setHh_size("2");
            } else if (size > 4) {
                checkQuotaModel.setHh_size("3");
            }
        }
        checkQuotaModel.setHighest_education(b2A4);
        String inputText = etBlock2q9.getText().toString().trim();
        if (inputText.contains("D") || inputText.contains("E")) {
            checkQuotaModel.setNccs("DE");
        } else {
            checkQuotaModel.setNccs(String.valueOf(inputText.charAt(0)));
        }
        checkQuotaModel.setLsah(b2q5Al.toString().replace("[","").replace("]",""));
        checkQuotaModel.setLmos(b2A6);
        checkQuotaModel.setPhase_id(sharedPrefHelper.getString("selected_phase", ""));
        String mosr = "";
//        for (int j=0; j<b2q1Al.size(); j++) {
//            if (mosr.isEmpty()) {
//                if (b2q1Al.get(j).equals("1") || b2q1Al.get(j).equals("2")) {
//                    mosr = "1";
//                } else if (b2q1Al.get(j).equals("3")) {
//                    mosr = "2";
//                } else if (b2q1Al.get(j).equals("7")) {
//                    mosr = "3";
//                }
//            } else {
//                if (b2q1Al.get(j).equals("1") || b2q1Al.get(j).equals("2")) {
//                    if (!mosr.contains("")) {
//                        mosr = mosr + ",1";
//                    }
//                } else if (b2q1Al.get(j).equals("3")) {
//                    mosr = mosr+",2";
//                } else if (b2q1Al.get(j).equals("7")) {
//                    mosr = mosr+",3";
//                }
//            }
//        }
        if (b2A1.equals("1") && b2A2.equals("1")) {
            mosr = "1";
        } else if (b2A1.equals("1") && b2A2.equals("2")) {
            mosr = "3";
        } else if (b2A1.equals("2")) {
            mosr = "1";
        } else if (b2A1.equals("3")) {
            mosr = "2";
        } else if (b2A1.equals("5")) {
            mosr = "4";
        } else if (b2A1.equals("6")) {
            mosr = "5";
        } else if (b2A1.equals("7")) {
            mosr = "6";
        }
//        checkQuotaModel.setMosr(b2q1Al.toString().replace("[","").replace("]",""));
        checkQuotaModel.setMosr(mosr);

        AlertDialogClass.showProgressDialog(context);
        Gson gson = new Gson();
        String data = gson.toJson(checkQuotaModel);
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, data);
        Log.d("jsonbody", ""+body);

        ApiClient.getClient().create(BARC_API.class).checkQuota(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    String success = jsonObject.optString("status");
                    String message = jsonObject.optString("message");
                    if (success.equals("1")) {
                        String uid = jsonObject.optString("Unique Key");
                        sharedPrefHelper.setString("unique_key", uid);
//                        ((HouseholdSurveyActivity) getActivity()).loadAutoCode();
                        doBack();
                        Toast.makeText(context, "" + message, Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                    } else {
                        if (!message.equals("file name is emplty")) {
                            showPopupForTerminateDynamicnew("0", message, "In Eligible NCCS");
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                            AlertDialogClass.dismissProgressDialog();
                        } else {
                            AlertDialogClass.dismissProgressDialog();
                            if (message.equals("file name is emplty")) {
                                // Retry after a small delay (to avoid infinite fast loop)
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    checkQuota();
                                }, 200); // retry after 2 seconds
                            } else {
                                AlertDialogClass.dismissProgressDialog();
                            }
                        }
                    }
                } catch (Exception e) {
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(context, "Fail", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(context, "Fail", Toast.LENGTH_SHORT).show();
                AlertDialogClass.showProgressDialog(context);
            }
        });
    }

    private void checkQuota2(String reason) {
        setData();
        CheckQuotaModel checkQuotaModel = new CheckQuotaModel();
//        checkQuotaModel.setTown_code(sharedPrefHelper.getString("Original_Town_Village_Code", ""));
//        checkQuotaModel.setTown_class(sharedPrefHelper.getString("BI_Weighting_town_class", ""));
        checkQuotaModel.setState_code(sharedPrefHelper.getString("censusStateCode",""));
        checkQuotaModel.setBI_Weighting_town_class(sharedPrefHelper.getString("BI_Weighting_town_class", ""));
        checkQuotaModel.setState_Group_id(sharedPrefHelper.getString("State_Group_id", ""));
//        checkQuotaModel.setSampling_town_class(sharedPrefHelper.getString("Sampling_town_class", ""));
        checkQuotaModel.setDetailed_tc(sharedPrefHelper.getString("block_detailed_tc", ""));
        checkQuotaModel.setPhase_id(sharedPrefHelper.getString("selected_phase", ""));
        if (!etBlock2q3.getText().toString().equals("")) {
            int size = Integer.parseInt(etBlock2q3.getText().toString());
            if (size == 1 || size == 2) {
                checkQuotaModel.setHh_size("1");
            } else if (size == 3 || size == 4) {
                checkQuotaModel.setHh_size("2");
            } else if (size > 4) {
                checkQuotaModel.setHh_size("3");
            }
        }
        checkQuotaModel.setHighest_education(b2A4);
//        String inputText = etBlock2q9.getText().toString().trim();
//        if (inputText.contains("D") || inputText.contains("E")) {
//            checkQuotaModel.setNccs("DE");
//        } else {
//            checkQuotaModel.setNccs(String.valueOf(inputText.charAt(0)));
//        }
        checkQuotaModel.setLsah(b2q5Al.toString().replace("[","").replace("]",""));
        checkQuotaModel.setLmos(b2A6);
        String mosr = "";
//        for (int j=0; j<b2q1Al.size(); j++) {
//            if (mosr.isEmpty()) {
//                if (b2q1Al.get(j).equals("1") || b2q1Al.get(j).equals("2")) {
//                    mosr = "1";
//                } else if (b2q1Al.get(j).equals("3")) {
//                    mosr = "2";
//                } else if (b2q1Al.get(j).equals("7")) {
//                    mosr = "3";
//                }
//            } else {
//                if (b2q1Al.get(j).equals("1") || b2q1Al.get(j).equals("2")) {
//                    if (!mosr.contains("")) {
//                        mosr = mosr + ",1";
//                    }
//                } else if (b2q1Al.get(j).equals("3")) {
//                    mosr = mosr+",2";
//                } else if (b2q1Al.get(j).equals("7")) {
//                    mosr = mosr+",3";
//                }
//            }
//        }

        if (b2A1.equals("1") && b2A2.equals("1")) {
            mosr = "1";
        } else if (b2A1.equals("1") && b2A2.equals("2")) {
            mosr = "3";
        } else if (b2A1.equals("2")) {
            mosr = "1";
        } else if (b2A1.equals("3")) {
            mosr = "2";
        } else if (b2A1.equals("5")) {
            mosr = "4";
        } else if (b2A1.equals("6")) {
            mosr = "5";
        } else if (b2A1.equals("7")) {
            mosr = "6";
        }
//        checkQuotaModel.setMosr(b2q1Al.toString().replace("[","").replace("]",""));
        checkQuotaModel.setMosr(mosr);

        AlertDialogClass.showProgressDialog(context);
        Gson gson = new Gson();
        String data = gson.toJson(checkQuotaModel);
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, data);
        Log.d("jsonbody", ""+body);

        ApiClient.getClient().create(BARC_API.class).checkQuota(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    String success = jsonObject.optString("status");
                    String message = jsonObject.optString("message");
                    if (success.equals("1")) {
//                        String uid = jsonObject.optString("Unique Key");
//                        sharedPrefHelper.setString("unique_key", uid);
////                        ((HouseholdSurveyActivity) getActivity()).loadAutoCode();
//                        doBack();
//                        if (qid==1) {
//                            etBlock2q3.setEnabled(true);
//                            btnValidate3.setEnabled(true);
//                        } else if (qid==2) {
//                            rbBlock2q4_O1.setEnabled(true);
//                            rbBlock2q4_O2.setEnabled(true);
//                            rbBlock2q4_O3.setEnabled(true);
//                        }
                        Toast.makeText(context, "" + message, Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                    } else {
                        if (!message.equals("file name is emplty")) {
                            if (message.equals("Quota Not Available!")) {
                                setData();
                                showPopupForTerminateDynamicnew("0", message, reason);
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                                AlertDialogClass.dismissProgressDialog();
                            } else {
                                showPopupForTerminateDynamicnew("0", message, message.replace("!!", ""));
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
                                AlertDialogClass.dismissProgressDialog();
                            }
                        } else {
                            AlertDialogClass.dismissProgressDialog();
                            if (message.equals("file name is emplty")) {
                                // Retry after a small delay (to avoid infinite fast loop)
                                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                    checkQuota2(reason);
                                }, 200); // retry after 2 seconds
                            } else {
                                AlertDialogClass.dismissProgressDialog();
                            }
                        }
                    }
                } catch (Exception e) {
                    AlertDialogClass.dismissProgressDialog();
                    Toast.makeText(context, "Fail", Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(context, "Fail", Toast.LENGTH_SHORT).show();
                AlertDialogClass.showProgressDialog(context);
            }
        });
    }

    private boolean checkValidation() {
        if (b2q1Al.isEmpty()) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2A2.equals("") && b2q1Al.contains("1")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (etBlock2q3.getText().toString().trim().equals("")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2A4.equals("")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2q5Al.isEmpty()) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2A6.equals("")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2A7.equals("")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (b2q8Al.isEmpty()) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        } else if (etBlock2q9.getText().toString().trim().equals("")) {
            Toast.makeText(context, "All field required", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }


    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        // You don't need to inflate the menu here, as it's inflated in the activity
        super.onCreateOptionsMenu(menu, inflater);
    }

    // Hide or show specific menu items
    @Override
    public void onPrepareOptionsMenu(@NonNull Menu menu) {
        super.onPrepareOptionsMenu(menu);

        // Hide specific menu items from the activity
        MenuItem someMenuItem = menu.findItem(R.id.home_icon);  // Replace with your actual menu item ID
        MenuItem anotherMenuItem = menu.findItem(R.id.stop_survey);  // Another menu item

        // Example: Hide the menu items based on a condition

            someMenuItem.setVisible(false);  // Hide the item
            anotherMenuItem.setVisible(false);  // Hide another item

    }

    // Optional: Handle menu item clicks if needed
//    @Override
//    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
//        switch (item.getItemId()) {
//            case R.id.some_menu_item:
//                // Handle action for the menu item if needed
//                return true;
//            case R.id.another_menu_item:
//                // Handle action for the other menu item
//                return true;
//            default:
//                return super.onOptionsItemSelected(item);
//        }
//    }

//    showPopupForError("Highest Education of family member should be greater than or equal to CWE highest education");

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

    private void showPopupForTerminateForTV(String id) {
        final SweetAlertDialog pDialog = new SweetAlertDialog(
                context, SweetAlertDialog.WARNING_TYPE);
        //new SweetAlertDialog(context, SweetAlertDialog.WARNING_TYPE)
        pDialog.setTitleText("")
                .setContentText("Terminating interview")
                .setConfirmText("Ok")
//                .setCancelText("No")
                .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
                    @Override
                    public void onClick(SweetAlertDialog sDialog) {
                        sDialog.dismiss();
//                        setTerminattion(id,0,"Electricity required in durables");
                        // new changes 02-12-24
                        ((HouseholdSurveyActivity) getActivity()).setTerminattion3(id,0,"No Electricity in the Household","quota_terminate", "", "");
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
}