package com.smartexpense.tracker.service;

import com.smartexpense.tracker.model.Income;
import com.smartexpense.tracker.repository.IncomeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;

    public IncomeService(IncomeRepository incomeRepository) {
        this.incomeRepository = incomeRepository;
    }

    public List<Income> getByUser(Long userId) {
        return incomeRepository.findByUserIdOrderByDateDesc(userId);
    }

    @Transactional
    public Income save(Income income) {
        return incomeRepository.save(income);
    }

    @Transactional
    public Income update(Income income) {
        return incomeRepository.save(income);
    }

    @Transactional
    public void delete(Long id) {
        incomeRepository.deleteById(id);
    }

    public Income findById(Long id) {
        return incomeRepository.findById(id).orElseThrow(() -> new RuntimeException("Income not found"));
    }

    public Double getMonthlyTotal(Long userId, int month, int year) {
        Double total = incomeRepository.sumByUserAndMonthYear(userId, month, year);
        return total != null ? total : 0.0;
    }

    public List<Object[]> getMonthlyTrend(Long userId, int year) {
        return incomeRepository.findMonthlyIncomeTrend(userId, year);
    }
}
