package com.taskflow.app.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Project;
import com.taskflow.app.model.Task;
import com.taskflow.app.model.User;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Screen for Supervisor/Manager/Admin to assign a new task or edit an existing task. */
public class AssignTaskActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private SessionManager session;
    private EditText etTitle, etDescription;
    private Spinner spProject, spEmployee;
    private TextView btnPriorityLow, btnPriorityMedium, btnPriorityHigh, tvDueDatePicker, tvScreenTitle;
    private Button btnSaveTask;

    private final List<Project> projects = new ArrayList<>();
    private final List<User> employees = new ArrayList<>();
    private String selectedPriority = "Medium";
    private String selectedDueDate;
    private int editTaskId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn() || !session.isAdminOrManager()) {
            Nav.goLogin(this);
            return;
        }
        setContentView(R.layout.activity_assign_task);

        editTaskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spProject = findViewById(R.id.spProject);
        spEmployee = findViewById(R.id.spEmployee);
        btnPriorityLow = findViewById(R.id.btnPriorityLow);
        btnPriorityMedium = findViewById(R.id.btnPriorityMedium);
        btnPriorityHigh = findViewById(R.id.btnPriorityHigh);
        tvDueDatePicker = findViewById(R.id.tvDueDatePicker);
        btnSaveTask = findViewById(R.id.btnSaveTask);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvNewProject).setOnClickListener(v -> showNewProjectDialog());

        btnPriorityLow.setOnClickListener(v -> selectPriority("Low"));
        btnPriorityMedium.setOnClickListener(v -> selectPriority("Medium"));
        btnPriorityHigh.setOnClickListener(v -> selectPriority("High"));

        selectedDueDate = DBHelper.daysFromToday(7);
        tvDueDatePicker.setText(selectedDueDate);
        tvDueDatePicker.setOnClickListener(v -> openDatePicker());

        loadSpinners(-1, -1);

        if (editTaskId > 0) {
            populateForEdit(editTaskId);
        } else {
            selectPriority("Medium");
        }

        btnSaveTask.setOnClickListener(v -> saveTask());
    }

    private void loadSpinners(int selectProjectId, int selectEmployeeId) {
        DBHelper db = DBHelper.get(this);
        projects.clear();
        projects.addAll(db.getProjects());
        ArrayAdapter<Project> projectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, projects);
        projectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProject.setAdapter(projectAdapter);

        if (selectProjectId > 0) {
            for (int i = 0; i < projects.size(); i++) {
                if (projects.get(i).id == selectProjectId) {
                    spProject.setSelection(i);
                    break;
                }
            }
        }

        employees.clear();
        employees.addAll(db.getEmployees());
        ArrayAdapter<User> empAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, employees);
        empAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEmployee.setAdapter(empAdapter);

        if (selectEmployeeId > 0) {
            for (int i = 0; i < employees.size(); i++) {
                if (employees.get(i).id == selectEmployeeId) {
                    spEmployee.setSelection(i);
                    break;
                }
            }
        }
    }

    private void populateForEdit(int taskId) {
        Task task = DBHelper.get(this).getTaskById(taskId);
        if (task == null) {
            finish();
            return;
        }
        tvScreenTitle.setText("Edit Task");
        btnSaveTask.setText("Save Changes");
        etTitle.setText(task.title);
        etDescription.setText(task.description);
        selectPriority(task.priority != null ? task.priority : "Medium");
        if (task.dueDate != null && !task.dueDate.isEmpty()) {
            selectedDueDate = task.dueDate;
            tvDueDatePicker.setText(selectedDueDate);
        }
        loadSpinners(task.projectId, task.assignedTo);
    }

    private void selectPriority(String priority) {
        selectedPriority = priority;
        stylePriorityBtn(btnPriorityLow, "Low".equals(priority));
        stylePriorityBtn(btnPriorityMedium, "Medium".equals(priority));
        stylePriorityBtn(btnPriorityHigh, "High".equals(priority));
    }

    private void stylePriorityBtn(TextView btn, boolean active) {
        btn.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
        btn.setTextColor(ContextCompat.getColor(this, active ? R.color.white : R.color.tf_muted));
    }

    private void openDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedDueDate != null && selectedDueDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            String[] parts = selectedDueDate.split("-");
            try {
                cal.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
            } catch (NumberFormatException ignored) {
            }
        }
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDueDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    tvDueDatePicker.setText(selectedDueDate);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void showNewProjectDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText etProjName = new EditText(this);
        etProjName.setHint("Project name");
        container.addView(etProjName);

        EditText etProjDesc = new EditText(this);
        etProjDesc.setHint("Short description (optional)");
        container.addView(etProjDesc);

        new AlertDialog.Builder(this)
                .setTitle("Create New Project")
                .setView(container)
                .setPositiveButton("Create", (d, w) -> {
                    String name = etProjName.getText().toString().trim();
                    String desc = etProjDesc.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(this, "Project name is required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    long newId = DBHelper.get(this).createProject(name, desc);
                    if (newId > 0) {
                        int currentEmpId = spEmployee.getSelectedItemPosition() >= 0 && spEmployee.getSelectedItemPosition() < employees.size()
                                ? employees.get(spEmployee.getSelectedItemPosition()).id : -1;
                        loadSpinners((int) newId, currentEmpId);
                        Toast.makeText(this, "Project created", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Please enter a task title");
            etTitle.requestFocus();
            return;
        }
        if (projects.isEmpty() || spProject.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "Please select or create a project", Toast.LENGTH_SHORT).show();
            return;
        }
        if (employees.isEmpty() || spEmployee.getSelectedItemPosition() < 0) {
            Toast.makeText(this, "No active employee available to assign", Toast.LENGTH_SHORT).show();
            return;
        }

        Project project = projects.get(spProject.getSelectedItemPosition());
        User employee = employees.get(spEmployee.getSelectedItemPosition());
        DBHelper db = DBHelper.get(this);

        if (editTaskId > 0) {
            db.updateTask(editTaskId, project.id, title, desc, employee.id, selectedPriority, selectedDueDate);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        } else {
            long id = db.createTask(project.id, title, desc, employee.id, selectedPriority, selectedDueDate, session.getUserId());
            if (id > 0) {
                db.addTaskComment((int) id, session.getUserId(),
                        "Assigned task to " + employee.name + " (Priority: " + selectedPriority + ", Due: " + selectedDueDate + ")");
                Toast.makeText(this, "Task assigned to " + employee.name, Toast.LENGTH_SHORT).show();
            }
        }
        finish();
    }
}
