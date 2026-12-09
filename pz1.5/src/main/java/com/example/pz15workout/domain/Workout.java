package com.example.pz15workout.domain;

public class Workout {

    private Long id;
    private String title;
    private String category;
    private int durationMinutes;
    private double distanceKm;
    private String notes;

    public Workout() {
    }

    public Workout(Long id, String title, String category, int durationMinutes, double distanceKm, String notes) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.distanceKm = distanceKm;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
