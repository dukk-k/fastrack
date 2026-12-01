package com.example.rizky.model;

/**
 * Model agregasi jumlah laporan per kategori untuk statistik Admin.
 */
public class CategoryStat {
    private final String categoryName;
    private final int count;
    private final int percentage;

    public CategoryStat(String categoryName, int count, int percentage) {
        this.categoryName = categoryName;
        this.count = count;
        this.percentage = percentage;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getCount() {
        return count;
    }

    public int getPercentage() {
        return percentage;
    }
}
