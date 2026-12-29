package com.mahmoud.autoaccept;

public class Offer {
    private final String title;
    private final String details;

    public Offer(String title, String details) {
        this.title = title;
        this.details = details;
    }

    public String getTitle() {
        return title;
    }

    public String getDetails() {
        return details;
    }
}
