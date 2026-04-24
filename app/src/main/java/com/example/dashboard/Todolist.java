package com.example.dashboard;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;


public class Todolist extends AppCompatActivity implements TaskAdapter.OnTaskDeleteListener {

    private static final String TAG = "Todolist";
    public static FirebaseFirestore db;
    private RecyclerView recyclerView;
    public static TaskAdapter taskAdapter;
    public static ArrayList<Task> taskList;
    private NotificationHelper notificationHelper;
    private Spinner categorySpinner;
    private ActivityResultLauncher<Intent> addTaskActivityResultLauncher;
   private ArrayAdapter<CharSequence> adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);
        notificationHelper = new NotificationHelper(this);
        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recycler_view);
        taskList = new ArrayList<>();
        taskAdapter = new TaskAdapter(taskList, this, this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(taskAdapter);

        categorySpinner = findViewById(R.id.category_spinner);
         adapter = ArrayAdapter.createFromResource(this,
                            R.array.category_array, android.R.layout.simple_spinner_item);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            categorySpinner.setAdapter(adapter);

        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
          @Override
          public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
          String selectedCategory = parent.getItemAtPosition(position).toString();
          filterTasksByPriority(selectedCategory);
          }

         @Override
         public void onNothingSelected(AdapterView<?> adapterView) {

             }
        });

                addTaskActivityResultLauncher = registerForActivityResult(
                        new ActivityResultContracts.StartActivityForResult(), result -> {
                            if (result.getResultCode() == RESULT_OK) {
                                Intent data = result.getData();
                                if (data != null) {
                                    Task newTask = (Task) data.getSerializableExtra("newTask");
                                    if (newTask != null) {
                                        taskList.add(newTask);
                                        taskAdapter.notifyDataSetChanged();
                                        fetchTasksFromFirestore();
                                    }
                                }
                            }
                        });

                FloatingActionButton addTaskButton = findViewById(R.id.addTaskButton);
                addTaskButton.setOnClickListener(v -> {
                    Intent intent = new Intent(Todolist.this, AddTaskActivity.class);
                    addTaskActivityResultLauncher.launch(intent);
                });

                fetchTasksFromFirestore();
            }

            @Override
            public void onDelete(Task task) {
                cancelTaskNotification(task);
                deleteTaskFromFirestore(task);
            }

            private void deleteTaskFromFirestore(Task task) {
                String documentId = task.getId();
                if (documentId != null) {
                    db.collection("tasks").document(documentId).delete()
                            .addOnSuccessListener(aVoid -> Log.d("Firestore", "Task deleted with ID: " + documentId))
                            .addOnFailureListener(e -> Log.w("Firestore", "Error deleting task", e));
                    fetchTasksFromFirestore();
                } else {
                    Log.w("Firestore", "Task ID is null. Cannot delete.");
                }
            }

            private void cancelTaskNotification(Task task) {
                NotificationHelper notificationHelper = new NotificationHelper(this);
                notificationHelper.cancelNotification(task.getId());
            }

            public void updateTaskCompletionStatus(Task task) {
                if (task.isCompleted()) {
                    cancelTaskNotification(task);
                }
                String documentId = task.getId();
                if (documentId != null) {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("completed", task.isCompleted());

                    db.collection("tasks").document(documentId)
                            .update(updates)
                            .addOnSuccessListener(aVoid -> {
                                Log.d(TAG, "Task completion status updated successfully");
                                int index = taskList.indexOf(task);
                                if (index != -1) {
                                    taskList.set(index, task);
                                    taskAdapter.notifyItemChanged(index);
                                }
                            })
                            .addOnFailureListener(e -> {
                                Log.w(TAG, "Error updating task completion status", e);
                                task.setCompleted(!task.isCompleted());
                                int index = taskList.indexOf(task);
                                if (index != -1) {
                                    taskAdapter.notifyItemChanged(index);
                                }
                            });
                } else {
                    Log.w(TAG, "Task ID is null. Cannot update completion status.");
                }
            }

            public void updateTaskPriority(String documentId, Long newPriority) {
                if (documentId != null) {
                    db.collection("tasks").document(documentId)
                            .update("priority", newPriority)
                            .addOnSuccessListener(aVoid -> Log.d(TAG, "Task priority updated successfully"))
                            .addOnFailureListener(e -> Log.w(TAG, "Error updating task priority", e));
                } else {
                    Log.w(TAG, "Task ID is null. Cannot update priority.");
                }
            }
    private void filterTasksByPriority(String selectedCategory) {
        List<Task> filteredTasks = new ArrayList<>();

        for (Task task : taskList) {
            if (selectedCategory.equals("All") ||
                    (selectedCategory.equals("High") && task.getPriority() == 1L) ||
                    (selectedCategory.equals("Medium") && task.getPriority() == 2L) ||
                    (selectedCategory.equals("Low") && task.getPriority() == 3L)) {
                filteredTasks.add(task);
            }
        }
        taskAdapter.updateTaskList(filteredTasks);
    }

            private void fetchTasksFromFirestore() {
                CollectionReference tasksCollection = db.collection("tasks");

                tasksCollection.get().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {
                            taskList.clear();
                            for (QueryDocumentSnapshot document : querySnapshot) {
                                Task fetchedTask = document.toObject(Task.class);
                                fetchedTask.setId(document.getId());
                                Boolean isCompleted = document.getBoolean("completed");
                                if (isCompleted != null) {
                                    fetchedTask.setCompleted(isCompleted);
                                }
                                taskList.add(fetchedTask);
                            }
                            sortTasksByPriority();
                            taskAdapter.notifyDataSetChanged();

                            categorySpinner.setSelection(adapter.getPosition("All"));
                                           filterTasksByPriority("All");

                        }
                    } else {
                        Log.w("Firestore", "Error getting tasks", task.getException());
                    }
                });
            }

            private void sortTasksByPriority() {
                Collections.sort(taskList, Comparator.comparing(Task::getPriority));

                Button homeButton = findViewById(R.id.homeBtn);
                homeButton.setOnClickListener(v -> {
                    Intent homeIntent = new Intent(Todolist.this, MainActivity.class);
                    startActivity(homeIntent);
                });
            }

        }
