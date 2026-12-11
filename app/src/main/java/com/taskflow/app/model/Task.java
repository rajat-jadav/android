package com.taskflow.app.model;

import com.taskflow.app.db.DBHelper;

public class Task {
    public int id;
    public int projectId;
    public String projectName;
    public String title;
    public String description;
    public int assignedTo;
    public String assignedToName;
    public String priority;      // High / Medium / Low
    public String status;        // Pending / In Progress / Completed
    public int progress;         // 0..100
    public String startDate;
    public String dueDate;
    public int createdBy;
    public String createdByName;
    public String createdDate;

    public boolean isOverdue() {
        if ("Completed".equals(status)) return false;
        if (dueDate == null || dueDate.isEmpty()) return false;
        return dueDate.compareTo(DBHelper.today()) < 0;
    }
}
