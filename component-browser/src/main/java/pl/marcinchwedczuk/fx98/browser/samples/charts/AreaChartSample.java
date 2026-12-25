package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberSeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class AreaChartSample implements ComponentSample {
    @Override
    public String name() {
        return "AreaChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), AreaChart.class,
                "Areas use .chart-series-area-fill and .chart-series-area-line.",
                AreaChartSample::chart);
    }

    private static AreaChart<Number, Number> chart() {
        AreaChart<Number, Number> chart = still(new AreaChart<>(numberAxis("Minute"), numberAxis("Usage %")), "Performance");
        chart.getData().addAll(numberSeries());
        return chart;
    }
}
