package com.example.tugas1;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DetailTaskActivity extends AppCompatActivity
        implements DatePickerFragment.OnDatePickedListener, TimePickerFragment.OnTimePickedListener {

    public static final String EXTRA_TASK = "extra_task";
    public static final String EXTRA_INDEX = "extra_index";

    private static final String STATE_DATE = "state_date";
    private static final String STATE_TIME = "state_time";

    private EditText editTitle, editNotes, editUrl;
    private MaterialAutoCompleteTextView autoCompleteCategory, autoCompleteStatus;
    private ArrayAdapter<CharSequence> statusAdapter;
    private RadioGroup radioGroupPriority;
    private RadioButton radioLow, radioMedium, radioHigh;
    private CheckBox checkReminder;
    private TextView textDate, textTime;

    private final TaskManager taskManager = new TaskManager();
    private int editIndex = -1;
    private String selectedDate = today();
    private String selectedTime = oneHourFromNow();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_task);
        setTitle(R.string.title_detail_task);
        applySystemBarInsets();
        setSupportActionBar(findViewById(R.id.toolbar));

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editTitle = findViewById(R.id.editTaskTitle);
        editNotes = findViewById(R.id.editTaskNotes);
        editUrl = findViewById(R.id.editTaskUrl);
        autoCompleteCategory = findViewById(R.id.autoCompleteCategory);
        autoCompleteStatus = findViewById(R.id.autoCompleteStatus);
        radioGroupPriority = findViewById(R.id.radioGroupPriority);
        radioLow = findViewById(R.id.radioLow);
        radioMedium = findViewById(R.id.radioMedium);
        radioHigh = findViewById(R.id.radioHigh);
        checkReminder = findViewById(R.id.checkReminder);
        textDate = findViewById(R.id.textSelectedDate);
        textTime = findViewById(R.id.textSelectedTime);

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                this, R.array.task_categories, android.R.layout.simple_dropdown_item_1line);
        autoCompleteCategory.setAdapter(spinnerAdapter);
        autoCompleteCategory.setText(spinnerAdapter.getItem(0), false);

        statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.task_statuses, android.R.layout.simple_dropdown_item_1line);
        autoCompleteStatus.setAdapter(statusAdapter);
        autoCompleteStatus.setText(statusAdapter.getItem(0), false);

        if (savedInstanceState != null) {
            selectedDate = savedInstanceState.getString(STATE_DATE, selectedDate);
            selectedTime = savedInstanceState.getString(STATE_TIME, selectedTime);
        } else if (getIntent() != null && getIntent().hasExtra(MainActivity.EXTRA_TASK_PASS)) {
            Task existing = (Task) getIntent().getSerializableExtra(MainActivity.EXTRA_TASK_PASS);
            editIndex = getIntent().getIntExtra(MainActivity.EXTRA_INDEX_PASS, -1);
            if (existing != null) {
                populateExistingTask(existing, spinnerAdapter, statusAdapter);
            }
        }

        textDate.setText(selectedDate);
        textTime.setText(selectedTime);

        Button btnPickDate = findViewById(R.id.btnPickDate);
        btnPickDate.setOnClickListener(v ->
                DatePickerFragment.newInstance(selectedDate)
                        .show(getSupportFragmentManager(), "datePicker"));

        Button btnPickTime = findViewById(R.id.btnPickTime);
        btnPickTime.setOnClickListener(v ->
                TimePickerFragment.newInstance(selectedTime)
                        .show(getSupportFragmentManager(), "timePicker"));

        Button btnSave = findViewById(R.id.btnSaveTask);
        btnSave.setOnClickListener(v -> saveTask());

        Button btnOpenLink = findViewById(R.id.btnOpenLink);
        btnOpenLink.setOnClickListener(v -> openLinkImplicit());

        Button btnShare = findViewById(R.id.btnShareTask);
        btnShare.setOnClickListener(v -> shareTaskImplicit());
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private static String oneHourFromNow() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.HOUR_OF_DAY, 1);
        return new SimpleDateFormat("HH:mm", Locale.US).format(c.getTime());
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

    private void populateExistingTask(Task task, ArrayAdapter<CharSequence> spinnerAdapter,
                                      ArrayAdapter<CharSequence> statusAdapter) {
        editTitle.setText(task.getTitle());
        editNotes.setText(task.getNotes());
        editUrl.setText(task.getUrl());
        checkReminder.setChecked(task.isHasReminder());
        selectedDate = task.getDate();
        selectedTime = task.getTime();

        int pos = spinnerAdapter.getPosition(task.getCategory());
        if (pos >= 0) autoCompleteCategory.setText(spinnerAdapter.getItem(pos), false);
        autoCompleteStatus.setText(statusAdapter.getItem(task.getStatus().ordinal()), false);

        if ("Rendah".equalsIgnoreCase(task.getPriority())) {
            radioLow.setChecked(true);
        } else if ("Tinggi".equalsIgnoreCase(task.getPriority())) {
            radioHigh.setChecked(true);
        } else {
            radioMedium.setChecked(true);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE, selectedDate);
        outState.putString(STATE_TIME, selectedTime);
    }

    @Override
    public void onDatePicked(String formattedDate) {
        selectedDate = formattedDate;
        textDate.setText(selectedDate);
    }

    @Override
    public void onTimePicked(String formattedTime) {
        selectedTime = formattedTime;
        textTime.setText(selectedTime);
    }

    private String getSelectedPriority() {
        int checkedId = radioGroupPriority.getCheckedRadioButtonId();
        if (checkedId == R.id.radioLow) return getString(R.string.priority_low);
        if (checkedId == R.id.radioHigh) return getString(R.string.priority_high);
        return getString(R.string.priority_medium);
    }

    private void saveTask() {
        String title = editTitle.getText().toString().trim();
        if (!taskManager.isValidTitle(title)) {
            Toast.makeText(this, R.string.toast_title_required, Toast.LENGTH_SHORT).show();
            return;
        }

        String statusText = autoCompleteStatus.getText().toString();
        Task.Status selected = Task.Status.NOT_STARTED;
        for (int i = 0; i < statusAdapter.getCount(); i++) {
            if (statusText.contentEquals(statusAdapter.getItem(i))) {
                selected = Task.Status.values()[i];
                break;
            }
        }

        Task task = new Task(
                title,
                editNotes.getText().toString().trim(),
                taskManager.normalizeUrl(editUrl.getText().toString()),
                autoCompleteCategory.getText().toString(),
                getSelectedPriority(),
                selectedDate,
                selectedTime,
                checkReminder.isChecked()
        );
        task.setStatus(selected);

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_TASK, task);
        resultIntent.putExtra(EXTRA_INDEX, editIndex);
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void openLinkImplicit() {
        String normalized = taskManager.normalizeUrl(editUrl.getText().toString());
        if (normalized.isEmpty()) {
            Toast.makeText(this, R.string.toast_url_required, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(normalized));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(this, R.string.toast_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareTaskImplicit() {
        String summary = editTitle.getText().toString().trim()
                + " (" + selectedDate + " " + selectedTime + ") - "
                + editNotes.getText().toString().trim();

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, summary);
        sendIntent.setType("text/plain");

        Intent chooser = Intent.createChooser(sendIntent, getString(R.string.btn_share_task));
        if (chooser.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        } else {
            Toast.makeText(this, R.string.toast_no_app, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
