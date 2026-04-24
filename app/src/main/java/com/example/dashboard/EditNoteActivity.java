package com.example.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.MetadataChanges;

public class EditNoteActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private DocumentReference noteRef;
    private EditText titleEditText, tagEditText, bodyEditText;
    private String noteId;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.edit_note);

        db = FirebaseFirestore.getInstance();
        titleEditText = findViewById(R.id.titleTextField);
        tagEditText = findViewById(R.id.customTag);
        bodyEditText = findViewById(R.id.body_text_layout);

        Button saveButton = findViewById(R.id.saveNoteButton);
        Button deleteButton = findViewById(R.id.deleteButton);

        // Button that returns view to main notebook page
        backButton = findViewById(R.id.homeBtn);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(EditNoteActivity.this, NotebookActivity.class);
            startActivity(intent);
            finish();
        });

        noteId = getIntent().getStringExtra("noteId");
        if (noteId != null) {
            noteRef = db.collection("notes").document(noteId);
            LoadNote();
        }

        saveButton.setOnClickListener(v -> SaveNote.SaveNote(EditNoteActivity.this, db, noteId));
        deleteButton.setOnClickListener(v -> DeleteNote());
    }

    private void LoadNote() {
        // Check for any missing data. If there is then the function ends
        noteRef.addSnapshotListener(MetadataChanges.INCLUDE, (documentSnapshot, e) -> {
            if (e != null || documentSnapshot == null || !documentSnapshot.exists()) {
                return;
            }

            String title = documentSnapshot.getString("title");
            String tag = documentSnapshot.getString("tag");
            String body = documentSnapshot.getString("body");

            //Update UI with existing data
            titleEditText.setText(title);
            tagEditText.setText(tag);
            bodyEditText.setText(body);
        });
    }

    private void DeleteNote() {
        noteRef.delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditNoteActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(EditNoteActivity.this, NotebookActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(EditNoteActivity.this, "Error deleting note", Toast.LENGTH_SHORT).show();
                });
    }
}




