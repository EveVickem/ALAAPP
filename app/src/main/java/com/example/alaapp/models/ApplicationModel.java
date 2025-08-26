package com.example.alaapp.models;

import java.util.Map;

public class ApplicationModel {
    private String applicationId;
    private String userId;
    private String attachmentId;
    private String fullName;
    private String email;
    private String phone;
    private Map<String, String> uploadedFiles; // Key: Requirement Name, Value: File URL
    private long timestamp;

    // Required empty constructor for Firebase
    public ApplicationModel() {
    }

    public ApplicationModel(String applicationId, String userId, String attachmentId, String fullName, String email, String phone, Map<String, String> uploadedFiles, long timestamp) {
        this.applicationId = applicationId;
        this.userId = userId;
        this.attachmentId = attachmentId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.uploadedFiles = uploadedFiles;
        this.timestamp = timestamp;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(String attachmentId) {
        this.attachmentId = attachmentId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Map<String, String> getUploadedFiles() {
        return uploadedFiles;
    }

    public void setUploadedFiles(Map<String, String> uploadedFiles) {
        this.uploadedFiles = uploadedFiles;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}