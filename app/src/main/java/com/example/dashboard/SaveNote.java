package com.example.dashboard;

//titleTextField
//body_text_layout
//customTag

import android.app.Activity;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SaveNote {

    private static EditText titleTextField;
    private static EditText body_text_layout;
    private static EditText customTag;

    public static void SaveNote(Activity activity, FirebaseFirestore db, String noteId) {

        titleTextField = activity.findViewById(R.id.titleTextField);
        customTag = activity.findViewById(R.id.customTag);
        body_text_layout = activity.findViewById(R.id.body_text_layout);

        // Save entered text to variables
        String titleText = titleTextField.getText().toString();
        String tagText = customTag.getText().toString();
        String bodyText = body_text_layout.getText().toString();

        Map<String, Object> note = new HashMap<>();
        note.put("title", titleText);
        note.put("tag", tagText);
        note.put("body", bodyText);

        if (noteId != null && !noteId.isEmpty()) {
            // Update the existing note
            db.collection("notes").document(noteId)
                    .update(note)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Toast.makeText(activity, "Note updated", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(activity, NotebookActivity.class);
                            activity.startActivity(intent);
                            activity.finish(); // Return to previous activity
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(activity, "Error updating note", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Add a new note
            db.collection("notes")
                    .add(note)
                    .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                        @Override
                        public void onSuccess(DocumentReference documentReference) {
                            Toast.makeText(activity, "Note added", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(activity, NotebookActivity.class);
                            activity.startActivity(intent);
                            activity.finish(); // Return to previous activity
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(activity, "Error adding note", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}
