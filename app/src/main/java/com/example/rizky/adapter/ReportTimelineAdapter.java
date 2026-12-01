package com.example.rizky.adapter;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.ui.UiFormatHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView untuk linimasa perkembangan status laporan.
 */
public class ReportTimelineAdapter extends RecyclerView.Adapter<ReportTimelineAdapter.ViewHolder> {

    private final List<ReportHistory> items = new ArrayList<>();

    public void submitList(List<ReportHistory> data) {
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
                .inflate(R.layout.item_timeline_step, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ReportHistory item = items.get(position);
        ReportStatus status = item.getStatus();

        holder.tvTitle.setText(status.getIndonesianLabel());
        holder.tvTime.setText(UiFormatHelper.formatDateTime(item.getTimestamp()));
        holder.tvActor.setText("Oleh: " + item.getActorName());
        holder.tvNote.setText(item.getNote());
        holder.connector.setVisibility(position == items.size() - 1 ? View.INVISIBLE : View.VISIBLE);

        if (status == ReportStatus.COMPLETED) {
            holder.dotBg.setBackgroundResource(R.drawable.bg_pill_success);
            holder.dotIcon.setImageResource(R.drawable.ic_check_circle);
            holder.dotIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.success)));
        } else if (status == ReportStatus.REJECTED) {
            holder.dotBg.setBackgroundResource(R.drawable.bg_pill_danger);
            holder.dotIcon.setImageResource(R.drawable.ic_cancel);
            holder.dotIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.danger)));
        } else if (status == ReportStatus.IN_PROGRESS || status == ReportStatus.PENDING) {
            holder.dotBg.setBackgroundResource(R.drawable.bg_pill_warning);
            holder.dotIcon.setImageResource(R.drawable.ic_schedule);
            holder.dotIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.on_warning_container)));
        } else {
            holder.dotBg.setBackgroundResource(R.drawable.bg_circle_light_blue);
            holder.dotIcon.setImageResource(R.drawable.ic_check);
            holder.dotIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_blue)));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final FrameLayout dotBg;
        final ImageView dotIcon;
        final View connector;
        final TextView tvTitle;
        final TextView tvTime;
        final TextView tvActor;
        final TextView tvNote;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            dotBg = itemView.findViewById(R.id.timelineDotBg);
            dotIcon = itemView.findViewById(R.id.timelineDotIcon);
            connector = itemView.findViewById(R.id.timelineConnector);
            tvTitle = itemView.findViewById(R.id.tvTimelineTitle);
            tvTime = itemView.findViewById(R.id.tvTimelineTime);
            tvActor = itemView.findViewById(R.id.tvTimelineActor);
            tvNote = itemView.findViewById(R.id.tvTimelineNote);
        }
    }
}
