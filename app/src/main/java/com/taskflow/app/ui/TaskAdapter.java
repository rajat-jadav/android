package com.taskflow.app.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.model.Task;

import java.util.ArrayList;
import java.util.List;

/** Reusable task list adapter for both Manager and Employee dashboards. */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final List<Task> items = new ArrayList<>();
    private final boolean isManagerView;
    private final OnTaskClickListener listener;

    public TaskAdapter(boolean isManagerView, OnTaskClickListener listener) {
        this.isManagerView = isManagerView;
        this.listener = listener;
    }

    public void setTasks(List<Task> tasks) {
        items.clear();
        if (tasks != null) {
            items.addAll(tasks);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder h, int position) {
        Task t = items.get(position);
        Context ctx = h.itemView.getContext();

        h.tvProject.setText(t.projectName);
        h.tvTitle.setText(t.title);

        if (t.description != null && !t.description.trim().isEmpty()) {
            h.tvDesc.setVisibility(View.VISIBLE);
            h.tvDesc.setText(t.description);
        } else {
            h.tvDesc.setVisibility(View.GONE);
        }

        h.pbProgress.setProgress(t.progress);
        h.tvProgressPct.setText(t.progress + "%");

        if (isManagerView) {
            h.tvPerson.setText("Assigned to: " + t.assignedToName);
        } else {
            h.tvPerson.setText("By: " + t.createdByName + " • Tap to update");
        }

        if (t.isOverdue()) {
            h.tvDueDate.setText("Overdue • " + t.dueDate);
            h.tvDueDate.setTextColor(ContextCompat.getColor(ctx, R.color.tf_danger));
        } else {
            h.tvDueDate.setText("Due: " + (t.dueDate != null ? t.dueDate : "—"));
            h.tvDueDate.setTextColor(ContextCompat.getColor(ctx, R.color.tf_muted));
        }

        stylePriorityBadge(ctx, h.tvPriority, t.priority);
        styleStatusBadge(ctx, h.tvStatus, t.status);

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(t);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static void stylePriorityBadge(Context ctx, TextView tv, String priority) {
        String p = priority != null ? priority : "Medium";
        tv.setText(p);
        int bgColor;
        int txtColor;
        if ("High".equals(p)) {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_danger_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_danger);
        } else if ("Low".equals(p)) {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_accent_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_accent);
        } else {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_warning_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_warning);
        }
        applyBadgeColors(tv, bgColor, txtColor);
    }

    public static void styleStatusBadge(Context ctx, TextView tv, String status) {
        String s = status != null ? status : "Pending";
        tv.setText(s);
        int bgColor;
        int txtColor;
        if ("Completed".equals(s)) {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_success_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_success);
        } else if ("In Progress".equals(s)) {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_info_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_info);
        } else {
            bgColor = ContextCompat.getColor(ctx, R.color.tf_warning_soft);
            txtColor = ContextCompat.getColor(ctx, R.color.tf_warning);
        }
        applyBadgeColors(tv, bgColor, txtColor);
    }

    public static void applyBadgeColors(TextView tv, int bgColor, int txtColor) {
        tv.setTextColor(txtColor);
        if (tv.getBackground() != null) {
            GradientDrawable d = (GradientDrawable) tv.getBackground().mutate();
            d.setColor(bgColor);
        }
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        final TextView tvProject, tvPriority, tvStatus, tvTitle, tvDesc, tvProgressPct, tvPerson, tvDueDate;
        final ProgressBar pbProgress;

        TaskViewHolder(@NonNull View v) {
            super(v);
            tvProject = v.findViewById(R.id.tvProject);
            tvPriority = v.findViewById(R.id.tvPriority);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvDesc = v.findViewById(R.id.tvDesc);
            pbProgress = v.findViewById(R.id.pbProgress);
            tvProgressPct = v.findViewById(R.id.tvProgressPct);
            tvPerson = v.findViewById(R.id.tvPerson);
            tvDueDate = v.findViewById(R.id.tvDueDate);
        }
    }
}
