package com.example.noodlenotes;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    AppCompatButton btnShowAns;
    ImageView btnAddCard, btnEditCard, btnDelete;
    ImageButton btnNext, btnPrev;
    TextView tv_card_heading, tv_qna, tvCount;
    boolean isShowingQuestion = true;

    FirebaseDatabase database = FirebaseDatabase.getInstance();
    DatabaseReference flashcardsRef;

    List<Flashcard> flashcardList = new ArrayList<>();
    List<String> flashcardIds = new ArrayList<>();
    int totalcards;
    int currentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Firebase setup
        flashcardsRef = database.getReference("flashcards");

        // component setup
        btnShowAns = findViewById(R.id.btn_show_ans);
        tv_card_heading = findViewById(R.id.tv_card_heading);
        tvCount = findViewById(R.id.tv_count);
        tv_qna = findViewById(R.id.tv_qna);
        btnAddCard = findViewById(R.id.btn_add_card);
        btnEditCard = findViewById(R.id.btn_edit_card);
        btnDelete = findViewById(R.id.btn_delete);
        btnNext = findViewById(R.id.btn_next);
        btnPrev = findViewById(R.id.btn_prev);

        loadAllFlashcards();

        // Delete card
        btnDelete.setOnClickListener(v -> openDeleteDialog());

        // Toggle question/answer
        btnShowAns.setOnClickListener(v -> toggleQnA());

        // Next card
        btnNext.setOnClickListener(v -> showNextCard());

        // Previous card
        btnPrev.setOnClickListener(v -> showPreviousCard());

        // Add / Edit
        btnAddCard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddFlashcardActivity.class);
            startActivity(intent);
        });

        btnEditCard.setOnClickListener(v -> {
//            if (flashcardIds.size() > 0) {
                Toast.makeText(this, "Edit clicked", Toast.LENGTH_SHORT).show();
//            }
        });
    }

    private void loadAllFlashcards() {
        flashcardsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                flashcardList.clear();
                flashcardIds.clear();

                for (DataSnapshot flashcardSnapshot : snapshot.getChildren()) {
                    Flashcard card = flashcardSnapshot.getValue(Flashcard.class);
                    String id = flashcardSnapshot.getKey();

                    if (card != null && id != null) {
                        flashcardList.add(card);
                        flashcardIds.add(id);
                    }
                }

                if (!flashcardList.isEmpty()) {
                    totalcards = flashcardIds.size();
                    currentIndex = 0;
                    showCard(currentIndex);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(MainActivity.this,
                        "Failed to load flashcards: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCard(int index) {
        if (flashcardList.isEmpty()) return;

        Flashcard card = flashcardList.get(index);
        tvCount.setText(String.format("Flashcard %d of %d", index + 1, totalcards));
        tv_qna.setText(card.question);
        isShowingQuestion = true;
    }

    private void showNextCard() {
        if (flashcardList.isEmpty()) return;

        currentIndex = (currentIndex + 1) % flashcardList.size();
        showCard(currentIndex);
    }

    private void showPreviousCard() {
        if (flashcardList.isEmpty()) return;

        currentIndex = (currentIndex - 1 + flashcardList.size()) % flashcardList.size();
        showCard(currentIndex);
    }

    private void toggleQnA() {
        if (flashcardList.isEmpty()) return;

        Flashcard card = flashcardList.get(currentIndex);

        if (isShowingQuestion) {
            tv_qna.setText(card.answer);
            tv_card_heading.setText(R.string.question);
        } else {
            tv_qna.setText(card.question);
            tv_card_heading.setText(R.string.answer);
        }
        isShowingQuestion = !isShowingQuestion;
    }

    void openDeleteDialog() {
        if (flashcardIds.isEmpty()) return;

        String currentCardId = flashcardIds.get(currentIndex);

        Dialog deleteDialog = new Dialog(MainActivity.this);
        deleteDialog.setContentView(R.layout.dialog_delete);
        deleteDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        deleteDialog.getWindow().setBackgroundDrawable(getDrawable(R.drawable.custom_dialog_bg));

        Button cancelBtn = deleteDialog.findViewById(R.id.cancelBtn);
        Button deleteBtn = deleteDialog.findViewById(R.id.deleteBtn);

        cancelBtn.setOnClickListener(v -> deleteDialog.dismiss());

        deleteBtn.setOnClickListener(v -> {
            flashcardsRef.child(currentCardId).removeValue()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Flashcard Deleted", Toast.LENGTH_SHORT).show();
                        flashcardList.remove(currentIndex);
                        flashcardIds.remove(currentIndex);

                        if (flashcardList.isEmpty()) {
                            tv_qna.setText("");
                            tvCount.setText("No Flashcards");
                        } else {
                            currentIndex = currentIndex % flashcardList.size();
                            showCard(currentIndex);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
            deleteDialog.dismiss();
        });

        deleteDialog.setCancelable(false);
        deleteDialog.show();
    }

    void openEditDialog(){
        if (flashcardIds.isEmpty()) return;
//        btnAdd = findViewById(R.id.btn_add);
//        edtAnswer = findViewById(R.id.edt_answer2);
//        edtQuestion = findViewById(R.id.edt_question2);
//        DatabaseReference flashcardsRef = FirebaseDatabase.getInstance().getReference("flashcards");
//        Flashcard card = new Flashcard();
//        edtQuestion.setText(card.question);
//        edtAnswer.setText(card.answer);
//        try {
//            btnAdd.setOnClickListener(v -> {
//                question = edtQuestion.getText().toString();
//                answer = edtAnswer.getText().toString(); // Firebase will auto-generate a unique ID
//                flashcardsRef.child(card.id).child("answer").setValue(answer);
//                flashcardsRef.child(card.id).child("question").setValue(question);
//
////                Intent intent = new Intent(EditFlashcardActivity.this,MainActivity.class);
////                startActivity(intent);
//            });
//        } catch (Exception e) {
//            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show();
//        }





        String currentCardId = flashcardIds.get(currentIndex);

        Dialog deleteDialog = new Dialog(MainActivity.this);
        deleteDialog.setContentView(R.layout.dialog_edit_card);
        deleteDialog.getWindow().setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        deleteDialog.getWindow().setBackgroundDrawable(getDrawable(R.drawable.custom_dialog_bg));

        AppCompatButton cancelBtn = deleteDialog.findViewById(R.id.cancel);
        AppCompatButton saveChangesBtn = deleteDialog.findViewById(R.id.btn_save_changes);

        cancelBtn.setOnClickListener(v -> deleteDialog.dismiss());

        saveChangesBtn.setOnClickListener(v -> {
            flashcardsRef.child(currentCardId).removeValue()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Flashcard Deleted", Toast.LENGTH_SHORT).show();
                        flashcardList.remove(currentIndex);
                        flashcardIds.remove(currentIndex);

                        if (flashcardList.isEmpty()) {
                            tv_qna.setText("");
                            tvCount.setText("No Flashcards");
                        } else {
                            currentIndex = currentIndex % flashcardList.size();
                            showCard(currentIndex);
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
            deleteDialog.dismiss();
        });

        deleteDialog.setCancelable(false);
        deleteDialog.show();


    }
}
