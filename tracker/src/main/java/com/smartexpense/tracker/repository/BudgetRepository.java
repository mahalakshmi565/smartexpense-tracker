package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByUserIdAndMonthAndYear(Long userId, int month, int year);
    List<Budget> findByUserIdOrderByYearDescMonthDesc(Long userId);
    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(Long userId, Long categoryId, int month, int year);
    Optional<Budget> findByUserIdAndCategoryIsNullAndMonthAndYear(Long userId, int month, int year);

    @Modifying
    @Transactional
    @Query("DELETE FROM Budget b WHERE b.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
