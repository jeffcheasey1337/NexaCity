package com.nexacity.app.ui.checkout;
import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.nexacity.app.api.RetrofitClient;
import com.nexacity.app.db.NexaCityDatabase;
import com.nexacity.app.db.entity.*;
import com.nexacity.app.model.*;
import com.nexacity.app.utils.Resource;
import com.nexacity.app.utils.SessionManager;
import retrofit2.*;
import java.util.ArrayList;
import java.util.List;
public class CheckoutViewModel extends AndroidViewModel {
    private final NexaCityDatabase db;
    private final long uid;
    private final MutableLiveData<Resource<OrderModel>> orderResult = new MutableLiveData<>();
    private final MutableLiveData<Resource<PromoResult>> promoResult = new MutableLiveData<>();
    private final MutableLiveData<String> selectedMethod = new MutableLiveData<>("CARD");
    private final MutableLiveData<AddressEntity> selectedAddress = new MutableLiveData<>();
    private double appliedDiscount = 0;
    public CheckoutViewModel(@NonNull Application app) {
        super(app);
        db = NexaCityDatabase.get(app);
        uid = SessionManager.get(app).getUserId();
    }
    public void applyPromo(String code, double orderAmount) {
        promoResult.setValue(Resource.loading());
        PromoRequest req = new PromoRequest();
        req.code = code; req.applicableTo = "ALL"; req.orderAmount = orderAmount;
        RetrofitClient.api().validatePromo(req).enqueue(new Callback<ApiResponse<PromoResult>>() {
            @Override public void onResponse(Call<ApiResponse<PromoResult>> c, Response<ApiResponse<PromoResult>> r) {
                if (r.isSuccessful() && r.body() != null && r.body().success)
                    promoResult.postValue(Resource.success(r.body().data));
                else promoResult.postValue(Resource.error("Промокод недействителен"));
            }
            @Override public void onFailure(Call<ApiResponse<PromoResult>> c, Throwable t) {
                promoResult.postValue(Resource.error(t.getMessage()));
            }
        });
    }
    public void placeOrder(String orderType, Long restaurantId) {
        orderResult.setValue(Resource.loading());
        new Thread(() -> {
            List<CartEntity> cartItems = db.cartDao().getCartSync(uid);
            if (cartItems == null || cartItems.isEmpty()) {
                orderResult.postValue(Resource.error("Корзина пуста")); return;
            }
            List<OrderItemRequest> items = new ArrayList<>();
            for (CartEntity item : cartItems) {
                OrderItemRequest req = new OrderItemRequest();
                req.productId = item.productId; req.quantity = item.quantity;
                items.add(req);
            }
            CreateOrderRequest req = new CreateOrderRequest();
            req.type = orderType != null ? orderType : "MARKET";
            req.paymentMethod = selectedMethod.getValue();
            req.items = items;
            if (restaurantId != null) req.restaurantId = restaurantId;
            RetrofitClient.api().createOrder(req).enqueue(new Callback<ApiResponse<OrderModel>>() {
                @Override public void onResponse(Call<ApiResponse<OrderModel>> c, Response<ApiResponse<OrderModel>> r) {
                    if (r.isSuccessful() && r.body() != null && r.body().success) {
                        new Thread(() -> db.cartDao().clearCart(uid)).start();
                        orderResult.postValue(Resource.success(r.body().data));
                    } else orderResult.postValue(Resource.error("Ошибка оформления"));
                }
                @Override public void onFailure(Call<ApiResponse<OrderModel>> c, Throwable t) {
                    orderResult.postValue(Resource.error(t.getMessage()));
                }
            });
        }).start();
    }
    public LiveData<List<CartEntity>> getCart() { return db.cartDao().getCart(uid); }
    public LiveData<Double> getCartTotal() { return db.cartDao().getTotal(uid); }
    public LiveData<List<AddressEntity>> getAddresses() { return db.addressDao().getByUser(uid); }
    public LiveData<AddressEntity> getSelectedAddress() { return selectedAddress; }
    public LiveData<String> getSelectedMethod() { return selectedMethod; }
    public LiveData<Resource<PromoResult>> getPromoResult() { return promoResult; }
    public LiveData<Resource<OrderModel>> getOrderResult() { return orderResult; }
    public double getAppliedDiscount() { return appliedDiscount; }
    public void selectAddress(AddressEntity addr) { selectedAddress.setValue(addr); }
    public void selectMethod(String method) { selectedMethod.setValue(method); }
}