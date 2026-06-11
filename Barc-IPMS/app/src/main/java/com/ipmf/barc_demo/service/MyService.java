package com.ipmf.barc_demo.service;


import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;
import android.view.Surface;

import androidx.annotation.Nullable;

import com.google.gson.JsonObject;
import com.ipmf.barc_demo.models.AudioRecordModel;
import com.ipmf.barc_demo.rest_api.ApiClient;
import com.ipmf.barc_demo.rest_api.BARC_API;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.AlertDialogClass;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyService extends Service {
    ArrayList<AudioRecordModel>uploadMediaAudioVideoQuestionDataArrayList;
    ArrayList<String>finalAudioVideoArrayList;
    ArrayList<String>fieldNamestringArrayList;
    ArrayList<String>SurveyIdstringArrayList;
    ArrayList<String>surveySequenceIdArrayList;
    ArrayList<String>SurveyDataMonitoringIdstringArrayList;
    public static String QuestionAudioSavePathInDevice1 = null;
    MultipartBody.Part part1;
    int countIndex=0;
    int arrayListCount=0;
    int arrayListAudioImageCount=0;


    @Override

    // execution of service will start
    // on calling this method
    public int onStartCommand(Intent intent, int flags, int startId) {

        SendQuestionSurveyAudioDataOnServer();

        return START_STICKY;
    }

    @Override

    // stop on calling this method
    public void onDestroy() {
        super.onDestroy();

        // stopping the process
//        player.stop();
    }


    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }


//    private void SendQuestionSurveyAudioDataOnServer(){
////       ProgressDialog mProgressDialog=ProgressDialog.show(context, "", "Please Wait...", false);
//        MultipartBody.Part part;
//        ArrayList<QuestionAudioRecordingModel> questionAudioRecordingModelArrayList=new ArrayList<>();
//        ArrayList<UploadMediaQuestionData>uploadMediaQuestionDataArrayList=new ArrayList<>();
//        uploadMediaAudioVideoQuestionDataArrayList=new ArrayList<>();
//        finalAudioVideoArrayList=new ArrayList<>();
//        fieldNamestringArrayList=new ArrayList<>();
//        SurveyIdstringArrayList=new ArrayList<>();
//        SurveyDataMonitoringIdstringArrayList=new ArrayList<>();
//        surveySequenceIdArrayList=new ArrayList<>();
//
//
//
//        SqliteHelper sqliteHelper;
//        SharedPrefHelper sharedPrefHelper;
//        sharedPrefHelper=new SharedPrefHelper(getApplicationContext());
//        sqliteHelper=new SqliteHelper(getApplicationContext());
//
//        questionAudioRecordingModelArrayList=sqliteHelper.getQuestionAudioListSync();
//        uploadMediaQuestionDataArrayList=sqliteHelper.getUploadMediaQuestionData("","","image","flag");
//        uploadMediaAudioVideoQuestionDataArrayList=sqliteHelper.getUploadMediaQuestionData("","","audio","flag");
//
//        ArrayList<UploadMediaQuestionData> finalUploadMediaQuestionDataArrayList = uploadMediaQuestionDataArrayList;
//
//        if(questionAudioRecordingModelArrayList.size()>0) {
//            int checkArrayListCount = questionAudioRecordingModelArrayList.size();
//
//            for (int i = 0; i < questionAudioRecordingModelArrayList.size(); i++) {
//                int finalF = i;
//                String field_name = "",audio_recordingPath="",survey_id="",sequenceId="";
//                int survey_data_monitoring_id=0;
//                audio_recordingPath = questionAudioRecordingModelArrayList.get(i).getAudio_recording();
//                field_name = questionAudioRecordingModelArrayList.get(i).getField_name();
//                survey_id = questionAudioRecordingModelArrayList.get(i).getSurvey_id();
//                sequenceId = questionAudioRecordingModelArrayList.get(i).getSequence_id();
//                survey_data_monitoring_id = Integer.parseInt(questionAudioRecordingModelArrayList.get(i).getSurvey_data_monitoring_id());
//                Uri imageUri = Uri.parse(audio_recordingPath);
//                File file = new File(imageUri.getPath());
//                RequestBody fileReqBody = RequestBody.create(MediaType.parse("Image/*"), file);
//                part = null;
//                part = MultipartBody.Part.createFormData("media_file", file.getName(), fileReqBody);
//
//                String finalSurvey_id = survey_id;
//                ArrayList<QuestionAudioRecordingModel> finalQuestionAudioRecordingModelArrayList = questionAudioRecordingModelArrayList;
//                ApiClient.getClient(sharedPrefHelper.getString("newToken",""), sharedPrefHelper.getString("newRefreshToken", ""), this).create(MQUAD_API.class).sendQuestionAudio(sequenceId,sharedPrefHelper.getString("user_id", ""), survey_id, sharedPrefHelper.getString("survey_name_id", ""), sharedPrefHelper.getString("client_idd", ""), field_name, survey_data_monitoring_id, part).enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jsonObject = new JSONObject(response.body().toString());
////                                            Log.e("audio-upload", jsonObject.toString());
//                            String success = "";
//                            success = jsonObject.optString("success");
//                            if (success.equalsIgnoreCase("1")) {
//                                long id=sqliteHelper.updateLocalFlag("audio_recording", "question_audio_recording", finalSurvey_id, 1);
//                                if (finalF == checkArrayListCount - 1) {
////                                    Toast.makeText(MyService.this, "Audio Data Sync " , Toast.LENGTH_SHORT).show();
//                                    SendImageSignatureDataOnServer(finalUploadMediaQuestionDataArrayList, sharedPrefHelper, sqliteHelper);
//                                }
//
//                            }
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                            AlertDialogClass.dismissProgressDialog();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        AlertDialogClass.dismissProgressDialog();
//                    }
//                });
//            }
//        }
//        else {
//            SendImageSignatureDataOnServer(finalUploadMediaQuestionDataArrayList, sharedPrefHelper, sqliteHelper);
//        }
//
//    }

