package com.taskflow.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Stats;
import com.taskflow.app.model.Task;
import com.taskflow.app.model.User;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

/** Dashboard for Admin and Manager: view team stats, assign tasks, and monitor employee progress. */
public class AdminDashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvEmployees, tvProjects, tvTasks, tvOverdue, tvPending, tvInProgress, tvCompleted, tvEmpty;
    private TextView chipAll, chipPending, chipInProgress, chipCompleted, chipOverdue;
    private Spinner spEmployeeFilter;
    private TaskAdapter taskAdapter;

    private final List<User> filterEmployees = new ArrayList<>();
    private String selectedStatus = "All";
    private int selectedEmployeeId = 0;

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
        tvEmpty = findViewById(R.id.tvEmpty);

        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipCompleted = findViewById(R.id.chipCompleted);
        chipOverdue = findViewById(R.id.chipOverdue);
        spEmployeeFilter = findViewById(R.id.spEmployeeFilter);

        RecyclerView rvTasks = findViewById(R.id.rvTasks);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        taskAdapter = new TaskAdapter(true, task -> Nav.openTaskDetail(this, task.id));
        rvTasks.setAdapter(taskAdapter);

        findViewById(R.id.btnAssignTask).setOnClickListener(v -> Nav.openAssignTask(this));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            session.logout();
            Nav.goLogin(this);
        });

        setupStatusChips();
        setupEmployeeFilter();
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
            loadTasks();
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

    private void setupEmployeeFilter() {
        filterEmployees.clear();
        User allOption = new User();
        allOption.id = 0;
        allOption.name = "All Employees";
        filterEmployees.add(allOption);
        filterEmployees.addAll(DBHelper.get(this).getEmployees());

        List<String> labels = new ArrayList<>();
        for (User u : filterEmployees) {
            labels.add(u.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEmployeeFilter.setAdapter(adapter);
        spEmployeeFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < filterEmployees.size()) {
                    selectedEmployeeId = filterEmployees.get(position).id;
                    loadTasks();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedEmployeeId = 0;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tvEmployees == null) return;
        refreshStats();
        loadTasks();
    }

    private void refreshStats() {
        Stats s = DBHelper.get(this).getStats(0);
        tvEmployees.setText(s.employees + " Employees");
        tvProjects.setText(s.projects + " Projects");
        tvTasks.setText(String.valueOf(s.total));
        tvOverdue.setText(String.valueOf(s.overdue));
        tvPending.setText(s.pending + " Pending");
        tvInProgress.setText(String.valueOf(s.inProgress));
        tvCompleted.setText(String.valueOf(s.completed));
    }

    private void loadTasks() {
        List<Task> tasks = DBHelper.get(this).getTasks(selectedStatus, selectedEmployeeId);
        taskAdapter.setTasks(tasks);
        tvEmpty.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
