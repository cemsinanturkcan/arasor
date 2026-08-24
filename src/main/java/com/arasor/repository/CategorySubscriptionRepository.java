package com.arasor.repository;

import com.arasor.entity.CategorySubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategorySubscriptionRepository extends JpaRepository<CategorySubscription, Long> {

    List<CategorySubscription> findByCategoryAndCity(String category, String city);

    List<CategorySubscription> findByCategory(String category);
}
