package com.example.noodlenotes;

public class Flashcard {
    public String id;
    public String question;
    public String answer;

    public Flashcard() {} // Needed for Firebase

    public Flashcard(String id, String question, String answer) {
        this.id = id;
        this.question = question;
        this.answer = answer;
    }
}
