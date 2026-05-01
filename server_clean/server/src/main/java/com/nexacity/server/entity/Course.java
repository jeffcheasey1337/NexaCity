package com.nexacity.server.entity;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
@Data @Entity @Table(name="courses")
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title, description, imageUrl, category, level, language;
    public double price;
    public int duration, totalLessons, studentsCount;
    public float rating;
    public boolean isFree = false, isPublished = true;
    public Long instructorId;
    public String instructorName;
    public LocalDateTime createdAt = LocalDateTime.now();
}