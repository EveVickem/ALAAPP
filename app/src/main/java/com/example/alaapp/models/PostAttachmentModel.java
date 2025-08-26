
package com.example.alaapp.models;

public class PostAttachmentModel {
    private String id; // ID field
    private String title;
    private String company;
    private String location;
    private String description;
    private String requirements;
    private String deadline;
    private boolean available;

    // Constructor with all fields (including id)
    public PostAttachmentModel(String id, String title, String company, String location, String description, String requirements, String deadline, boolean available) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.requirements = requirements;
        this.deadline = deadline;
        this.available = available;
    }

    // Constructor without ID for Firebase (Firebase auto-generates the ID)
    public PostAttachmentModel(String title, String company, String location, String description, String requirements, String deadline, boolean available) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.description = description;
        this.requirements = requirements;
        this.deadline = deadline;
        this.available = available;
    }

    // Required empty constructor for Firebase
    public PostAttachmentModel() {}

    // Getter and setter for ID
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    // Other getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }

    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}