//    private void SendImageSignatureDataOnServer(ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayList, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper){
//
//        try {
//            ArrayList<String>finalAudioVideoArrayList=new ArrayList<>();
//
//            if (uploadMediaQuestionDataArrayList.size()>0) {
//                ArrayList<UploadMediaQuestionData>uploadMediaQuestionDataArrayListFinal=new ArrayList<>();
//                for (int j=0;j<uploadMediaQuestionDataArrayList.size();j++) {
//                    if(!uploadMediaQuestionDataArrayList.get(j).getAudio_video_path().equals("No")){
//                        if(!uploadMediaQuestionDataArrayList.get(j).getAudio_video_path().equals("")) {
//                            finalAudioVideoArrayList.add(uploadMediaQuestionDataArrayList.get(j).getAudio_video_path());
//                        }
//                    }
//
//                    if(!uploadMediaQuestionDataArrayList.get(j).getImage_signature_base64().equals("")){
//                        if(!uploadMediaQuestionDataArrayList.get(j).getImage_signature_base64().equals("No")) {
//                            UploadMediaQuestionData uploadMediaQuestionData = new UploadMediaQuestionData();
//
//                            uploadMediaQuestionData.setSurvey_id(uploadMediaQuestionDataArrayList.get(j).getSurvey_id());
//                            uploadMediaQuestionData.setImage_signature_base64(uploadMediaQuestionDataArrayList.get(j).getImage_signature_base64());
//                            uploadMediaQuestionData.setField_name(uploadMediaQuestionDataArrayList.get(j).getField_name());
//                            uploadMediaQuestionData.setSurvey_data_monitoring_id(uploadMediaQuestionDataArrayList.get(j).getSurvey_data_monitoring_id());
//                            uploadMediaQuestionData.setSequence_id(uploadMediaQuestionDataArrayList.get(j).getSequence_id());
//
//                            uploadMediaQuestionDataArrayListFinal.add(uploadMediaQuestionData);
//                        }
//                    }
//                }
//
//
//                    String imageBas64Data="",fieldNameMedia="";
//                int checkArrayListCount=uploadMediaQuestionDataArrayListFinal.size();
//                JSONObject data = new JSONObject();
//
//                for (int j=0;j<uploadMediaQuestionDataArrayListFinal.size();j++) {
//                    int finalJ = j;
//                    imageBas64Data=uploadMediaQuestionDataArrayListFinal.get(j).getImage_signature_base64();
//                    fieldNameMedia=uploadMediaQuestionDataArrayListFinal.get(j).getField_name();
//
//                    data.put("user_id", sharedPrefHelper.getString("user_id", ""));
//                    data.put("survey_id", uploadMediaQuestionDataArrayListFinal.get(j).getSurvey_id());
//                    data.put("sequence_id",uploadMediaQuestionDataArrayListFinal.get(j).getSequence_id());
//                    data.put("picture", imageBas64Data);
//                    data.put("survey_name_id", sharedPrefHelper.getString("survey_name_id", ""));
//                    data.put("client_id", sharedPrefHelper.getString("client_idd", ""));
//                    data.put("field_name", fieldNameMedia);
//                    data.put("survey_data_monitoring_id", uploadMediaQuestionDataArrayListFinal.get(j).getSurvey_data_monitoring_id());
//                    String finalSurvey_id = uploadMediaQuestionDataArrayListFinal.get(j).getSurvey_id();
//
//                    RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), String.valueOf(data));
//
//                    ApiClient.getClient(sharedPrefHelper.getString("newToken",""), sharedPrefHelper.getString("newRefreshToken", ""), this).create(MQUAD_API.class).sendUploadPictureSignatureData(body).enqueue(new Callback<JsonObject>() {
//                        @Override
//                        public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                            try {
//                                JSONObject jsonObject = new JSONObject(response.body().toString());
//                                Log.e("audio-upload", jsonObject.toString());
//                                String success = jsonObject.optString("success");
//                                String message = jsonObject.optString("message");
//                                String name = jsonObject.optString("name");
//                                String file_status = jsonObject.optString("file_status");
//
//                                if (success.equalsIgnoreCase("1")) {
//                                    sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", finalSurvey_id, 1);
//                                    if (finalJ == checkArrayListCount - 1) {
//                                        if(uploadMediaAudioVideoQuestionDataArrayList.size()>0) {
//                                            sendAudioVideoData(sharedPrefHelper, sqliteHelper);
//                                        }
//                                    }
//                                }
//                            } catch (JSONException e) {
//                                e.printStackTrace();
//
//                            }
//                        }
//
//                        @Override
//                        public void onFailure(Call<JsonObject> call, Throwable t) {
//
//                        }
//                    });
//
//                }
//
//            }else {
//                if(uploadMediaAudioVideoQuestionDataArrayList.size()>0) {
//                    sendAudioVideoData(sharedPrefHelper, sqliteHelper);
//                }
//            }
//        }catch (Exception e){
//            e.printStackTrace();
//        }
//
//    }
//    private void sendAudioVideoData(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper){
//        for (int mm=0;mm<uploadMediaAudioVideoQuestionDataArrayList.size();mm++){
//            if(!uploadMediaAudioVideoQuestionDataArrayList.get(mm).getAudio_video_path().equals("")){
//                if(!uploadMediaAudioVideoQuestionDataArrayList.get(mm).getAudio_video_path().equals("No")) {
//                    finalAudioVideoArrayList.add(uploadMediaAudioVideoQuestionDataArrayList.get(mm).getAudio_video_path());
//                    fieldNamestringArrayList.add(uploadMediaAudioVideoQuestionDataArrayList.get(mm).getField_name());
//                    SurveyIdstringArrayList.add(uploadMediaAudioVideoQuestionDataArrayList.get(mm).getSurvey_id());
//                    surveySequenceIdArrayList.add(uploadMediaAudioVideoQuestionDataArrayList.get(mm).getSequence_id());
//                    SurveyDataMonitoringIdstringArrayList.add(uploadMediaAudioVideoQuestionDataArrayList.get(mm).getSurvey_data_monitoring_id());
//                }
//            }
//        }
//
//        if(finalAudioVideoArrayList.size()>0) {
//            Log.d("VideoData",""+finalAudioVideoArrayList.size());
//            for (int k = 0; k < finalAudioVideoArrayList.size(); k++) {
//                int FinalK = k;
//                QuestionAudioSavePathInDevice1 = finalAudioVideoArrayList.get(k);
//
//                Uri imageUri = Uri.parse(QuestionAudioSavePathInDevice1);
//                File file = new File(imageUri.getPath());
//                RequestBody fileReqBody = RequestBody.create(MediaType.parse("media_file/*"), file);
//                part1 = MultipartBody.Part.createFormData("media_file", file.getName(), fileReqBody);
//                int monitoringId= Integer.parseInt(SurveyDataMonitoringIdstringArrayList.get(k));
//                int finalK = k;
//                int finalK1 = k;
//                ApiClient.getClient(sharedPrefHelper.getString("newToken",""), sharedPrefHelper.getString("newRefreshToken", ""), this).create(MQUAD_API.class).sendUploadMediaData(surveySequenceIdArrayList.get(k),sharedPrefHelper.getString("user_id", ""), SurveyIdstringArrayList.get(k), sharedPrefHelper.getString("survey_name_id", ""), sharedPrefHelper.getString("client_idd", ""), fieldNamestringArrayList.get(k),monitoringId, part1).enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            JSONObject jsonObject = new JSONObject(response.body().toString());
//                            String success = jsonObject.optString("success");
//
//                            if (success.equalsIgnoreCase("1")) {
//                                sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", SurveyIdstringArrayList.get(finalK), 1);
//
//                            }
//
//                        } catch (JSONException e) {
//                            e.printStackTrace();
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                         t.printStackTrace();
//                    }
//                });
//
//
//            }
//        }
//    }

    private void SendQuestionSurveyAudioDataOnServer() {
        SharedPrefHelper sharedPrefHelper = new SharedPrefHelper(getApplicationContext());
        SqliteHelper sqliteHelper = new SqliteHelper(getApplicationContext());

//        ArrayList<AudioRecordModel> questionAudioRecordingModelArrayList = sqliteHelper.getAudioList2();
//        ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayList = sqliteHelper.getUploadMediaQuestionData("", "", "image", "flag");
        uploadMediaAudioVideoQuestionDataArrayList = sqliteHelper.getAudioList2();

        finalAudioVideoArrayList = new ArrayList<>();
        fieldNamestringArrayList = new ArrayList<>();
        SurveyIdstringArrayList = new ArrayList<>();
        SurveyDataMonitoringIdstringArrayList = new ArrayList<>();
        surveySequenceIdArrayList = new ArrayList<>();

        if (!uploadMediaAudioVideoQuestionDataArrayList.isEmpty()) {
            processAudioRecordings(uploadMediaAudioVideoQuestionDataArrayList, sharedPrefHelper, sqliteHelper);
        } else {
//            sendAudioVideoData(sharedPrefHelper,sqliteHelper);
//            SendImageSignatureDataOnServer(uploadMediaQuestionDataArrayList, sharedPrefHelper, sqliteHelper);
        }
    }

    private void processAudioRecordings(ArrayList<AudioRecordModel> questionAudioRecordingModelArrayList, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper) {
        int checkArrayListCount = questionAudioRecordingModelArrayList.size();

        for (int i = 0; i < questionAudioRecordingModelArrayList.size(); i++) {
            int finalIndex = i;

            AudioRecordModel recordingModel = questionAudioRecordingModelArrayList.get(i);
            String audioRecordingPath = recordingModel.getAudio_file_path();
            String clusterId1 = recordingModel.getCluster_id();
            String surveyId1 = recordingModel.getSurvey_id();
            String surveyStatus1 = recordingModel.getSurvey_status();
            String date = recordingModel.getCapture_time();
            String localId = recordingModel.getLocal_id();
            String state_code = recordingModel.getState_code();
            String appliction_type = recordingModel.getAppliction_type();
//            int surveyDataMonitoringId = Integer.parseInt(recordingModel.getSurvey_data_monitoring_id());

            try {
                RequestBody surveyStatus = RequestBody.create(MultipartBody.FORM, surveyStatus1);
                RequestBody clusterId = RequestBody.create(MultipartBody.FORM, clusterId1);
                RequestBody captureDate = RequestBody.create(MultipartBody.FORM, date);
                RequestBody surveyId = RequestBody.create(MultipartBody.FORM, surveyId1);
                RequestBody stateCode = RequestBody.create(MultipartBody.FORM, state_code);
                RequestBody applictionType = RequestBody.create(MultipartBody.FORM, appliction_type);

                // Create a file object and RequestBody for the file part
                File file = new File(audioRecordingPath);
                RequestBody fileBody = RequestBody.create(MediaType.parse("application/octet-stream"), file);
                MultipartBody.Part audioFile = MultipartBody.Part.createFormData("audio_file", file.getName(), fileBody);

//                Uri audioUri = Uri.parse(audioRecordingPath);
//                File file = new File(audioUri.getPath());
//                RequestBody fileReqBody = RequestBody.create(MediaType.parse("audio/*"), file);
//                MultipartBody.Part part = MultipartBody.Part.createFormData("media_file", file.getName(), fileReqBody);

                sendAudioDataToServer(clusterId, sharedPrefHelper, surveyId, surveyStatus, captureDate, audioFile, finalIndex, checkArrayListCount, sqliteHelper,localId,stateCode, applictionType);
            } catch (Exception e) {
                Log.e("processAudioRecordings", "Error processing audio recording", e);
            }
        }
    }
    //
    private void sendAudioDataToServer(RequestBody clusterId, SharedPrefHelper sharedPrefHelper, RequestBody surveyId, RequestBody surveyStatus, RequestBody date, MultipartBody.Part part, int finalIndex, int checkArrayListCount, SqliteHelper sqliteHelper, String localId, RequestBody stateCode, RequestBody applictionType) {
//        String encryptionKey = BuildConfig.ENCRYPTION_KEY;
//        EncryptionUtil mCrypt = new EncryptionUtil(encryptionKey);
        ApiClient.getClient()
                .create(BARC_API.class)
                .sendAudio2(surveyStatus, clusterId, date, part, surveyId, stateCode, applictionType)
                .enqueue(new Callback<JsonObject>() {
                    @Override
                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        handleAudioUploadResponse(response, surveyId, currentIndex, totalSize, sqliteHelper, uploadMediaQuestionDataArrayList,sharedPrefHelper);
                        Log.d("fds",""+response.body());
                        Log.d("fds",""+response.body());
                        try {
                            JSONObject jsonObject = new JSONObject(response.body().toString());
                            String status = jsonObject.optString("status");
                            if (status.equalsIgnoreCase("success")) {
                                sqliteHelper.updateAudioSyncFlag("survey_audio", localId);
                            }
                        } catch (Exception e) {
                            Log.d("fail", ""+e);
                        }
                    }

                    @Override
                    public void onFailure(Call<JsonObject> call, Throwable t) {
                        Log.e("sendAudioDataToServer", "API call failure", t);
                        AlertDialogClass.dismissProgressDialog();
                    }
                });
    }

    @SuppressLint("LongLogTag")
