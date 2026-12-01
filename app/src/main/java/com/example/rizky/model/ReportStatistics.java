package com.example.rizky.model;

import java.util.List;

/**
 * Ringkasan metrik dashboard dan statistik laporan yang dihitung langsung dari SQLite.
 */
public class ReportStatistics {
    private final int totalCount;
    private final int pendingCount;
    private final int inProgressCount;
    private final int completedCount;
    private final int rejectedCount;
    private final double avgResolutionDays;
    private final List<CategoryStat> categoryStats;

    public ReportStatistics(
            int totalCount,
            int pendingCount,
            int inProgressCount,
            int completedCount,
            int rejectedCount,
            double avgResolutionDays,
            List<CategoryStat> categoryStats
    ) {
        this.totalCount = totalCount;
        this.pendingCount = pendingCount;
        this.inProgressCount = inProgressCount;
        this.completedCount = completedCount;
        this.rejectedCount = rejectedCount;
        this.avgResolutionDays = avgResolutionDays;
        this.categoryStats = categoryStats;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public int getInProgressCount() {
        return inProgressCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public int getRejectedCount() {
        return rejectedCount;
    }

    public double getAvgResolutionDays() {
        return avgResolutionDays;
    }

    public List<CategoryStat> getCategoryStats() {
        return categoryStats;
    }
}
