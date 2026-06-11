package com.ipmf.barc_demo.service;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.sqlite_db.SqliteHelper;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RecordingService extends Service {
    private MediaRecorder mediaRecorder;
    public static String QuestionAudioSavePathInDevice = null;
    CountDownTimer cTimer = null;
    public static AudioManager audioManager;
    SharedPrefHelper sharedPrefHelper;
    SqliteHelper sqliteHelper;
    private boolean isRecordingQuestion;

    @SuppressLint("ForegroundServiceType")
    @Override
    public void onCreate() {
        super.onCreate();
        sharedPrefHelper=new SharedPrefHelper(this);
        sqliteHelper=new SqliteHelper(this);
        startForeground(1, getNotification());
    }

    private Notification getNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel("RecordingChannel", "Recording Service", NotificationManager.IMPORTANCE_LOW);
            manager.createNotificationChannel(channel);

            return new Notification.Builder(this, "RecordingChannel")
                    .setContentTitle("Recording in Progress")
                    .setContentText("App recording your audio.")
                    .setSmallIcon(R.drawable.logo)
                    .build();
        } else {
            // For versions below Android Oreo
            return new Notification.Builder(this)
                    .setContentTitle("Recording in Progress")
                    .setContentText("App recording your audio.")
                    .setSmallIcon(R.drawable.logo)
                    .build();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startRecording();
        return START_STICKY;
    }
    private void startRecording() {

        mediaRecorder = new MediaRecorder();
        IntentFilter intentFilter = new IntentFilter(AudioManager.ACTION_SCO_AUDIO_STATE_UPDATED);
        registerReceiver(mBluetoothScoReceiver, intentFilter);
        audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        // Start Bluetooth SCO.
        audioManager.setMode(audioManager.MODE_NORMAL);
        audioManager.setBluetoothScoOn(true);
        audioManager.startBluetoothSco();
        // Stop Speaker.
        audioManager.setSpeakerphoneOn(false);
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
//            QuestionAudioSavePathInDevice = Environment.getExternalStorageDirectory().getAbsolutePath() + "/" +
//                    timeStamp + ".mp3";

        File storageDir = getApplication().getExternalFilesDir(Environment.DIRECTORY_MUSIC);
        QuestionAudioSavePathInDevice=storageDir.getAbsolutePath()+ "/" + timeStamp + ".mp3";

        Log.d("AddBGRecording",QuestionAudioSavePathInDevice);

        MediaRecorderReady();

        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecordingQuestion = true;
//            startTimer();
        } catch (IllegalStateException | IOException e) {
            // TODO Auto-generated catch block
            //Toast.makeText(context, "Recording Failed", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
            isRecordingQuestion = false;
        }

    }
    public void MediaRecorderReady() {
        mediaRecorder = new MediaRecorder();
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.DEFAULT);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        mediaRecorder.setAudioEncoder(MediaRecorder.OutputFormat.AMR_NB);
        mediaRecorder.setOutputFile(QuestionAudioSavePathInDevice);
    }
    private void startTimer() {
        // 2-Minutes Audio Recording Validation
        cTimer = new CountDownTimer(121000, 1000) {
            public void onTick(long millisUntilFinished) {
//                Toast.makeText(context, "Audio"+millisUntilFinished / 1000, Toast.LENGTH_LONG).show();

            }
            public void onFinish() {
//                Toast.makeText(context, "Completed", Toast.LENGTH_LONG).show();
//                cancelTimer();
//                stopRecordingQuestionAudio();
            }
        };
        cTimer.start();
    }
    private void cancelTimer() {
        if(cTimer!=null)
            cTimer.cancel();
    }

    private void stopRecordingQuestionAudio() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                //mediaRecorder.release();
                //mediaRecorder = null;
            } catch (Exception e) {
                // Add your handling here.
                e.printStackTrace();
            }
        }
//        sharedPrefHelper.setString("QuestionAudioSavePathInDeviceService", QuestionAudioSavePathInDevice);
//        questionAudioRecordingModel.setAudio_recording(QuestionAudioSavePathInDevice);
//        questionAudioRecordingModel.setSurvey_id(sharedPrefHelper.getString("SurveyIdRecording", ""));
//        questionAudioRecordingModel.setField_name(sharedPrefHelper.getString("FieldName", ""));
//        questionAudioRecordingModel.setSurvey_name_id(sharedPrefHelper.getString("survey_name_id", ""));
//        questionAudioRecordingModel.setSequence_id(sharedPrefHelper.getString("AlreadySequenceId" + sharedPrefHelper.getString("SurveyIdRecording", ""), ""));
//        sqliteHelper.saveQuestionAudio(questionAudioRecordingModel);
        stopForeground(true); // Remove the foreground notification
        stopSelf();
    }


    private BroadcastReceiver mBluetoothScoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int state = intent.getIntExtra(AudioManager.EXTRA_SCO_AUDIO_STATE, -1);
            System.out.println("ANDROID Audio SCO state: " + state);
            if (AudioManager.SCO_AUDIO_STATE_CONNECTED == state) {
                /*
                 * Now the connection has been established to the bluetooth device.
                 * Record audio or whatever (on another thread).With AudioRecord you can record with an object created like this:
                 * new AudioRecord(MediaRecorder.AudioSource.MIC, 8000, AudioFormat.CHANNEL_CONFIGURATION_MONO,
                 * AudioFormat.ENCODING_PCM_16BIT, audioBufferSize);
                 *
                 * After finishing, don't forget to unregister this receiver and
                 * to stop the bluetooth connection with am.stopBluetoothSco();
                 */
            } else {
            }
        }
    };


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaRecorder != null) {
//            cancelTimer();
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
        }
//        sharedPrefHelper.setString("QuestionAudioSavePathInDeviceService", QuestionAudioSavePathInDevice);
//        questionAudioRecordingModel.setAudio_recording(QuestionAudioSavePathInDevice);
//        questionAudioRecordingModel.setSurvey_id(sharedPrefHelper.getString("SurveyIdRecording", ""));
//        questionAudioRecordingModel.setField_name(sharedPrefHelper.getString("FieldName", ""));
//        questionAudioRecordingModel.setSurvey_name_id(sharedPrefHelper.getString("survey_name_id", ""));
//        questionAudioRecordingModel.setSequence_id(sharedPrefHelper.getString("AlreadySequenceId" + sharedPrefHelper.getString("SurveyIdRecording", ""), ""));
//        sqliteHelper.saveQuestionAudio(questionAudioRecordingModel);
        stopForeground(true); // Remove the foreground notification
        stopSelf();

    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    }

