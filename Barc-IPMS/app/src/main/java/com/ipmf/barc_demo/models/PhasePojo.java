package com.ipmf.barc_demo.models;

public class PhasePojo {

    private int phase_id;
    private String phase_name;

    public int getPhase_id() {
        return phase_id;
    }

    public void setPhase_id(int phase_id) {
        this.phase_id = phase_id;
    }

    public String getPhase_name() {
        return phase_name;
    }

    public void setPhase_name(String phase_name) {
        this.phase_name = phase_name;
    }

    public static final String TABLE_NAME = "phase";
    public static final String COLUMN_LOCAL_ID = "local_id";
    public static final String COLUMN_PHASE_ID = "phase_id";
    public static final String COLUMN_PHASE_NAME = "phase_name";
    public static final String COLUMN_FLAG = "flag";

    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_PHASE_ID + " TEXT,"
                    + COLUMN_PHASE_NAME + " TEXT,"
                    + COLUMN_FLAG + " TEXT"
                    + ")";

}
