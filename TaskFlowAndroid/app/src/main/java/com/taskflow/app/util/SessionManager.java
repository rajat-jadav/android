package com.taskflow.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.taskflow.app.model.User;

/** Replaces ASP.NET Session["UserID"], Session["Name"], Session["Role"]. */
public class SessionManager {

    private static final String PREFS = "taskflow_session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void save(User u) {
        prefs.edit()
                .putInt("userId", u.id)
                .putString("name", u.name)
                .putString("role", u.role)
                .apply();
    }

    public boolean isLoggedIn() { return getUserId() > 0; }
    public int getUserId() { return prefs.getInt("userId", 0); }
    public String getName() { return prefs.getString("name", ""); }
    public String getRole() { return prefs.getString("role", ""); }

    public boolean isAdmin() { return "Admin".equals(getRole()); }
    public boolean isManager() { return "Manager".equals(getRole()); }
    public boolean isAdminOrManager() { return isAdmin() || isManager(); }

    public void logout() { prefs.edit().clear().apply(); }
}
