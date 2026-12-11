package com.taskflow.app.model;

public class Project {
    public int id;
    public String name;
    public String description;
    public String startDate;
    public String endDate;
    public String status;

    @Override
    public String toString() {
        return name != null ? name : "";
    }
}
