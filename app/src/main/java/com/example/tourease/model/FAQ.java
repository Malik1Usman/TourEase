package com.example.tourease.model;

public class FAQ {
    private String question;
    private String answer;
    private boolean isExpanded;

    public FAQ(String question, String answer) {
        this.question = question;
        this.answer = answer;
        this.isExpanded = false;
    }

    // Getters and setters
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public boolean isExpanded() { return isExpanded; }
    public void setExpanded(boolean expanded) { isExpanded = expanded; }
}