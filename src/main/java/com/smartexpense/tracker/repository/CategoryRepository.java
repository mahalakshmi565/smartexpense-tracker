package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Each user gets their own set of categories (default ones included)
    List<Category> findByUserIdOrderByNameAsc(Long userId);

    // Used for admin overview
    List<Category> findByUserIsNullAndIsDefaultTrue();

    boolean existsByNameAndUserId(String name, Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Category c WHERE c.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
