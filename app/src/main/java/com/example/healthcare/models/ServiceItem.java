package com.example.healthcare.models;

public class ServiceItem {
    private final String title;
    private final int iconResId;

    public ServiceItem(String title, int iconResId) {
        this.title = title;
        this.iconResId = iconResId;
    }

    public String getTitle() { return title; }
    public int getIconResId() { return iconResId; }
}
