package com.nutritrack.app.model;

import java.io.Serializable;

public class NutritionLabelData implements Serializable {

    private Double servingSize;
    private String measurement;
    private Double calories;
    private Double protein;
    private Double totalFat;
    private Double satFat;
    private Double netCarbs;
    private Double carbohydrates;
    private Double fiber;
    private Double sugar;
    private Double cholesterol;
    private Double sodium;
    private Double potassium;

    public boolean hasAnyValues() {
        return servingSize != null || measurement != null || calories != null
                || protein != null || totalFat != null || satFat != null
                || netCarbs != null || carbohydrates != null || fiber != null
                || sugar != null || cholesterol != null || sodium != null
                || potassium != null;
    }

    public Double getServingSize() { return servingSize; }
    public void setServingSize(Double servingSize) { this.servingSize = servingSize; }

    public String getMeasurement() { return measurement; }
    public void setMeasurement(String measurement) { this.measurement = measurement; }

    public Double getCalories() { return calories; }
    public void setCalories(Double calories) { this.calories = calories; }

    public Double getProtein() { return protein; }
    public void setProtein(Double protein) { this.protein = protein; }

    public Double getTotalFat() { return totalFat; }
    public void setTotalFat(Double totalFat) { this.totalFat = totalFat; }

    public Double getSatFat() { return satFat; }
    public void setSatFat(Double satFat) { this.satFat = satFat; }

    public Double getNetCarbs() { return netCarbs; }
    public void setNetCarbs(Double netCarbs) { this.netCarbs = netCarbs; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }

    public Double getFiber() { return fiber; }
    public void setFiber(Double fiber) { this.fiber = fiber; }

    public Double getSugar() { return sugar; }
    public void setSugar(Double sugar) { this.sugar = sugar; }

    public Double getCholesterol() { return cholesterol; }
    public void setCholesterol(Double cholesterol) { this.cholesterol = cholesterol; }

    public Double getSodium() { return sodium; }
    public void setSodium(Double sodium) { this.sodium = sodium; }

    public Double getPotassium() { return potassium; }
    public void setPotassium(Double potassium) { this.potassium = potassium; }
}
