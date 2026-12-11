package com.example.resourcemanagement.dto;

import java.util.List;

public class ResourceStatistics {

    private final long totalResources;
    private final long totalQuantity;
    private final long availableCount;
    private final long inUseCount;
    private final long maintenanceCount;
    private final List<CategoryStatistic> categories;

    public ResourceStatistics(long totalResources, long totalQuantity, long availableCount,
            long inUseCount, long maintenanceCount, List<CategoryStatistic> categories) {
        this.totalResources = totalResources;
        this.totalQuantity = totalQuantity;
        this.availableCount = availableCount;
        this.inUseCount = inUseCount;
        this.maintenanceCount = maintenanceCount;
        this.categories = categories;
    }

    public long getTotalResources() {
        return totalResources;
    }

    public long getTotalQuantity() {
        return totalQuantity;
    }

    public long getAvailableCount() {
        return availableCount;
    }

    public long getInUseCount() {
        return inUseCount;
    }

    public long getMaintenanceCount() {
        return maintenanceCount;
    }

    public List<CategoryStatistic> getCategories() {
        return categories;
    }
}
