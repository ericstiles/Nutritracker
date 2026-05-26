package com.nutritrack.app.service;

import java.util.Locale;

public class TdeeCalculator {

    public static int calculateTdee(String sex, int ageYears, int weightLbs,
                                    int heightFeet, int heightInches, String activityLevel) {
        if (!isComplete(sex, ageYears, weightLbs, heightFeet, heightInches, activityLevel)) {
            return 0;
        }

        double weightKg = weightLbs * 0.453592;
        double heightCm = ((heightFeet * 12) + heightInches) * 2.54;

        double bmr;
        if (sex.equalsIgnoreCase("MALE")) {
            bmr = (10 * weightKg) + (6.25 * heightCm) - (5 * ageYears) + 5;
        } else {
            bmr = (10 * weightKg) + (6.25 * heightCm) - (5 * ageYears) - 161;
        }

        double multiplier = getActivityMultiplier(activityLevel);
        return (int) Math.round(bmr * multiplier);
    }

    public static boolean isComplete(String sex, int ageYears, int weightLbs,
                                     int heightFeet, int heightInches, String activityLevel) {
        if (sex == null || sex.isEmpty()) return false;
        if (!sex.equalsIgnoreCase("MALE") && !sex.equalsIgnoreCase("FEMALE")) return false;
        if (ageYears < 10 || ageYears > 120) return false;
        if (weightLbs < 50 || weightLbs > 700) return false;
        if (heightFeet < 0 || heightInches < 0 || heightInches > 11) return false;
        int totalInches = (heightFeet * 12) + heightInches;
        if (totalInches < 36 || totalInches > 107) return false;
        if (activityLevel == null || activityLevel.isEmpty()) return false;
        if (getActivityMultiplier(activityLevel) == 0) return false;
        return true;
    }

    private static double getActivityMultiplier(String activityLevel) {
        if (activityLevel == null) return 0;
        switch (activityLevel.toUpperCase(Locale.ROOT)) {
            case "SEDENTARY":          return 1.200;
            case "LIGHTLY_ACTIVE":     return 1.375;
            case "MODERATELY_ACTIVE":  return 1.550;
            case "VERY_ACTIVE":        return 1.725;
            case "EXTRA_ACTIVE":       return 1.900;
            default:                   return 0;
        }
    }
}
