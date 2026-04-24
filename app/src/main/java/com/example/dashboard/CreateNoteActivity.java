package com.example.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;

public class CreateNoteActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String noteId;
    private Button homeBtn;
    private Button saveButton;
    private EditText titleTextField;
    private EditText customTag;
    private EditText bodyTextLayout;
    private Button deleteButton;
    private ConstraintLayout createNoteLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.create_note);

        db = FirebaseFirestore.getInstance();
        createNoteLayout = findViewById(R.id.create_note_layout);
        homeBtn = findViewById(R.id.homeBtn);
        saveButton = findViewById(R.id.saveNoteButton);
        titleTextField = findViewById(R.id.titleTextField);
        customTag = findViewById(R.id.customTag);
        bodyTextLayout = findViewById(R.id.body_text_layout);
        deleteButton = findViewById(R.id.deleteButton);

        noteId = getIntent().getStringExtra("noteId");

        homeBtn.setOnClickListener(v -> {
            // Go back to the main notebook page activity
            Intent intent = new Intent(CreateNoteActivity.this, NotebookActivity.class);
            startActivity(intent);
            finish();
        });

        saveButton.setOnClickListener(v -> SaveNote.SaveNote(CreateNoteActivity.this, db, noteId));
        deleteButton.setOnClickListener(v -> deleteNote());
    }

    // Delete note from firestore database
    private void deleteNote() {
        // Check if there is a note to delete
        if (noteId != null && !noteId.isEmpty()) {
            // Reference the note in the firestore database
            DocumentReference noteRef = db.collection("notes").document(noteId);
            noteRef.delete() // Delete the Note
                    .addOnSuccessListener(a -> {
                        Toast.makeText(CreateNoteActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(CreateNoteActivity.this, NotebookActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK); // NotebookActivity is brought to the front and any existing activities on top of it are cleared
                        startActivity(intent);
                        finish();
                    }) // When no note to delete
                    .addOnFailureListener(e -> Toast.makeText(CreateNoteActivity.this, "Error deleting note", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "No note to delete", Toast.LENGTH_SHORT).show();
        }
    }
}
