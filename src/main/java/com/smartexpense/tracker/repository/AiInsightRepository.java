package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.AiInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface AiInsightRepository extends JpaRepository<AiInsight, Long> {

    List<AiInsight> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AiInsight> findByUserIdAndIsReadFalse(Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM AiInsight a WHERE a.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
