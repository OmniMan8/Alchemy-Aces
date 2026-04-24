package com.example.dashboard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class NotebookActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private ListView listBox;
    private SearchView searchView;
    private EditText tagFilterText;
    private Button filterButton;
    private Button backButton;
    private ArrayAdapter<String> adapter;
    private List<String> noteTitles = new ArrayList<>();
    private List<Note> noteList = new ArrayList<>();
    private List<Note> filteredNotes = new ArrayList<>(); // For filtered notes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.notebook_activity);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        listBox = findViewById(R.id.listBox);
        searchView = findViewById(R.id.searchBar);
        tagFilterText = findViewById(R.id.tagFilterText);
        filterButton = findViewById(R.id.filterButton);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, noteTitles);
        listBox.setAdapter(adapter);

        listBox.setOnItemClickListener((parent, view, position, id) -> {
            Note selectedNote = filteredNotes.get(position);
            Intent intent = new Intent(NotebookActivity.this, EditNoteActivity.class);
            intent.putExtra("noteId", selectedNote.getId());
            startActivity(intent);
        });

        SearchView();
        FilterButton();

        Button backButton = findViewById(R.id.homeBtn);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(NotebookActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        FloatingActionButton createNewNoteButton = findViewById(R.id.createNewNoteButton);
        createNewNoteButton.setOnClickListener(v -> {
            Intent intent = new Intent(NotebookActivity.this, CreateNoteActivity.class);
            startActivity(intent);
        });

        // Fetch documents from Firestore and display them
        db.collection("notes").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                QuerySnapshot querySnapshot = task.getResult();
                if (querySnapshot != null) {
                    // Go through each note in the snapshot
                    for (DocumentSnapshot document : querySnapshot.getDocuments()) {
                        //Retrieve fields from each note
                        Note note = new Note(
                                document.getId(),
                                document.getString("title"),
                                document.getString("tag"),
                                document.getString("body")
                        );
                        // Add notes with retrieved details/fields to a list and display them in a ListView, showing their Titles only
                        noteList.add(note);
                        noteTitles.add(note.getTitle());
                    }
                    filteredNotes.addAll(noteList);
                    adapter.notifyDataSetChanged(); //Update the display
                }
            }
        });
    }

    private void SearchView() {
        // Listen for any text changes in the search box
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // No need for text submit
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                noteTitles.clear();
                filteredNotes.clear(); // Clear filteredNotes before updating

                if (newText.isEmpty()) {
                    // Show all notes
                    filteredNotes.addAll(noteList);
                } else {
                    // Filter notes based on query
                    for (Note note : noteList) {
                        if (note.getTitle().toLowerCase().contains(newText.toLowerCase())) {
                            filteredNotes.add(note);
                        }
                    }
                }

                for (Note note : filteredNotes) {
                    noteTitles.add(note.getTitle());
                }

                adapter.notifyDataSetChanged();
                return true;
            }
        });
    }

    private void FilterButton() {
        filterButton.setOnClickListener(v -> {
            String filterTag = tagFilterText.getText().toString().trim();
            noteTitles.clear();
            filteredNotes.clear(); // Clear filteredNotes before updating

            if (filterTag.isEmpty()) {
                // Show all notes if filter tag is empty
                filteredNotes.addAll(noteList);
            } else {
                // Filter notes based on the custom tag
                for (Note note : noteList) {
                    if (note.getTag().equalsIgnoreCase(filterTag)) {
                        filteredNotes.add(note);
                    }
                }
            }

            for (Note note : filteredNotes) {
                noteTitles.add(note.getTitle());
            }

            adapter.notifyDataSetChanged();
        });
    }
}
