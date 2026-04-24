package com.example.dashboard;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private ArrayList<Task> taskList;
    private OnTaskDeleteListener deleteListener;
    private Todolist todolist;
    private Context context;

    public TaskAdapter(ArrayList<Task> taskList, OnTaskDeleteListener deleteListener, Todolist todolist, Context context) {
        this.taskList = taskList;
        this.deleteListener = deleteListener;
        this.todolist = todolist;
        this.context = context;
    }

    public interface OnTaskDeleteListener {
        void onDelete(Task task);
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {

        CheckBox taskCheckbox;
        TextView taskText;
        TextView taskDuration;
        Spinner taskPrioritySpinner;
        ImageButton deleteTaskButton;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskCheckbox = itemView.findViewById(R.id.task_checkbox);
            taskText = itemView.findViewById(R.id.task_text);
            taskDuration = itemView.findViewById(R.id.task_duration);
            taskPrioritySpinner = itemView.findViewById(R.id.task_priority_spinner);
            deleteTaskButton = itemView.findViewById(R.id.delete_task_button);
        }
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);
        return new TaskViewHolder(itemView);
    }

    public void updateTaskList(List<Task> newTaskList) {
              this.taskList = (ArrayList<Task>) newTaskList;
                notifyDataSetChanged();
            }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.taskText.setText(task.getTaskText());
        holder.taskDuration.setText("Duration: " + task.getDuration());

        setTaskPriorityColor(holder.itemView, task.getPriority());

        holder.taskCheckbox.setOnCheckedChangeListener(null);
        holder.taskCheckbox.setChecked(task.isCompleted());
        holder.taskCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            task.setCompleted(isChecked);
            todolist.updateTaskCompletionStatus(task);
            notifyItemChanged(position);
        });

        holder.deleteTaskButton.setOnClickListener(v -> {
            deleteListener.onDelete(task);
            if (position < taskList.size()) {
                taskList.remove(position);
                notifyDataSetChanged();
            } else {
                Log.w("TaskAdapter", "Attempted to remove item outside of list bounds.");
            }
        });

        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM dd, yyyy hh:mm a", Locale.getDefault());
        String dueDate = task.getDueDate() != null ? dateTimeFormat.format(new Date(task.getDueDate())) : "No due date";


        holder.taskDuration.setText(String.format("Duration: %s \nDue: %s",
                task.getDuration(), dueDate));

        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(
                holder.itemView.getContext(),
                R.array.priority_array,
                android.R.layout.simple_spinner_item
        );
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.taskPrioritySpinner.setAdapter(priorityAdapter);

        int priorityPosition = task.getPriority().intValue() - 1;
        holder.taskPrioritySpinner.setSelection(priorityPosition);

        holder.taskPrioritySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parentView, View selectedItemView, int position, long id) {
                Long newPriority = (long) (position + 1);
                if (!newPriority.equals(task.getPriority())) {
                    task.setPriority(newPriority);
                    setTaskPriorityColor(holder.itemView, newPriority);
                    todolist.updateTaskPriority(task.getId(), newPriority);
                }
            }

    @Override
            public void onNothingSelected(AdapterView<?> parentView) {
            }
        });
    }

    private void setTaskPriorityColor(View itemView, Long priority) {
        switch (priority.intValue()) {
            case 1:
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_high));
                break;
            case 2:
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_medium));
                break;
            case 3:
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_low));
                break;
            default:
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), R.color.priority_low));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }
}
