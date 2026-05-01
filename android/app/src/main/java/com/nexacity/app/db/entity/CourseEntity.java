package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="courses")
public class CourseEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public String title, description, imageUrl, category, level, instructorName, instructorAvatar, language;
    public double price;
    public int duration, totalLessons, studentsCount;
    public float rating;
    public boolean isFree, isPublished;
    public long createdAt;
}