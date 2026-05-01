package com.nexacity.app.db.entity;
import androidx.room.*;
import java.util.List;

@Entity(tableName="user_courses")
public class UserCourseEntity {
    @PrimaryKey(autoGenerate=true) public long id;
    public long userId, courseId;
    public String status;
    public int progress, completedLessons;
    public long enrolledAt, completedAt;
}