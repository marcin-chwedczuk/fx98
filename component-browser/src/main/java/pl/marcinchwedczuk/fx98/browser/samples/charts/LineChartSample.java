package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberSeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class LineChartSample implements ComponentSample {
    @Override
    public String name() {
        return "LineChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), LineChart.class,
                "Lines use .chart-series-line and points .chart-line-symbol, with .default-color0... classes.",
                LineChartSample::chart);
    }

    private static LineChart<Number, Number> chart() {
        LineChart<Number, Number> chart = still(new LineChart<>(numberAxis("Minute"), numberAxis("Usage %")), "Performance");
        chart.getData().addAll(numberSeries());
        return chart;
    }
}
