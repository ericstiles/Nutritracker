package com.nutritrack.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.CleanupCandidate;

import java.util.List;

public class CleanupTabAdapter extends RecyclerView.Adapter<CleanupTabAdapter.ViewHolder> {

    private final List<CleanupCandidate> candidates;

    public CleanupTabAdapter(List<CleanupCandidate> candidates) {
        this.candidates = candidates;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cleanup_tab, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.txtTabName.setText(candidates.get(position).getTabName());
    }

    @Override
    public int getItemCount() {
        return candidates.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView txtTabName;

        ViewHolder(View itemView) {
            super(itemView);
            txtTabName = itemView.findViewById(R.id.txtTabName);
        }
    }
}
