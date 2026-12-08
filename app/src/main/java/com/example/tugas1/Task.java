package com.example.tugas1;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

public class Task implements Serializable {
    public enum Status { NOT_STARTED, IN_PROGRESS, DONE }
    private static final AtomicLong ID_COUNTER = new AtomicLong(System.currentTimeMillis());

    private final long id;
    private String title;
    private String notes;
    private String url;
    private String category;
    private String priority;
    private String date;
    private String time;
    private boolean hasReminder;
    private Status status = Status.NOT_STARTED;

    public Task(String title, String notes, String url, String category,
                String priority, String date, String time, boolean hasReminder) {
        this(title, notes, url, category, priority, date, time, hasReminder,
                ID_COUNTER.incrementAndGet());
    }

    public Task(String title, String notes, String url, String category,
                String priority, String date, String time, boolean hasReminder, long id) {
        this.title = title;
        this.notes = notes;
        this.url = url;
        this.category = category;
        this.priority = priority;
        this.date = date;
        this.time = time;
        this.hasReminder = hasReminder;
        this.status = Status.NOT_STARTED;
        this.id = id;
    }

    public long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public boolean isHasReminder() { return hasReminder; }
    public void setHasReminder(boolean hasReminder) { this.hasReminder = hasReminder; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
