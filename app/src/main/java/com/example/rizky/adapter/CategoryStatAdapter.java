package com.example.rizky.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.model.CategoryStat;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView distribusi jumlah laporan berdasarkan kategori.
 */
public class CategoryStatAdapter extends RecyclerView.Adapter<CategoryStatAdapter.ViewHolder> {

    private final List<CategoryStat> items = new ArrayList<>();

    public void submitList(List<CategoryStat> data) {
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
                .inflate(R.layout.item_category_stat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryStat stat = items.get(position);
        holder.tvName.setText(stat.getCategoryName());
        holder.tvCount.setText(stat.getCount() + " laporan (" + stat.getPercentage() + "%)");
        holder.progressBar.setProgress(stat.getPercentage());

        if ("Lampu Jalan Mati".equals(stat.getCategoryName())) {
            holder.imgIcon.setImageResource(R.drawable.ic_lightbulb);
        } else if ("Jalan Rusak".equals(stat.getCategoryName())) {
            holder.imgIcon.setImageResource(R.drawable.ic_construction);
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_category);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgIcon;
        final TextView tvName;
        final TextView tvCount;
        final ProgressBar progressBar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgCategoryIcon);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvCount = itemView.findViewById(R.id.tvCategoryCount);
            progressBar = itemView.findViewById(R.id.progressCategory);
        }
    }
}
