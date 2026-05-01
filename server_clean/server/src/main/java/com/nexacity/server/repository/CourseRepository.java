package com.nexacity.server.repository;
import com.nexacity.server.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByIsPublishedTrue();
    List<Course> findByCategoryAndIsPublishedTrue(String category);
}