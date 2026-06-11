package com.ipmf.barc_demo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ipmf.barc_demo.R;

import java.util.ArrayList;

import butterknife.BindView;
import butterknife.ButterKnife;

public class VariableAdapter extends RecyclerView.Adapter<VariableAdapter.ViewHolder>{

    Context context;
    ArrayList arrayList;
    ArrayList achiAL;
    String[] type;
    String screen_type;

    public VariableAdapter(Context context, ArrayList<String> arrayList, String[] type, ArrayList<String> achiAL, String screen_type) {
        this.context=context;
        this.arrayList=arrayList;
        this.achiAL=achiAL;
        this.type=type;
        this.screen_type=screen_type;
    }

    @NonNull
    @Override
    public VariableAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(context).inflate(R.layout.custom_primary_sec_variable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VariableAdapter.ViewHolder holder, int position) {
        holder.col_1.setText(type[position]);
        if (!arrayList.get(position).equals("null")) {
            holder.col_2.setText(arrayList.get(position).toString());
        }
        if (!achiAL.get(position).equals("null")) {
            holder.col_3.setText(achiAL.get(position).toString());
        }
        if (screen_type.equals("sec")){
            if (arrayList.get(position).equals("null")) {
                holder.col_2.setText("      0");
            }else {
                holder.col_2.setText("      "+arrayList.get(position).toString());
            }
        }
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.col_1)
        TextView col_1;
        @BindView(R.id.col_2)
        TextView col_2;
        @BindView(R.id.col_3)
        TextView col_3;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
        }
    }
}
