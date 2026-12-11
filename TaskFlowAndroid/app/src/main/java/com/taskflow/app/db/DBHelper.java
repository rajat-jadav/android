package com.taskflow.app.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.taskflow.app.model.Stats;
import com.taskflow.app.model.User;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * SQLite replacement for the SQL Server TaskFlowDB used in the .NET version.
 * Dates are stored as text in yyyy-MM-dd so they sort and compare correctly.
 */
public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "taskflow.db";
    private static final int DB_VERSION = 1;

    private static DBHelper instance;

    public static synchronized DBHelper get(Context context) {
        if (instance == null) instance = new DBHelper(context.getApplicationContext());
        return instance;
    }

    private DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ---------- date helpers ----------
    public static String daysFromToday(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    public static String today() { return daysFromToday(0); }

    // ---------- schema ----------
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Users (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "Name TEXT NOT NULL," +
                "Email TEXT," +
                "Username TEXT NOT NULL UNIQUE," +
                "Password TEXT NOT NULL," +
                "Role TEXT NOT NULL DEFAULT 'Employee'," +
                "Department TEXT," +
                "Contact TEXT," +
                "Status TEXT NOT NULL DEFAULT 'Active')");

        db.execSQL("CREATE TABLE Projects (" +
                "ProjectID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ProjectName TEXT NOT NULL," +
                "Description TEXT," +
                "StartDate TEXT," +
                "EndDate TEXT," +
                "Status TEXT NOT NULL DEFAULT 'Not Started')");

        db.execSQL("CREATE TABLE Tasks (" +
                "TaskID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "ProjectID INTEGER NOT NULL REFERENCES Projects(ProjectID)," +
                "TaskTitle TEXT NOT NULL," +
                "Description TEXT," +
                "AssignedTo INTEGER REFERENCES Users(UserID)," +
                "Priority TEXT NOT NULL DEFAULT 'Medium'," +
                "Status TEXT NOT NULL DEFAULT 'Pending'," +
                "Progress INTEGER NOT NULL DEFAULT 0," +
                "StartDate TEXT," +
                "DueDate TEXT," +
                "CreatedBy INTEGER REFERENCES Users(UserID)," +
                "CreatedDate TEXT)");

        db.execSQL("CREATE TABLE TaskComments (" +
                "CommentID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "TaskID INTEGER NOT NULL REFERENCES Tasks(TaskID) ON DELETE CASCADE," +
                "UserID INTEGER REFERENCES Users(UserID)," +
                "Message TEXT NOT NULL," +
                "CreatedDate TEXT DEFAULT CURRENT_TIMESTAMP)");

        db.execSQL("CREATE TABLE TaskAttachments (" +
                "AttachmentID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "TaskID INTEGER NOT NULL REFERENCES Tasks(TaskID) ON DELETE CASCADE," +
                "UploadedBy INTEGER REFERENCES Users(UserID)," +
                "FileName TEXT NOT NULL," +
                "StoredFileName TEXT NOT NULL," +
                "FileSizeKB INTEGER," +
                "UploadedDate TEXT DEFAULT CURRENT_TIMESTAMP)");

        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS TaskAttachments");
        db.execSQL("DROP TABLE IF EXISTS TaskComments");
        db.execSQL("DROP TABLE IF EXISTS Tasks");
        db.execSQL("DROP TABLE IF EXISTS Projects");
        db.execSQL("DROP TABLE IF EXISTS Users");
        onCreate(db);
    }

    // ---------- demo data (same logins as the web version) ----------
    private void seed(SQLiteDatabase db) {
        long admin = insertUser(db, "Admin", "admin@taskflow.com", "admin", "admin123", "Admin", "Management", "9999999999");
        long manager = insertUser(db, "Priya Shah", "priya@taskflow.com", "manager", "manager123", "Manager", "Operations", "9999999997");
        long rahul = insertUser(db, "Rahul Mehta", "rahul@taskflow.com", "rahul", "rahul123", "Employee", "Development", "9999999998");
        long neha = insertUser(db, "Neha Patel", "neha@taskflow.com", "neha", "neha123", "Employee", "Design", "9999999996");

        long p1 = insertProject(db, "Website Redesign", "Redesign the company website", daysFromToday(-10), daysFromToday(30), "In Progress");
        long p2 = insertProject(db, "Mobile Banking App", "Customer banking app for Android", daysFromToday(-3), daysFromToday(60), "Not Started");

        insertTask(db, p1, "Design homepage mockup", "Create the homepage layout in Figma", neha, "High", "Completed", 100, -10, -3, admin);
        insertTask(db, p1, "Build responsive header", "Header with navigation for all screen sizes", rahul, "Medium", "In Progress", 60, -5, 7, admin);
        insertTask(db, p1, "Fix footer links", "Update broken links in the footer", rahul, "Low", "Pending", 0, -2, -1, manager);
        insertTask(db, p2, "Login screen UI", "Design and build the login screen", neha, "High", "In Progress", 30, -1, 10, manager);
        insertTask(db, p2, "Set up database schema", "Tables for accounts and transactions", rahul, "High", "Pending", 0, 0, 14, admin);
    }

    private long insertUser(SQLiteDatabase db, String name, String email, String username,
                            String password, String role, String dept, String contact) {
        ContentValues v = new ContentValues();
        v.put("Name", name);
        v.put("Email", email);
        v.put("Username", username);
        v.put("Password", password);
        v.put("Role", role);
        v.put("Department", dept);
        v.put("Contact", contact);
        v.put("Status", "Active");
        return db.insert("Users", null, v);
    }

    private long insertProject(SQLiteDatabase db, String name, String desc, String start, String end, String status) {
        ContentValues v = new ContentValues();
        v.put("ProjectName", name);
        v.put("Description", desc);
        v.put("StartDate", start);
        v.put("EndDate", end);
        v.put("Status", status);
        return db.insert("Projects", null, v);
    }

    private void insertTask(SQLiteDatabase db, long projectId, String title, String desc, long assignedTo,
                            String priority, String status, int progress, int startOffset, int dueOffset, long createdBy) {
        ContentValues v = new ContentValues();
        v.put("ProjectID", projectId);
        v.put("TaskTitle", title);
        v.put("Description", desc);
        v.put("AssignedTo", assignedTo);
        v.put("Priority", priority);
        v.put("Status", status);
        v.put("Progress", progress);
        v.put("StartDate", daysFromToday(startOffset));
        v.put("DueDate", daysFromToday(dueOffset));
        v.put("CreatedBy", createdBy);
        v.put("CreatedDate", today());
        db.insert("Tasks", null, v);
    }

    // ---------- auth ----------
    /** Returns the matching user, or null if username/password are wrong. */
    public User login(String username, String password) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT UserID, Name, Email, Username, Role, Department, Contact, Status " +
                        "FROM Users WHERE Username=? AND Password=?",
                new String[]{username, password});
        try {
            if (c.moveToFirst()) {
                User u = new User();
                u.id = c.getInt(0);
                u.name = c.getString(1);
                u.email = c.getString(2);
                u.username = c.getString(3);
                u.role = c.getString(4);
                u.department = c.getString(5);
                u.contact = c.getString(6);
                u.status = c.getString(7);
                return u;
            }
        } finally {
            c.close();
        }
        return null;
    }

    // ---------- dashboard stats ----------
    private int count(String sql, String... args) {
        Cursor c = getReadableDatabase().rawQuery(sql, args);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    /** userId <= 0 gives stats for all tasks (Admin/Manager); otherwise only that employee's tasks. */
    public Stats getStats(int userId) {
        Stats s = new Stats();
        String and = userId > 0 ? " AND AssignedTo=" + userId : "";
        s.employees = count("SELECT COUNT(*) FROM Users WHERE Role='Employee'");
        s.projects = count("SELECT COUNT(*) FROM Projects");
        s.total = count("SELECT COUNT(*) FROM Tasks WHERE 1=1" + and);
        s.pending = count("SELECT COUNT(*) FROM Tasks WHERE Status='Pending'" + and);
        s.inProgress = count("SELECT COUNT(*) FROM Tasks WHERE Status='In Progress'" + and);
        s.completed = count("SELECT COUNT(*) FROM Tasks WHERE Status='Completed'" + and);
        s.overdue = count("SELECT COUNT(*) FROM Tasks WHERE Status<>'Completed' AND DueDate<?" + and, today());
        return s;
    }
}