//    private void handleAudioUploadResponse(Response<JsonObject> response, String surveyId, int currentIndex, int totalSize, SqliteHelper sqliteHelper, ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayList, SharedPrefHelper sharedPrefHelper) {
//        try {
//            JSONObject jsonObject = new JSONObject(response.body().toString());
//            String success = jsonObject.optString("success");
//
//            if ("1".equalsIgnoreCase(success)) {
//                sqliteHelper.updateLocalFlag("audio_recording", "question_audio_recording", surveyId, 1);
//
//                if (currentIndex == totalSize - 1) {
//                    sendAudioVideoData(sharedPrefHelper,sqliteHelper);
////                    SendImageSignatureDataOnServer(uploadMediaQuestionDataArrayList, sharedPrefHelper, sqliteHelper);
//                }
//            }
//        } catch (JSONException e) {
//            Log.e("handleAudioUploadResponse", "JSON parsing error", e);
//            AlertDialogClass.dismissProgressDialog();
//        }
//    }
//    private void SendImageSignatureDataOnServer(ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayList, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper) {
//        try {
//            ArrayList<String> finalAudioVideoArrayList = new ArrayList<>();
//            ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayListFinal = new ArrayList<>();
//
//            for (UploadMediaQuestionData data : uploadMediaQuestionDataArrayList) {
//                processAudioVideoData(data, finalAudioVideoArrayList);
//                processImageSignatureData(data, uploadMediaQuestionDataArrayListFinal);
//            }
//
//            if (!uploadMediaQuestionDataArrayListFinal.isEmpty()) {
//                uploadImageSignatures(uploadMediaQuestionDataArrayListFinal, sharedPrefHelper, sqliteHelper, finalAudioVideoArrayList);
//            } else if (!uploadMediaAudioVideoQuestionDataArrayList.isEmpty()) {
//                sendAudioVideoData(sharedPrefHelper, sqliteHelper);
//            }
//        } catch (Exception e) {
//            Log.e("SendImageSignatureData", "Unexpected error", e);
//        }
//    }
//
//    private void processAudioVideoData(UploadMediaQuestionData data, ArrayList<String> finalAudioVideoArrayList) {
//        String audioVideoPath = data.getAudio_video_path();
//        if (!"No".equals(audioVideoPath) && !audioVideoPath.isEmpty()) {
//            finalAudioVideoArrayList.add(audioVideoPath);
//        }
//    }
//
//    private void processImageSignatureData(UploadMediaQuestionData data, ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayListFinal) {
//        String imageSignatureBase64 = data.getImage_signature_base64();
//        if (!"No".equals(imageSignatureBase64) && !imageSignatureBase64.isEmpty()) {
//            uploadMediaQuestionDataArrayListFinal.add(data);
//        }
//    }
//
//    private void uploadImageSignatures(ArrayList<UploadMediaQuestionData> uploadMediaQuestionDataArrayListFinal, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper, ArrayList<String> finalAudioVideoArrayList) {
//        for (int j = 0; j < uploadMediaQuestionDataArrayListFinal.size(); j++) {
//            try {
//                UploadMediaQuestionData data = uploadMediaQuestionDataArrayListFinal.get(j);
//                JSONObject jsonData = createImageSignatureData(sharedPrefHelper, data);
//                RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), jsonData.toString());
//
//                sendImageSignatureDataToServer(body, data.getSurvey_id(), j, uploadMediaQuestionDataArrayListFinal.size(), sharedPrefHelper, sqliteHelper, finalAudioVideoArrayList);
//            } catch (JSONException e) {
//                Log.e("UploadImageSignatures", "JSON creation error", e);
//            }
//        }
//    }
//
//    private JSONObject createImageSignatureData(SharedPrefHelper sharedPrefHelper, UploadMediaQuestionData data) throws JSONException {
//        JSONObject jsonData = new JSONObject();
//        jsonData.put("user_id", sharedPrefHelper.getString("user_id", ""));
//        jsonData.put("survey_id", data.getSurvey_id());
//        jsonData.put("sequence_id", data.getSequence_id());
//        jsonData.put("picture", data.getImage_signature_base64());
//        jsonData.put("survey_name_id", sharedPrefHelper.getString("survey_name_id", ""));
//        jsonData.put("client_id", sharedPrefHelper.getString("client_idd", ""));
//        jsonData.put("field_name", data.getField_name());
//        jsonData.put("survey_data_monitoring_id", data.getSurvey_data_monitoring_id());
//
//        return jsonData;
//    }
//
//    private void sendImageSignatureDataToServer(RequestBody body, String surveyId, int currentIndex, int totalSize, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper, ArrayList<String> finalAudioVideoArrayList) {
//        ApiClient.getClient(sharedPrefHelper.getString("newToken", ""), sharedPrefHelper.getString("newRefreshToken", ""), this)
//                .create(MQUAD_API.class)
//                .sendUploadPictureSignatureData(body)
//                .enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        handleImageSignatureResponse(response, surveyId, currentIndex, totalSize, sharedPrefHelper, sqliteHelper, finalAudioVideoArrayList);
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        Log.e("sendImageSignatureData", "API call failure", t);
//                    }
//                });
//    }
//
//    @SuppressLint("LongLogTag")
//    private void handleImageSignatureResponse(Response<JsonObject> response, String surveyId, int currentIndex, int totalSize, SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper, ArrayList<String> finalAudioVideoArrayList) {
//        try {
//            JSONObject jsonObject = new JSONObject(response.body().toString());
//            String success = jsonObject.optString("success");
//
//            if ("1".equalsIgnoreCase(success)) {
//                sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", surveyId, 1);
//                if (currentIndex == totalSize - 1 && !finalAudioVideoArrayList.isEmpty()) {
//                    sendAudioVideoData(sharedPrefHelper, sqliteHelper);
//                }
//            }
//        } catch (JSONException e) {
//            Log.e("handleImageSignatureResponse", "JSON parsing error", e);
//        }
//    }

