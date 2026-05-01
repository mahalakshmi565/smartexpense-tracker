package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.Income;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByUserIdOrderByDateDesc(Long userId);

    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.user.id = :userId AND MONTH(i.date) = :month AND YEAR(i.date) = :year")
    Double sumByUserAndMonthYear(@Param("userId") Long userId, @Param("month") int month, @Param("year") int year);

    @Query("SELECT MONTH(i.date), SUM(i.amount) FROM Income i WHERE i.user.id = :userId AND YEAR(i.date) = :year GROUP BY MONTH(i.date) ORDER BY MONTH(i.date)")
    List<Object[]> findMonthlyIncomeTrend(@Param("userId") Long userId, @Param("year") int year);

    @Modifying
    @Transactional
    @Query("DELETE FROM Income i WHERE i.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
