package com.nutritrack.app.util;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.renderer.XAxisRenderer;
import com.github.mikephil.charting.utils.Transformer;
import com.github.mikephil.charting.utils.ViewPortHandler;

/**
 * MPAndroidChart's default axis label placement caps forced positions at 25
 * ({@code AxisBase#setLabelCount}) and only draws text at near-exact integer
 * positions ({@code IndexAxisValueFormatter}), so it can never place one label
 * slot per day for a 30/90-day range. This renderer bypasses that computation
 * entirely and places exactly one integer position per day, so every index in
 * the chart's date-label list is addressable.
 *
 * <p>Assumes {@code min}/{@code max} are always the chart's full integer day
 * range (0..days-1) — only true while the chart has zoom disabled
 * ({@code setScaleEnabled(false)}), since zoom/pan would otherwise pass a
 * fractional visible sub-range here instead.
 */
public class WeightChartXAxisRenderer extends XAxisRenderer {

    public WeightChartXAxisRenderer(ViewPortHandler viewPortHandler, XAxis xAxis, Transformer transformer) {
        super(viewPortHandler, xAxis, transformer);
    }

    @Override
    protected void computeAxisValues(float min, float max) {
        int days = Math.round(max - min) + 1;
        float[] entries = new float[days];
        for (int i = 0; i < days; i++) {
            entries[i] = min + i;
        }
        mAxis.mEntries = entries;
        mAxis.mEntryCount = days;
    }
}
