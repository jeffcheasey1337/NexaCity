// ════════════════════════════════════════════════════════
// LessonViewModel.java
// ════════════════════════════════════════════════════════
package com.nexacity.app.ui.edu.lesson;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LessonViewModel extends AndroidViewModel {

    private final MutableLiveData<Resource<LessonModel>>  lesson   = new MutableLiveData<>();
    private final MutableLiveData<Boolean>                completed= new MutableLiveData<>(false);
    private final MutableLiveData<Integer>                xpEarned = new MutableLiveData<>(0);
    private long courseId;
    private int  lessonNumber;

    public LessonViewModel(@NonNull Application app) { super(app); }

    public void init(long courseId, int lessonNumber) {
        this.courseId     = courseId;
        this.lessonNumber = lessonNumber;
        loadLesson();
    }

    private void loadLesson() {
        lesson.setValue(Resource.loading());
        // Загружаем детали урока (программа курса в syllabus JSON)
        RetrofitClient.api().getCourse(courseId)
            .enqueue(new Callback<ApiResponse<CourseModel>>() {
                @Override public void onResponse(Call<ApiResponse<CourseModel>> c,
                                                  Response<ApiResponse<CourseModel>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        // Достаём нужный урок из syllabus
                        CourseModel course = r.body().data;
                        if (course.syllabus != null && lessonNumber < course.syllabus.size()) {
                            lesson.setValue(Resource.success(course.syllabus.get(lessonNumber)));
                        } else {
                            lesson.setValue(Resource.error("Урок не найден"));
                        }
                    } else {
                        lesson.setValue(Resource.error("Ошибка загрузки"));
                    }
                }
                @Override public void onFailure(Call<ApiResponse<CourseModel>> c, Throwable t) {
                    lesson.setValue(Resource.error(t.getMessage()));
                }
            });
    }

    public void onLessonCompleted(int quizScore) {
        int xp = 50 + quizScore * 10; // базовые XP + бонус за quiz
        xpEarned.setValue(xp);
        completed.setValue(true);
        // Обновить прогресс на сервере
        int progress = (lessonNumber + 1) * 100 / Math.max(1, getLessonCount());
        RetrofitClient.api()
            .updateProgress(courseId, new ProgressRequest(lessonNumber + 1, progress))
            .enqueue(new Callback<ApiResponse<Void>>() {
                @Override public void onResponse(Call<ApiResponse<Void>> c, Response<ApiResponse<Void>> r) {}
                @Override public void onFailure(Call<ApiResponse<Void>> c, Throwable t) {}
            });
    }

    private int getLessonCount() { return 10; } // упрощённо

    public LiveData<Resource<LessonModel>> getLesson()    { return lesson; }
    public LiveData<Boolean>               isCompleted()  { return completed; }
    public LiveData<Integer>               getXpEarned()  { return xpEarned; }
}

// ════════════════════════════════════════════════════════
