package com.example.demo.repository;

import com.example.demo.model.Phone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PhoneRepository extends JpaRepository<Phone, Long> {
    List<Phone> findByBrandId(Long brandId);
    List<Phone> findByCategoryId(Long categoryId);
    List<Phone> findByModelContainingIgnoreCase(String model);

    @Query("SELECT p FROM Phone p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Phone> findByPriceRange(@Param("minPrice") Double minPrice,
                                 @Param("maxPrice") Double maxPrice);

    List<Phone> findByStockGreaterThan(Integer stock);
}