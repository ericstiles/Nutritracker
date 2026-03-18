package com.nutritrack.app.model;

public class WeeklySummary {

    private final double totalCalories;
    private final double totalFatCalories;
    private final double totalProtein;
    private final double totalFiber;
    private final int daysWithData;
    private final String startDate;
    private final String endDate;

    public WeeklySummary(double totalCalories, double totalFatCalories, double totalProtein,
                         double totalFiber, int daysWithData, String startDate, String endDate) {
        this.totalCalories = totalCalories;
        this.totalFatCalories = totalFatCalories;
        this.totalProtein = totalProtein;
        this.totalFiber = totalFiber;
        this.daysWithData = daysWithData;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static WeeklySummary zero() {
        return new WeeklySummary(0, 0, 0, 0, 0, "", "");
    }

    public double getTotalCalories() { return totalCalories; }
    public double getTotalFatCalories() { return totalFatCalories; }
    public double getTotalProtein() { return totalProtein; }
    public double getTotalFiber() { return totalFiber; }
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
}
