package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.*;
import com.smartexpense.tracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SavingsService {

    private final SavingsRepository savingsRepository;
    private final NotificationRepository notificationRepository;

    public SavingsService(SavingsRepository savingsRepository, NotificationRepository notificationRepository) {
        this.savingsRepository = savingsRepository;
        this.notificationRepository = notificationRepository;
    }

    public List<Savings> getByUser(Long userId) {
        return savingsRepository.findByUserIdOrderByYearDescMonthDesc(userId);
    }

    public Optional<Savings> getByUserAndMonth(Long userId, int month, int year) {
        return savingsRepository.findByUserIdAndMonthAndYear(userId, month, year);
    }

    @Transactional
    public Savings calculateAndSave(User user, double totalIncome, double totalExpense, int month, int year) {
        double savedAmount = totalIncome - totalExpense;

        Savings savings = savingsRepository.findByUserIdAndMonthAndYear(user.getId(), month, year)
                .orElse(Savings.builder().user(user).month(month).year(year).build());

        savings.setTotalIncome(totalIncome);
        savings.setTotalExpense(totalExpense);
        savings.setSavedAmount(Math.max(savedAmount, 0));

        int points = 0;
        Savings.AchievementLevel level = Savings.AchievementLevel.BRONZE;

        if (savedAmount > 0) {
            double savingsRate = (savedAmount / totalIncome) * 100;
            if (savingsRate >= 30) {
                points = 100;
                level = Savings.AchievementLevel.GOLD;
            } else if (savingsRate >= 15) {
                points = 50;
                level = Savings.AchievementLevel.SILVER;
            } else {
                points = 20;
                level = Savings.AchievementLevel.BRONZE;
            }
        }

        savings.setRewardPoints(points);
        savings.setAchievementLevel(level);
        Savings saved = savingsRepository.save(savings);

        if (savedAmount > 0) {
            String levelLabel = level == Savings.AchievementLevel.GOLD ? "[Gold]" :
                    level == Savings.AchievementLevel.SILVER ? "[Silver]" : "[Bronze]";
            Notification notif = Notification.builder()
                    .user(user)
                    .message(String.format("%s Great job! You saved Rs.%.2f this month! You earned %d reward points. Achievement: %s",
                            levelLabel, savedAmount, points, level.name()))
                    .type(Notification.NotificationType.REWARD)
                    .build();
            notificationRepository.save(notif);
        }

        return saved;
    }

    public double getTotalSavings(Long userId) {
        return savingsRepository.findByUserIdOrderByYearDescMonthDesc(userId)
                .stream().mapToDouble(s -> s.getSavedAmount() != null ? s.getSavedAmount() : 0.0).sum();
    }
}
