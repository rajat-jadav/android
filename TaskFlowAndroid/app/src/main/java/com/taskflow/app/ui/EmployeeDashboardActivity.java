package com.taskflow.app.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Stats;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

public class EmployeeDashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvTotal, tvPending, tvInProgress, tvCompleted, tvOverdue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn() || session.isAdminOrManager()) {
            Nav.goLogin(this);
            return;
        }
        setContentView(R.layout.activity_employee_dashboard);

        ((TextView) findViewById(R.id.tvWelcome)).setText("Welcome, " + session.getName());

        tvTotal = findViewById(R.id.tvTotal);
        tvPending = findViewById(R.id.tvPending);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvCompleted = findViewById(R.id.tvCompleted);
        tvOverdue = findViewById(R.id.tvOverdue);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Nav.goLogin(this);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvTotal == null) return;
        Stats s = DBHelper.get(this).getStats(session.getUserId());
        tvTotal.setText(String.valueOf(s.total));
        tvPending.setText(String.valueOf(s.pending));
        tvInProgress.setText(String.valueOf(s.inProgress));
        tvCompleted.setText(String.valueOf(s.completed));
        tvOverdue.setText(String.valueOf(s.overdue));
    }
}
