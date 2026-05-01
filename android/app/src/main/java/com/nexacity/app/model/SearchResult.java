package com.nexacity.app.model;
import com.google.gson.annotations.SerializedName;
import java.util.List;

public class SearchResult {
    public List<ProductModel>    products;
    public List<RestaurantModel> restaurants;
    public List<EventModel>      events;
    public List<CourseModel>     courses;
    public List<RentalModel>     rentals;
    public List<UserModel>       users;
}
