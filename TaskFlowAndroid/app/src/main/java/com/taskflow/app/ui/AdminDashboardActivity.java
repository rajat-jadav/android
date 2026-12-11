package com.taskflow.app.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Stats;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

/** Dashboard for Admin and Manager (same screen, as in the web version). */
public class AdminDashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvEmployees, tvProjects, tvTasks, tvOverdue, tvPending, tvInProgress, tvCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn() || !session.isAdminOrManager()) {
            Nav.goLogin(this);
            return;
        }
        setContentView(R.layout.activity_admin_dashboard);

        ((TextView) findViewById(R.id.tvWelcome)).setText("Welcome, " + session.getName());
        ((TextView) findViewById(R.id.tvRole)).setText(session.getRole());

        tvEmployees = findViewById(R.id.tvEmployees);
        tvProjects = findViewById(R.id.tvProjects);
        tvTasks = findViewById(R.id.tvTasks);
        tvOverdue = findViewById(R.id.tvOverdue);
        tvPending = findViewById(R.id.tvPending);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvCompleted = findViewById(R.id.tvCompleted);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Nav.goLogin(this);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvEmployees == null) return; // redirected to login in onCreate
        Stats s = DBHelper.get(this).getStats(0);
        tvEmployees.setText(String.valueOf(s.employees));
        tvProjects.setText(String.valueOf(s.projects));
        tvTasks.setText(String.valueOf(s.total));
        tvOverdue.setText(String.valueOf(s.overdue));
        tvPending.setText(String.valueOf(s.pending));
        tvInProgress.setText(String.valueOf(s.inProgress));
        tvCompleted.setText(String.valueOf(s.completed));
    }
}
