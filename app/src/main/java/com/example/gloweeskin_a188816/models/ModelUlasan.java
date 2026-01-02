package com.example.gloweeskin_a188816.models;

public class ModelUlasan {
    private String id;
    private String userId;
    private String userName;
    private String reviewText;

    // Empty constructor needed for Firestore
    public ModelUlasan() {}

    public ModelUlasan(String id, String userId, String userName, String reviewText) {
        this.id = id;
        this.userId = userId;
        this.userName = userName;
        this.reviewText = reviewText;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }
}