//    private void sendAudioVideoData(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper) {
//        String encryptionKey = BuildConfig.ENCRYPTION_KEY;
//        EncryptionUtil mCrypt = new EncryptionUtil(encryptionKey);
//        // Prepare data for upload
//        for (UploadMediaQuestionData data : uploadMediaAudioVideoQuestionDataArrayList) {
//            String path = data.getAudio_video_path();
//            String pathImage = data.getImage_signature_base64();
//            if (!path.isEmpty() && !path.equals("No")) {
//                if(!path.contains("mp4")) {
//                    finalAudioVideoArrayList.add(path);
//                    fieldNamestringArrayList.add(data.getField_name());
//                    SurveyIdstringArrayList.add(data.getSurvey_id());
//                    surveySequenceIdArrayList.add(data.getSequence_id());
//                    SurveyDataMonitoringIdstringArrayList.add(data.getSurvey_data_monitoring_id());
//                }
//            }else {
//                if(!pathImage.isEmpty() && !pathImage.equals("No"))  {
//                    finalAudioVideoArrayList.add(pathImage);
//                    fieldNamestringArrayList.add(data.getField_name());
//                    SurveyIdstringArrayList.add(data.getSurvey_id());
//                    surveySequenceIdArrayList.add(data.getSequence_id());
//                    SurveyDataMonitoringIdstringArrayList.add(data.getSurvey_data_monitoring_id());
//                }
//            }
//        }
//
//        if (finalAudioVideoArrayList.isEmpty()) {
//            Log.d("sendAudioVideoData", "No media files to upload");
//            return;
//        }
//
//        Log.d("sendAudioVideoData", "Uploading " + finalAudioVideoArrayList.size() + " media files");
//        arrayListAudioImageCount=finalAudioVideoArrayList.size();
//        for (int k = 0; k < finalAudioVideoArrayList.size(); k++) {
//            String mediaPath = finalAudioVideoArrayList.get(k);
//            Uri mediaUri = Uri.parse(mediaPath);
//            File mediaFile = new File(mediaUri.getPath());
//
//            if (!mediaFile.exists()) {
//                Log.e("sendAudioVideoData", "File does not exist: " + mediaPath);
//                continue; // Skip this file and move to the next one
//            }
//
//            // Stream media file to avoid out of memory issues
//            RequestBody requestBody = new RequestBody() {
//                @Override
//                public MediaType contentType() {
//                    return MediaType.parse("media_file/*");
//                }
//
//                @Override
//                public void writeTo(BufferedSink sink) throws IOException {
//                    try (InputStream inputStream = new FileInputStream(mediaFile)) {
//                        byte[] buffer = new byte[8192]; // Buffer size can be adjusted
//                        int bytesRead;
//                        while ((bytesRead = inputStream.read(buffer)) != -1) {
//                            sink.write(buffer, 0, bytesRead);
//                        }
//                    } catch (IOException e) {
//                        Log.e("sendAudioVideoData", "Error reading media file", e);
//                        throw e;
//                    }
//                }
//            };
//
//            MultipartBody.Part part = MultipartBody.Part.createFormData("media_file", mediaFile.getName(), requestBody);
//            int monitoringId = Integer.parseInt(SurveyDataMonitoringIdstringArrayList.get(k));
//
//            try {
//                // Make the API call asynchronously
//                int finalK = k;
//                ApiClient.getClient(mCrypt.decrypt(sharedPrefHelper.getString("newToken", "")), sharedPrefHelper.getString("newRefreshToken", ""), this)
//                        .create(MQUAD_API.class)
//                        .sendUploadMediaData(surveySequenceIdArrayList.get(k), sharedPrefHelper.getString("user_id", ""), SurveyIdstringArrayList.get(k), sharedPrefHelper.getString("survey_name_id", ""), sharedPrefHelper.getString("client_idd", ""), fieldNamestringArrayList.get(k), monitoringId, part)
//                        .enqueue(new Callback<JsonObject>() {
//                            @Override
//                            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                                try {
//                                    if (response.isSuccessful() && response.body() != null) {
//                                        JSONObject jsonObject = new JSONObject(response.body().toString());
//                                        String success = jsonObject.optString("success");
//
//                                        if ("1".equalsIgnoreCase(success)) {
//                                            sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", SurveyIdstringArrayList.get(finalK), 1);
//                                            if(arrayListAudioImageCount==1){
//                                                sendOnlyVideoData(sharedPrefHelper,sqliteHelper);
//                                            }
//                                            arrayListAudioImageCount--;
//                                        } else {
//                                            Log.e("sendUploadMediaData", "Upload failed: " + jsonObject.toString());
//                                        }
//                                    } else {
//                                        Log.e("sendUploadMediaData", "Response not successful: " + response.message());
//                                    }
//                                } catch (JSONException e) {
//                                    Log.e("sendUploadMediaData", "JSON parsing error", e);
//                                }
//                            }
//
//                            @Override
//                            public void onFailure(Call<JsonObject> call, Throwable t) {
//                                Log.e("sendUploadMediaData", "API call failure", t);
//                            }
//                        });
//
//            }catch (Exception e){
//                e.printStackTrace();
//            }
//
//        }
//    }
//
//
//private void sendOnlyVideoData(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper){
//    finalAudioVideoArrayList.clear();
//    fieldNamestringArrayList.clear();
//    SurveyIdstringArrayList.clear();
//    surveySequenceIdArrayList.clear();
//    SurveyDataMonitoringIdstringArrayList.clear();
//
//    for (UploadMediaQuestionData data : uploadMediaAudioVideoQuestionDataArrayList) {
//        String path = data.getAudio_video_path();
//        if (!path.isEmpty() && !path.equals("No")) {
//            if(path.contains("mp4")) {
//                finalAudioVideoArrayList.add(path);
//                fieldNamestringArrayList.add(data.getField_name());
//                SurveyIdstringArrayList.add(data.getSurvey_id());
//                surveySequenceIdArrayList.add(data.getSequence_id());
//                SurveyDataMonitoringIdstringArrayList.add(data.getSurvey_data_monitoring_id());
//            }
//        }
//    }
//    if(finalAudioVideoArrayList.size()>0){
//        arrayListCount=finalAudioVideoArrayList.size();
//        sendVideoOnServer(sharedPrefHelper,sqliteHelper);
//    }
//
//}
//private void sendVideoOnServer(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper){
//    try {
//        String encryptionKey = BuildConfig.ENCRYPTION_KEY;
//        EncryptionUtil mCrypt = new EncryptionUtil(encryptionKey);
//        String mediaPath = finalAudioVideoArrayList.get(countIndex);
//        Uri mediaUri = Uri.parse(mediaPath);
//        File mediaFile = new File(mediaUri.getPath());
//
//        // Stream media file to avoid out of memory issues
//        RequestBody requestBody = new RequestBody() {
//            @Override
//            public MediaType contentType() {
//                return MediaType.parse("media_file/*");
//            }
//
//            @Override
//            public void writeTo(BufferedSink sink) throws IOException {
//                try (InputStream inputStream = new FileInputStream(mediaFile)) {
//                    byte[] buffer = new byte[8192]; // Buffer size can be adjusted
//                    int bytesRead;
//                    while ((bytesRead = inputStream.read(buffer)) != -1) {
//                        sink.write(buffer, 0, bytesRead);
//                    }
//                } catch (IOException e) {
//                    Log.e("sendAudioVideoData", "Error reading media file", e);
//                    throw e;
//                }
//            }
//        };
//
//        MultipartBody.Part part = MultipartBody.Part.createFormData("media_file", mediaFile.getName(), requestBody);
//        int monitoringId = Integer.parseInt(SurveyDataMonitoringIdstringArrayList.get(countIndex));
//
//        // Make the API call asynchronously
//        int finalK = countIndex;
//        ApiClient.getClient(mCrypt.decrypt(sharedPrefHelper.getString("newToken", "")), sharedPrefHelper.getString("newRefreshToken", ""), this)
//                .create(MQUAD_API.class)
//                .sendUploadMediaData(surveySequenceIdArrayList.get(countIndex), sharedPrefHelper.getString("user_id", ""), SurveyIdstringArrayList.get(countIndex), sharedPrefHelper.getString("survey_name_id", ""), sharedPrefHelper.getString("client_idd", ""), fieldNamestringArrayList.get(countIndex), monitoringId, part)
//                .enqueue(new Callback<JsonObject>() {
//                    @Override
//                    public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                        try {
//                            if (response.isSuccessful() && response.body() != null) {
//                                JSONObject jsonObject = new JSONObject(response.body().toString());
//                                String success = jsonObject.optString("success");
//                                if ("1".equalsIgnoreCase(success)) {
//                                    sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", SurveyIdstringArrayList.get(finalK), 1);
//                                    if(arrayListCount==1){
//
//                                    }else {
//                                        arrayListCount--;
//                                        countIndex(sharedPrefHelper,sqliteHelper);
//                                    }
//                                } else {
//                                    Log.e("sendUploadMediaData", "Upload failed: " + jsonObject.toString());
//                                }
//                            } else {
//                                Log.e("sendUploadMediaData", "Response not successful: " + response.message());
//                            }
//                        } catch (JSONException e) {
//                            Log.e("sendUploadMediaData", "JSON parsing error", e);
//                        }
//                    }
//
//                    @Override
//                    public void onFailure(Call<JsonObject> call, Throwable t) {
//                        Log.e("sendUploadMediaData", "API call failure", t);
//                    }
//                });
//
//    }catch (Exception e) {
//        e.printStackTrace();
//
//    }
//
//}






