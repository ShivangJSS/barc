package com.ipmf.barc_demo.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.interfaces.ItemClickListener;
import com.ipmf.barc_demo.models.SuppementaryRequestPojo;
import com.ipmf.barc_demo.utils.SharedPrefHelper;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SupplementaryAdapter extends RecyclerView.Adapter<SupplementaryAdapter.ViewHolder>{

    Context context;
    ArrayList<SuppementaryRequestPojo> suppementaryModelAL;
    int selectedPosition = -1;
    ItemClickListener itemClickListener;
    int flag = 1;
    public String sup_reason="";
    public Boolean sup_priority = false;
    SharedPrefHelper sharedPrefHelper;


    public SupplementaryAdapter(Context context, ArrayList<SuppementaryRequestPojo> suppementaryModelAL, ItemClickListener itemClickListener) {
        this.context = context;
        this.suppementaryModelAL = suppementaryModelAL;
        this.itemClickListener = itemClickListener;
        sharedPrefHelper=new SharedPrefHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.activity_supplemetary_adapter, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.rb_supp.setText(suppementaryModelAL.get(position).getCensus_Village_Town_Name()+" ("+suppementaryModelAL.get(position).getSpl_priority()+")");
        holder.rb_supp.setChecked(position==selectedPosition);

        holder.et_sup_reason.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                sup_reason = "";
                sup_reason = holder.et_sup_reason.getText().toString().trim();
            }
        });

        if (suppementaryModelAL.get(position).getSpl_priority().equalsIgnoreCase("1") && flag == 1){
            holder.rb_supp.setChecked(true);
            Log.e("radio", "check");
            selectedPosition = holder.getAdapterPosition();
            itemClickListener.onClick(position);
            flag++;
        }

//        if (sharedPrefHelper.getString("supplymentry_status", "").equals("3")) {
//            if (sharedPrefHelper.getString("SPL_priority", "").equalsIgnoreCase(suppementaryModelAL.get(position).getPriority_id())) {
//                holder.rb_supp.setTypeface(null, Typeface.BOLD);
//                holder.et_sup_reason.setHint("Supplementary (" + suppementaryModelAL.get(position).getPriority_id() + ") is rejected by supervisor");
//            }
//        }

        holder.rb_supp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                holder.txt_sup_reason.setVisibility(View.GONE);
                holder.et_sup_reason.setVisibility(View.GONE);
                holder.et_sup_reason.setText("");
                if (isChecked){
                    /*if (!suppementaryModelAL.get(position).getPriority_id().equalsIgnoreCase("p1")){
                        holder.txt_sup_reason.setText("Supplementary Reason for ("+suppementaryModelAL.get(position).getPriority_id()+")");
                        holder.txt_sup_reason.setVisibility(View.VISIBLE);
                        holder.et_sup_reason.setVisibility(View.VISIBLE);
                        sup_priority = true;
                    } else {
                        holder.txt_sup_reason.setVisibility(View.GONE);
                        holder.et_sup_reason.setVisibility(View.GONE);
                        sup_priority = false;
                    }*/
                    selectedPosition = holder.getAdapterPosition();
                    itemClickListener.onClick(position);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return suppementaryModelAL.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.rb_supp)
        RadioButton rb_supp;
        @BindView(R.id.txt_sup_reason)
        TextView txt_sup_reason;
        @BindView(R.id.et_sup_reason)
        EditText et_sup_reason;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
}
