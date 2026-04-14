package com.example.sl_erp.models;

public class Announcement {
    private int id;
    private String classSection;
    private String title;
    private String message;
    private long timestamp; // millis since epoch

    public Announcement() {}

    public Announcement(String classSection, String title, String message, long timestamp) {
        this.classSection = classSection;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }

    public Announcement(int id, String classSection, String title, String message, long timestamp) {
        this.id = id;
        this.classSection = classSection;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
    }

    // Getters
    public int getId() { return id; }
    public String getClassSection() { return classSection; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setClassSection(String classSection) { this.classSection = classSection; }
    public void setTitle(String title) { this.title = title; }
    public void setMessage(String message) { this.message = message; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
