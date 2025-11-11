package com.example.Patashala.model;

public class Material {
    private Integer id;
    private Integer courseId;
    private String filename;
    private String storedPath;
    private Integer uploadedBy;
    private java.sql.Timestamp uploadedAt;

    public Material() {}

    public Material(Integer id, Integer courseId, String filename, String storedPath, Integer uploadedBy, java.sql.Timestamp uploadedAt) {
        this.id = id;
        this.courseId = courseId;
        this.filename = filename;
        this.storedPath = storedPath;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = uploadedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public String getStoredPath() {
        return storedPath;
    }

    public void setStoredPath(String storedPath) {
        this.storedPath = storedPath;
    }

    public Integer getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(Integer uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public java.sql.Timestamp getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(java.sql.Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}

