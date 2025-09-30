package com.example.reliefreachwearapp.models;

/**
 * Task is the java model class that represents a task with all its related attributes and methods.
 */
public class Task {
    public String id;
    public String category;
    public String description;
    public double latitude;
    public double longitude;
    public String status;

    // Default constructor
    public Task(String id, String category, String description, double latitude, double longitude, String status) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
    }
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}