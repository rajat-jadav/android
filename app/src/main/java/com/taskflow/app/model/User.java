package com.taskflow.app.model;

public class User {
    public int id;
    public String name;
    public String email;
    public String username;
    public String role;       // Admin / Manager / Employee
    public String department;
    public String contact;
    public String status;     // Active / Inactive

    public boolean isAdmin() { return "Admin".equals(role); }
    public boolean isManager() { return "Manager".equals(role); }
    public boolean isAdminOrManager() { return isAdmin() || isManager(); }

    @Override
    public String toString() {
        if (department != null && !department.isEmpty()) {
            return name + " (" + department + ")";
        }
        return name != null ? name : "";
    }
}
