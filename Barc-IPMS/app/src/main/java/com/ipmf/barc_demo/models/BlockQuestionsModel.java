package com.ipmf.barc_demo.models;

public class BlockQuestionsModel {
    private String local_id;
    private String lang_id;
    private String question_id;
    private String question_text;
    private String question_options;

    public String getLocal_id() {
        return local_id;
    }

    public void setLocal_id(String local_id) {
        this.local_id = local_id;
    }

    public String getLang_id() {
        return lang_id;
    }

    public void setLang_id(String lang_id) {
        this.lang_id = lang_id;
    }

    public String getQuestion_id() {
        return question_id;
    }

    public void setQuestion_id(String question_id) {
        this.question_id = question_id;
    }

    public String getQuestion_text() {
        return question_text;
    }

    public void setQuestion_text(String question_text) {
        this.question_text = question_text;
    }

    public String getQuestion_options() {
        return question_options;
    }

    public void setQuestion_options(String question_options) {
        this.question_options = question_options;
    }

    private static final String TABLE_NAME="block_question" ;

    public static final String COLUMN_LOCAL_ID="local_id";
    public static final String COLUMN_lang_id="lang_id";
    public static final String COLUMN_question_id="question_id";
    public static final String COLUMN_question_text="question_text";
    public static final String COLUMN_question_options="question_options";


    public static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + "("
                    + COLUMN_LOCAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_lang_id + " INTEGER ,"
                    + COLUMN_question_id + " TEXT ,"
                    + COLUMN_question_text + " TEXT ,"
                    + COLUMN_question_options + " TEXT "
                    + ")";

}
