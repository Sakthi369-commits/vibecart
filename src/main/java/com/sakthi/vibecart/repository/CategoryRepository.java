package com.sakthi.vibecart.repository;

import com.sakthi.vibecart.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

//<Category-Type of Entity,Long- Type of Primary key of the entity>
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Category findByCategoryNameIgnoreCase(String categoryName);
}
