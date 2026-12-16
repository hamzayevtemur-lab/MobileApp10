package com.example.finalproject10.db;

import java.io.Serializable;

public class RecordItem implements Serializable {
    private int id;
    private int userId;
    private String title;
    private String category;
    private String detail;
    private String deadline;
    private String imageUri;
    private String priority;
    private String status;
    private String dateCreated;

    public RecordItem() {
    }

    public RecordItem(int id, int userId, String title, String category, String detail, String deadline, String imageUri, String priority, String status, String dateCreated) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.category = category;
        this.detail = detail;
        this.deadline = deadline;
        this.imageUri = imageUri;
        this.priority = priority;
        this.status = status;
        this.dateCreated = dateCreated;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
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

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}
