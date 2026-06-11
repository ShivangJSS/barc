/*
 * Copyright (c)  2020. Indev Consultancy Private Limited,
 * Auther : Vimal Kumar
 * Date : 2020/12/15
 * Modified Date :
 * Modified By :
 */

package com.ipmf.barc_demo.adapters;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.interfaces.ClickListener;
import com.ipmf.barc_demo.models.ClusterModel;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;
import de.hdodenhof.circleimageview.CircleImageView;

public class ClusterAdapter extends RecyclerView.Adapter<ClusterAdapter.ViewHolder> {
    private Context context;
    private ArrayList<ClusterModel> arrayList;
    ClickListener clickListener;
    String msg="";

    public ClusterAdapter(Context context, ArrayList<ClusterModel> arrayList) {
        this.context = context;
        this.arrayList = arrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.activity_cluster_adapter, parent, false);
        return new ViewHolder(view);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.tv_cluster_id.setText(arrayList.get(position).getCluster_no());
        holder.tv_cluster_name.setText(arrayList.get(position).getCensus_Village_Town_Name());
        //lock_status (0) means open(O) and if lock_status (1) means locked(L)
        if (arrayList.get(position).getLock_status().equals("0")) {
            holder.btn_action.setText("O");
            holder.btn_action.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#0F9D58")));
        } else {
            holder.btn_action.setText("L");
            holder.btn_action.setBackgroundTintList(ColorStateList.valueOf(Color.RED));
        }

        if (arrayList.get(position).getSupplementary_status().equals("1")){
            holder.img_req.setImageResource(R.drawable.circle_yellow);
            msg = "Supplementary Request Pending";
        }else if (arrayList.get(position).getSupplementary_status().equals("2")) {
            holder.img_req.setImageResource(R.drawable.circle_green);
            msg = "Supplementary Request Approved";
        }else if (arrayList.get(position).getSupplementary_status().equals("3")) {
            holder.img_req.setImageResource(R.drawable.circle_red);
            msg = "Supplementary Request Rejected";
        }else {
            holder.img_req.setImageResource(R.drawable.circle_white);
            msg = "Supplementary Not Requested";
        }

        holder.img_req.setTooltipText(msg);

        holder.btn_action.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String spl_status = arrayList.get(position).getSupplementary_status();
                if (spl_status.equals("1") || spl_status.equals("2") || spl_status.equals("3")){
                    Log.d("mssg", "Supplementary requested");
                }else {
                    clickListener.onItemClick(position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.tv_cluster_id)
        MaterialTextView tv_cluster_id;
        @BindView(R.id.tv_cluster_name)
        MaterialTextView tv_cluster_name;
        @BindView(R.id.btn_action)
        MaterialButton btn_action;
        @BindView(R.id.img_req)
        CircleImageView img_req;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
    public void onItemClick(ClickListener listener) {
        this.clickListener=listener;
    }
}