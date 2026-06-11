/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.rest_api;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    public static String BASE_URL = "https://ipmsbarc.indevconsultancy.in/api2/";
    public static String BASE_URL_APK = "https://ipmsbarc.indevconsultancy.in/apk2/";

    // live
//    public static String BASE_URL = "https://ppsurvey.barcindia.in/ipms/api2/";
//    public static String BASE_URL_APK = "https://ppsurvey.barcindia.in/ipms/apk2/";

//    public static String IPMS_BASE_URL_LIVE = "https://barcindia7.my.salesforce.com/"; - not use this
    public static String IPMS_BASE_URL_LIVE = "https://barcindia7.my.salesforce-sites.com/";
    public static String IPMS_BASE_URL_STGL = "https://barcindia7--uatsb.sandbox.my.salesforce-sites.com/";    // also change end point

    private static Retrofit retrofit = null;
    private static Retrofit retrofitIPMS = null;       // For IPMS APIs
    private static Retrofit retrofitSalesforce = null;
    private static Retrofit retrofitSalesforce2 = null;

    // Init using SharedPrefHelper
    public static void init(Context context, SharedPrefHelper prefHelper) {
        //stgl
        BASE_URL = "https://ipmsbarc.indevconsultancy.in/api2/";
        BASE_URL_APK = "https://ipmsbarc.indevconsultancy.in/apk2/";


        //live
//        BASE_URL = prefHelper.getString("BASE_URL", "https://ppsurvey.barcindia.in/ipms/api2/");
//        BASE_URL_APK = prefHelper.getString("BASE_URL_APK", "https://ppsurvey.barcindia.in/ipms/apk2/");

    }

    public static void setBaseUrl(Context context, SharedPrefHelper prefHelper, String baseUrl, String baseUrlApk) {
        BASE_URL = baseUrl;
        BASE_URL_APK = baseUrlApk;

        // save using SharedPrefHelper
        prefHelper.setString("BASE_URL", baseUrl);
        prefHelper.setString("BASE_URL_APK", baseUrlApk);

        retrofitIPMS = null; // reset so new Retrofit will be built
    }

    public static Retrofit getClient() {
        if (retrofitIPMS == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.NONE);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(6000, TimeUnit.SECONDS)
                    .readTimeout(6000, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();

            Gson gson = new GsonBuilder()
                    .setLenient()
                    .create();

            retrofitIPMS = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create(gson))
                    .client(client)
                    .build();
        }
        return retrofitIPMS;
    }

    public static Retrofit getClient2() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.NONE);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(6000, TimeUnit.SECONDS)
                .readTimeout(6000, TimeUnit.SECONDS)
                .addInterceptor(logging).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();

        return retrofit;
    }

    public static Retrofit getClient3() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.NONE);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(6000, TimeUnit.SECONDS)
                .readTimeout(6000, TimeUnit.SECONDS)
                .addInterceptor(logging).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        retrofitSalesforce = new Retrofit.Builder()
                .baseUrl(IPMS_BASE_URL_STGL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();

        return retrofitSalesforce;
    }

    public static Retrofit getClient4() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.NONE);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(6000, TimeUnit.SECONDS)
                .readTimeout(6000, TimeUnit.SECONDS)
                .addInterceptor(logging).build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        retrofitSalesforce2 = new Retrofit.Builder()
                .baseUrl(IPMS_BASE_URL_STGL)
//                .baseUrl("https://barcindia7.my.salesforce-sites.com")
                .addConverterFactory(GsonConverterFactory.create(gson))
                .client(client)
                .build();

        return retrofitSalesforce2;
    }
}
