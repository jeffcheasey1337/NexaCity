package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class EnrollmentModel {
    public long   id, userId, courseId;
    public int    progressPercent, currentLesson, xpEarned;
    public boolean isCompleted;
    public long   enrolledAt;
}
