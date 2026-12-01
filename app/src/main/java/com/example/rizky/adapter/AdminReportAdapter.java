package com.example.rizky.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.ui.UiFormatHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView daftar seluruh laporan warga pada layar Admin.
 */
public class AdminReportAdapter extends RecyclerView.Adapter<AdminReportAdapter.ViewHolder> {

    public interface OnAdminReportActionListener {
        void onOpenReport(Report report);
    }

    private final List<Report> items = new ArrayList<>();
    private final OnAdminReportActionListener listener;

    public AdminReportAdapter(OnAdminReportActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Report> data) {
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
                .inflate(R.layout.item_admin_report_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report report = items.get(position);
        holder.tvCode.setText(report.getReportCode());
        holder.tvTitle.setText(report.getTitle());
        holder.tvReporterCategory.setText(report.getReporterName() + " • " + report.getCategory());
        holder.tvLocationDate.setText(report.getLocation() + " • " + UiFormatHelper.formatShortDate(report.getCreatedAt()));
        UiFormatHelper.styleStatusBadge(holder.tvStatus, report.getStatus());

        if (report.getStatus() == ReportStatus.PENDING) {
            holder.btnAction.setText("Tinjau");
            holder.btnAction.setBackgroundResource(R.drawable.bg_pill_btn_navy);
        } else if (report.getStatus() == ReportStatus.ACCEPTED) {
            holder.btnAction.setText("Tugaskan");
            holder.btnAction.setBackgroundResource(R.drawable.bg_btn_primary);
        } else {
            holder.btnAction.setText("Detail");
            holder.btnAction.setBackgroundResource(R.drawable.bg_pill_btn_navy);
        }

        holder.itemView.setOnClickListener(v -> listener.onOpenReport(report));
        holder.btnAction.setOnClickListener(v -> listener.onOpenReport(report));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCode;
        final TextView tvStatus;
        final TextView tvTitle;
        final TextView tvReporterCategory;
        final TextView tvLocationDate;
        final TextView btnAction;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tvReportCode);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvReporterCategory = itemView.findViewById(R.id.tvReporterCategory);
            tvLocationDate = itemView.findViewById(R.id.tvLocationDate);
            btnAction = itemView.findViewById(R.id.btnAction);
        }
    }
}
