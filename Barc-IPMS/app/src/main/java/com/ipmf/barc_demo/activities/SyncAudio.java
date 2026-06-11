package com.ipmf.barc_demo.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.CompoundButton;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textview.MaterialTextView;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.adapters.AudioAdapter;
import com.ipmf.barc_demo.models.AudioRecordModel;
import com.ipmf.barc_demo.models.SyncAudioModel;
import com.ipmf.barc_demo.service.MyService;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import java.util.ArrayList;
import java.util.HashMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MultipartBody;

public class SyncAudio extends AppCompatActivity {
    @BindView(R.id.check_box_all)
    MaterialCheckBox check_box_all;
    @BindView(R.id.rvAudioFile)
    RecyclerView rvAudioFile;
    @BindView(R.id.tvNoDataFound)
    MaterialTextView tvNoDataFound;
    @BindView(R.id.fab)
    ExtendedFloatingActionButton fab;

    /*normal widgets*/
    private Context context=this;
    SharedPrefHelper sharedPrefHelper;
    SqliteHelper sqliteHelper;
    private AudioAdapter audioAdapter;
    private ArrayList<AudioRecordModel> surveyModelAL;

    private HashMap<Integer, String> selectedVlauesHM;
    private ArrayList<SyncAudioModel> syncAudioModelAl;
    ArrayList<String> surveyIds = new ArrayList<>();
    public static String AudioSavePathInDevice="";
    MultipartBody.Part part;

    HashMap<String,ArrayList<String>> listHashMap = new HashMap<String,ArrayList<String>>();
    int sendDataCount=0;
    SyncAudioModel syncAudioModel=new SyncAudioModel();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sync_audio);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        ButterKnife.bind(this);
        setTitle(R.string.synchronize_audio);
        initialization();

        setAudioListAdapter();
        clickAllCheckedButton();
        clickOnSubmitButton();
    }

    private void clickOnSubmitButton() {
        /*fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //get list data here
                ArrayList<AudioRecordModel> syncAudioModelsAL=new ArrayList<>();
                listHashMap.clear();
                listHashMap=audioAdapter.getSelectedValues();
                if (surveyModelAL.size()>0){
                    int i = 0;
                    // iterating over a map
//                    for(Map.Entry<Integer, ArrayList<String>> listEntry : listHashMap.entrySet()){
//                        System.out.println("Iterating list number >>> " + ++i);
//                        AudioRecordModel syncAudioModel=new AudioRecordModel();
//                        int key = listEntry.getKey();
//                        ArrayList<String> mapValues = new ArrayList<>();
//                        // iterating over a list
//                        for(String values : listEntry.getValue()){
//                            System.out.println("City >>> " + values);
//                            mapValues.add(values);
//                        }
//                        syncAudioModel.se(mapValues.get(0));
//                        syncAudioModel.setSurvey_id(mapValues.get(1));
//                        syncAudioModel.setAudio_recording(mapValues.get(2));
//
//                    }
                    syncAudioModelsAL = surveyModelAL;
                    for (int j = 0; j < syncAudioModelsAL.size(); j++) {
                        AudioSavePathInDevice=syncAudioModelsAL.get(j).getAudio_file_path();

                        if (CommonClass.isInternetOn(context)){
                            if(!AudioSavePathInDevice.equals("")) {
                                Uri imageUri = Uri.parse(AudioSavePathInDevice);
                                File file = new File(imageUri.getPath());
                                RequestBody fileReqBody = RequestBody.create(MediaType.parse("Image/*"), file);
//                                part = MultipartBody.Part.createFormData("audio_name", file.getName(), fileReqBody);
                                part = MultipartBody.Part.createFormData("audio_file_path", file.getName(), fileReqBody);
                                Log.e("audio_params-", "audio_params- "
                                        + "\n" + Encrypted_User_id
                                        + "\n" + syncAudioModelsAL.get(j).getSurvey_id() + "\n" + syncAudioModelsAL.get(j).getSurvey_id() + "\n" + part);
                                String survey_id=syncAudioModelsAL.get(j).getSurvey_id();
                                ProgressDialog mProgressDialog = ProgressDialog.show(context, "", "Please Wait...", true);
                                ApiClient.getClient().create(BARC_API.class).sendAudio2(syncAudioModelsAL.get(j).getSurvey_id(), syncAudioModelsAL.get(j).getCluster_id(), syncAudioModelsAL.get(j).getSurvey_status(), syncAudioModelsAL.get(j).getCapture_time() ,part).enqueue(new Callback<JsonObject>() {
                                    @Override
                                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                                        try {
                                            JSONObject jsonObject = new JSONObject(response.body().toString());
                                            Log.e("audio-upload", jsonObject.toString());
                                            sendDataCount=sendDataCount+1;
                                            String success = jsonObject.optString("success");
                                            if (success.equalsIgnoreCase("1")) {
                                                String message = jsonObject.optString("message");
                                                String name = jsonObject.optString("name");
                                                String file_status = jsonObject.optString("file_status");
                                                //update audio in table
                                                sqliteHelper.updateSyncAudio("survey", survey_id, 1);
                                            }
                                            if(sendDataCount==listHashMap.size()){
                                                mProgressDialog.dismiss();
                                                Intent intent = new Intent(SyncAudio.this, MainMenu.class);
                                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                                                startActivity(intent);
                                                finish();
                                            }

                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                            mProgressDialog.dismiss();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<JsonObject> call, Throwable t) {
                                        mProgressDialog.dismiss();
                                    }
                                });
                            }
                        }else{
                            CommonClass.showPopupForNoInternet(context);
                        }
                    }
                }
            }
        });*/

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startService(new Intent(context, MyService.class));
            }
        });
    }

    private void setAudioListAdapter() {
        surveyModelAL = sqliteHelper.getAudioList2();
        if (surveyModelAL.size()>0){
            LinearLayoutManager mLayoutManager = new LinearLayoutManager(this);
            audioAdapter = new AudioAdapter(context, surveyModelAL);
            rvAudioFile.setLayoutManager(mLayoutManager);
            rvAudioFile.setAdapter(audioAdapter);
        }else{
            tvNoDataFound.setVisibility(View.VISIBLE);
        }
    }

    private void clickAllCheckedButton() {
        check_box_all.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (check_box_all.isChecked()) {
                    audioAdapter.selectAll();
                }
                else {
                    audioAdapter.unSelectAll();
                }
            }
        });
    }

    private void initialization() {
        sharedPrefHelper=new SharedPrefHelper(this);
        sqliteHelper=new SqliteHelper(this);
        surveyModelAL=new ArrayList<>();
        selectedVlauesHM=new HashMap<>();
        syncAudioModelAl=new ArrayList<>();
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
        MenuItem item_logout=menu.findItem(R.id.logout);
        item_logout.setVisible(false);
        return true;
    }
}