package com.example.alaapp.models;

public class ManageUserModel {
    private String userId;
    private String username; // Change 'name' to 'username'
    private String email;
    private String role;

    public ManageUserModel() {}

    public ManageUserModel(String userId, String username, String email, String role) { // Update constructor
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() { // Change getName() to getUsername()
        return username;
    }

    public void setUsername(String username) { // Change setName() to setUsername()
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
        