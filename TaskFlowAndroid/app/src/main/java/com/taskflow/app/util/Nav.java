package com.taskflow.app.util;

import android.app.Activity;
import android.content.Intent;

import com.taskflow.app.ui.AdminDashboardActivity;
import com.taskflow.app.ui.EmployeeDashboardActivity;
import com.taskflow.app.ui.LoginActivity;

/** Role-based routing, same rule as Login.aspx.cs: Admin/Manager -> admin area, else employee area. */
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
}
