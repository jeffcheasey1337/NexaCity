package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import retrofit2.*;
import java.util.List;
public class EducationViewModel extends AndroidViewModel {
    private final MutableLiveData<Resource<PagedResult<CourseModel>>> courses = new MutableLiveData<>();
    private final MutableLiveData<Resource<CourseModel>> detail = new MutableLiveData<>();
    private final MutableLiveData<Resource<EnrollmentModel>> enrollment = new MutableLiveData<>();
    public EducationViewModel(@NonNull Application app) { super(app); }
    public void loadCourses(String category, String level, int page) {
        courses.setValue(Resource.loading());
        RetrofitClient.api().getCourses(category, level, page).enqueue(new Callback<ApiResponse<PagedResult<CourseModel>>>() {
            @Override public void onResponse(Call<ApiResponse<PagedResult<CourseModel>>> c, Response<ApiResponse<PagedResult<CourseModel>>> r) {
                if (r.isSuccessful() && r.body() != null) courses.postValue(Resource.success(r.body().data));
                else courses.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<PagedResult<CourseModel>>> c, Throwable t) { courses.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void loadCourse(long id) {
        detail.setValue(Resource.loading());
        RetrofitClient.api().getCourse(id).enqueue(new Callback<ApiResponse<CourseModel>>() {
            @Override public void onResponse(Call<ApiResponse<CourseModel>> c, Response<ApiResponse<CourseModel>> r) {
                if (r.isSuccessful() && r.body() != null) detail.postValue(Resource.success(r.body().data));
                else detail.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<CourseModel>> c, Throwable t) { detail.postValue(Resource.error(t.getMessage())); }
        });
    }
    public void enroll(long courseId) {
        RetrofitClient.api().enrollCourse(courseId).enqueue(new Callback<ApiResponse<EnrollmentModel>>() {
            @Override public void onResponse(Call<ApiResponse<EnrollmentModel>> c, Response<ApiResponse<EnrollmentModel>> r) {
                if (r.isSuccessful() && r.body() != null) enrollment.postValue(Resource.success(r.body().data));
            }
            @Override public void onFailure(Call<ApiResponse<EnrollmentModel>> c, Throwable t) {}
        });
    }
    public LiveData<Resource<PagedResult<CourseModel>>> getCourses() { return courses; }
    public LiveData<Resource<CourseModel>> getDetail() { return detail; }
    public LiveData<Resource<EnrollmentModel>> getEnrollment() { return enrollment; }
}