package com.nutritrack.app.service;

import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.WeeklySummary;

import java.util.List;

public class WeeklyTotalsService {

    public WeeklySummary aggregate(List<DailyTotals> dailyTotals, String startDate, String endDate) {
        if (dailyTotals.isEmpty()) {
            return new WeeklySummary(0, 0, 0, 0, 0, 0, 0, startDate, endDate);
        }

        double totalCalories = 0;
        double totalFatCalories = 0;
        double totalProtein = 0;
        double totalFiber = 0;
        double totalCarbs = 0;
        double totalFat = 0;
        int daysWithData = 0;

        for (DailyTotals day : dailyTotals) {
            totalCalories += day.getCalories();
            totalFatCalories += day.getFatCalories();
            totalProtein += day.getProtein();
            totalFiber += day.getFiber();
            totalCarbs += day.getCarbs();
            totalFat += day.getFat();
            if (day.getCalories() > 0 || day.getProtein() > 0 || day.getFiber() > 0) {
                daysWithData++;
            }
        }

        return new WeeklySummary(totalCalories, totalFatCalories, totalProtein, totalFiber,
                totalCarbs, totalFat, daysWithData, startDate, endDate);
    }
}
