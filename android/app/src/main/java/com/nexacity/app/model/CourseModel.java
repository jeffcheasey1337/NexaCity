package com.nexacity.app.model;
import java.util.List;
public class CourseModel {
    public long id;
    public String title, description, imageUrl, category, level;
    public String instructorName, instructorAvatar, language;
    public double price;
    public int duration, durationMinutes, totalLessons, studentsCount, enrollCount, progressPercent;
    public float rating;
    public boolean isFree, isPublished, isEnrolled;
    public long createdAt;
    public List<LessonModel> syllabus;
    public List<ReviewModel> reviews;
    public EnrollmentModel enrollment;
    public UserModel author;
}