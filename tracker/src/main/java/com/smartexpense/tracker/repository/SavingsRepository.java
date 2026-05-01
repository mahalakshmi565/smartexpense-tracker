package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.Savings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface SavingsRepository extends JpaRepository<Savings, Long> {
    Optional<Savings> findByUserIdAndMonthAndYear(Long userId, int month, int year);
    List<Savings> findByUserIdOrderByYearDescMonthDesc(Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Savings s WHERE s.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
