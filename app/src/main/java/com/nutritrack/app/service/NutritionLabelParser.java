package com.nutritrack.app.service;

import com.nutritrack.app.model.NutritionLabelData;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NutritionLabelParser {

    private static final Pattern CALORIES = Pattern.compile(
            "(?:Calories|Cal\\.?|Cals\\.?|Kcal)\\s+(\\d+\\.?\\d*)", Pattern.CASE_INSENSITIVE);

    private static final Pattern TOTAL_FAT = Pattern.compile(
            "(?:Total\\s+Fat|Tot\\.?\\s*Fat)\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern SAT_FAT = Pattern.compile(
            "(?:Saturated\\s+Fat|Sat\\.?\\s*Fat)\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern PROTEIN = Pattern.compile(
            "Protein\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern CARBOHYDRATES = Pattern.compile(
            "(?:Total\\s+)?Carbohydrate[s]?\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern FIBER = Pattern.compile(
            "(?:Dietary\\s+)?Fiber\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern SUGAR = Pattern.compile(
            "(?:Total\\s+)?Sugars?\\s+(\\d+\\.?\\d*)\\s*g", Pattern.CASE_INSENSITIVE);

    private static final Pattern CHOLESTEROL = Pattern.compile(
            "(?:Cholesterol|Chol\\.?)\\s+(\\d+\\.?\\d*)\\s*mg", Pattern.CASE_INSENSITIVE);

    private static final Pattern SODIUM = Pattern.compile(
            "(?:Sodium|Sod\\.?)\\s+(\\d+\\.?\\d*)\\s*mg", Pattern.CASE_INSENSITIVE);

    private static final Pattern POTASSIUM = Pattern.compile(
            "Potassium\\s+(\\d+\\.?\\d*)\\s*mg", Pattern.CASE_INSENSITIVE);

    private static final Pattern SERVING_SIZE = Pattern.compile(
            "Serving\\s+[Ss]ize\\s+(\\d+\\.?\\d*)\\s+(.*)", Pattern.CASE_INSENSITIVE);

    public NutritionLabelData parse(String ocrText) {
        NutritionLabelData data = new NutritionLabelData();

        data.setCalories(extractDouble(CALORIES, ocrText));
        data.setTotalFat(extractDouble(TOTAL_FAT, ocrText));
        data.setSatFat(extractDouble(SAT_FAT, ocrText));
        data.setProtein(extractDouble(PROTEIN, ocrText));
        data.setCarbohydrates(extractDouble(CARBOHYDRATES, ocrText));
        data.setFiber(extractDouble(FIBER, ocrText));
        data.setSugar(extractDouble(SUGAR, ocrText));
        data.setCholesterol(extractDouble(CHOLESTEROL, ocrText));
        data.setSodium(extractDouble(SODIUM, ocrText));
        data.setPotassium(extractDouble(POTASSIUM, ocrText));

        Matcher servingMatcher = SERVING_SIZE.matcher(ocrText);
        if (servingMatcher.find()) {
            try {
                data.setServingSize(Double.parseDouble(servingMatcher.group(1)));
            } catch (NumberFormatException e) {
                // leave null
            }
            String unit = servingMatcher.group(2).trim();
            if (!unit.isEmpty()) {
                data.setMeasurement(unit);
            }
        }

        // Derive Net Carbs = Carbohydrates - Fiber when both present
        if (data.getCarbohydrates() != null && data.getFiber() != null) {
            data.setNetCarbs(data.getCarbohydrates() - data.getFiber());
        }

        return data;
    }

    private Double extractDouble(Pattern pattern, String text) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }
}
