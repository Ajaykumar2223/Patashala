package com.example.Patashala.model;

public class Attempt {
    private Integer id;
    private Integer quizId;
    private Integer userId;
    private String answers; // JSON or pipe-delimited for prototype
    private Integer score;
    private java.sql.Timestamp attemptedAt;

    public Attempt() {}

    public Attempt(Integer id, Integer quizId, Integer userId, String answers, Integer score, java.sql.Timestamp attemptedAt) {
        this.id = id;
        this.quizId = quizId;
        this.userId = userId;
        this.answers = answers;
        this.score = score;
        this.attemptedAt = attemptedAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getQuizId() {
        return quizId;
    }

    public void setQuizId(Integer quizId) {
        this.quizId = quizId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getAnswers() {
        return answers;
    }

    public void setAnswers(String answers) {
        this.answers = answers;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public java.sql.Timestamp getAttemptedAt() {
        return attemptedAt;
    }

    public void setAttemptedAt(java.sql.Timestamp attemptedAt) {
        this.attemptedAt = attemptedAt;
    }
}

