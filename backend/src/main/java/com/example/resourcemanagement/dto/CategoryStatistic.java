package com.example.resourcemanagement.dto;

public class CategoryStatistic {

    private final String category;
    private final long count;

    public CategoryStatistic(String category, long count) {
        this.category = category;
        this.count = count;
    }

    public String getCategory() {
        return category;
    }

    public long getCount() {
        return count;
    }
}
