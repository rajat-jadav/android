package com.taskflow.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.db.DBHelper;
import com.taskflow.app.model.Task;
import com.taskflow.app.model.TaskComment;
import com.taskflow.app.util.Nav;
import com.taskflow.app.util.SessionManager;

import java.util.List;

/**
 * Shared Task Detail screen:
 * - Employees update progress (0-100%), change status, and add progress notes.
 * - Managers review live progress, post feedback comments, edit/reassign, or delete the task.
 */
public class TaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TASK_ID = "extra_task_id";

    private SessionManager session;
    private int taskId;
    private Task currentTask;

    private TextView tvProject, tvPriority, tvStatusBadge, tvTitle, tvDescription;
    private TextView tvAssignedTo, tvCreatedBy, tvStartDate, tvDueDate;
    private TextView tvProgressPercent, tvNoComments;
    private TextView btnStatusPending, btnStatusInProgress, btnStatusCompleted;
    private ProgressBar pbDetailProgress;
    private SeekBar sbProgress;
    private EditText etProgressNote, etComment;
    private Button btnEditTask, btnDeleteTask;
    private CommentAdapter commentAdapter;

    private int draftProgress = 0;
    private String draftStatus = "Pending";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            Nav.goLogin(this);
            return;
        }
        setContentView(R.layout.activity_task_detail);

        taskId = getIntent().getIntExtra(EXTRA_TASK_ID, -1);
        if (taskId <= 0) {
            finish();
            return;
        }

        tvProject = findViewById(R.id.tvProject);
        tvPriority = findViewById(R.id.tvPriority);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvAssignedTo = findViewById(R.id.tvAssignedTo);
        tvCreatedBy = findViewById(R.id.tvCreatedBy);
        tvStartDate = findViewById(R.id.tvStartDate);
        tvDueDate = findViewById(R.id.tvDueDate);

        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        pbDetailProgress = findViewById(R.id.pbDetailProgress);
        sbProgress = findViewById(R.id.sbProgress);
        btnStatusPending = findViewById(R.id.btnStatusPending);
        btnStatusInProgress = findViewById(R.id.btnStatusInProgress);
        btnStatusCompleted = findViewById(R.id.btnStatusCompleted);
        etProgressNote = findViewById(R.id.etProgressNote);
        etComment = findViewById(R.id.etComment);
        tvNoComments = findViewById(R.id.tvNoComments);
        btnEditTask = findViewById(R.id.btnEditTask);
        btnDeleteTask = findViewById(R.id.btnDeleteTask);

        RecyclerView rvComments = findViewById(R.id.rvComments);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter();
        rvComments.setAdapter(commentAdapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        if (session.isAdminOrManager()) {
            btnEditTask.setVisibility(View.VISIBLE);
            btnDeleteTask.setVisibility(View.VISIBLE);
            btnEditTask.setOnClickListener(v -> Nav.openEditTask(this, taskId));
            btnDeleteTask.setOnClickListener(v -> confirmDelete());
        }

        setupProgressControls();

        findViewById(R.id.btnSaveProgress).setOnClickListener(v -> saveProgress());
        findViewById(R.id.btnPostComment).setOnClickListener(v -> postComment());
    }

    private void setupProgressControls() {
        sbProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    applyDraftProgress(progress, true);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btnPct0).setOnClickListener(v -> applyDraftProgress(0, true));
        findViewById(R.id.btnPct25).setOnClickListener(v -> applyDraftProgress(25, true));
        findViewById(R.id.btnPct50).setOnClickListener(v -> applyDraftProgress(50, true));
        findViewById(R.id.btnPct75).setOnClickListener(v -> applyDraftProgress(75, true));
        findViewById(R.id.btnPct100).setOnClickListener(v -> applyDraftProgress(100, true));

        btnStatusPending.setOnClickListener(v -> {
            draftStatus = "Pending";
            applyDraftProgress(0, false);
            updateStatusButtonStyles();
        });
        btnStatusInProgress.setOnClickListener(v -> {
            draftStatus = "In Progress";
            if (draftProgress == 0 || draftProgress == 100) {
                applyDraftProgress(50, false);
            }
            updateStatusButtonStyles();
        });
        btnStatusCompleted.setOnClickListener(v -> {
            draftStatus = "Completed";
            applyDraftProgress(100, false);
            updateStatusButtonStyles();
        });
    }

    private void applyDraftProgress(int value, boolean syncStatus) {
        draftProgress = Math.max(0, Math.min(100, value));
        sbProgress.setProgress(draftProgress);
        pbDetailProgress.setProgress(draftProgress);
        tvProgressPercent.setText(draftProgress + "%");

        if (syncStatus) {
            if (draftProgress == 0) {
                draftStatus = "Pending";
            } else if (draftProgress >= 100) {
                draftStatus = "Completed";
            } else {
                draftStatus = "In Progress";
            }
            updateStatusButtonStyles();
        }
    }

    private void updateStatusButtonStyles() {
        styleStatusBtn(btnStatusPending, "Pending".equals(draftStatus));
        styleStatusBtn(btnStatusInProgress, "In Progress".equals(draftStatus));
        styleStatusBtn(btnStatusCompleted, "Completed".equals(draftStatus));
    }

    private void styleStatusBtn(TextView btn, boolean active) {
        btn.setBackgroundResource(active ? R.drawable.bg_chip_active : R.drawable.bg_chip_inactive);
        btn.setTextColor(ContextCompat.getColor(this, active ? R.color.white : R.color.tf_muted));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTask();
    }

    private void loadTask() {
        currentTask = DBHelper.get(this).getTaskById(taskId);
        if (currentTask == null) {
            Toast.makeText(this, "Task no longer exists", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProject.setText(currentTask.projectName);
        tvTitle.setText(currentTask.title);
        tvDescription.setText(currentTask.description != null && !currentTask.description.trim().isEmpty()
                ? currentTask.description
                : "No description provided.");
        tvAssignedTo.setText(currentTask.assignedToName);
        tvCreatedBy.setText(currentTask.createdByName);
        tvStartDate.setText(currentTask.startDate != null ? currentTask.startDate : "—");

        if (currentTask.isOverdue()) {
            tvDueDate.setText(currentTask.dueDate + " (Overdue)");
            tvDueDate.setTextColor(ContextCompat.getColor(this, R.color.tf_danger));
        } else {
            tvDueDate.setText(currentTask.dueDate != null ? currentTask.dueDate : "—");
            tvDueDate.setTextColor(ContextCompat.getColor(this, R.color.tf_text));
        }

        TaskAdapter.stylePriorityBadge(this, tvPriority, currentTask.priority);
        TaskAdapter.styleStatusBadge(this, tvStatusBadge, currentTask.status);

        draftStatus = currentTask.status != null ? currentTask.status : "Pending";
        applyDraftProgress(currentTask.progress, false);
        updateStatusButtonStyles();

        loadComments();
    }

    private void loadComments() {
        List<TaskComment> comments = DBHelper.get(this).getTaskComments(taskId);
        commentAdapter.setComments(comments);
        tvNoComments.setVisibility(comments.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void saveProgress() {
        String note = etProgressNote.getText().toString().trim();
        boolean updated = DBHelper.get(this).updateTaskProgress(
                taskId, draftProgress, draftStatus, session.getUserId(), note);
        if (updated) {
            etProgressNote.setText("");
            Toast.makeText(this, "Progress saved (" + draftProgress + "% • " + draftStatus + ")", Toast.LENGTH_SHORT).show();
            loadTask();
        } else {
            Toast.makeText(this, "Could not save progress", Toast.LENGTH_SHORT).show();
        }
    }

    private void postComment() {
        String msg = etComment.getText().toString().trim();
        if (msg.isEmpty()) {
            etComment.setError("Enter a comment");
            return;
        }
        DBHelper.get(this).addTaskComment(taskId, session.getUserId(), msg);
        etComment.setText("");
        loadComments();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete \"" + (currentTask != null ? currentTask.title : "this task") + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    DBHelper.get(this).deleteTask(taskId);
                    Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
