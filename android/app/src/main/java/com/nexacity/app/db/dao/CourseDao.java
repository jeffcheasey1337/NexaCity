package com.nexacity.app.db.dao;
import androidx.room.*;
import com.nexacity.app.db.entity.CourseEntity;
import com.nexacity.app.db.entity.UserCourseEntity;
import java.util.List;
@Dao
public interface CourseDao {
    @Query("SELECT * FROM courses") List<CourseEntity> getAll();
    @Query("SELECT * FROM user_courses WHERE userId=:uid") List<UserCourseEntity> getUserCourses(long uid);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertAll(List<CourseEntity> list);
    @Insert(onConflict=OnConflictStrategy.REPLACE) void insertUserCourse(UserCourseEntity e);
    @Query("DELETE FROM courses") void deleteAll();
}