package com.nexacity.app.api;
import com.nexacity.app.model.*;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;

public interface NexaCityApi {

    // AUTH
    @POST("auth/login") Call<ApiResponse<AuthResult>> login(@Body LoginRequest body);
    @POST("auth/register") Call<ApiResponse<AuthResult>> register(@Body RegisterRequest body);
    @POST("auth/refresh") Call<ApiResponse<AuthResult>> refresh(@Body RefreshRequest body);
    @POST("auth/forgot-password") Call<ApiResponse<Void>> forgotPassword(@Body ForgotPasswordRequest body);
    @POST("auth/firebase") Call<ApiResponse<AuthResult>> loginWithFirebase(@Body FirebaseAuthRequest body);
    @POST("auth/oauth") Call<ApiResponse<AuthResult>> loginWithOAuth(@Body OAuthRequest body);

    // USERS
    @GET("users/me") Call<ApiResponse<UserModel>> getMe();
    @PUT("users/me") Call<ApiResponse<UserModel>> updateProfile(@Body UpdateProfileRequest body);
    @GET("users/{id}") Call<ApiResponse<UserModel>> getUser(@Path("id") long id);
    @GET("users") Call<ApiResponse<PagedResult<UserModel>>> getAdminUsers(@Query("q") String q, @Query("role") String role, @Query("page") int page, @Query("size") int size);
    @PUT("admin/users/{id}/ban") Call<ApiResponse<Void>> banUser(@Path("id") long id);
    @DELETE("users/{id}") Call<ApiResponse<Void>> deleteUser(@Path("id") long id);

    // PRODUCTS
    @GET("products") Call<ApiResponse<PagedResult<ProductModel>>> getProducts(@Query("categoryId") Long categoryId, @Query("q") String q, @Query("sort") String sort, @Query("minPrice") Double minPrice, @Query("page") int page);
    @GET("products/featured") Call<ApiResponse<List<ProductModel>>> getFeatured();
    @GET("products/{id}") Call<ApiResponse<ProductModel>> getProduct(@Path("id") long id);
    @POST("products") Call<ApiResponse<ProductModel>> createProduct(@Body ProductRequest body);
    @PUT("products/{id}") Call<ApiResponse<ProductModel>> updateProduct(@Path("id") long id, @Body ProductRequest body);
    @GET("products/favorites") Call<ApiResponse<List<ProductModel>>> getFavorites();
    @PUT("admin/products/{id}/approve") Call<ApiResponse<Void>> approveProduct(@Path("id") long id);

    // CATEGORIES
    @GET("categories") Call<ApiResponse<List<CategoryModel>>> getCategories(@Query("type") String type);

    // ORDERS
    @GET("orders/my") Call<ApiResponse<PagedResult<OrderModel>>> getMyOrders(@Query("status") String status, @Query("page") int page, @Query("size") int size);
    @GET("admin/orders") Call<ApiResponse<PagedResult<OrderModel>>> getAdminOrders(@Query("status") String status, @Query("page") int page, @Query("size") int size);
    @POST("orders") Call<ApiResponse<OrderModel>> createOrder(@Body CreateOrderRequest body);
    @PUT("orders/{id}/status") Call<ApiResponse<OrderModel>> updateOrderStatus(@Path("id") long id, @Body StatusRequest body);
    @PUT("driver/orders/{id}/status") Call<ApiResponse<OrderModel>> updateCourierOrderStatus(@Path("id") long id, @Query("status") String status);

    // RESTAURANTS
    @GET("restaurants") Call<ApiResponse<List<RestaurantModel>>> getRestaurants(@Query("cuisine") String cuisine, @Query("open") Boolean open, @Query("sort") String sort);
    @GET("restaurants/{id}") Call<ApiResponse<RestaurantModel>> getRestaurant(@Path("id") long id);
    @GET("restaurants/{id}/menu") Call<ApiResponse<List<MenuItemModel>>> getMenu(@Path("id") long id);

    // TAXI
    @POST("taxi/estimate") Call<ApiResponse<TaxiEstimate>> estimateRide(@Body RideEstimateRequest body);
    @POST("taxi/book") Call<ApiResponse<TaxiRide>> bookRide(@Body BookRideRequest body);
    @GET("taxi/active") Call<ApiResponse<TaxiRide>> getDriverActiveRide();
    @PUT("taxi/rides/{id}/status") Call<ApiResponse<TaxiRide>> updateRideStatus(@Path("id") long id, @Body StatusRequest body);
    @GET("taxi/nearby-drivers") Call<ApiResponse<List<DriverModel>>> getNearbyDrivers(@Query("lat") double lat, @Query("lng") double lng);

    // RENTALS
    @GET("rentals") Call<ApiResponse<PagedResult<RentalModel>>> getRentals(@Query("type") String type, @Query("period") String period, @Query("minPrice") Double minPrice, @Query("maxPrice") Double maxPrice, @Query("page") int page);
    @GET("rentals/{id}") Call<ApiResponse<RentalModel>> getRental(@Path("id") long id);
    @POST("rentals") Call<ApiResponse<RentalModel>> createRental(@Body RentalRequest body);
    @POST("rentals/{id}/book") Call<ApiResponse<BookingModel>> bookRental(@Path("id") long id, @Body RentalBookingRequest body);

