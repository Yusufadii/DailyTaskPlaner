package com.example.tugas1;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {

    private static final String TAG = "MainActivity";
    private static final String STATE_TASKS = "state_tasks";

    public static final String EXTRA_TASK_PASS = "extra_task_pass";
    public static final String EXTRA_INDEX_PASS = "extra_index_pass";

    private TaskManager taskManager;
    private TaskAdapter adapter;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted ->
                    Log.d(TAG, "Izin POST_NOTIFICATIONS diberikan: " + granted));

    private final ActivityResultLauncher<Intent> detailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Task receivedTask = (Task) result.getData().getSerializableExtra(DetailTaskActivity.EXTRA_TASK);
                    int editIndex = result.getData().getIntExtra(DetailTaskActivity.EXTRA_INDEX, -1);

                    if (receivedTask != null) {
                        if (editIndex >= 0 && editIndex < taskManager.getTasks().size()) {
                            Task oldTask = taskManager.getTasks().get(editIndex);
                            ReminderScheduler.cancel(this, oldTask);
                            taskManager.getTasks().set(editIndex, receivedTask);
                            adapter.notifyItemChanged(editIndex);
                            Log.d(TAG, "Task diperbarui di index: " + editIndex);
                        } else {
                            taskManager.addTask(receivedTask);
                            adapter.notifyItemInserted(taskManager.getTasks().size() - 1);
                            Log.d(TAG, "Task baru ditambahkan: " + receivedTask.getTitle());
                        }
                        String message = getString(R.string.toast_task_saved);
                        int duration = Toast.LENGTH_SHORT;
                        if (receivedTask.getStatus() != Task.Status.DONE
                                && receivedTask.isHasReminder()) {
                            if (!ReminderScheduler.schedule(this, receivedTask)) {
                                message = getString(R.string.toast_reminder_time_passed);
                                duration = Toast.LENGTH_LONG;
                            } else if (isNotificationPermissionMissing()) {
                                message = getString(R.string.toast_notification_permission_needed);
                                duration = Toast.LENGTH_LONG;
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                            }
                        }
                        Toast.makeText(this, message, duration).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate dipanggil");
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));

        taskManager = new TaskManager();

        if (savedInstanceState != null) {
            @SuppressWarnings("unchecked")
            ArrayList<Task> savedTasks = (ArrayList<Task>) savedInstanceState.getSerializable(STATE_TASKS);
            if (savedTasks != null) {
                taskManager.getTasks().addAll(savedTasks);
            }
        } else {
            seedInitialTasks();
        }

        RecyclerView recyclerView = findViewById(R.id.recyclerViewTasks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this, taskManager.getTasks(), this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabAddTask = findViewById(R.id.fabAddTask);
        fabAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DetailTaskActivity.class);
            detailLauncher.launch(intent);
        });

        requestNotificationPermission();
    }

    private void requestNotificationPermission() {
        if (isNotificationPermissionMissing()) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private boolean isNotificationPermissionMissing() {
        return Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED;
    }

    private void applySystemBarInsets() {
        ViewGroup content = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(0, bars.top, 0, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    private void seedInitialTasks() {
        Task review = new Task(
                "Review Modul Pemrograman Mobile",
                "Pelajari Intent, RecyclerView, dan Unit Test",
                "https://developer.android.com",
                "Kuliah",
                "Tinggi",
                "2026-12-07",
                "13:00",
                true
        );
        review.setStatus(Task.Status.IN_PROGRESS);
        taskManager.addTask(review);
        taskManager.addTask(new Task(
                "Olahraga Sore",
                "Jogging ringan 30 menit",
                "",
                "Kesehatan",
                "Sedang",
                "2026-12-07",
                "17:00",
                false
        ));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_TASKS, new ArrayList<>(taskManager.getTasks()));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_clear_all) {
            showClearAllDialog();
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.menu_about)
                    .setMessage("Daily Task Planner - Tugas 1 Pemrograman Mobile.")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showClearAllDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_all_msg)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    for (Task task : taskManager.getTasks()) {
                        ReminderScheduler.cancel(this, task);
                    }
                    taskManager.clearTasks();
                    adapter.notifyDataSetChanged();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    @Override
    public void onTaskClick(int position) {
        if (position < 0 || position >= taskManager.getTasks().size()) return;
        Task task = taskManager.getTasks().get(position);
        Intent intent = new Intent(this, DetailTaskActivity.class);
        intent.putExtra(EXTRA_TASK_PASS, task);
        intent.putExtra(EXTRA_INDEX_PASS, position);
        detailLauncher.launch(intent);
    }

    @Override
    public void onTaskLongClick(int position) {
        if (position < 0 || position >= taskManager.getTasks().size()) return;
        Task task = taskManager.getTasks().get(position);
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(getString(R.string.dialog_delete_item_msg, task.getTitle()))
                .setPositiveButton("Hapus", (dialog, which) -> {
                    ReminderScheduler.cancel(this, task);
                    taskManager.removeTaskAt(position);
                    adapter.notifyItemRemoved(position);
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
