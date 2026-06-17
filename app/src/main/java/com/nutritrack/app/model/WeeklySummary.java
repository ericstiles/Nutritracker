package com.nutritrack.app.model;

public class WeeklySummary {

    private final double totalCalories;
    private final double totalFatCalories;
    private final double totalProtein;
    private final double totalFiber;
    private final double totalCarbs;
    private final double totalFat;
    private final int daysWithData;
    private final String startDate;
    private final String endDate;

    public WeeklySummary(double totalCalories, double totalFatCalories, double totalProtein,
                         double totalFiber, double totalCarbs, double totalFat,
                         int daysWithData, String startDate, String endDate) {
        this.totalCalories = totalCalories;
        this.totalFatCalories = totalFatCalories;
        this.totalProtein = totalProtein;
        this.totalFiber = totalFiber;
        this.totalCarbs = totalCarbs;
        this.totalFat = totalFat;
        this.daysWithData = daysWithData;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static WeeklySummary zero() {
        return new WeeklySummary(0, 0, 0, 0, 0, 0, 0, "", "");
    }

    public double getTotalCalories() { return totalCalories; }
    public double getTotalFatCalories() { return totalFatCalories; }
    public double getTotalProtein() { return totalProtein; }
    public double getTotalFiber() { return totalFiber; }
    public double getTotalCarbs() { return totalCarbs; }
    public double getTotalFat() { return totalFat; }
    public int getDaysWithData() { return daysWithData; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }

    public double getAvgCalories() {
        return daysWithData == 0 ? 0 : totalCalories / daysWithData;
    }

    public double getAvgFatCalories() {
        return daysWithData == 0 ? 0 : totalFatCalories / daysWithData;
    }

    public double getAvgProtein() {
        return daysWithData == 0 ? 0 : totalProtein / daysWithData;
    }

    public double getAvgFiber() {
        return daysWithData == 0 ? 0 : totalFiber / daysWithData;
    }

    public double getAvgCarbs() {
        return daysWithData == 0 ? 0 : totalCarbs / daysWithData;
    }

    public double getAvgFat() {
        return daysWithData == 0 ? 0 : totalFat / daysWithData;
    }
}
