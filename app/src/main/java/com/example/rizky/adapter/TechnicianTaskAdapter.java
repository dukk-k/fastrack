package com.example.rizky.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.ui.UiFormatHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView daftar tugas milik Petugas Lapangan.
 */
public class TechnicianTaskAdapter extends RecyclerView.Adapter<TechnicianTaskAdapter.ViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(Assignment assignment);
    }

    private final List<Assignment> items = new ArrayList<>();
    private final OnTaskClickListener listener;

    public TechnicianTaskAdapter(OnTaskClickListener listener) {
        this.listener = listener;
    }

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
                .inflate(R.layout.item_tech_task_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assignment item = items.get(position);
        holder.tvMeta.setText(item.getTaskCode() + " • " + item.getReportCode());
        holder.tvTitle.setText(item.getReportTitle());
        holder.tvCategory.setText(item.getReportCategory() + " • Prioritas " + item.getReportPriority());
        holder.tvLocationDate.setText(item.getReportLocation() + " • " + UiFormatHelper.formatShortDate(item.getAssignedAt()));
        UiFormatHelper.styleStatusBadge(holder.tvStatus, item.getStatus());

        if (item.getStatus() == ReportStatus.COMPLETED) {
            holder.btnOpenTask.setText("Lihat Detail");
        } else {
            holder.btnOpenTask.setText("Buka Tugas");
        }

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(item));
        holder.btnOpenTask.setOnClickListener(v -> listener.onTaskClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMeta;
        final TextView tvStatus;
        final TextView tvTitle;
        final TextView tvCategory;
        final TextView tvLocationDate;
        final TextView btnOpenTask;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMeta = itemView.findViewById(R.id.tvTaskMeta);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            tvCategory = itemView.findViewById(R.id.tvTaskCategory);
            tvLocationDate = itemView.findViewById(R.id.tvTaskLocationDate);
            btnOpenTask = itemView.findViewById(R.id.btnOpenTask);
        }
    }
}
