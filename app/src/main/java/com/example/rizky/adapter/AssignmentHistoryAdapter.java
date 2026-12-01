package com.example.rizky.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.Assignment;
import com.example.rizky.ui.UiFormatHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView riwayat penugasan petugas pada layar Penugasan Admin.
 */
public class AssignmentHistoryAdapter extends RecyclerView.Adapter<AssignmentHistoryAdapter.ViewHolder> {

    private final List<Assignment> items = new ArrayList<>();

    public void submitList(List<Assignment> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_assignment_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment item = items.get(position);
        holder.tvCodes.setText(item.getTaskCode() + " • " + item.getReportCode());
        holder.tvTitle.setText(item.getReportTitle());
        holder.tvTechAndDate.setText("Petugas: " + item.getTechnicianName()
                + " • " + UiFormatHelper.formatDate(item.getAssignedAt()));
        UiFormatHelper.styleStatusBadge(holder.tvStatus, item.getStatus());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCodes;
        final TextView tvStatus;
        final TextView tvTitle;
        final TextView tvTechAndDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCodes = itemView.findViewById(R.id.tvTaskReportCode);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvTechAndDate = itemView.findViewById(R.id.tvTechAndDate);
        }
    }
}
