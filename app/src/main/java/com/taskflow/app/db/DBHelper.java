package com.taskflow.app.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.taskflow.app.model.Project;
import com.taskflow.app.model.Stats;
import com.taskflow.app.model.Task;
import com.taskflow.app.model.TaskComment;
import com.taskflow.app.model.User;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite database for TaskFlow: Users, Projects, Tasks, TaskComments, TaskAttachments.
 * Dates are stored as text in yyyy-MM-dd so they sort and compare reliably.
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

    public static String today() {
        return daysFromToday(0);
    }

    public static String nowTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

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

    // ---------- demo data ----------
    private void seed(SQLiteDatabase db) {
        long admin = insertUser(db, "Admin", "admin@taskflow.com", "admin", "admin123", "Admin", "Management", "9999999999");
        long manager = insertUser(db, "Priya Shah", "priya@taskflow.com", "manager", "manager123", "Manager", "Operations", "9999999997");
        long rahul = insertUser(db, "Rahul Mehta", "rahul@taskflow.com", "rahul", "rahul123", "Employee", "Development", "9999999998");
        long neha = insertUser(db, "Neha Patel", "neha@taskflow.com", "neha", "neha123", "Employee", "Design", "9999999996");

        long p1 = insertProject(db, "Website Redesign", "Redesign the company website", daysFromToday(-10), daysFromToday(30), "In Progress");
        long p2 = insertProject(db, "Mobile Banking App", "Customer banking app for Android", daysFromToday(-3), daysFromToday(60), "In Progress");

        long t1 = insertTask(db, p1, "Design homepage mockup", "Create the homepage layout and component library in Figma.", neha, "High", "Completed", 100, -10, -3, admin);
        long t2 = insertTask(db, p1, "Build responsive header", "Implement sticky navigation header with mobile menu for all screen sizes.", rahul, "Medium", "In Progress", 60, -5, 7, admin);
        long t3 = insertTask(db, p1, "Fix footer links", "Audit and update all broken support and policy links in the footer.", rahul, "Low", "Pending", 0, -2, -1, manager);
        long t4 = insertTask(db, p2, "Login screen UI", "Design and build the login screen with biometric option and error states.", neha, "High", "In Progress", 30, -1, 10, manager);
        insertTask(db, p2, "Set up database schema", "Create normalized SQLite tables for user accounts and transactions.", rahul, "High", "Pending", 0, 0, 14, admin);

        insertSeedComment(db, t1, neha, "Updated progress to 100% (Completed) — Final mockups approved and shared.");
        insertSeedComment(db, t2, rahul, "Updated progress to 60% (In Progress) — Desktop layout done, working on mobile drawer.");
        insertSeedComment(db, t2, manager, "Looks good Rahul, please check tablet breakpoint too.");
        insertSeedComment(db, t4, neha, "Updated progress to 30% (In Progress) — Wireframes ready, starting high-fidelity layout.");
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

    private long insertTask(SQLiteDatabase db, long projectId, String title, String desc, long assignedTo,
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
        return db.insert("Tasks", null, v);
    }

    private void insertSeedComment(SQLiteDatabase db, long taskId, long userId, String message) {
        ContentValues v = new ContentValues();
        v.put("TaskID", taskId);
        v.put("UserID", userId);
        v.put("Message", message);
        v.put("CreatedDate", nowTimestamp());
        db.insert("TaskComments", null, v);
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
                return readUser(c);
            }
        } finally {
            c.close();
        }
        return null;
    }

    private User readUser(Cursor c) {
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

    // ---------- users & projects ----------
    public List<User> getEmployees() {
        List<User> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT UserID, Name, Email, Username, Role, Department, Contact, Status " +
                        "FROM Users WHERE Role='Employee' AND Status='Active' ORDER BY Name ASC",
                null);
        try {
            while (c.moveToNext()) {
                list.add(readUser(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public List<Project> getProjects() {
        List<Project> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT ProjectID, ProjectName, Description, StartDate, EndDate, Status " +
                        "FROM Projects ORDER BY ProjectName ASC",
                null);
        try {
            while (c.moveToNext()) {
                Project p = new Project();
                p.id = c.getInt(0);
                p.name = c.getString(1);
                p.description = c.getString(2);
                p.startDate = c.getString(3);
                p.endDate = c.getString(4);
                p.status = c.getString(5);
                list.add(p);
            }
        } finally {
            c.close();
        }
        return list;
    }

    public long createProject(String name, String description) {
        ContentValues v = new ContentValues();
        v.put("ProjectName", name);
        v.put("Description", description);
        v.put("StartDate", today());
        v.put("EndDate", daysFromToday(30));
        v.put("Status", "In Progress");
        return getWritableDatabase().insert("Projects", null, v);
    }

    // ---------- tasks CRUD ----------
    private static final String TASK_SELECT =
            "SELECT t.TaskID, t.ProjectID, COALESCE(p.ProjectName, 'General'), " +
                    "t.TaskTitle, t.Description, t.AssignedTo, COALESCE(u.Name, 'Unassigned'), " +
                    "t.Priority, t.Status, t.Progress, t.StartDate, t.DueDate, " +
                    "t.CreatedBy, COALESCE(cb.Name, 'Manager'), t.CreatedDate " +
                    "FROM Tasks t " +
                    "LEFT JOIN Projects p ON t.ProjectID = p.ProjectID " +
                    "LEFT JOIN Users u ON t.AssignedTo = u.UserID " +
                    "LEFT JOIN Users cb ON t.CreatedBy = cb.UserID ";

    private Task readTask(Cursor c) {
        Task t = new Task();
        t.id = c.getInt(0);
        t.projectId = c.getInt(1);
        t.projectName = c.getString(2);
        t.title = c.getString(3);
        t.description = c.getString(4);
        t.assignedTo = c.getInt(5);
        t.assignedToName = c.getString(6);
        t.priority = c.getString(7);
        t.status = c.getString(8);
        t.progress = c.getInt(9);
        t.startDate = c.getString(10);
        t.dueDate = c.getString(11);
        t.createdBy = c.getInt(12);
        t.createdByName = c.getString(13);
        t.createdDate = c.getString(14);
        return t;
    }

    /**
     * Queries tasks with optional statusFilter ("All", "Pending", "In Progress", "Completed", "Overdue")
     * and optional employeeIdFilter (<= 0 means all employees).
     */
    public List<Task> getTasks(String statusFilter, int employeeIdFilter) {
        List<Task> list = new ArrayList<>();
        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<String> args = new ArrayList<>();

        if (employeeIdFilter > 0) {
            where.append("AND t.AssignedTo=? ");
            args.add(String.valueOf(employeeIdFilter));
        }

        if (statusFilter != null && !"All".equals(statusFilter)) {
            if ("Overdue".equals(statusFilter)) {
                where.append("AND t.Status<>'Completed' AND t.DueDate<? ");
                args.add(today());
            } else {
                where.append("AND t.Status=? ");
                args.add(statusFilter);
            }
        }

        String orderBy = "ORDER BY CASE t.Status WHEN 'Completed' THEN 2 ELSE 1 END, " +
                "t.DueDate ASC, t.TaskID DESC";

        Cursor c = getReadableDatabase().rawQuery(
                TASK_SELECT + where + orderBy,
                args.toArray(new String[0]));
        try {
            while (c.moveToNext()) {
                list.add(readTask(c));
            }
        } finally {
            c.close();
        }
        return list;
    }

    public Task getTaskById(int taskId) {
        Cursor c = getReadableDatabase().rawQuery(
                TASK_SELECT + "WHERE t.TaskID=?",
                new String[]{String.valueOf(taskId)});
        try {
            if (c.moveToFirst()) {
                return readTask(c);
            }
        } finally {
            c.close();
        }
        return null;
    }

    public long createTask(int projectId, String title, String description, int assignedTo,
                           String priority, String dueDate, int createdBy) {
        ContentValues v = new ContentValues();
        v.put("ProjectID", projectId);
        v.put("TaskTitle", title);
        v.put("Description", description);
        v.put("AssignedTo", assignedTo);
        v.put("Priority", priority);
        v.put("Status", "Pending");
        v.put("Progress", 0);
        v.put("StartDate", today());
        v.put("DueDate", dueDate);
        v.put("CreatedBy", createdBy);
        v.put("CreatedDate", today());
        return getWritableDatabase().insert("Tasks", null, v);
    }

    public int updateTask(int taskId, int projectId, String title, String description,
                          int assignedTo, String priority, String dueDate) {
        ContentValues v = new ContentValues();
        v.put("ProjectID", projectId);
        v.put("TaskTitle", title);
        v.put("Description", description);
        v.put("AssignedTo", assignedTo);
        v.put("Priority", priority);
        v.put("DueDate", dueDate);
        return getWritableDatabase().update("Tasks", v, "TaskID=?", new String[]{String.valueOf(taskId)});
    }

    public int deleteTask(int taskId) {
        return getWritableDatabase().delete("Tasks", "TaskID=?", new String[]{String.valueOf(taskId)});
    }

    /**
     * Updates task progress and status, and automatically logs a progress entry in TaskComments
     * so managers see both the updated bar/status and a history of updates.
     */
    public boolean updateTaskProgress(int taskId, int progress, String status, int userId, String note) {
        int clamped = Math.max(0, Math.min(100, progress));
        ContentValues v = new ContentValues();
        v.put("Progress", clamped);
        v.put("Status", status);
        int rows = getWritableDatabase().update("Tasks", v, "TaskID=?", new String[]{String.valueOf(taskId)});

        if (rows > 0) {
            String trimmedNote = note != null ? note.trim() : "";
            String logMsg = "Updated progress to " + clamped + "% (" + status + ")";
            if (!trimmedNote.isEmpty()) {
                logMsg += " — " + trimmedNote;
            }
            addTaskComment(taskId, userId, logMsg);
            return true;
        }
        return false;
    }

    // ---------- comments / activity ----------
    public List<TaskComment> getTaskComments(int taskId) {
        List<TaskComment> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT tc.CommentID, tc.TaskID, tc.UserID, COALESCE(u.Name, 'User'), " +
                        "COALESCE(u.Role, 'Employee'), tc.Message, tc.CreatedDate " +
                        "FROM TaskComments tc " +
                        "LEFT JOIN Users u ON tc.UserID = u.UserID " +
                        "WHERE tc.TaskID=? ORDER BY tc.CommentID DESC",
                new String[]{String.valueOf(taskId)});
        try {
            while (c.moveToNext()) {
                TaskComment tc = new TaskComment();
                tc.id = c.getInt(0);
                tc.taskId = c.getInt(1);
                tc.userId = c.getInt(2);
                tc.userName = c.getString(3);
                tc.userRole = c.getString(4);
                tc.message = c.getString(5);
                tc.createdDate = c.getString(6);
                list.add(tc);
            }
        } finally {
            c.close();
        }
        return list;
    }

    public long addTaskComment(int taskId, int userId, String message) {
        ContentValues v = new ContentValues();
        v.put("TaskID", taskId);
        v.put("UserID", userId);
        v.put("Message", message);
        v.put("CreatedDate", nowTimestamp());
        return getWritableDatabase().insert("TaskComments", null, v);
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
        s.employees = count("SELECT COUNT(*) FROM Users WHERE Role='Employee' AND Status='Active'");
        s.projects = count("SELECT COUNT(*) FROM Projects");
        if (userId > 0) {
            String uid = String.valueOf(userId);
            s.total = count("SELECT COUNT(*) FROM Tasks WHERE AssignedTo=?", uid);
            s.pending = count("SELECT COUNT(*) FROM Tasks WHERE Status='Pending' AND AssignedTo=?", uid);
            s.inProgress = count("SELECT COUNT(*) FROM Tasks WHERE Status='In Progress' AND AssignedTo=?", uid);
            s.completed = count("SELECT COUNT(*) FROM Tasks WHERE Status='Completed' AND AssignedTo=?", uid);
            s.overdue = count("SELECT COUNT(*) FROM Tasks WHERE Status<>'Completed' AND DueDate<? AND AssignedTo=?", today(), uid);
        } else {
            s.total = count("SELECT COUNT(*) FROM Tasks");
            s.pending = count("SELECT COUNT(*) FROM Tasks WHERE Status='Pending'");
            s.inProgress = count("SELECT COUNT(*) FROM Tasks WHERE Status='In Progress'");
            s.completed = count("SELECT COUNT(*) FROM Tasks WHERE Status='Completed'");
            s.overdue = count("SELECT COUNT(*) FROM Tasks WHERE Status<>'Completed' AND DueDate<?", today());
        }
        return s;
    }
}
