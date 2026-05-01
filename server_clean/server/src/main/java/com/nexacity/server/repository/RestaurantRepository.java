package com.nexacity.server.repository;
import com.nexacity.server.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByIsActiveTrue();
    List<Restaurant> findByCuisineTypeAndIsActiveTrue(String cuisineType);
}