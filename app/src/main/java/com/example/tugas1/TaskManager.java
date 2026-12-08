package com.example.tugas1;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();

    public boolean isValidTitle(String title) {
        return title != null && !title.trim().isEmpty();
    }

    public String normalizeUrl(String rawUrl) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return "";
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return "https://" + trimmed;
        }
        return trimmed;
    }

    public int getPriorityScore(String priority) {
        if ("Tinggi".equalsIgnoreCase(priority)) return 3;
        if ("Sedang".equalsIgnoreCase(priority)) return 2;
        return 1;
    }

    public void addTask(Task task) {
        if (task != null && isValidTitle(task.getTitle())) {
            tasks.add(task);
        }
    }

    public void removeTaskAt(int index) {
        if (index >= 0 && index < tasks.size()) {
            tasks.remove(index);
        }
    }

    public void clearTasks() {
        tasks.clear();
    }

    public List<Task> getTasks() {
        return tasks;
    }
}
