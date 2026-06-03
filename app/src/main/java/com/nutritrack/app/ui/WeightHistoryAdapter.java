package com.nutritrack.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.WeightEntry;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class WeightHistoryAdapter extends RecyclerView.Adapter<WeightHistoryAdapter.ViewHolder> {

    private final List<WeightEntry> entries;

    public WeightHistoryAdapter(List<WeightEntry> entries) {
        this.entries = entries;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_weight_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeightEntry entry = entries.get(position);
        holder.textDate.setText(formatDate(entry.date));
        if (entry.weightLbs != null) {
            holder.textWeight.setText(String.format(Locale.US, "%.1f", entry.weightLbs));
        } else {
            holder.textWeight.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    private String formatDate(String isoDate) {
        try {
            String[] parts = isoDate.split("-");
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(parts[0]),
                    Integer.parseInt(parts[1]) - 1,
                    Integer.parseInt(parts[2]));
            return new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(cal.getTime());
        } catch (Exception e) {
            return isoDate;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textDate;
        final TextView textWeight;

        ViewHolder(View itemView) {
            super(itemView);
            textDate = itemView.findViewById(R.id.textHistoryDate);
            textWeight = itemView.findViewById(R.id.textHistoryWeight);
        }
    }
}
