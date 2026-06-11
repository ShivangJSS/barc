package com.ipmf.barc_demo.activities;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_name;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.adapters.SupplementaryAdapter;
import com.ipmf.barc_demo.interfaces.ItemClickListener;
import com.ipmf.barc_demo.models.SuppementaryRequestPojo;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SupplementaryRequest extends AppCompatActivity {

    @BindView(R.id.etxt_clu_no)
    EditText etxt_clu_no;
    @BindView(R.id.etxt_user_code)
    EditText etxt_user_code;
    @BindView(R.id.spn_sup_reason)
    Spinner spn_sup_reason;
    @BindView(R.id.txt_specify)
    TextView txt_specify;
    @BindView(R.id.etxt_reason)
    EditText etxt_reason;
    @BindView(R.id.btn_submit)
    Button btn_submit;
    @BindView(R.id.txt_sup_list)
    TextView txt_sup_list;
    @BindView(R.id.rv_supplementary_list)
    RecyclerView rv_supplementary_list;
    @BindView(R.id.spn_sup_cat_reason)
    Spinner spn_sup_cat_reason;
    @BindView(R.id.txt_reason)
    TextView txt_reason;
    @BindView(R.id.ll_reason)
    LinearLayout ll_reason;

    SharedPrefHelper sharedPrefHelper;
    ArrayList<SuppementaryRequestPojo> suppementaryModelAL;
    SuppementaryRequestPojo suppementaryRequestPojo;
    SupplementaryAdapter supplementaryAdapter;
    private Context context=this;
    ItemClickListener clickListener;
    public Boolean sup_priority_status = false;

//    String[] reasons = {"Select Reason","Low Population in Village","Village Exhausted after doing Part Field Work",
//            "No Permission from Local Authorities","MOSR Issue","NCCS Issue","Not Able to conduct Surveys due to Social/Political issues",
//            "Not Able to conduct Surveys due to Religious issues","Other issues"};

    String[] reasons = {"Select Reason"};

    String[] category = {"Select Reason Category", "General Reasons", "Primary Variable", "Secondary Variable"};

    String sup_reason="",reason_for_not_choose_p1="";
    String supplementary_id="",supplymentry_status="",sup_priority="";
    String Original_Town_Village_Code="",Census_Village_Town_Code="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_supplementary_request);
        ButterKnife.bind(this);
        setTitle("Supplementary Request");
        sharedPrefHelper = new SharedPrefHelper(getApplicationContext());
        suppementaryModelAL=new ArrayList<>();

        setdata();
        reasonCategory();
        supplementaryReason();
        callSupplementaryListApi();

        clickListener = new ItemClickListener() {
            @Override
            public void onClick(int pos) {
                rv_supplementary_list.post(new Runnable() {
                    @Override
                    public void run() {
//                        try {
//                            sup_priority = suppementaryModelAL.get(pos).getPriority_id();
//                        }catch (IndexOutOfBoundsException e){
//                            Log.d("fail",""+e);
//                        }
                        supplementaryAdapter.notifyDataSetChanged();
                        Original_Town_Village_Code = suppementaryModelAL.get(pos).getOriginal_Town_Village_Code();
                        Census_Village_Town_Code = suppementaryModelAL.get(pos).getCensus_Village_Town_Code();
                    }
                });
            }
        };

        btn_submit.setOnClickListener(v -> {
            try {
//                reason_for_not_choose_p1 = supplementaryAdapter.sup_reason;
//                sup_priority_status = supplementaryAdapter.sup_priority;
                if (sup_reason.equals("")){
                    Toast.makeText(getApplicationContext(), "Please select reason", Toast.LENGTH_SHORT).show();
                }else if (sup_reason.equals("Other issues")){
                    if (etxt_reason.getText().toString().trim().length()==0){
                        Toast.makeText(getApplicationContext(), "Please specify reason", Toast.LENGTH_SHORT).show();
                    }else if (reason_for_not_choose_p1.equals("") && sup_priority_status==true){
                        Toast.makeText(getApplicationContext(), "Please select supplementary reason", Toast.LENGTH_SHORT).show();
                    } else if (reason_for_not_choose_p1.length()<2 && sup_priority_status==true){
                        Toast.makeText(getApplicationContext(), "Minimum two characters required in supplementary reason", Toast.LENGTH_SHORT).show();
                    }else {
                        sup_reason = etxt_reason.getText().toString().trim();
                        sendSupplymentryRequest(sup_reason);
                    }
                }else {
                    sendSupplymentryRequest(sup_reason);
                }

                /*else if (reason_for_not_choose_p1.equals("") && sup_priority_status==true){
                    Toast.makeText(getApplicationContext(), "Please enter supplementary reason", Toast.LENGTH_SHORT).show();
                }else if (reason_for_not_choose_p1.length()<2 && sup_priority_status==true){
                    Toast.makeText(getApplicationContext(), "Minimum 2 characters required in supplementary reason", Toast.LENGTH_SHORT).show();
                }*/
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });

    }


    private void setdata() {
        etxt_clu_no.setText(sharedPrefHelper.getString("cluster_no",""));
//        etxt_user_code.setText(sharedPrefHelper.getString("user_name", ""));
        etxt_user_code.setText(Encrypted_User_name);
    }

    private void reasonCategory() {
        ArrayAdapter adapter = new ArrayAdapter(this, R.layout.support_simple_spinner, category);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_sup_cat_reason.setAdapter(adapter);

        spn_sup_cat_reason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (!spn_sup_cat_reason.getSelectedItem().toString().trim().equals("Select Reason Category")){
                    txt_reason.setVisibility(View.VISIBLE);
                    ll_reason.setVisibility(View.VISIBLE);
                    if (spn_sup_cat_reason.getSelectedItem().toString().trim().equals("General Reasons")) {
                        reasons = new String[]{"Select Reason", "Permissions not granted",
                                "Town/ Village Exhausted",
                                "Accessibility Issues",
                                "Naxalite Area",
                                "Police Interventions",
                                "No Television",
                                "Weather Issues",
                                "Town/ Village not found",
                                "Not able to conduct Surveys due to Social/ Political/ Religious Issues"
                        };
                        supplementaryReason();
                    } else if (spn_sup_cat_reason.getSelectedItem().toString().trim().equals("Primary Variable")) {
                        reasons = new String[] {
                                "Select Reason","Not Getting NCCS A",
                                "Not Getting NCCS B",
                                "Not Getting NCCS C",
                                "Not Getting NCCS D/E"
                        };
                        supplementaryReason();
                    } else if (spn_sup_cat_reason.getSelectedItem().toString().trim().equals("Secondary Variable")) {
                        reasons = new String[]{
                                "Select Reason","Not Getting Family Size - 1 to 2",
                                "Not Getting Family Size - 3 to 4",
                                "Not Getting Family Size - 5+",
                                "Not Getting MOSR - Pay DTH",
                                "Not Getting MOSR - Cable",
                                "Not Getting MOSR - Terrestrial antenna-Free dish",
                                "Not Getting Highest Education - Graduate and above",
                                "Not Getting Highest Education - School upto 9th std",
                                "Not Getting Highest Education - SSC and some college",
                                "Not Getting Language - LSAH-English & LMOS-PL",
                                "Not Getting Language - LSAH-English & LMOS-Others",
                                "Not Getting Language - LSAH-No English & LMOS-PL",
                                "Not Getting Language - LSAH-No English & LMOS-Others"
                        };
                        supplementaryReason();
                    }
                } else {
                    txt_reason.setVisibility(View.GONE);
                    ll_reason.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void supplementaryReason(){
        ArrayAdapter adapter = new ArrayAdapter(this, R.layout.support_simple_spinner, reasons);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spn_sup_reason.setAdapter(adapter);

        spn_sup_reason.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                sup_reason="";
                if (!spn_sup_reason.getSelectedItem().toString().trim().equals("Select Reason")){
                    sup_reason = spn_sup_reason.getSelectedItem().toString().trim();
                    if (sup_reason.equals("Other issues")){
                        txt_specify.setVisibility(View.VISIBLE);
                        etxt_reason.setVisibility(View.VISIBLE);
                    }else {
                        txt_specify.setVisibility(View.GONE);
                        etxt_reason.setVisibility(View.GONE);
                    }
                }else {
                    txt_specify.setVisibility(View.GONE);
                    etxt_reason.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void sendSupplymentryRequest(String reason) throws JSONException {
        AlertDialogClass.showProgressDialog(SupplementaryRequest.this);
        JSONObject jsonObject = new JSONObject();
        /*jsonObject.put("cluster_code",sharedPrefHelper.getString("cluster_no", ""));
        jsonObject.put("suppl_id",supplementary_id);
        jsonObject.put("other_reason",reason_for_not_choose_p1);*/
        jsonObject.put("original_census_town_code", Original_Town_Village_Code);
        jsonObject.put("supplementary_town_code", Census_Village_Town_Code);
//        jsonObject.put("rm_code",sharedPrefHelper.getString("user_name", ""));
        jsonObject.put("rm_code",Encrypted_User_name);
        jsonObject.put("reason",reason);
        jsonObject.put("phase",sharedPrefHelper.getString("phase_name", ""));

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(jsonObject));

        ApiClient.getClient().create(BARC_API.class).sendSupplymentryRequest2(body).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                try {
                    JSONObject jsonObject = new JSONObject(response.body().toString());
                    String success = jsonObject.optString("success");
                    String message = jsonObject.optString("message");
                    if (success.equals("1")){
//                        sharedPrefHelper.setString("supplymentry_status", "1");
//                        String supplymentry_status = jsonObject.optString("supplymentry_status");
                        Toast.makeText(getApplicationContext(), ""+message, Toast.LENGTH_SHORT).show();
                        AlertDialogClass.dismissProgressDialog();
                        onBackPressed();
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
                AlertDialogClass.showProgressDialog(getApplicationContext());
            }
        });
    }

    private void callSupplementaryListApi() {
        JSONObject data = new JSONObject();
        try {
            data.put("cluster_code",sharedPrefHelper.getString("cluster_no", ""));
        } catch (JSONException e) {
            e.printStackTrace();
        }
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, String.valueOf(data));
        AlertDialogClass.showProgressDialog(SupplementaryRequest.this);

        ApiClient.getClient().create(BARC_API.class).fetchSupplemetary(body).enqueue(new Callback<JsonArray>() {
            @SuppressLint("LongLogTag")
            @Override
            public void onResponse(Call<JsonArray> call, Response<JsonArray> response) {
                try {
                    suppementaryModelAL.clear();
                    JSONArray jsonArray = new JSONArray(response.body().toString());
//                    Log.e(TAG, "onResponse: "+jsonArray.toString());
                    AlertDialogClass.dismissProgressDialog();

                    if (jsonArray.length()>0) {
                        txt_sup_list.setVisibility(View.VISIBLE);
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject jsonObject = jsonArray.getJSONObject(i);

                            Iterator keys = jsonObject.keys();
                            ContentValues contentValues = new ContentValues();
                            while (keys.hasNext()) {
                                String currentDynamicKey = (String) keys.next();
                                if(!currentDynamicKey.equalsIgnoreCase("NCC_catagory"))
                                    contentValues.put(currentDynamicKey, jsonObject.get(currentDynamicKey).toString());
                            }

                            suppementaryRequestPojo = new SuppementaryRequestPojo();
                            suppementaryRequestPojo.setCensus_Village_Town_Code(jsonObject.getString("Census_Village_Town_Code"));
                            suppementaryRequestPojo.setBARC_Town_Code(jsonObject.getString("BARC_Town_Code"));
                            suppementaryRequestPojo.setCensus_Village_Town_Name(jsonObject.getString("Census_Village_Town_Name"));
                            suppementaryRequestPojo.setSpl_priority(jsonObject.getString("spl_priority"));
                            suppementaryRequestPojo.setOriginal_Town_Village_Code(jsonObject.getString("Original_Town_Village_Code"));

                            suppementaryModelAL.add(suppementaryRequestPojo);
                        }
//                        Toast.makeText(getApplicationContext(), ""+suppementaryModelAL.get(0).toString(), Toast.LENGTH_SHORT).show();
                        if (suppementaryModelAL.size()>0) {
                            LinearLayoutManager mLayoutManager = new LinearLayoutManager(context);
                            supplementaryAdapter = new SupplementaryAdapter(context, suppementaryModelAL, clickListener);
                            rv_supplementary_list.setLayoutManager(mLayoutManager);
                            rv_supplementary_list.setAdapter(supplementaryAdapter);
                        }

                    }else {
                        txt_sup_list.setVisibility(View.VISIBLE);
                        txt_sup_list.setText("Supplementary not available");
                        btn_submit.setEnabled(false);
//                        Toast.makeText(getApplicationContext(), "No Supplementary Found", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    AlertDialogClass.dismissProgressDialog();
                }
            }
            @Override
            public void onFailure(Call<JsonArray> call, Throwable t) {
                Toast.makeText(context, "" + t.getMessage(), Toast.LENGTH_SHORT).show();
                AlertDialogClass.dismissProgressDialog();
            }
        });

    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}