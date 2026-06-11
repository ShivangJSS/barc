/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.adapters;

import static android.content.Context.WINDOW_SERVICE;

import static com.ipmf.barc_demo.activities.UpdateQuestions.Encrypted_User_name;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Display;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.interfaces.ClickListener;
import com.ipmf.barc_demo.models.SurveyModel;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import java.util.ArrayList;

import androidmads.library.qrgenearator.QRGContents;
import androidmads.library.qrgenearator.QRGEncoder;
import butterknife.BindView;
import butterknife.ButterKnife;

public class SurveyListAdapter extends RecyclerView.Adapter<SurveyListAdapter.ViewHolder> {
    private Context context;
    private ArrayList<SurveyModel> arrayList;
    ClickListener clickListener;
    Dialog qrDialog;
    SharedPrefHelper sharedPrefHelper;

    public SurveyListAdapter(Context context, ArrayList<SurveyModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
        sharedPrefHelper = new SharedPrefHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.survey_list_adapter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.tv_survey_id.setText(arrayList.get(position).getSurvey_id());
        holder.tv_hh_name.setText(arrayList.get(position).getCluster_no());

        //change status here
        if (arrayList.get(position).getStatus().equals("4")) {
            holder.btn_status.setText(context.getString(R.string.rejected));
            holder.btn_status.setBackgroundTintList(ColorStateList.valueOf(Color.LTGRAY));
        } else if (arrayList.get(position).getStatus().equals("1")){
            holder.btn_status.setText(context.getString(R.string.completed));
            holder.btn_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F9D58")));
        } else if (arrayList.get(position).getStatus().equals("2")) {
            holder.btn_status.setText(context.getString(R.string.halt));
            holder.btn_status.setBackgroundTintList(ColorStateList.valueOf(Color.YELLOW));
        } else if (arrayList.get(position).getStatus().equals("3")) {
            holder.btn_status.setText(context.getString(R.string.terminated));
            holder.btn_status.setBackgroundTintList(ColorStateList.valueOf(Color.RED));
        } else if (arrayList.get(position).getStatus().equals("0")) {
            holder.btn_status.setText(context.getString(R.string.pending));
            holder.btn_status.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#00ACEE")));
        }

        holder.btn_status.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickListener.onItemClick(position);
            }
        });

        holder.ll_list.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (arrayList.get(position).getStatus().equals("1")) {

                    String qr_data = arrayList.get(position).getSurvey_id() + "," + arrayList.get(position).getCluster_no() + "," + Encrypted_User_name+","+sharedPrefHelper.getString("town_village_class", "")+","+sharedPrefHelper.getString("interviewer_id", "");
//                    String qr_data = arrayList.get(position).getSurvey_id() + "," + arrayList.get(position).getCluster_no() + "," + sharedPrefHelper.getString("user_name", "")+","+sharedPrefHelper.getString("town_village_class", "")+","+sharedPrefHelper.getString("interviewer_id", "");
                    showQRCode(qr_data,arrayList.get(position).getSurvey_id(),arrayList.get(position).getCluster_no());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.tv_survey_id)
        MaterialTextView tv_survey_id;
        @BindView(R.id.tv_hh_name)
        MaterialTextView tv_hh_name;
        @BindView(R.id.btn_status)
        MaterialButton btn_status;
        @BindView(R.id.ll_list)
        LinearLayout ll_list;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }

    public void onItemClick(ClickListener listener) {
        this.clickListener=listener;
    }

    // QR Code Popup
    private void showQRCode(String qr_data, String survey_id, String clusterNo){
        qrDialog = new Dialog(context);
        qrDialog.setContentView(R.layout.custom_qr_layout);
        qrDialog.setCancelable(false);
        qrDialog.getWindow().setBackgroundDrawable(new ColorDrawable(context.getResources().getColor(R.color.float_transparent)));
        WindowManager.LayoutParams params = qrDialog.getWindow().getAttributes();
        params.gravity = Gravity.CENTER | Gravity.CENTER_HORIZONTAL;
        ImageView ivCancelImage = qrDialog.findViewById(R.id.ivCancelImage);
        ImageView idIVQrcode = qrDialog.findViewById(R.id.idIVQrcode);
        TextView txt_survey_id = qrDialog.findViewById(R.id.txt_survey_id);
        TextView txt_cluster_id = qrDialog.findViewById(R.id.txt_cluster_id);
        txt_survey_id.setText("Survey id : "+survey_id);
        txt_cluster_id.setText("Cluster : "+clusterNo);
        generateQR(idIVQrcode,qr_data);
        ivCancelImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                qrDialog.dismiss();
            }
        });
        qrDialog.show();
        qrDialog.setCancelable(false);
    }

    private void generateQR(ImageView idIVQrcode, String qr_data) {
        Bitmap bitmap;
        QRGEncoder qrgEncoder;

        WindowManager manager = (WindowManager) context.getSystemService(WINDOW_SERVICE);

        // initializing a variable for default display.
        Display display = manager.getDefaultDisplay();

        // creating a variable for point which
        // is to be displayed in QR Code.
        Point point = new Point();
        display.getSize(point);

        // getting width and
        // height of a point
        int width = point.x;
        int height = point.y;

        // generating dimension from width and height.
        int dimen = width < height ? width : height;
        dimen = dimen * 3 / 4;

        // setting this dimensions inside our qr code
        // encoder to generate our qr code.
        qrgEncoder = new QRGEncoder(qr_data, null, QRGContents.Type.TEXT, dimen);
//        qrgEncoder.setColorBlack(R.color.color_white);
//        qrgEncoder.setColorWhite(R.color.color_black);
        try {
            // Getting QR-Code as Bitmap
            bitmap = qrgEncoder.getBitmap();
            // Setting Bitmap to ImageView
            idIVQrcode.setImageBitmap(bitmap);
        } catch (Exception e) {
            Log.v("TAG", e.toString());
        }
    }
}
