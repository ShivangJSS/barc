/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.rest_api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface BARC_API {
    //@POST("loginv2.php")
    @POST("loginv3.php")
    Call<JsonObject> callLogin(@Body RequestBody body);
    @POST("check_status.php")
    Call<JsonObject> callCheckStatus(@Body RequestBody body);
    @POST("logout.php")
    Call<JsonObject> callLogout(@Body RequestBody body);

    @POST("forget_password.php")
    Call<JsonObject> getForgetPassword(@Body RequestBody body);

//    @GET("questions_v3.php")
    @GET("questions_v3_code.php")
    Call<JsonObject> getBarcDemoJsonPP();

    @GET("questions_v3_code_ipms.php")
    Call<JsonObject> getBarcDemoJson();

//    @POST("download_cluster_v3.php")
    @POST("download_cluster_v4.php")
    Call<JsonArray> getClusterList(@Body RequestBody body);

//    @POST("lock_cluster.php")
    @POST("lock_cluster_v4.php")
    Call<JsonObject> lockCluster(@Body RequestBody body);

    @POST("survey_data_upload_v2.php")
    Call<JsonObject> sendSurveyData(@Body RequestBody body);

    @POST("download_general.php")
    Call<JsonArray> saveCities(@Body RequestBody body);

    @Multipart
    @POST("upload_audio.php")
    Call<JsonObject> sendAudio(@Query("user_id") String user_id, @Query("survey_id") String survey_id,
                               @Query("survey_data_monitoring_id") int survey_data_monitoring_id, @Query("survey_status") int survey_status,
                               @Part MultipartBody.Part part);


//    @Multipart
//    @POST("upload_survey_recorded_audio.php")
//    Call<JsonObject> sendAudio2(@Form("survey_id") String user_id, @Query("cluster_id") String survey_id,
//                               @Query("survey_status") String survey_status,
//                               @Query("capture_time") String capture_time,
//                               @Part MultipartBody.Part part);

    @Multipart
    @POST("upload_survey_recorded_audio.php")
    Call<JsonObject> sendAudio2(
            @Part("survey_status") RequestBody surveyStatus,
            @Part("cluster_id") RequestBody clusterId,
            @Part("capture_date") RequestBody captureDate,
            @Part MultipartBody.Part audioFile,
            @Part("survey_id") RequestBody surveyId,
            @Part("state_code") RequestBody state_code,
            @Part("appliction_type") RequestBody appliction_type
    );

    @POST("supplymentry_request.php")
    Call<JsonObject> sendSupplymentryRequest(@Body RequestBody body);

    @POST("supplymentry_request_rm.php")
    Call<JsonObject> sendSupplymentryRequest2(@Body RequestBody body);

    @POST("download_user_census.php")
    Call<JsonArray> getUserCensus(@Body RequestBody body);

//    @POST("download_listing_control.php")
//    @POST("download_listing_control_dummy.php")
    @POST("download_clusterwise_tva.php")
    Call<JsonArray> getListingControl(@Body RequestBody body);

    @POST("download_userwise_target_achieved.php")
    Call<JsonObject> getTargetVsAchieved (@Body RequestBody body);

    @POST("sup_supplymentry_requested_list.php")
    Call<JsonArray> fetchSupplemetary(@Body RequestBody body);

    @POST("skip.php")
    Call<JsonObject> sendSkipData(@Body RequestBody body);

    @GET("questions_block2_code.php")
    Call<JsonObject> getBlockQuestions();

//    @POST("download_quota_control.php")
    @POST("download_quota_control_new.php")
    Call<JsonObject> checkQuota(@Body RequestBody body);

    @GET("auth/services/apexrest/getToken")  // for stgl
//    @GET("services/apexrest/getToken")
    Call<JsonObject> getToken();

    @POST("services/apexrest/ListingPoolAccount/")
    Call<ResponseBody> sendSurveyData(
            @Header("Authorization") String bearerToken,
            @Body RequestBody body
    );

}
