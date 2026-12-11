package com.taskflow.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Stats;
import com.taskflow.app.model.Task;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

import java.util.List;

/** Dashboard for Employees: view personal stats, filter assigned tasks, and open tasks to update progress. */
public class EmployeeDashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvTotal, tvPending, tvInProgress, tvCompleted, tvOverdue, tvEmpty;
    private TextView chipAll, chipPending, chipInProgress, chipCompleted, chipOverdue;
    private TaskAdapter taskAdapter;
    private String selectedStatus = "All";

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
        tvEmpty = findViewById(R.id.tvEmpty);

        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipCompleted = findViewById(R.id.chipCompleted);
        chipOverdue = findViewById(R.id.chipOverdue);

        RecyclerView rvMyTasks = findViewById(R.id.rvMyTasks);
        rvMyTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(false, task -> Nav.openTaskDetail(this, task.id));
        rvMyTasks.setAdapter(taskAdapter);

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Nav.goLogin(this);
        });

        setupStatusChips();
    }

    private void setupStatusChips() {
        View.OnClickListener click = v -> {
            int id = v.getId();
            if (id == R.id.chipPending) selectedStatus = "Pending";
            else if (id == R.id.chipInProgress) selectedStatus = "In Progress";
            else if (id == R.id.chipCompleted) selectedStatus = "Completed";
            else if (id == R.id.chipOverdue) selectedStatus = "Overdue";
            else selectedStatus = "All";
            updateChipStyles();
            loadMyTasks();
        };
        chipAll.setOnClickListener(click);
        chipPending.setOnClickListener(click);
        chipInProgress.setOnClickListener(click);
        chipCompleted.setOnClickListener(click);
        chipOverdue.setOnClickListener(click);
        updateChipStyles();
    }

    private void updateChipStyles() {
        styleChip(chipAll, "All".equals(selectedStatus));
        styleChip(chipPending, "Pending".equals(selectedStatus));
        styleChip(chipInProgress, "In Progress".equals(selectedStatus));
        styleChip(chipCompleted, "Completed".equals(selectedStatus));
        styleChip(chipOverdue, "Overdue".equals(selectedStatus));
    }

    private void styleChip(TextView chip, boolean active) {
        chip.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
        chip.setTextColor(ContextCompat.getColor(this, active ? R.color.white : R.color.tf_muted));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvTotal == null) return;
        refreshStats();
        loadMyTasks();
    }

    private void refreshStats() {
        Stats s = DBHelper.get(this).getStats(session.getUserId());
        tvTotal.setText(String.valueOf(s.total));
        tvInProgress.setText(String.valueOf(s.inProgress));
        tvPending.setText(s.pending + " Pending");
        tvCompleted.setText(s.completed + " Completed");
        tvOverdue.setText(s.overdue + " Overdue");
    }

    private void loadMyTasks() {
        List<Task> tasks = DBHelper.get(this).getTasks(selectedStatus, session.getUserId());
        taskAdapter.setTasks(tasks);
        tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
