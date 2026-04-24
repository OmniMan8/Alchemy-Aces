package com.example.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseApp;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase
        FirebaseApp.initializeApp(this);

        // Set the content view
        setContentView(R.layout.activity_main);

        // Initialize ImageButtons by ID
        ImageButton notebookButton = findViewById(R.id.notebookButton);
        ImageButton calendarButton = findViewById(R.id.calendarButton);
        ImageButton chatButton = findViewById(R.id.gpaButton);
        ImageButton todoButton = findViewById(R.id.todoButton);
        ImageButton timerButton = findViewById(R.id.timerButton);
        // Set click listeners for each button
        timerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent timerIntent = new Intent(MainActivity.this, TimerActivity.class);
                startActivity(timerIntent);
            }
        });
        notebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent notebookIntent = new Intent(MainActivity.this, NotebookActivity.class);
                startActivity(notebookIntent);
            }
        });

        calendarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent calendarIntent = new Intent(MainActivity.this, CalendarActivity.class);
                startActivity(calendarIntent);
            }
        });

        chatButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent chatIntent = new Intent(MainActivity.this, GPAActivity.class);
                startActivity(chatIntent);
            }
        });

        todoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent todoIntent = new Intent(MainActivity.this, Todolist.class);
                startActivity(todoIntent);
            }
        });
    }
}
