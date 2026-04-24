package com.example.dashboard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;


public class GPAActivity extends AppCompatActivity {

    private LinearLayout linearLayoutCourses;
    private TextInputEditText[] courseGrades = new TextInputEditText[6];  // For grades
    private Spinner[] courseSpinners = new Spinner[6];  // For course selection
    private Button btnCalculateGPA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gpa);


        linearLayoutCourses = findViewById(R.id.linear_layout_courses);
        btnCalculateGPA = findViewById(R.id.btnCalculateGPA);

        // Initialize the spinners and grade fields
        courseSpinners[0] = findViewById(R.id.spinnerCourse1);
        courseSpinners[1] = findViewById(R.id.spinnerCourse2);
        courseSpinners[2] = findViewById(R.id.spinnerCourse3);
        courseSpinners[3] = findViewById(R.id.spinnerCourse4);
        courseSpinners[4] = findViewById(R.id.spinnerCourse5);
        courseSpinners[5] = findViewById(R.id.spinnerCourse6);


        courseGrades[0] = findViewById(R.id.etCourseGrade1);
        courseGrades[1] = findViewById(R.id.etCourseGrade2);
        courseGrades[2] = findViewById(R.id.etCourseGrade3);
        courseGrades[3] = findViewById(R.id.etCourseGrade4);
        courseGrades[4] = findViewById(R.id.etCourseGrade5);
        courseGrades[5] = findViewById(R.id.etCourseGrade6);

        Button backButton = findViewById(R.id.homeBtn);
        backButton.setOnClickListener(v -> {
            Log.d("GPAActivity", "Back button clicked");
            Intent intent = new Intent(GPAActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        // List of subjects to be displayed in the dropdown (Spinners)
        String[] subjects = {
                "none", "English", "Mathematics", "Maths Lit", "First Additional Language", "Life Sciences", "Physics",
                "Accounting", "Geography", "Life Orientation", "History", "IT", "other"
        };

        // Create an ArrayAdapter to bind the subjects to the Spinners
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjects);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        // Set the adapter for each Spinner
        for (int i = 0; i < courseSpinners.length; i++) {
            courseSpinners[i].setAdapter(subjectAdapter);
        }

        btnCalculateGPA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateGPA();
            }
        });


    Button btnVisitWebsite = findViewById(R.id.btnVisitWebsite);

    btnVisitWebsite.setOnClickListener(new View.OnClickListener(){
        @Override
        public void onClick (View v){
        String url = "https://www.education.gov.za/";
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(Uri.parse(url));
        startActivity(intent);
    }
    });
}


    private void calculateGPA() {
        float total = 0;
        int courseCount = 0;

        for (int i = 0; i < courseGrades.length; i++) {
            String gradeStr = courseGrades[i].getText().toString().trim();
            if (!gradeStr.isEmpty()) {
                try {
                    float grade = Float.parseFloat(gradeStr);
                    if (grade >= 0 && grade <= 100) {
                        total += grade;
                        courseCount++;
                    } else {
                        courseGrades[i].setError("Grade must be between 0 and 100");
                    }
                } catch (NumberFormatException e) {
                    courseGrades[i].setError("Invalid grade format");
                }
            }
        }

        if (courseCount > 0) {
            float gpa = total / courseCount;
            displayGPA(gpa);
            // Clear the input fields after calculating the GPA
            clearInputFields();
        }
    }

    private void clearInputFields() {
        // Clear all grade fields
        for (int i = 0; i < courseGrades.length; i++) {
            courseGrades[i].setText(""); // Clears each input field
        }
    }

    private void displayGPA(float gpa) {
        String message = "Your score is " + String.format("%.2f", gpa);
        int color;

        if (gpa < 50) {
            color = ContextCompat.getColor(this, R.color.red);
        } else if (gpa < 80) {
            color = ContextCompat.getColor(this, R.color.yellow);
        } else {
            color = ContextCompat.getColor(this, R.color.green);
        }

        // Set background color based on GPA
        linearLayoutCourses.setBackgroundColor(color);
        btnCalculateGPA.setText(message);
    }
}
