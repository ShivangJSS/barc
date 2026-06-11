package com.ipmf.barc_demo.models;

public class BlockSurveyDataModel {

    private String local_id;
    private String survey_id;
    private String cluster_id;
    private String b2q1;
    private String b2q2;
    private String b2q3;
    private String b2q4;
    private String b2q5;
    private String b2q6;
    private String b2q7;
    private String b2q8;
    private String b2q9;

    public String getB2q9() {
        return b2q9;
    }

    public void setB2q9(String b2q9) {
        this.b2q9 = b2q9;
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

    public String getB2q1() {
        return b2q1;
    }

    public void setB2q1(String b2q1) {
        this.b2q1 = b2q1;
    }

    public String getB2q2() {
        return b2q2;
    }

    public void setB2q2(String b2q2) {
        this.b2q2 = b2q2;
    }

    public String getB2q3() {
        return b2q3;
    }

    public void setB2q3(String b2q3) {
        this.b2q3 = b2q3;
    }

    public String getB2q4() {
        return b2q4;
    }

    public void setB2q4(String b2q4) {
        this.b2q4 = b2q4;
    }

    public String getB2q5() {
        return b2q5;
    }

    public void setB2q5(String b2q5) {
        this.b2q5 = b2q5;
    }

    public String getB2q6() {
        return b2q6;
    }

    public void setB2q6(String b2q6) {
        this.b2q6 = b2q6;
    }

    public String getB2q7() {
        return b2q7;
    }

    public void setB2q7(String b2q7) {
        this.b2q7 = b2q7;
    }

    public String getB2q8() {
        return b2q8;
    }

    public void setB2q8(String b2q8) {
        this.b2q8 = b2q8;
    }

    private static final String TABLE_NAME="block_survey_data" ;

    public static final String COLUMN_LOCAL_ID="local_id";
    public static final String COLUMN_ID="survey_id";
    public static final String COLUMN_CLUSTER_NO="cluster_id";
    public static final String COLUMN_b2q1="b2q1";
    public static final String COLUMN_b2q2="b2q2";
    public static final String COLUMN_b2q3="b2q3";
    public static final String COLUMN_b2q4="b2q4";
    public static final String COLUMN_b2q5="b2q5";
    public static final String COLUMN_b2q6="b2q6";
    public static final String COLUMN_b2q7="b2q7";
    public static final String COLUMN_b2q8="b2q8";
    public static final String COLUMN_b2q9="b2q9";


    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_ID + " INTEGER ,"
                    + COLUMN_CLUSTER_NO + " TEXT ,"
                    + COLUMN_b2q1 + " TEXT ,"
                    + COLUMN_b2q2 + " TEXT ,"
                    + COLUMN_b2q3 + " TEXT ,"
                    + COLUMN_b2q4 + " TEXT ,"
                    + COLUMN_b2q5 + " TEXT ,"
                    + COLUMN_b2q6 + " TEXT ,"
                    + COLUMN_b2q7 + " TEXT ,"
                    + COLUMN_b2q8 + " TEXT ,"
                    + COLUMN_b2q9 + " TEXT "
                    + ")";
}
