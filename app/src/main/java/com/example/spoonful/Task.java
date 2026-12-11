package com.example.spoonful;

import android.content.Context;

public class Task {

    private int id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private String status;
    private int subjectId;

    private int userId;
    private String subjectName;
    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
    public Task(int id, String title, String description,
                String dueDate, String priority, String status,
                int subjectId, int userId) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.subjectId = subjectId;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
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

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getLocalizedPriority(Context context) {
        if (priority == null) return "";
        String p = priority.trim().toLowerCase();
        switch (p) {
            case "low":
            case "faible":
                return context.getString(R.string.priority_low);
            case "medium":
            case "moyenne":
                return context.getString(R.string.priority_medium);
            case "high":
            case "élevée":
            case "elevee":
                return context.getString(R.string.priority_high);
            default:
                return priority;
        }
    }

    public String getLocalizedStatus(Context context) {
        if (status == null) return "";
        String s = status.trim().toLowerCase();
        switch (s) {
            case "todo":
            case "à faire":
            case "a faire":
                return context.getString(R.string.task_status_todo);
            case "progress":
            case "en cours":
            case "in progress":
                return context.getString(R.string.task_status_progress);
            case "done":
            case "terminée":
            case "terminee":
                return context.getString(R.string.task_status_done);
            default:
                return status;
        }
    }
}
