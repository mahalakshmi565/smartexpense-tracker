package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.User;
import com.smartexpense.tracker.model.UserActivity;
import com.smartexpense.tracker.repository.UserActivityRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserActivityService {

    private final UserActivityRepository userActivityRepository;

    public UserActivityService(UserActivityRepository userActivityRepository) {
        this.userActivityRepository = userActivityRepository;
    }

    public void log(User user, String action, UserActivity.ActivityModule module) {
        UserActivity activity = UserActivity.builder()
                .user(user)
                .action(action)
                .module(module)
                .build();
        userActivityRepository.save(activity);
    }

    public void log(User user, String action, UserActivity.ActivityModule module, String metadata) {
        UserActivity activity = UserActivity.builder()
                .user(user)
                .action(action)
                .module(module)
                .metadata(metadata)
                .build();
        userActivityRepository.save(activity);
    }

    public List<UserActivity> getRecentActivity(Long userId) {
        return userActivityRepository.findTop20ByUserIdOrderByTimestampDesc(userId);
    }

    public List<UserActivity> getAllActivity(Long userId) {
        return userActivityRepository.findByUserIdOrderByTimestampDesc(userId);
    }
}
