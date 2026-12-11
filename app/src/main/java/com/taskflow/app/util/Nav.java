package com.taskflow.app.util;

import android.app.Activity;
import android.content.Intent;

import com.taskflow.app.ui.AdminDashboardActivity;
import com.taskflow.app.ui.AssignTaskActivity;
import com.taskflow.app.ui.EmployeeDashboardActivity;
import com.taskflow.app.ui.LoginActivity;
import com.taskflow.app.ui.TaskDetailActivity;

/** Centralized navigation helper for role-based routing and task screens. */
public class Nav {

    public static void goHome(Activity from, String role) {
        Class<?> target = ("Admin".equals(role) || "Manager".equals(role))
                ? AdminDashboardActivity.class
                : EmployeeDashboardActivity.class;
        Intent i = new Intent(from, target);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(i);
        from.finish();
    }

    public static void goLogin(Activity from) {
        Intent i = new Intent(from, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(i);
        from.finish();
    }

    public static void openAssignTask(Activity from) {
        Intent i = new Intent(from, AssignTaskActivity.class);
        from.startActivity(i);
    }

    public static void openEditTask(Activity from, int taskId) {
        Intent i = new Intent(from, AssignTaskActivity.class);
        i.putExtra(AssignTaskActivity.EXTRA_TASK_ID, taskId);
        from.startActivity(i);
    }

    public static void openTaskDetail(Activity from, int taskId) {
        Intent i = new Intent(from, TaskDetailActivity.class);
        i.putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId);
        from.startActivity(i);
    }
}
