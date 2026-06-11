/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.sqlite_db;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_id;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.ipmf.barc_demo.activities.MainMenu;
import com.ipmf.barc_demo.login.DataDownloadInput;
import com.ipmf.barc_demo.models.AudioRecordModel;
import com.ipmf.barc_demo.models.BlockQuestionsModel;
import com.ipmf.barc_demo.models.BlockSurveyDataModel;
import com.ipmf.barc_demo.models.ClusterModel;
import com.ipmf.barc_demo.models.NccsMatrixModel;
import com.ipmf.barc_demo.models.PhasePojo;
import com.ipmf.barc_demo.models.SkipPojo;
import com.ipmf.barc_demo.models.SurveyModel;
import com.ipmf.barc_demo.utils.FinalVars;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SqliteHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "barc.db";
    private static final int DATABASE_VERSION = 11;
    private static final String TAG = "SqLiteHelper";
    String DB_PATH_SUFFIX = "/databases/";
    int version;
    Context ctx;

    SharedPrefHelper sharedPrefHelper;

    public SqliteHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        ctx = context;
        sharedPrefHelper = new SharedPrefHelper(context);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SurveyModel.CREATE_TABLE);
        db.execSQL(ClusterModel.CREATE_TABLE);
        db.execSQL(DataDownloadInput.CREATE_TABLE);
        db.execSQL(NccsMatrixModel.CREATE_TABLE);
        db.execSQL(SkipPojo.CREATE_TABLE);
        db.execSQL(PhasePojo.CREATE_TABLE);
        db.execSQL(AudioRecordModel.CREATE_TABLE);
        db.execSQL(BlockQuestionsModel.CREATE_TABLE);
        db.execSQL(BlockSurveyDataModel.CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d(TAG, "onUpgrade() from Version" + oldVersion + " to " + newVersion);
//        if(oldVersion<2){
//            db.execSQL("ALTER TABLE cluster ADD current_city_name TEXT DEFAULT ''");
//        }
//        if(oldVersion<3){
//            db.execSQL("ALTER TABLE cluster ADD nccs_classification TEXT DEFAULT ''");
//            db.execSQL("ALTER TABLE cluster ADD current_city_name TEXT DEFAULT ''");
////            db.execSQL("ALTER TABLE cluster ADD tot_terminated INTEGER DEFAULT 0");
//        }
//        if(oldVersion<4){
//            db.execSQL("ALTER TABLE survey ADD is_audio_sync INTEGER DEFAULT 0");
//        }
//        if (oldVersion<10){
//            db.execSQL(PhasePojo.CREATE_TABLE);
//        }
//        if (oldVersion<11){
//            db.execSQL("ALTER TABLE cluster ADD phase_name TEXT DEFAULT ''");
//        }
    }

    public SQLiteDatabase openDataBase() throws SQLException {
        Log.e("version", "outside" + version);

        File dbFile = ctx.getDatabasePath(DATABASE_NAME);
        //  checkDbVersion(dbFile);
        return SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.NO_LOCALIZED_COLLATORS | SQLiteDatabase.CREATE_IF_NECESSARY);
    }
    public void getDBVersion() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            int version =db.getVersion();
            Log.e("DB Version","version"+version);
            ;        } catch (Exception e) {
            e.printStackTrace();
            Log.e("DB Version Exception","version"+e.getMessage());
            db.close();
        }
    }

    public void dropTable(String tablename) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.execSQL("DELETE FROM'" + tablename + "'");
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }

    public void saveSurveyDataInTable(JSONObject jsonObject, String survey_id) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();

                values.put("survey_id", survey_id);
                values.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                values.put("audio_recording", sharedPrefHelper.getString("AudioSavePathInDevice", ""));
                values.put("survey_data", String.valueOf(jsonObject));
                values.put("state", "2");
                values.put("district", "1");
                values.put("city", "4");
                values.put("town", "3");
                values.put("user_id", Encrypted_User_id);
                values.put("date_time", sharedPrefHelper.getString("dateTime", ""));
                values.put("household_name", sharedPrefHelper.getString("interviewer_name", ""));
                values.put("address", "");
                values.put("address_type", sharedPrefHelper.getString("address_type", ""));
                values.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                values.put("flag", "0");

                values.put("status", "0");

                db.insert("survey", null, values);
                db.close(); // closing database connection
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }

    public void saveSurveyDataInTable2(JSONObject jsonObject, String survey_id, String surveyStartTime, String survey_end_time, String timeTaken) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();

                values.put("survey_id", survey_id);
                values.put("cluster_no", sharedPrefHelper.getString("cluster_no", ""));
                values.put("audio_recording", sharedPrefHelper.getString("AudioSavePathInDevice", ""));
                values.put("survey_data", String.valueOf(jsonObject));
                values.put("state", "2");
                values.put("district", "1");
                values.put("city", "4");
                values.put("town", "3");
                values.put("user_id", Encrypted_User_id);
                values.put("date_time", sharedPrefHelper.getString("dateTime", ""));
                values.put("household_name", sharedPrefHelper.getString("interviewer_name", ""));
                values.put("address", "");
                values.put("address_type", sharedPrefHelper.getString("address_type", ""));
                values.put("reason_of_change", sharedPrefHelper.getString("reason_of_change", ""));
                values.put("flag", "0");
                values.put("survey_start_time", surveyStartTime);
                values.put("survey_end_time", survey_end_time);
                values.put("survey_time_diff", timeTaken);

                values.put("status", "0");

                db.insert("survey", null, values);
                db.close(); // closing database connection
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }



    public HashMap<String, Integer> getCity() {
        HashMap<String, Integer> city = new HashMap<>();
        DataDownloadInput dataDownloadInput;
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        try {
            if (sqLiteDatabase != null && sqLiteDatabase.isOpen() && !sqLiteDatabase.isReadOnly()) {
                //String query = "Select  partner_id,partner_name from partner";
                String query = "Select sub_district_id,sub_district_name from sub_districts order by sub_district_name asc";
                Cursor cursor = sqLiteDatabase.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        dataDownloadInput = new DataDownloadInput();
                        dataDownloadInput.setCity_name(cursor.getString(cursor.getColumnIndex("sub_district_name")));
                        dataDownloadInput.setCity_code(cursor.getInt(cursor.getColumnIndex("sub_district_id")));
                        cursor.moveToNext();
                        city.put(dataDownloadInput.getCity_name().trim(), dataDownloadInput.getCity_code());
                    }

                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            sqLiteDatabase.close();
        }
        return city;
    }

    public boolean getNCCMatrix(String education_id,String durables_id,String NCC_catagory) {
        boolean status=false;
        String[]  arraydurables = durables_id.split(",");
        int durableLength=arraydurables.length;
        int nccs_education_id=getNCCSEducationID(education_id);
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select nccs_category from nccs_matrix where nccs_education_id="+nccs_education_id+" AND durables_id in("+durableLength+")";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        String st_nccs_category=cursor.getString(cursor.getColumnIndex("nccs_category"));
                        if(NCC_catagory.equals(st_nccs_category)){
                            status=true;
                        }
                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return status;
    }

    public void saveBlockQuestionsData(String questionId, String questionText, String questionLang, String questionOptions) {
        long last_id=0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();

                values.put("lang_id", questionLang);
                values.put("question_id", questionId);
                values.put("question_text", questionText);
                values.put("question_options", questionOptions);

                last_id = db.insert("block_question", null, values);
                db.close(); // closing database connection
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }

    public String getNCCMatrix2(String education_id,String durables_id) {
        //boolean status=false;
        String status="";
        String[]  arraydurables = durables_id.split(",");
        int durableLength=arraydurables.length;
        int nccs_education_id=getNCCSEducationID(education_id);
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select nccs_category from nccs_matrix where nccs_education_id="+nccs_education_id+" AND durables_id in("+durableLength+")";
                //String query = "Select nccs_category from nccs_matrix where durables_id in("+durableLength+")";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        status=cursor.getString(cursor.getColumnIndex("nccs_category"));
                        /*if(NCC_catagory.equals(st_nccs_category)){
                            status=true;
                        }*/
                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return status;
    }

    public int getNCCSEducationID(String education_id) {
        int nccs_education_id=0;
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select nccs_education_id from nccs_matrix where education_id="+education_id+" limit 0,1";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        nccs_education_id=Integer.parseInt(cursor.getString(cursor.getColumnIndex("nccs_education_id")));
                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return nccs_education_id;
    }

    public ArrayList<Integer> getCategoryCount() {
        ArrayList<Integer> categoryCount = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT " +
                "SUM(CASE WHEN reason_category = 'Eligible' THEN 1 ELSE 0 END) AS eligible_count, " +
                "SUM(CASE WHEN reason_category = 'Ineligible' THEN 1 ELSE 0 END) AS ineligible_count " +
                "FROM survey " +
                "WHERE status IN (2, 3);";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                @SuppressLint("Range") int eligibleCount = cursor.getInt(cursor.getColumnIndex("eligible_count"));
                @SuppressLint("Range") int ineligibleCount = cursor.getInt(cursor.getColumnIndex("ineligible_count"));

                categoryCount.add(eligibleCount);
                categoryCount.add(ineligibleCount);
                Log.d("CategoryCount", "Eligible Count: " + eligibleCount);
                Log.d("CategoryCount", "Ineligible Count: " + ineligibleCount);
            }
            cursor.close();
        }
        return categoryCount;
    }

    public String getLastAddress() {
        SQLiteDatabase db = this.getReadableDatabase();
        String surveyJSON="";
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select survey_address from survey where status = 1 order by id desc limit 1";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyJSON=cursor.getString(cursor.getColumnIndex("survey_address"));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return surveyJSON;
    }

    @SuppressLint("Range")
    public ArrayList<SurveyModel> getSurveyList() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<SurveyModel> arrayList = new ArrayList<>();
        String cluster_no= sharedPrefHelper.getString("cluster_no", "");
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select survey_id,household_name,status,cluster_no,date_time,survey_start_time,survey_end_time,survey_time_diff,survey_address from survey where cluster_no='"+cluster_no+"'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        SurveyModel surveyModel = new SurveyModel();
                        surveyModel.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));
                        surveyModel.setHousehold_name(cursor.getString(cursor.getColumnIndex("household_name")));
                        surveyModel.setStatus(cursor.getString(cursor.getColumnIndex("status")));
                        surveyModel.setCluster_no(cursor.getString(cursor.getColumnIndex("cluster_no")));
                        surveyModel.setDate_time(cursor.getString(cursor.getColumnIndex("date_time")));
                        surveyModel.setSurvey_start_time(cursor.getString(cursor.getColumnIndex("survey_start_time")));
                        surveyModel.setSurvey_end_time(cursor.getString(cursor.getColumnIndex("survey_end_time")));
                        surveyModel.setSurvey_time_diff(cursor.getString(cursor.getColumnIndex("survey_time_diff")));
                        surveyModel.setSurvey_address(cursor.getString(cursor.getColumnIndex("survey_address")));

                        cursor.moveToNext();
                        arrayList.add(surveyModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    @SuppressLint("Range")
    public ArrayList<ClusterModel> getClusterList() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<ClusterModel> arrayList = new ArrayList<>();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select * from cluster";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        ClusterModel clusterModel = new ClusterModel();
                        clusterModel.setCluster_no(cursor.getString(cursor.getColumnIndex("cluster_no")));
                        clusterModel.setCensus_State_Code(cursor.getString(cursor.getColumnIndex("Census_State_Code")));
                        clusterModel.setState_Name(cursor.getString(cursor.getColumnIndex("State_Name")));
                        clusterModel.setTown_Village_Class(cursor.getString(cursor.getColumnIndex("Town_Village_Class")));
                        clusterModel.setCensus_District_Code(cursor.getString(cursor.getColumnIndex("Census_District_Code")));
                        clusterModel.setCensus_District_Name(cursor.getString(cursor.getColumnIndex("Census_District_Name")));
                        clusterModel.setCensus_Village_Town_Code(cursor.getString(cursor.getColumnIndex("Census_Village_Town_Code")));
                        clusterModel.setCensus_Village_Town_Name(cursor.getString(cursor.getColumnIndex("Census_Village_Town_Name")));
                        clusterModel.setUA_Component(cursor.getString(cursor.getColumnIndex("UA_Component")));
                        clusterModel.setUA_Component_code(cursor.getString(cursor.getColumnIndex("UA_Component_code")));
                        clusterModel.setBARC_Town_Code(cursor.getString(cursor.getColumnIndex("BARC_Town_Code")));
                        clusterModel.setOriginal_Town_Village(cursor.getString(cursor.getColumnIndex("Original_Town_Village")));
                        clusterModel.setOriginal_Town_Village_Code(cursor.getString(cursor.getColumnIndex("Original_Town_Village_Code")));
                        clusterModel.setSampling_town_class(cursor.getString(cursor.getColumnIndex("Sampling_town_class")));
                        clusterModel.setSP_No(cursor.getString(cursor.getColumnIndex("SP_No")));
                        clusterModel.setAfter_10_Voter_Address(cursor.getString(cursor.getColumnIndex("After_10_Voter_Address")));
                        clusterModel.setOriginal_address(cursor.getString(cursor.getColumnIndex("Original_address")));
                        clusterModel.setPrevious_10_Voter_Address(cursor.getString(cursor.getColumnIndex("Previous_10_Voter_Address")));
                        clusterModel.setPincode(cursor.getString(cursor.getColumnIndex("Pincode")));
                        clusterModel.setOperator_Agency(cursor.getString(cursor.getColumnIndex("Operator_Agency")));
                        clusterModel.setLock_status(cursor.getString(cursor.getColumnIndex("lock_status")));
                        clusterModel.setBI_Weighting_town_class(cursor.getString(cursor.getColumnIndex("BI_Weighting_town_class")));
                        clusterModel.setUser_id(cursor.getString(cursor.getColumnIndex("user_id")));
                        clusterModel.setNCCCatagory(cursor.getString(cursor.getColumnIndex("nccs_category")));
                        clusterModel.setsample_size(cursor.getString(cursor.getColumnIndex("sample_size")));
                        clusterModel.setEP_address(cursor.getString(cursor.getColumnIndex("EP_address")));
                        clusterModel.setSupplementary_status(cursor.getString(cursor.getColumnIndex("supplementary_status")));
                        clusterModel.setStatus_Type(cursor.getString(cursor.getColumnIndex("Status_Type")));
                        clusterModel.setPhase_name(cursor.getString(cursor.getColumnIndex("phase_name")));
                        clusterModel.setLandmark(cursor.getString(cursor.getColumnIndex("landmark")));

                        clusterModel.setName(cursor.getString(cursor.getColumnIndex("name")));
                        clusterModel.setEmail(cursor.getString(cursor.getColumnIndex("email")));
                        clusterModel.setAge(cursor.getString(cursor.getColumnIndex("age")));
                        clusterModel.setGender(cursor.getString(cursor.getColumnIndex("gender")));
                        clusterModel.setPincode2(cursor.getString(cursor.getColumnIndex("pincode")));
                        clusterModel.setPhone_number(cursor.getString(cursor.getColumnIndex("phone_number")));
                        clusterModel.setHow_many_bedroom_h(cursor.getString(cursor.getColumnIndex("how_many_bedroom_h")));
                        clusterModel.setPurchase_price_car(cursor.getString(cursor.getColumnIndex("purchase_price_car")));
                        clusterModel.setTelevision_tv(cursor.getString(cursor.getColumnIndex("television_tv")));
                        clusterModel.setRefrigerator(cursor.getString(cursor.getColumnIndex("refrigerator")));
                        clusterModel.setWashing_machine(cursor.getString(cursor.getColumnIndex("washing_machine")));
                        clusterModel.setAir_conditioner(cursor.getString(cursor.getColumnIndex("air_conditioner")));
                        clusterModel.setMicrowave_oven(cursor.getString(cursor.getColumnIndex("microwave_oven")));
                        clusterModel.setLaptop_desktop_t(cursor.getString(cursor.getColumnIndex("laptop_desktop_t")));
                        clusterModel.setMobile_phone(cursor.getString(cursor.getColumnIndex("mobile_phone")));
                        clusterModel.setElectric_fan(cursor.getString(cursor.getColumnIndex("electric_fan")));
                        clusterModel.setHow_many_tv_set(cursor.getString(cursor.getColumnIndex("how_many_tv_set")));
                        clusterModel.setMsor(cursor.getString(cursor.getColumnIndex("msor")));
                        clusterModel.setHousehold_is_located(cursor.getString(cursor.getColumnIndex("household_is_located")));

                        cursor.moveToNext();
                        arrayList.add(clusterModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    public int getTotallockrd() {
        int sum = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT count(lock_status) as total from cluster where lock_status = 1", null);
        if (cursor.moveToFirst())
            sum = cursor.getInt(cursor.getColumnIndex("total"));
        return sum;
    }

    public int getTotalsurvey() {
        int sum = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "select count(id) from survey";
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor.moveToFirst())

            sum = cursor.getInt(cursor.getColumnIndex("count(id)"));
        return sum;
    }
    public int getTotalsurveyhousehold(int type) {
        int sum = 0;
        String search="";
        if(type!=0){
            String cluster_no= sharedPrefHelper.getString("cluster_no", "");
            search=" where cluster_no='"+cluster_no+"'";
        }
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "select count(household_name) from survey"+search+"";
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor.moveToFirst())

            sum = cursor.getInt(cursor.getColumnIndex("count(household_name)"));
        return sum;
    }



    public int getChartValue(int status,int type) {
        int sum = 0;
        String search="";
        if(type!=0){
            String cluster_no= sharedPrefHelper.getString("cluster_no", "");
            search=" AND cluster_no='"+cluster_no+"'";
        }
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "select count(status) from survey where status ='" + status + "'"+search+"";
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor.moveToFirst())

            sum = cursor.getInt(cursor.getColumnIndex("count(status)"));
        return sum;
    }
    public int getTotalchart4(int status,int type) {
        int sum = 0;
        String search="";
        if(type!=0){
            String cluster_no= sharedPrefHelper.getString("cluster_no", "");
            search=" AND cluster_no='"+cluster_no+"'";
        }
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "select count(status) from survey where status ='" + status + "'"+search+"";
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor.moveToFirst())
            sum = cursor.getInt(cursor.getColumnIndex("count(status)"));
        return sum;
    }

    public int getTotalchartInprogress(int type) {
        String search="";
        if(type!=0){
            String cluster_no= sharedPrefHelper.getString("cluster_no", "");
            search=" AND cluster_no='"+cluster_no+"'";
        }
        int sum = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT count(status) as total from survey where status IN (2,0) "+search, null);
        if (cursor.moveToFirst())
            sum = cursor.getInt(cursor.getColumnIndex("total"));
        return sum;
    }

    /*public void updateSkipCount(String table,int count, String whr, String survey_id){
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("skip_count", count);

                db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }*/

    public void updateSkipCount2(String table,int count, String whr, String clu, String skipped_reason){
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("last_survey_skip", count);
                values.put("skipped_reason", skipped_reason);

                db.update(table, values, whr + " = '" + clu + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }

    public long updateSurveyDataInTable(String table, String whr, String survey_id, JSONObject jsonObject) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("survey_data", String.valueOf(jsonObject));

                inserted_id = db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }


    public long updateSurveyDataInTable2(String table, String whr, String survey_id, JSONObject jsonObject, String start_time, String end_time, String time_diff, String reasonCategory, String address) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("survey_data", String.valueOf(jsonObject));
                values.put("survey_start_time", start_time);
                values.put("survey_end_time", end_time);
                values.put("survey_time_diff", time_diff);
                values.put("reason_category", reasonCategory);
                values.put("survey_address", address);

                inserted_id = db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public long updateGroupDataInTable(String table, String whr, String survey_id) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("tv_data", "");
                values.put("family_data", "");

                inserted_id = db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public long updateFamilyDataInTable(String table, String whr, String survey_id, JSONObject jsonObject) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("family_data", String.valueOf(jsonObject));

                inserted_id = db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }
    public long updateTVDataInTable(String table, String whr, String survey_id, JSONObject jsonObject) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("tv_data", String.valueOf(jsonObject));

                inserted_id = db.update(table, values, whr + " = '" + survey_id + "'", null);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }




    public ArrayList<String> getClusterID() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> arrayList = new ArrayList<>();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select cluster_no from cluster";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();

                    while (!cursor.isAfterLast()) {
//                        PhcPojo phcPojo = new PhcPojo();
                        String name = cursor.getString(cursor.getColumnIndex("cluster_no"));

                        cursor.moveToNext();
                        arrayList.add(name);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {


            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }



    public String getSurveyData(String survey_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String surveyJSON="";
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select survey_data from survey where survey_id='"+survey_id+"' and flag=1 and status IN(2,0)";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyJSON=cursor.getString(cursor.getColumnIndex("survey_data"));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return surveyJSON;
    }
    public String getSurveyFamilyData(String survey_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String surveyJSON="";
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select family_data from survey where survey_id='"+survey_id+"' and flag=1 and status IN(2,0)";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyJSON=cursor.getString(cursor.getColumnIndex("family_data"));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return surveyJSON;
    }
    public String getSurveyTvData(String survey_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String surveyJSON="";
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select tv_data from survey where survey_id='"+survey_id+"' and flag=1 and status IN(2,0)";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyJSON=cursor.getString(cursor.getColumnIndex("tv_data"));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return surveyJSON;
    }

    public void saveMasterTable(ContentValues contentValues, String table_name) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            long rowId = db.insert(table_name, null, contentValues);

            if (rowId == -1) {
                Log.e("DB_ERROR", "Insert failed for table: " + table_name);
            } else {
                Log.d("DB_SUCCESS", "Insert success, rowId: " + rowId);
            }
        } catch (Exception e) {
            Log.e("DB_EXCEPTION", "Error inserting into " + table_name + ": " + e.getMessage(), e);
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }


    public long updateServerId(String table, String survey_id, int surveyID) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("id", surveyID);

                inserted_id = db.update(table, values, "survey_id" + " = '" + survey_id + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }
    public long updateSyncAudio(String table, String survey_id, int isAudioSync) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("is_audio_sync", isAudioSync);

                inserted_id = db.update(table, values, "survey_id" + " = '" + survey_id + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }
    public long updateStatus(String table, String survey_id, int surveyID) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("status", surveyID);

                inserted_id = db.update(table, values, "survey_id" + " = '" + survey_id + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public long updateAudioFileInTable(String table, String survey_id, String audio_file) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("audio_recording", audio_file);

                inserted_id = db.update(table, values, "survey_id" + " = '" + survey_id + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public long updateLocalFlag(String screenType, String table, String survey_id, int flag) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("flag", flag);
                if (screenType.equals("household_survey"))
                    values.put("status", 1);
                else if (screenType.equals("terminate"))
                    values.put("status", 3);
                else if (screenType.equals("halt"))
                    values.put("status", 2);
                else if (screenType.equals("partial"))
                    values.put("status", 0);

                inserted_id = db.update(table, values, "survey_id" + " = '" + survey_id + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public ArrayList<SurveyModel> getAllSurveyDataFromTableToSync() {
        ArrayList<SurveyModel> arrayList = new ArrayList<>();
        SurveyModel surveyModel;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select survey_id, survey_data, audio_recording,status from survey where flag=0 and status in (1,3)";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyModel=new SurveyModel();
                        surveyModel.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));
                        surveyModel.setSurvey_data(cursor.getString(cursor.getColumnIndex("survey_data")));
                        surveyModel.setAudio_recording(cursor.getString(cursor.getColumnIndex("audio_recording")));
                        surveyModel.setStatus(cursor.getString(cursor.getColumnIndex("status")));

                        cursor.moveToNext();
                        arrayList.add(surveyModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }
    public String getFamilyDataFromTable(String survey_id) {
        String family_data = null;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select family_data from survey where survey_id= '" + survey_id + "'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        family_data = cursor.getString(cursor.getColumnIndex("family_data"));
                        cursor.moveToNext();

                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return family_data;
    }
    public String getTVDataFromTable(String survey_id) {
        String tv_data = "";
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select tv_data from survey where survey_id= '" + survey_id + "'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        tv_data = cursor.getString(cursor.getColumnIndex("tv_data"));
                        cursor.moveToNext();

                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return tv_data;
    }
    public int getClusterSampleSizeFromTable(String cluster_no) {
        int sampleSize = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select sample_size from cluster where cluster_no= '" + cluster_no + "'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        sampleSize = cursor.getInt(cursor.getColumnIndex("sample_size"));
                        cursor.moveToNext();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return sampleSize;
    }
    public int getClusterCompletedFromTable(String cluster_no,String coloumn_name) {
        int sampleSize = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select "+coloumn_name+" from cluster where cluster_no= '" + cluster_no + "'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        sampleSize = cursor.getInt(cursor.getColumnIndex(coloumn_name));
                        cursor.moveToNext();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return sampleSize;
    }
    public long updateClusterTable(String cluster_no) {
        int totalSurveyForCluster=sharedPrefHelper.getInt("totalSurvey",0);
        totalSurveyForCluster=totalSurveyForCluster+1;

        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("completed_record", totalSurveyForCluster);
                inserted_id = db.update("cluster", values, "cluster_no = '" + cluster_no + "'", null);
                sharedPrefHelper.setInt("totalSurvey",totalSurveyForCluster);
                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }
    public int getTotalSurveyForCluster(String cluster_no) {
        int sum = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        String countQuery = "select count(cluster_no) from survey where cluster_no ='" + cluster_no + "' and status IN(1,0)";
        Cursor cursor = db.rawQuery(countQuery, null);
        if (cursor.moveToFirst())
            sum = cursor.getInt(cursor.getColumnIndex("count(cluster_no)"));
        return sum;
    }
    public String getSurveyIDFromTable(String survey_id) {
        String surveyID = "";
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select survey_id from survey where survey_id= '" + survey_id + "'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyID = cursor.getString(cursor.getColumnIndex("survey_id"));
                        cursor.moveToNext();

                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return surveyID;
    }

    public ArrayList<SurveyModel> getAudioList() {
        ArrayList<SurveyModel> arrayList = new ArrayList<>();
        SurveyModel surveyModel;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select id, survey_id, audio_recording, flag from survey where flag=1 and is_audio_sync=0";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyModel=new SurveyModel();
                        surveyModel.setId(cursor.getString(cursor.getColumnIndex("id")));
                        surveyModel.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));
                        surveyModel.setAudio_recording(cursor.getString(cursor.getColumnIndex("audio_recording")));
                        surveyModel.setFlag(cursor.getString(cursor.getColumnIndex("flag")));

                        cursor.moveToNext();
                        arrayList.add(surveyModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    public ArrayList<AudioRecordModel> getAudioList2() {
        ArrayList<AudioRecordModel> arrayList = new ArrayList<>();
        AudioRecordModel surveyModel;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select local_id, survey_id, cluster_id, survey_status, audio_file_path, capture_time, appliction_type, state_code from survey_audio where flag=0";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        surveyModel=new AudioRecordModel();
                        surveyModel.setLocal_id(cursor.getString(cursor.getColumnIndex("local_id")));
                        surveyModel.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));
                        surveyModel.setCluster_id(cursor.getString(cursor.getColumnIndex("cluster_id")));
                        surveyModel.setSurvey_status(cursor.getString(cursor.getColumnIndex("survey_status")));
                        surveyModel.setAudio_file_path(cursor.getString(cursor.getColumnIndex("audio_file_path")));
                        surveyModel.setCapture_time(cursor.getString(cursor.getColumnIndex("capture_time")));
                        surveyModel.setState_code(cursor.getString(cursor.getColumnIndex("state_code")));
                        surveyModel.setAppliction_type(cursor.getString(cursor.getColumnIndex("appliction_type")));

                        cursor.moveToNext();
                        arrayList.add(surveyModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    public static File getDBFile(MainMenu activitySettings) {
        File dbFile = activitySettings.getDatabasePath(FinalVars.DATABASE_FILE_NAME);
        return dbFile;
    }

    public int getSkipCount(String clu) {
        SQLiteDatabase db = this.getReadableDatabase();
        int skipCount=0;
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select last_survey_skip from cluster where cluster_no='"+clu+"'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        skipCount= Integer.parseInt(cursor.getString(cursor.getColumnIndex("last_survey_skip")));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return skipCount;
    }

    public long saveSkipDataInTable(SkipPojo skipPojo) {
        long last_id=0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();

                values.put("user_id", skipPojo.getUser_id());
                values.put("cluster_name", skipPojo.getCluster_name());
                values.put("town_type", skipPojo.getTown_type());
                values.put("skipped_reason", skipPojo.getSkipped_reason());
                values.put("other_reason", skipPojo.getOther_reason());
                values.put("lattitude", skipPojo.getLattitude());
                values.put("longitude", skipPojo.getLongitude());
                values.put("skipped_at", skipPojo.getSkipped_at());
                values.put("survey_id", skipPojo.getSurvey_id());
                values.put("skip_status", skipPojo.getSkip_status());
                values.put("flag", "0");

                last_id = db.insert("skip", null, values);
                db.close(); // closing database connection
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return last_id;
    }

    public long updateFlag( String table,String whr) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("flag","1");
                inserted_id = db.update(table, values, whr, null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    public ArrayList<SkipPojo> getAllSkipData() {
        ArrayList<SkipPojo> arrayList = new ArrayList<>();
        SkipPojo skipPojo;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select * from skip where flag=0";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        skipPojo=new SkipPojo();
                        skipPojo.setLocal_id(cursor.getString(cursor.getColumnIndex("local_id")));
                        skipPojo.setUser_id(cursor.getString(cursor.getColumnIndex("user_id")));
                        skipPojo.setCluster_name(cursor.getString(cursor.getColumnIndex("cluster_name")));
                        skipPojo.setTown_type(cursor.getString(cursor.getColumnIndex("town_type")));
                        skipPojo.setSkipped_reason(cursor.getString(cursor.getColumnIndex("skipped_reason")));
                        skipPojo.setOther_reason(cursor.getString(cursor.getColumnIndex("other_reason")));
                        skipPojo.setLattitude(cursor.getString(cursor.getColumnIndex("lattitude")));
                        skipPojo.setLongitude(cursor.getString(cursor.getColumnIndex("longitude")));
                        skipPojo.setSkipped_at(cursor.getString(cursor.getColumnIndex("skipped_at")));
                        skipPojo.setSkip_status(cursor.getString(cursor.getColumnIndex("skip_status")));
                        skipPojo.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));

                        cursor.moveToNext();
                        arrayList.add(skipPojo);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    public String getSkipReason(String cluster_no) {
        SQLiteDatabase db = this.getReadableDatabase();
        String skipped_reason="";
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select skipped_reason from cluster where cluster_no='"+cluster_no+"'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        skipped_reason= (cursor.getString(cursor.getColumnIndex("skipped_reason")));

                        cursor.moveToNext();
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return skipped_reason;
    }

    @SuppressLint("Range")
    public ArrayList<String> getPhase2() {
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<String> arrayList = new ArrayList<>();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "Select phase_id,phase_name from phase order by phase_name asc";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        String name = cursor.getString(cursor.getColumnIndex("phase_name"));

                        cursor.moveToNext();
                        arrayList.add(name);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }


    public void insertAudioFileInTable(String survey_id, String questionAudioSavePathInDevice, String clusterNo, String survey_status, String surveyStartTime, String state_id, String appliction_type) {

        long last_id=0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();

                values.put("survey_id", survey_id);
                values.put("cluster_id", clusterNo);
                values.put("survey_status", survey_status);
                values.put("audio_file_path", questionAudioSavePathInDevice);
                values.put("capture_time", surveyStartTime);
                values.put("flag", "0");
                values.put("state_code", state_id);
                values.put("appliction_type", appliction_type);

                last_id = db.insert("survey_audio", null, values);
                db.close(); // closing database connection
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
    }

    public long updateAudioSyncFlag(String table, String localId) {
        long inserted_id = 0;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                ContentValues values = new ContentValues();
                values.put("flag", "1");

                inserted_id = db.update(table, values, "local_id" + " = '" + localId + "'", null);

                db.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return inserted_id;
    }

    @SuppressLint("Range")
    public ArrayList<BlockQuestionsModel> getBlockQuestion(int langId) {
//        langId = langId+1;
//        if (langId==11) {
//            langId=12;
//        }
        ArrayList<BlockQuestionsModel> arrayList = new ArrayList<>();
        BlockQuestionsModel blockQuestionsModel;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select * from block_question where lang_id='"+langId+"'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        blockQuestionsModel=new BlockQuestionsModel();
                        blockQuestionsModel.setQuestion_id(cursor.getString(cursor.getColumnIndex("question_id")));
                        blockQuestionsModel.setQuestion_text(cursor.getString(cursor.getColumnIndex("question_text")));
                        blockQuestionsModel.setLang_id(cursor.getString(cursor.getColumnIndex("lang_id")));
                        blockQuestionsModel.setQuestion_options(cursor.getString(cursor.getColumnIndex("question_options")));

                        cursor.moveToNext();
                        arrayList.add(blockQuestionsModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    @SuppressLint("Range")
    public ArrayList<BlockSurveyDataModel> getBlockData(String surveyId) {
        ArrayList<BlockSurveyDataModel> arrayList = new ArrayList<>();
        BlockSurveyDataModel blockSurveyDataModel;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            if (db != null && db.isOpen() && !db.isReadOnly()) {
                String query = "select * from block_survey_data where survey_id='"+surveyId+"'";
                Cursor cursor = db.rawQuery(query, null);
                if (cursor != null && cursor.getCount() > 0) {
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast()) {
                        blockSurveyDataModel=new BlockSurveyDataModel();
                        blockSurveyDataModel.setSurvey_id(cursor.getString(cursor.getColumnIndex("survey_id")));
                        blockSurveyDataModel.setCluster_id(cursor.getString(cursor.getColumnIndex("cluster_id")));
                        blockSurveyDataModel.setB2q1(cursor.getString(cursor.getColumnIndex("b2q1")));
                        blockSurveyDataModel.setB2q2(cursor.getString(cursor.getColumnIndex("b2q2")));
                        blockSurveyDataModel.setB2q3(cursor.getString(cursor.getColumnIndex("b2q3")));
                        blockSurveyDataModel.setB2q4(cursor.getString(cursor.getColumnIndex("b2q4")));
                        blockSurveyDataModel.setB2q5(cursor.getString(cursor.getColumnIndex("b2q5")));
                        blockSurveyDataModel.setB2q6(cursor.getString(cursor.getColumnIndex("b2q6")));
                        blockSurveyDataModel.setB2q7(cursor.getString(cursor.getColumnIndex("b2q7")));
                        blockSurveyDataModel.setB2q8(cursor.getString(cursor.getColumnIndex("b2q8")));
                        blockSurveyDataModel.setB2q9(cursor.getString(cursor.getColumnIndex("b2q9")));

                        cursor.moveToNext();
                        arrayList.add(blockSurveyDataModel);
                    }
                    db.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            db.close();
        }
        return arrayList;
    }

    public boolean insertOrUpdate(String surveyId, String clusterNo, List<String> b2list1, String b2A2, String b2A3, String b2A4, List<String> b2list5, String b2list6, String b2A7, List<String> b2list8, String b2A9) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("survey_id", surveyId);
        contentValues.put("cluster_id", clusterNo);
        contentValues.put("b2q1", b2list1.toString());
        contentValues.put("b2q2", b2A2);
        contentValues.put("b2q3", b2A3);
        contentValues.put("b2q4", b2A4);
        contentValues.put("b2q5", b2list5.toString());
        contentValues.put("b2q6", b2list6);
        contentValues.put("b2q7", b2A7);
        contentValues.put("b2q8", b2list8.toString());
        contentValues.put("b2q9", b2A9);

        // Check if the record already exists
        Cursor cursor = db.rawQuery("SELECT * FROM block_survey_data where survey_id = ?", new String[]{String.valueOf(surveyId)});
        boolean recordExists = cursor.getCount() > 0;
        cursor.close();

        try {
            if (recordExists) {
                // Update the existing record
                db.update("block_survey_data", contentValues, "survey_id" + " = ?", new String[]{String.valueOf(surveyId)});
            } else {
                // Insert a new record
                db.insert("block_survey_data", null, contentValues);
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }
}
