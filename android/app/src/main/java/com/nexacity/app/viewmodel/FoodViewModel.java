package com.nexacity.app.viewmodel;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.CartEntity;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.List;
public class FoodViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final MutableLiveData<Resource<List<RestaurantModel>>> restaurants = new MutableLiveData<>();
    private final MutableLiveData<Resource<RestaurantModel>> restaurant = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<MenuItemModel>>> menu = new MutableLiveData<>();
    private final MutableLiveData<Resource<OrderModel>> order = new MutableLiveData<>();
    public FoodViewModel(@NonNull Application app) {
        super(app);
        db = NexaCityDatabase.get(app);
    }
    public void loadRestaurants(String cuisine) {
        restaurants.setValue(Resource.loading());
        RetrofitClient.api().getRestaurants(cuisine, null, null).enqueue(new Callback<ApiResponse<List<RestaurantModel>>>() {
            @Override public void onResponse(Call<ApiResponse<List<RestaurantModel>>> c, Response<ApiResponse<List<RestaurantModel>>> r) {
                if (r.isSuccessful() && r.body() != null) restaurants.postValue(Resource.success(r.body().data));
                else restaurants.postValue(Resource.error("Ошибка"));
            }
            @Override public void onFailure(Call<ApiResponse<List<RestaurantModel>>> c, Throwable t) {
                restaurants.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void addToCart(long productId, long restaurantId, double price) {
        long uid = SessionManager.get(getApplication()).getUserId();
        new Thread(() -> {
            CartEntity existing = db.cartDao().getItem(uid, productId);
            if (existing != null) {
                db.cartDao().setQty(existing.id, existing.quantity + 1);
            } else {
                CartEntity item = new CartEntity();
                item.userId = uid; item.productId = productId;
                item.restaurantId = restaurantId; item.quantity = 1;
                item.price = price; item.unitPrice = price;
                item.addedAt = System.currentTimeMillis();
                db.cartDao().insert(item);
            }
        }).start();
    }
    public void addToCart(long productId, double price) { addToCart(productId, 0, price); }
    public LiveData<Resource<List<RestaurantModel>>> getRestaurants() { return restaurants; }
    public LiveData<Resource<RestaurantModel>> getRestaurant() { return restaurant; }
    public LiveData<Resource<List<MenuItemModel>>> getMenu() { return menu; }
    public LiveData<Integer> getCartCount() {
        return db.cartDao().getCount(SessionManager.get(getApplication()).getUserId());
    }
}