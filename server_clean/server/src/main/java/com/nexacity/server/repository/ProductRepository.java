package com.nexacity.server.repository;
import com.nexacity.server.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByIsActiveTrue();
    List<Product> findByCategoryAndIsActiveTrue(String category);
    List<Product> findByTitleContainingIgnoreCaseAndIsActiveTrue(String title);
}