package com.nutritrack.app.repository;

import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.model.WeightEntry;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DailySnapshotRepository {

    private final DailySnapshotDao dao;

    public DailySnapshotRepository(DailySnapshotDao dao) {
        this.dao = dao;
    }

    public Double getWeightForDate(String date) {
        return dao.getWeight(date);
    }

    public void saveWeightForDate(String date, Double weightLbs) {
        dao.saveWeight(date, weightLbs);
    }

    public Double getWeeklyAverageWeight(String endDate) {
        String startDate = subtractDays(endDate, 6);
        return dao.getAverageWeight(startDate, endDate);
    }

    public List<WeightEntry> getWeightHistory(String endDate) {
        return getWeightHistory(endDate, 7);
    }

    public List<WeightEntry> getWeightHistory(String endDate, int days) {
        String startDate = subtractDays(endDate, days - 1);
        Map<String, Double> weightMap = dao.getWeightsForDateRange(startDate, endDate);
        List<WeightEntry> history = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            String date = subtractDays(endDate, i);
            history.add(new WeightEntry(date, weightMap.get(date)));
        }
        return history;
    }

    private String subtractDays(String dateStr, int days) {
        String[] parts = dateStr.split("-");
        Calendar cal = Calendar.getInstance();
        cal.set(Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]) - 1,
                Integer.parseInt(parts[2]));
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return String.format(Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH));
    }
}
