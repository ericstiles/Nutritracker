package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NutritionLabelDataTest {

    @Test
    public void shouldConstructWithAllFields() {
        NutritionLabelData data = new NutritionLabelData();
        data.setCalories(200.0);
        data.setTotalFat(8.0);
        data.setSatFat(3.0);
        data.setProtein(5.0);
        data.setCarbohydrates(37.0);
        data.setFiber(4.0);
        data.setSugar(12.0);
        data.setCholesterol(0.0);
        data.setSodium(160.0);
        data.setPotassium(190.0);
        data.setServingSize(1.0);
        data.setMeasurement("cup (240ml)");
        data.setNetCarbs(33.0);

        assertEquals(200.0, data.getCalories(), 0.001);
        assertEquals(8.0, data.getTotalFat(), 0.001);
        assertEquals(3.0, data.getSatFat(), 0.001);
        assertEquals(5.0, data.getProtein(), 0.001);
        assertEquals(37.0, data.getCarbohydrates(), 0.001);
        assertEquals(4.0, data.getFiber(), 0.001);
        assertEquals(12.0, data.getSugar(), 0.001);
        assertEquals(0.0, data.getCholesterol(), 0.001);
        assertEquals(160.0, data.getSodium(), 0.001);
        assertEquals(190.0, data.getPotassium(), 0.001);
        assertEquals(1.0, data.getServingSize(), 0.001);
        assertEquals("cup (240ml)", data.getMeasurement());
        assertEquals(33.0, data.getNetCarbs(), 0.001);
    }

    @Test
    public void shouldHaveNullFieldsByDefault() {
        NutritionLabelData data = new NutritionLabelData();

        assertNull(data.getCalories());
        assertNull(data.getTotalFat());
        assertNull(data.getSatFat());
        assertNull(data.getProtein());
        assertNull(data.getCarbohydrates());
        assertNull(data.getFiber());
        assertNull(data.getSugar());
        assertNull(data.getCholesterol());
        assertNull(data.getSodium());
        assertNull(data.getPotassium());
        assertNull(data.getServingSize());
        assertNull(data.getMeasurement());
        assertNull(data.getNetCarbs());
    }

    @Test
    public void shouldReturnTrueForHasAnyValuesWhenOneFieldSet() {
        NutritionLabelData data = new NutritionLabelData();
        data.setCalories(100.0);

        assertTrue(data.hasAnyValues());
    }

    @Test
    public void shouldReturnFalseForHasAnyValuesWhenAllNull() {
        NutritionLabelData data = new NutritionLabelData();

        assertFalse(data.hasAnyValues());
    }

    @Test
    public void shouldReturnTrueForHasAnyValuesWhenOnlyMeasurementSet() {
        NutritionLabelData data = new NutritionLabelData();
        data.setMeasurement("cup");

        assertTrue(data.hasAnyValues());
    }
}