    // EVENTS
    @GET("events") Call<ApiResponse<List<EventModel>>> getEvents(@Query("type") String type, @Query("from") Long from, @Query("featured") Boolean featured);
    @GET("events/{id}") Call<ApiResponse<EventModel>> getEvent(@Path("id") long id);
    @POST("events/{id}/tickets") Call<ApiResponse<TicketModel>> buyTicket(@Path("id") long id, @Body BuyTicketRequest body);

    // COURSES
    @GET("courses") Call<ApiResponse<PagedResult<CourseModel>>> getCourses(@Query("category") String category, @Query("level") String level, @Query("page") int page);
    @GET("courses/{id}") Call<ApiResponse<CourseModel>> getCourse(@Path("id") long id);
    @POST("courses/{id}/enroll") Call<ApiResponse<EnrollmentModel>> enrollCourse(@Path("id") long id);
    @PUT("courses/{id}/progress") Call<ApiResponse<Void>> updateProgress(@Path("id") long courseId, @Body ProgressRequest body);

    // SOCIAL
    @GET("posts") Call<ApiResponse<PagedResult<PostModel>>> getPosts(@Query("page") int page, @Query("size") int size);
    @POST("posts") Call<ApiResponse<PostModel>> createPost(@Body CreatePostRequest body);
    @POST("posts/{id}/like") Call<ApiResponse<Void>> likePost(@Path("id") long id);
    @GET("posts/{id}/comments") Call<ApiResponse<List<CommentModel>>> getComments(@Path("id") long id);
    @POST("posts/{id}/comments") Call<ApiResponse<CommentModel>> addComment(@Path("id") long id, @Body CommentRequest body);

    // REVIEWS
    @GET("reviews") Call<ApiResponse<List<ReviewModel>>> getReviews(@Query("targetId") long targetId, @Query("targetType") String targetType);
    @POST("reviews") Call<ApiResponse<ReviewModel>> addReview(@Body ReviewRequest body);

    // CHAT
    @GET("chats") Call<ApiResponse<List<ChatModel>>> getChats();
    @GET("chats/{id}/messages") Call<ApiResponse<List<MessageModel>>> getMessages(@Path("id") long chatId);
    @POST("chats/{id}/messages") Call<ApiResponse<MessageModel>> sendMessage(@Path("id") long chatId, @Body SendMessageRequest body);
    @GET("messages/recent") Call<ApiResponse<List<MessageModel>>> getRecentMessages(@Query("since") long since);

    // NOTIFICATIONS
    @GET("notifications") Call<ApiResponse<List<NotificationModel>>> getNotifications(@Query("page") int page, @Query("size") int size);
    @PUT("notifications/read-all") Call<Void> markAllRead();

    // PROMO
    @POST("promo/validate") Call<ApiResponse<PromoResult>> validatePromo(@Body PromoRequest body);

    // ADMIN
    @GET("admin/stats") Call<ApiResponse<AdminStats>> getAdminStats();
    @GET("admin/disputes") Call<ApiResponse<List<OrderModel>>> getDisputes();
    @PUT("admin/sellers/{id}/verify") Call<ApiResponse<Void>> verifySeller(@Path("id") long id);

    // DRIVER
    @POST("driver/location") Call<Void> updateDriverLocation(@Body com.nexacity.app.driver.LocationUpdateRequest req);
    @GET("driver/orders") Call<ApiResponse<List<OrderModel>>> getCourierOrders(@Query("status") String status);
    @POST("driver/duty") Call<Void> setDriverDuty(@Query("onDuty") boolean onDuty);
    @GET("driver/stats") Call<ApiResponse<com.nexacity.app.driver.DriverViewModel.DriverStats>> getDriverStats(@Query("period") String period);

    // GAMES
    @POST("games/score") Call<ApiResponse<com.nexacity.app.games.runner.GameScoreResult>> submitGameScore(@Body com.nexacity.app.games.runner.GameScoreRequest req);

    // BILLING
    @POST("billing/verify") Call<ApiResponse<Void>> verifyPurchase(@Body VerifyPurchaseRequest req);
    @POST("payments/yookassa/{orderId}") Call<ApiResponse<PaymentTokenModel>> createYooKassaPayment(@Path("orderId") long orderId);
    @POST("payments/sber/{orderId}") Call<ApiResponse<PaymentTokenModel>> createSberPayment(@Path("orderId") long orderId);
    @GET("payments/verify/{orderId}") Call<ApiResponse<PaymentResult>> verifyOrderPayment(@Path("orderId") long orderId, @Query("paymentId") String paymentId);

    // PUSH
    @POST("push/token") Call<ApiResponse<Void>> registerPushToken(@Body com.nexacity.app.push.huawei.PushTokenRequest req);

    @GET("tickets/validate/{code}") Call<ApiResponse<com.nexacity.app.model.TicketValidationResult>> validateTicket(@Path("code") String code);

    // WALLET
    @GET("wallet") Call<ApiResponse<WalletModel>> getWallet();

    // STORIES
    @GET("stories/{userId}") Call<ApiResponse<java.util.List<com.nexacity.app.model.StoryModel>>> getUserStories(@Path("userId") long userId);
    @GET("stories/feed") Call<ApiResponse<java.util.List<com.nexacity.app.model.StoryPreview>>> getStoriesFeed();

    // SEARCH
    @GET("search") Call<ApiResponse<SearchResult>> search(@Query("q") String query);
}