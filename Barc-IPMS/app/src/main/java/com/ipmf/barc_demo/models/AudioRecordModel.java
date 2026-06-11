package com.ipmf.barc_demo.models;

public class AudioRecordModel {

    private String local_id;
    private String survey_id;
    private String cluster_id;
    private String survey_status;
    private String audio_file_path;
    private String capture_time;
    private String status;
    private String created_at;
    private String flag;
    private String state_code;
    private String appliction_type;

    public String getAppliction_type() {
        return appliction_type;
    }

    public void setAppliction_type(String appliction_type) {
        this.appliction_type = appliction_type;
    }

    public String getState_code() {
        return state_code;
    }

    public void setState_code(String state_code) {
        this.state_code = state_code;
    }

    public String getLocal_id() {
        return local_id;
    }

    public void setLocal_id(String local_id) {
        this.local_id = local_id;
    }

    public String getSurvey_id() {
        return survey_id;
    }

    public void setSurvey_id(String survey_id) {
        this.survey_id = survey_id;
    }

    public String getCluster_id() {
        return cluster_id;
    }

    public void setCluster_id(String cluster_id) {
        this.cluster_id = cluster_id;
    }

    public String getSurvey_status() {
        return survey_status;
    }

    public void setSurvey_status(String survey_status) {
        this.survey_status = survey_status;
    }

    public String getAudio_file_path() {
        return audio_file_path;
    }

    public void setAudio_file_path(String audio_file_path) {
        this.audio_file_path = audio_file_path;
    }

    public String getCapture_time() {
        return capture_time;
    }

    public void setCapture_time(String capture_time) {
        this.capture_time = capture_time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreated_at() {
        return created_at;
    }

    public void setCreated_at(String created_at) {
        this.created_at = created_at;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    private static final String TABLE_NAME="survey_audio" ;

    public static final String COLUMN_LOCAL_ID="local_id";
    public static final String COLUMN_ID="survey_id";
    public static final String COLUMN_CLUSTER_NO="cluster_id";
    public static final String COLUMN_survey_status="survey_status";
    public static final String COLUMN_audio_file_path="audio_file_path";
    public static final String COLUMN_capture_time="capture_time";
    public static final String COLUMN_status="status";
    public static final String COLUMN_state_code="state_code";
    public static final String COLUMN_appliction_type="appliction_type";
    public static final String COLUMN_created_at="created_at";
    public static final String COLUMN_flag="flag";


    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ID + " INTEGER ,"
                    + COLUMN_CLUSTER_NO + " TEXT ,"
                    + COLUMN_survey_status + " TEXT ,"
                    + COLUMN_audio_file_path + " TEXT ,"
                    + COLUMN_capture_time + " TEXT ,"
                    + COLUMN_status + " TEXT ,"
                    + COLUMN_state_code + " TEXT ,"
                    + COLUMN_appliction_type + " TEXT ,"
                    + COLUMN_created_at + " TEXT ,"
                    + COLUMN_flag + " TEXT "
                    + ")";



}
