package com.example.reliefreach.models;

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
    public String requesterName;
    public String volunteerName;
    // Constructor for Task class
    public Task(String id, String category, String description, double latitude, double longitude, String status, String requesterName, String volunteerName) {
        this.id = id;
        this.category = category;
        this.description = description;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = status;
        this.requesterName = requesterName;
        this.volunteerName = volunteerName;
    }
    // Default constructor for Task class
    public String getId() {
        return id;
    }
    // Setter for Task ID
    public void setId(String id) {
        this.id = id;
    }
    // Getters and Setters for Task attributes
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
    // Getters and Setters for latitude and longitude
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
    // Getters and Setters for status, requesterName, and volunteerName
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequesterName() {
        return requesterName;
    }

    public void setRequesterName(String requesterName) {
        this.requesterName = requesterName;
    }

    public String getVolunteerName() {
        return volunteerName;
    }

    public void setVolunteerName(String volunteerName) {
        this.volunteerName = volunteerName;
    }
}