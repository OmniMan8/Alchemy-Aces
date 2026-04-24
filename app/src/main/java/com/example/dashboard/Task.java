package com.example.dashboard;

import java.io.Serializable;

public class Task implements Serializable {
    private String id;
    private String taskText;
    private boolean isCompleted;
    private String duration;
    private Long priority;
    private Long dueDate;


    public Task() {

    }

    public Task(String id, String taskText, boolean isCompleted, String duration, Long priority, Long dueDate) {
        this.id = id;
        this.taskText = taskText;
        this.isCompleted = isCompleted;
        this.duration = duration;
        this.priority = priority;
        this.dueDate = dueDate;

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTaskText() {
        return taskText;
    }

    public void setTaskText(String taskText) {
        this.taskText = taskText;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public Long getPriority() {
        return priority;
    }

    public void setPriority(Long priority) {
        this.priority = priority;
    }

    public Long getDueDate() {
        return dueDate;
    }

    public void setDueDate(Long dueDate) {
        this.dueDate = dueDate;
    }

}
