package com.ipmf.barc_demo.models;

public class SkipPojo {
    private String local_id;
    private String user_id;
    private String cluster_name;
    private String town_type;
    private String skipped_reason;
    private String other_reason;
    private String lattitude;
    private String longitude;
    private String skipped_at;
    private String flag;
    private String survey_id;
    private String skip_status;

    public String getSkip_status() {
        return skip_status;
    }

    public void setSkip_status(String skip_status) {
        this.skip_status = skip_status;
    }

    public String getSurvey_id() {
        return survey_id;
    }

    public void setSurvey_id(String survey_id) {
        this.survey_id = survey_id;
    }

    public String getLocal_id() {
        return local_id;
    }

    public void setLocal_id(String local_id) {
        this.local_id = local_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getCluster_name() {
        return cluster_name;
    }

    public void setCluster_name(String cluster_name) {
        this.cluster_name = cluster_name;
    }

    public String getTown_type() {
        return town_type;
    }

    public void setTown_type(String town_type) {
        this.town_type = town_type;
    }

    public String getSkipped_reason() {
        return skipped_reason;
    }

    public void setSkipped_reason(String skipped_reason) {
        this.skipped_reason = skipped_reason;
    }

    public String getOther_reason() {
        return other_reason;
    }

    public void setOther_reason(String other_reason) {
        this.other_reason = other_reason;
    }

    public String getLattitude() {
        return lattitude;
    }

    public void setLattitude(String lattitude) {
        this.lattitude = lattitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getSkipped_at() {
        return skipped_at;
    }

    public void setSkipped_at(String skipped_at) {
        this.skipped_at = skipped_at;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    private static final String TABLE_NAME="skip" ;

    public static final String COLUMN_LOCAL_ID="local_id";
    public static final String COLUMN_USER_ID="user_id";
    public static final String COLUMN_CLUSTER_NAME="cluster_name";
    public static final String COLUMN_town_type="town_type";
    public static final String COLUMN_skipped_reason="skipped_reason";
    public static final String COLUMN_other_reason="other_reason";
    public static final String COLUMN_survey_id="survey_id";
    public static final String COLUMN_skip_status="skip_status";
    public static final String COLUMN_lattitude="lattitude";
    public static final String COLUMN_longitude="longitude";
    public static final String COLUMN_skipped_at="skipped_at";
    public static final String COLUMN_flag="flag";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_USER_ID + " INTEGER ,"
                    + COLUMN_CLUSTER_NAME + " TEXT ,"
                    + COLUMN_town_type + " TEXT ,"
                    + COLUMN_skipped_reason+ " TEXT ,"
                    + COLUMN_other_reason + " TEXT ,"
                    + COLUMN_survey_id + " TEXT ,"
                    + COLUMN_skip_status + " TEXT ,"
                    + COLUMN_lattitude + " TEXT ,"
                    + COLUMN_longitude + " TEXT ,"
                    + COLUMN_skipped_at + " TEXT ,"
                    + COLUMN_flag + " TEXT "
                    + ")";
}
