package com.nutritrack.app.util;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.utils.Transformer;
import com.github.mikephil.charting.utils.ViewPortHandler;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

public class WeightChartXAxisRendererTest {

    @Test
    public void computeAxisValues_producesOneIntegerEntryPerDay() {
        XAxis xAxis = new XAxis();
        WeightChartXAxisRenderer renderer = new WeightChartXAxisRenderer(
                mock(ViewPortHandler.class), xAxis, mock(Transformer.class));

        renderer.computeAxisValues(0f, 29f);

        assertEquals("30 days must produce exactly 30 entries, not the library's default 25-label cap",
                30, xAxis.mEntryCount);
        for (int i = 0; i < 30; i++) {
            assertEquals("Entry " + i + " must be the exact integer day index",
                    (float) i, xAxis.mEntries[i], 0.0001f);
        }
    }

    @Test
    public void computeAxisValues_handlesNinetyDayRangeBeyondDefaultLabelCap() {
        XAxis xAxis = new XAxis();
        WeightChartXAxisRenderer renderer = new WeightChartXAxisRenderer(
                mock(ViewPortHandler.class), xAxis, mock(Transformer.class));

        renderer.computeAxisValues(0f, 89f);

        assertEquals(90, xAxis.mEntryCount);
        assertEquals(0f, xAxis.mEntries[0], 0.0001f);
        assertEquals(89f, xAxis.mEntries[89], 0.0001f);
    }
}
