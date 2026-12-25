package pl.marcinchwedczuk.fx98.browser.samples.charts;

import javafx.scene.Node;
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.StackedAreaChart;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberAxis;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.numberSeries;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.page;
import static pl.marcinchwedczuk.fx98.browser.samples.charts.ChartPages.still;

public class StackedAreaChartSample implements ComponentSample {
    @Override
    public String name() {
        return "StackedAreaChart";
    }

    @Override
    public Node createPreview() {
        return page(name(), StackedAreaChart.class,
                "Stacked areas use the same classes as AreaChart.",
                StackedAreaChartSample::chart);
    }

    private static StackedAreaChart<Number, Number> chart() {
        StackedAreaChart<Number, Number> chart = still(new StackedAreaChart<>(numberAxis("Minute"), numberAxis("Usage %")), "Performance");
        chart.getData().addAll(numberSeries());
        return chart;
    }
}
