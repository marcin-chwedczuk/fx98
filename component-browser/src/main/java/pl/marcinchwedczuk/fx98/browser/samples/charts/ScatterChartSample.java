package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.ScatterChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberSeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class ScatterChartSample implements ComponentSample {
    @Override
    public String name() {
        return "ScatterChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), ScatterChart.class,
                "Points use .chart-symbol with .default-color0... classes.",
                ScatterChartSample::chart);
    }

    private static ScatterChart<Number, Number> chart() {
        ScatterChart<Number, Number> chart = still(new ScatterChart<>(numberAxis("Minute"), numberAxis("Usage %")), "Performance");
        chart.getData().addAll(numberSeries());
        return chart;
    }
}
