package com.smartexpense.tracker.repository;

import com.smartexpense.tracker.model.UserActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivity, Long> {
    List<UserActivity> findByUserIdOrderByTimestampDesc(Long userId);
    List<UserActivity> findTop20ByUserIdOrderByTimestampDesc(Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM UserActivity a WHERE a.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
