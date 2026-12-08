package com.example.tugas1;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskClickListener {
        void onTaskClick(int position);
        void onTaskLongClick(int position);
    }

    private final Context context;
    private final List<Task> taskList;
    private final OnTaskClickListener listener;

    public TaskAdapter(Context context, List<Task> taskList, OnTaskClickListener listener) {
        this.context = context;
        this.taskList = taskList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.textTitle.setText(task.getTitle());
        holder.textPriority.setText(task.getPriority());
        holder.textNotes.setText(task.getNotes());

        String reminderText = task.isHasReminder() ? " • Pengingat ON" : "";
        String meta = task.getCategory() + " | " + task.getDate() + " " + task.getTime() + reminderText;
        holder.textMeta.setText(meta);

        int colorRes;
        if ("Tinggi".equalsIgnoreCase(task.getPriority())) {
            colorRes = R.color.priority_high;
        } else if ("Sedang".equalsIgnoreCase(task.getPriority())) {
            colorRes = R.color.priority_medium;
        } else {
            colorRes = R.color.priority_low;
        }
        int priorityColor = ContextCompat.getColor(context, colorRes);
        holder.textPriority.setTextColor(priorityColor);
        holder.textPriority.getBackground().mutate().setTint(
                ColorUtils.setAlphaComponent(priorityColor, 36));

        applyStatusPill(holder, task.getStatus());
        applyDoneVisual(holder, task.getStatus() == Task.Status.DONE);

        holder.itemView.setOnClickListener(v -> listener.onTaskClick(holder.getAdapterPosition()));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onTaskLongClick(holder.getAdapterPosition());
            return true;
        });
    }

    private void applyStatusPill(TaskViewHolder holder, Task.Status status) {
        String[] labels = context.getResources().getStringArray(R.array.task_statuses);
        holder.textStatus.setText(labels[status.ordinal()]);

        int color;
        switch (status) {
            case IN_PROGRESS:
                color = ContextCompat.getColor(context, R.color.priority_medium);
                break;
            case DONE:
                color = ContextCompat.getColor(context, R.color.priority_low);
                break;
            default:
                color = ContextCompat.getColor(context, R.color.on_surface_variant);
                break;
        }
        holder.textStatus.setTextColor(color);
        holder.textStatus.getBackground().mutate().setTint(
                ColorUtils.setAlphaComponent(color, 36));
    }

    private void applyDoneVisual(TaskViewHolder holder, boolean done) {
        float dim = done ? 0.45f : 1f;
        holder.textTitle.setPaintFlags(done
                ? holder.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
                : holder.textTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        holder.textTitle.setAlpha(dim);
        holder.textMeta.setAlpha(dim);
        holder.textNotes.setAlpha(dim);
        holder.textPriority.setAlpha(dim);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textPriority, textMeta, textNotes, textStatus;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTaskTitle);
            textPriority = itemView.findViewById(R.id.textTaskPriority);
            textMeta = itemView.findViewById(R.id.textTaskMeta);
            textNotes = itemView.findViewById(R.id.textTaskNotes);
            textStatus = itemView.findViewById(R.id.textTaskStatus);
        }
    }
}
