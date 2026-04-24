package com.example.dashboard;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.CollectionReference;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddTaskActivity extends AppCompatActivity {

    private EditText taskNameEditText, durationEditText;
    private TextView dueDateText;
    private Spinner prioritySpinner;
    private Button saveButton, selectDateButton;
    private String id, taskName, duration;
    private Long priority, selectedDueDate;
    private NotificationHelper notificationHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        notificationHelper = new NotificationHelper(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        taskNameEditText = findViewById(R.id.task_name);
        durationEditText = findViewById(R.id.task_duration);
        prioritySpinner = findViewById(R.id.priority_spinner);
        saveButton = findViewById(R.id.save_button);
        selectDateButton = findViewById(R.id.select_date_button);
        dueDateText = findViewById(R.id.due_date_text);

        selectDateButton.setOnClickListener(v -> showDatePickerDialog());
        saveButton.setOnClickListener(v -> saveTask());

        Button homeButton = findViewById(R.id.homeBtn);
        homeButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(AddTaskActivity.this, Todolist.class);
            startActivity(homeIntent);
        });
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        prioritySpinner.setAdapter(adapter);
    }

    public interface FirestoreCallback {
        void onCallback(String documentId);
    }

    private void addTaskToFirestore(Task task, FirestoreCallback callback) {
        CollectionReference tasksCollection = Todolist.db.collection("tasks");
        tasksCollection.add(task)
                .addOnSuccessListener(documentReference -> {
                    String documentId = documentReference.getId();
                    Log.d("Firestore", "Task added with ID: " + documentId);
                    task.setId(documentId);
                    int index = Todolist.taskList.indexOf(task);
                    if (index >= 0) {
                        Todolist.taskList.set(index, task);
                        Todolist.taskAdapter.notifyItemChanged(index);
                    }

                    callback.onCallback(documentId);
                })
                .addOnFailureListener(e -> {
                    Log.w("Firestore", "Error adding task", e);
                    callback.onCallback(null);
                });
    }

    private void saveTask() {
        taskName = taskNameEditText.getText().toString();
        duration = durationEditText.getText().toString();

        String selectedPriority = prioritySpinner.getSelectedItem().toString();
        Long priorityValue = mapPriorityToLong(selectedPriority);

        if (!taskName.isEmpty() && !duration.isEmpty() && selectedDueDate != null) {
            Task newTask = new Task(id, taskName, false, duration, priorityValue, selectedDueDate);

            addTaskToFirestore(newTask, documentId -> {
                if (documentId != null) {
                    newTask.setId(documentId);
                    Log.d("MainActivity", "Task added with ID: " + newTask.getId());
                    id = newTask.getId();

                    Log.d("SaveTask", "Saving task: " + newTask.getTaskText());  // Check if taskText is null
                    Log.d("SaveTask", "Task Due Date: " + newTask.getDueDate());  // Ensure due date is valid

                    notificationHelper.scheduleTaskReminder(newTask);

                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("newTask", newTask);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                } else {

                    Log.e("MainActivity", "Failed to add task");
                }
            });

        } else {
            showValidationError();
        }
    }

    private void showValidationError() {
        String errorMessage = "Please fill in all fields and select a due date";
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                // Permission denied
                Toast.makeText(this, "Notification permission denied. You won't receive reminders.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    Calendar selectedDateTime = Calendar.getInstance();
                    selectedDateTime.set(year1, monthOfYear, dayOfMonth);
                    showTimePickerDialog(selectedDateTime);
                }, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePickerDialog(Calendar selectedDateTime) {
        int hour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedDateTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute1) -> {
                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute1);
                    selectedDateTime.set(Calendar.SECOND, 0);
                    selectedDueDate = selectedDateTime.getTimeInMillis();

                    SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
                    String formattedDateTime = sdf.format(selectedDateTime.getTime());
                    dueDateText.setText("Due Date: " + formattedDateTime); // Update TextView here
                }, hour, minute, true);

        timePickerDialog.show();
    }

    private Long mapPriorityToLong(String priority) {
        switch (priority) {
            case "High":
                return 1L;
            case "Medium":
                return 2L;
            case "Low":
                return 3L;
            default:
                return 3L;
        }
    }}