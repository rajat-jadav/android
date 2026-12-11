package com.taskflow.app.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.taskflow.app.R;
import com.taskflow.app.model.TaskComment;

import java.util.ArrayList;
import java.util.List;

/** Displays chronological task progress updates and manager/employee comments. */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private final List<TaskComment> items = new ArrayList<>();

    public void setComments(List<TaskComment> comments) {
        items.clear();
        if (comments != null) {
            items.addAll(comments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder h, int position) {
        TaskComment c = items.get(position);
        Context ctx = h.itemView.getContext();

        h.tvAuthor.setText(c.userName);
        h.tvRole.setText(c.userRole);
        h.tvDate.setText(c.createdDate != null ? c.createdDate : "");
        h.tvMessage.setText(c.message);

        boolean isMgr = "Admin".equals(c.userRole) || "Manager".equals(c.userRole);
        int bg = ContextCompat.getColor(ctx, isMgr ? R.color.tf_primary_soft : R.color.tf_accent_soft);
        int txt = ContextCompat.getColor(ctx, isMgr ? R.color.tf_primary : R.color.tf_accent);
        TaskAdapter.applyBadgeColors(h.tvRole, bg, txt);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CommentViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAuthor, tvRole, tvDate, tvMessage;

        CommentViewHolder(@NonNull View v) {
            super(v);
            tvAuthor = v.findViewById(R.id.tvCommentAuthor);
            tvRole = v.findViewById(R.id.tvCommentRole);
            tvDate = v.findViewById(R.id.tvCommentDate);
            tvMessage = v.findViewById(R.id.tvCommentMessage);
        }
    }
}
