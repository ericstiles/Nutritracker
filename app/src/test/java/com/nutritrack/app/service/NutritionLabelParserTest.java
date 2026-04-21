package com.nutritrack.app.service;

import com.nutritrack.app.model.NutritionLabelData;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NutritionLabelParserTest {

    private final NutritionLabelParser parser = new NutritionLabelParser();

    @Test
    public void shouldParseStandardUSNutritionLabel() {
        String ocrText = "Nutrition Facts\n"
                + "Serving Size 1 cup (240ml)\n"
                + "Calories 200\n"
                + "Total Fat 8g\n"
                + "Saturated Fat 3g\n"
                + "Protein 5g\n"
                + "Total Carbohydrate 37g\n"
                + "Dietary Fiber 4g\n"
                + "Total Sugars 12g\n"
                + "Cholesterol 30mg\n"
                + "Sodium 160mg\n"
                + "Potassium 190mg\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertTrue(result.hasAnyValues());
        assertEquals(200.0, result.getCalories(), 0.001);
        assertEquals(8.0, result.getTotalFat(), 0.001);
        assertEquals(3.0, result.getSatFat(), 0.001);
        assertEquals(5.0, result.getProtein(), 0.001);
        assertEquals(37.0, result.getCarbohydrates(), 0.001);
        assertEquals(4.0, result.getFiber(), 0.001);
        assertEquals(12.0, result.getSugar(), 0.001);
        assertEquals(30.0, result.getCholesterol(), 0.001);
        assertEquals(160.0, result.getSodium(), 0.001);
        assertEquals(190.0, result.getPotassium(), 0.001);
        assertEquals(1.0, result.getServingSize(), 0.001);
        assertEquals("cup (240ml)", result.getMeasurement());
    }

    @Test
    public void shouldHandleCommonAbbreviations() {
        String ocrText = "Cal 250\n"
                + "Tot. Fat 10g\n"
                + "Sat. Fat 4g\n"
                + "Chol. 45mg\n"
                + "Sod. 200mg\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(250.0, result.getCalories(), 0.001);
        assertEquals(10.0, result.getTotalFat(), 0.001);
        assertEquals(4.0, result.getSatFat(), 0.001);
        assertEquals(45.0, result.getCholesterol(), 0.001);
        assertEquals(200.0, result.getSodium(), 0.001);
    }

    @Test
    public void shouldHandleDecimalValues() {
        String ocrText = "Calories 150\n"
                + "Total Fat 3.5g\n"
                + "Saturated Fat 1.5g\n"
                + "Protein 2.5g\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(3.5, result.getTotalFat(), 0.001);
        assertEquals(1.5, result.getSatFat(), 0.001);
        assertEquals(2.5, result.getProtein(), 0.001);
    }

    @Test
    public void shouldHandlePartialExtraction() {
        String ocrText = "Calories 100\n"
                + "Protein 8g\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertTrue(result.hasAnyValues());
        assertEquals(100.0, result.getCalories(), 0.001);
        assertEquals(8.0, result.getProtein(), 0.001);
        assertNull(result.getTotalFat());
        assertNull(result.getSatFat());
        assertNull(result.getCarbohydrates());
        assertNull(result.getFiber());
        assertNull(result.getSugar());
        assertNull(result.getCholesterol());
        assertNull(result.getSodium());
        assertNull(result.getPotassium());
    }

    @Test
    public void shouldReturnAllNullForUnrecognizableText() {
        String ocrText = "This is just some random text\nNothing useful here\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertFalse(result.hasAnyValues());
    }

    @Test
    public void shouldExtractServingSizeAndSplitNumericUnit() {
        String ocrText = "Serving Size 2 pieces (85g)\n"
                + "Calories 300\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(2.0, result.getServingSize(), 0.001);
        assertEquals("pieces (85g)", result.getMeasurement());
        assertEquals(300.0, result.getCalories(), 0.001);
    }

    @Test
    public void shouldDeriveNetCarbsFromCarbohydratesMinusFiber() {
        String ocrText = "Total Carbohydrate 37g\n"
                + "Dietary Fiber 4g\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(37.0, result.getCarbohydrates(), 0.001);
        assertEquals(4.0, result.getFiber(), 0.001);
        assertEquals(33.0, result.getNetCarbs(), 0.001);
    }

    @Test
    public void shouldNotDeriveNetCarbsWhenFiberMissing() {
        String ocrText = "Total Carbohydrate 37g\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(37.0, result.getCarbohydrates(), 0.001);
        assertNull(result.getNetCarbs());
    }

    @Test
    public void shouldHandleKcalAbbreviation() {
        String ocrText = "Kcal 180\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(180.0, result.getCalories(), 0.001);
    }

    @Test
    public void shouldHandleSugarsWithoutTotal() {
        String ocrText = "Sugars 8g\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(8.0, result.getSugar(), 0.001);
    }

    @Test
    public void shouldHandleServingSizeWithDecimal() {
        String ocrText = "Serving Size 0.5 cup\nCalories 100\n";

        NutritionLabelData result = parser.parse(ocrText);

        assertEquals(0.5, result.getServingSize(), 0.001);
        assertEquals("cup", result.getMeasurement());
    }
}