//    private void sendVideoOnServer(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper) {
//        String mediaPath = finalAudioVideoArrayList.get(countIndex);
//        Uri mediaUri = Uri.parse(mediaPath);
//        File mediaFile = new File(mediaUri.getPath());
//
//
//
//        File compressedVideoFile = compressVideoFile(mediaFile);
//        if(compressedVideoFile!=null) {
//
//            RequestBody requestBody = new RequestBody() {
//                @Override
//                public MediaType contentType() {
//                    return MediaType.parse("video/mp4"); // Adjust the media type if necessary
//                }
//
//                @Override
//                public void writeTo(BufferedSink sink) throws IOException {
//                    try (InputStream inputStream = new FileInputStream(compressedVideoFile)) {
//                        byte[] buffer = new byte[8192]; // Adjust buffer size as needed
//                        int bytesRead;
//                        while ((bytesRead = inputStream.read(buffer)) != -1) {
//                            sink.write(buffer, 0, bytesRead);
//                        }
//                    } catch (IOException e) {
//                        Log.e("sendVideoOnServer", "Error reading compressed video file", e);
//                        throw e;
//                    }
//                }
//            };
//
//            MultipartBody.Part part = MultipartBody.Part.createFormData("media_file", compressedVideoFile.getName(), requestBody);
//
//            int monitoringId = Integer.parseInt(SurveyDataMonitoringIdstringArrayList.get(countIndex));
//
//            // Make the API call asynchronously
//            ApiClient.getClient(sharedPrefHelper.getString("newToken", ""), sharedPrefHelper.getString("newRefreshToken", ""), this)
//                    .create(MQUAD_API.class)
//                    .sendUploadMediaData(surveySequenceIdArrayList.get(countIndex),
//                            sharedPrefHelper.getString("user_id", ""),
//                            SurveyIdstringArrayList.get(countIndex),
//                            sharedPrefHelper.getString("survey_name_id", ""),
//                            sharedPrefHelper.getString("client_idd", ""),
//                            fieldNamestringArrayList.get(countIndex),
//                            monitoringId,
//                            part)
//                    .enqueue(new Callback<JsonObject>() {
//                        @Override
//                        public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                            if (response.isSuccessful() && response.body() != null) {
//                                JSONObject jsonObject = null;
//                                try {
//                                    jsonObject = new JSONObject(response.body().toString());
//                                } catch (JSONException e) {
//                                    throw new RuntimeException(e);
//                                }
//                                String success = jsonObject.optString("success");
//                                if ("1".equalsIgnoreCase(success)) {
//                                    sqliteHelper.updateLocalFlag("image_signature", "upload_media_question_data", SurveyIdstringArrayList.get(countIndex), 1);
//                                    if (arrayListCount == 1) {
//                                        // All videos uploaded, handle completion as needed
//                                    } else {
//                                        arrayListCount--;
//                                        countIndex(sharedPrefHelper, sqliteHelper); // Call next iteration
//                                    }
//                                } else {
//                                    Log.e("sendUploadMediaData", "Upload failed: " + jsonObject.toString());
//                                }
//                            } else {
//                                Log.e("sendUploadMediaData", "Response not successful: " + response.message());
//                            }
//                        }
//
//                        @Override
//                        public void onFailure(Call<JsonObject> call, Throwable t) {
//                            Log.e("sendUploadMediaData", "API call failure", t);
//                        }
//                    });
//
//        }
//    }
    private File compressVideoFile(File inputFile) {
        File outputDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES);
        File outputFile = null;
        MediaExtractor extractor = null;
        MediaCodec encoder = null;
        MediaMuxer muxer = null;

        try {
            outputFile = File.createTempFile("compressed_video", ".mp4", outputDir);
            extractor = new MediaExtractor();
            extractor.setDataSource(inputFile.getAbsolutePath());
            int trackIndex = selectVideoTrack(extractor);

            if (trackIndex < 0) {
                throw new RuntimeException("No video track found in input file");
            }

            MediaFormat inputFormat = extractor.getTrackFormat(trackIndex);
            int originalWidth = inputFormat.getInteger(MediaFormat.KEY_WIDTH);
            int originalHeight = inputFormat.getInteger(MediaFormat.KEY_HEIGHT);
            int bitRate = calculateBitRate(originalWidth, originalHeight);

            MediaFormat outputFormat = MediaFormat.createVideoFormat("video/mp4", originalWidth, originalHeight);
            outputFormat.setInteger(MediaFormat.KEY_BIT_RATE, bitRate);
            outputFormat.setInteger(MediaFormat.KEY_FRAME_RATE, 30);
            outputFormat.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
            outputFormat.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 5);

            encoder = MediaCodec.createEncoderByType("video/avc");
            encoder.configure(outputFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
            Surface surface = encoder.createInputSurface();
            encoder.start();

            muxer = new MediaMuxer(outputFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            int track = muxer.addTrack(inputFormat);
            muxer.start();

            ByteBuffer[] encoderOutputBuffers = encoder.getOutputBuffers();
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean muxing = false;

            while (!muxing) {
                int encoderStatus = encoder.dequeueOutputBuffer(info, 10000);
                if (encoderStatus == MediaCodec.INFO_TRY_AGAIN_LATER) {
                    // no output available yet
                } else if (encoderStatus == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    // should happen before receiving buffers, and should only happen once
                    MediaFormat newFormat = encoder.getOutputFormat();
                    track = muxer.addTrack(newFormat);
                    muxer.start();
                } else if (encoderStatus < 0) {
                    // ignore it
                } else {
                    ByteBuffer encodedData = encoderOutputBuffers[encoderStatus];
                    if (encodedData == null) {
                        throw new RuntimeException("encoderOutputBuffer " + encoderStatus + " was null");
                    }

                    if ((info.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                        info.size = 0;
                    }

                    if (info.size != 0) {
                        encodedData.position(info.offset);
                        encodedData.limit(info.offset + info.size);
                        muxer.writeSampleData(track, encodedData, info);
                    }

                    encoder.releaseOutputBuffer(encoderStatus, false);

                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        muxing = true;
                    }
                }
            }

        } catch (IOException e) {
            Log.e("compressVideoFile", "Error creating temp file", e);
        } catch (Exception e) {
            Log.e("compressVideoFile", "Exception during compression", e);
        } finally {
            // Release resources in a safe manner
            if (muxer != null) {
                try {
                    muxer.stop();
                    muxer.release();
                } catch (Exception e) {
                    Log.e("compressVideoFile", "Error releasing muxer", e);
                }
            }
            if (encoder != null) {
                try {
                    encoder.stop();
                    encoder.release();
                } catch (Exception e) {
                    Log.e("compressVideoFile", "Error releasing encoder", e);
                }
            }
            if (extractor != null) {
                try {
                    extractor.release();
                } catch (Exception e) {
                    Log.e("compressVideoFile", "Error releasing extractor", e);
                }
            }
        }

        return outputFile;
    }

    private int selectVideoTrack(MediaExtractor extractor) {
        for (int i = 0; i < extractor.getTrackCount(); i++) {
            MediaFormat format = extractor.getTrackFormat(i);
            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime.startsWith("video/")) {
                extractor.selectTrack(i);
                return i;
            }
        }
        return -1;
    }

    private int calculateBitRate(int width, int height) {
        int bitrate = (int) (0.25 * width * height * 30);
        return Math.min(bitrate, 10000000); // Limit to 10 Mbps
    }

//    private void countIndex(SharedPrefHelper sharedPrefHelper, SqliteHelper sqliteHelper){
//        countIndex++;
//        sendVideoOnServer(sharedPrefHelper, sqliteHelper);
//}


}
