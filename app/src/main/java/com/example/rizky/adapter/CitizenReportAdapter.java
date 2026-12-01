package com.example.rizky.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.ui.UiFormatHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView daftar laporan milik Warga.
 */
public class CitizenReportAdapter extends RecyclerView.Adapter<CitizenReportAdapter.ViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(Report report);
    }

    private final List<Report> items = new ArrayList<>();
    private final OnReportClickListener listener;

    public CitizenReportAdapter(OnReportClickListener listener) {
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
                .inflate(R.layout.item_report_photo_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report report = items.get(position);
        holder.tvMeta.setText(report.getReportCode() + " • " + report.getCategory());
        holder.tvTitle.setText(report.getTitle());
        holder.tvLocationDate.setText(report.getLocation() + " • " + UiFormatHelper.formatShortDate(report.getCreatedAt()));
        UiFormatHelper.styleStatusBadge(holder.tvStatus, report.getStatus());
        UiFormatHelper.bindPhoto(holder.imgPhoto, report.getPhotoPath(), report.getCategory());
        holder.itemView.setOnClickListener(v -> listener.onReportClick(report));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgPhoto;
        final TextView tvMeta;
        final TextView tvStatus;
        final TextView tvTitle;
        final TextView tvLocationDate;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPhoto = itemView.findViewById(R.id.imgReportPhoto);
            tvMeta = itemView.findViewById(R.id.tvReportMeta);
            tvStatus = itemView.findViewById(R.id.tvStatusBadge);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvLocationDate = itemView.findViewById(R.id.tvReportLocationDate);
        }
    }
}
