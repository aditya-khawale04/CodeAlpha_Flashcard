package com.example.noodlenotes;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddFlashcardActivity extends AppCompatActivity {
    DatabaseReference flashcardsRef;
    AppCompatButton btnAdd;
    EditText edtQuestion, edtAnswer;
    String question, answer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_flashcard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        btnAdd = findViewById(R.id.btn_add);
        edtAnswer = findViewById(R.id.edt_answer);
        edtQuestion = findViewById(R.id.edt_question);
        DatabaseReference flashcardsRef = FirebaseDatabase.getInstance().getReference("flashcards");
        try {
            btnAdd.setOnClickListener(v -> {
                question = edtQuestion.getText().toString();
                answer = edtAnswer.getText().toString();
                String id = flashcardsRef.push().getKey();  // Firebase will auto-generate a unique ID
                Flashcard card = new Flashcard(id, question, answer);

                flashcardsRef.child(id).setValue(card);
                Intent intent = new Intent(AddFlashcardActivity.this, MainActivity.class);
                startActivity(intent);
            });
        } catch (Exception e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show();
        }
    }
}