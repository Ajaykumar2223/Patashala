package com.example.Patashala.model;

public class Quiz {
    private Integer id;
    private Integer courseId;
    private String title;
    private Integer createdBy;
    private java.sql.Timestamp createdAt;

    public Quiz() {}

    public Quiz(Integer id, Integer courseId, String title, Integer createdBy, java.sql.Timestamp createdAt) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public java.sql.Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(java.sql.Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

