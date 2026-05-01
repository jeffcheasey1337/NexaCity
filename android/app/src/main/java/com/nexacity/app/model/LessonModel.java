package com.nexacity.app.model;
import java.util.List;
public class LessonModel {
    public long id;
    public int number, duration, durationMin, xpReward;
    public String title, description, videoUrl, type;
    public boolean isFree, isCompleted, isAvailable;
    public List<QuizQuestion> quiz;
    public static class QuizQuestion {
        public String question;
        public List<String> options;
        public int correctIndex;
    }
}