package com.ipmf.barc_demo.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ipmf.barc_demo.R;
import com.ipmf.barc_demo.models.TimeSpendModel;

import java.util.List;

public class PopupAdapter extends RecyclerView.Adapter<PopupAdapter.ViewHolder> {

    private List<TimeSpendModel> items;
    private Context context;

    public PopupAdapter(Context context, List<TimeSpendModel> items) {
        this.context = context;
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.custom_time_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.txt_serial_number.setText(""+(position+1));
        holder.txt_date.setText(items.get(position).getDate());
        holder.txt_time_spend.setText(items.get(position).getTime_diff());
        holder.itemView.setOnClickListener(v -> {
            // Handle item click here (optional)
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txt_serial_number,txt_date,txt_time_spend;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txt_serial_number = itemView.findViewById(R.id.txt_serial_number);
            txt_date = itemView.findViewById(R.id.txt_date);
            txt_time_spend = itemView.findViewById(R.id.txt_time_spend);
        }
    }
}
