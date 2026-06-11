package com.ipmf.barc_demo.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.models.BlockQuestionsModel;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;

import java.util.ArrayList;

public class QualifyingCriteriaActivity extends AppCompatActivity {

    ArrayList<BlockQuestionsModel> arrayList = new ArrayList<>();
    SqliteHelper sqliteHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qualifying_criteria);
        sqliteHelper = new SqliteHelper(getApplicationContext());

//        arrayList = sqliteHelper.getBlockQuestion();
    }
}